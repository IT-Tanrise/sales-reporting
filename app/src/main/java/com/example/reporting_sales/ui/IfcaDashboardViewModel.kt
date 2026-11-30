package com.example.reporting_sales.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterOptions
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.IfcaRepository
import com.example.reporting_sales.data.local.IfcaLocalCacheStore
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesReportSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class IfcaDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = IfcaRepository(application)

    private val _uiState = MutableStateFlow(IfcaDashboardUiState(isLoading = true))
    val uiState: StateFlow<IfcaDashboardUiState> = _uiState.asStateFlow()

    private var activeLoadJob: Job? = null

    init {
        loadReport(isUserRefresh = false)
    }

    fun selectYear(year: Int?) {
        val current = _uiState.value.filterState
        val next = current.copy(
            year = year,
            month = if (year == null) null else current.month
        )
        applyFilter(next)
    }

    fun selectMonth(month: Int?) {
        val current = _uiState.value.filterState
        val effectiveYear = if (month != null && current.year == null) 2026 else current.year
        applyFilter(current.copy(year = effectiveYear, month = month))
    }

    fun selectProject(projectNo: String?, projectLabel: String?) {
        val current = _uiState.value.filterState
        val next = if (current.projectNo == projectNo) {
            current.copy(projectNo = null, projectLabel = null)
        } else {
            current.copy(projectNo = projectNo, projectLabel = projectLabel)
        }
        applyFilter(next)
    }

    fun selectStatus(status: String?) {
        val current = _uiState.value.filterState
        val nextStatus = if (current.status == status) null else status
        applyFilter(current.copy(status = nextStatus))
    }

    fun selectCategory(category: String?) {
        val current = _uiState.value.filterState
        val nextCategory = if (current.category == category) null else category
        applyFilter(current.copy(category = nextCategory))
    }

    fun resetFilters() {
        applyFilter(IfcaFilterState(year = 2026))
    }

    fun refresh() {
        loadReport(isUserRefresh = true, forceRefreshFilters = true)
    }

    private fun applyFilter(nextFilter: IfcaFilterState) {
        if (nextFilter == _uiState.value.filterState) return
        _uiState.update { it.copy(filterState = nextFilter) }
        loadReport(isUserRefresh = false, forceRefreshFilters = false)
    }

    private fun loadReport(
        isUserRefresh: Boolean,
        forceRefreshFilters: Boolean = false
    ) {
        activeLoadJob?.cancel()
        activeLoadJob = viewModelScope.launch {
            val currentFilter = _uiState.value.filterState

            if (!repository.hasInternetConnection()) {
                publishZeroOfflineState(
                    errorMessage = "Tidak ada koneksi internet. Hubungkan perangkat ke internet untuk memuat data."
                )
                return@launch
            }

            val hasExistingData = _uiState.value.debtors.isNotEmpty()
            _uiState.update {
                it.copy(
                    isLoading = !hasExistingData && !isUserRefresh,
                    isRefreshing = hasExistingData || isUserRefresh,
                    isLoadingPages = false,
                    errorMessage = null
                )
            }

            try {
                // Fetch page 1 first, then filters sequentially so single-threaded
                // local servers (e.g. `php artisan serve`) never drop/queue concurrent sockets.
                val page1 = repository.fetchPageWithDevFallback(
                    filter = currentFilter,
                    page = 1,
                    perPage = 100
                )
                if (page1.status.equals("error", ignoreCase = true)) {
                    throw IllegalStateException("API server mengembalikan status error.")
                }

                val filterOptions = try {
                    repository.fetchFilters(
                        year = currentFilter.year,
                        entityCd = currentFilter.entityCd,
                        forceRefresh = forceRefreshFilters
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Throwable) {
                    repository.fetchFirestoreFiltersFallback() ?: _uiState.value.filterOptions
                }

                val syncEpochMs = System.currentTimeMillis()
                val accumulated = page1.data.toMutableList()
                val lastPage = page1.meta.lastPage.coerceAtLeast(1)

                publishSnapshot(
                    filterState = currentFilter,
                    filterOptions = filterOptions,
                    page1 = page1,
                    debtors = accumulated,
                    loadedPages = 1,
                    totalPages = lastPage,
                    totalMatchingServer = page1.meta.total,
                    isLoadingPages = lastPage > 1,
                    isRefreshing = false,
                    isOfflineData = false,
                    isFirestoreFallback = false,
                    lastSyncedLocalAtEpochMs = syncEpochMs,
                    offlineNoticeMessage = null
                )

                if (lastPage > 1) {
                    try {
                        repository.fetchRemainingPages(
                            filter = currentFilter,
                            startPage = 2,
                            lastPage = lastPage,
                            perPage = 100
                        ) { completedPages, batch ->
                            accumulated.addAll(batch)
                            val isDone = completedPages >= lastPage
                            publishSnapshot(
                                filterState = currentFilter,
                                filterOptions = filterOptions,
                                page1 = page1,
                                debtors = accumulated.toList(),
                                loadedPages = completedPages,
                                totalPages = lastPage,
                                totalMatchingServer = page1.meta.total,
                                isLoadingPages = !isDone,
                                isRefreshing = false,
                                isOfflineData = false,
                                isFirestoreFallback = false,
                                lastSyncedLocalAtEpochMs = syncEpochMs,
                                offlineNoticeMessage = null
                            )
                        }
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (pageError: Throwable) {
                        val firestoreRecovered = tryFirestoreFallback(
                            filter = currentFilter,
                            laravelError = pageError
                        )
                        if (!firestoreRecovered) {
                            val wibLabel = IfcaLocalCacheStore.formatWibTimestamp(syncEpochMs)
                            _uiState.update {
                                it.copy(
                                    isLoadingPages = false,
                                    isRefreshing = false,
                                    isOfflineData = true,
                                    isFirestoreFallback = false,
                                    offlineNoticeMessage = "Koneksi ke server IFCA terputus di tengah proses. Menampilkan sebagian data yang ditarik pada $wibLabel."
                                )
                            }
                        }
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (laravelError: Throwable) {
                try {
                    val firestoreFallback = repository.fetchFirestoreReportFallback(currentFilter)
                    val resolvedOptions = firestoreFallback.filterOptions ?: _uiState.value.filterOptions

                    publishSnapshot(
                        filterState = currentFilter,
                        filterOptions = resolvedOptions,
                        page1 = firestoreFallback.response,
                        debtors = firestoreFallback.debtors,
                        loadedPages = 1,
                        totalPages = 1,
                        totalMatchingServer = firestoreFallback.debtors.size,
                        isLoadingPages = false,
                        isRefreshing = false,
                        isOfflineData = true,
                        isFirestoreFallback = true,
                        lastSyncedLocalAtEpochMs = firestoreFallback.syncedAtEpochMs,
                        offlineNoticeMessage = buildFirestoreNotice(
                            syncedAtEpochMs = firestoreFallback.syncedAtEpochMs,
                            laravelError = laravelError
                        )
                    )
                } catch (ce: CancellationException) {
                    throw ce
                } catch (firestoreError: Throwable) {
                    publishZeroOfflineState(
                        errorMessage = mapDualFailureError(
                            laravelError = laravelError,
                            firestoreError = firestoreError
                        )
                    )
                }
            }
        }
    }

    private suspend fun tryFirestoreFallback(
        filter: IfcaFilterState,
        laravelError: Throwable
    ): Boolean {
        return try {
            val firestoreFallback = repository.fetchFirestoreReportFallback(filter)
            val resolvedOptions = firestoreFallback.filterOptions ?: _uiState.value.filterOptions
            publishSnapshot(
                filterState = filter,
                filterOptions = resolvedOptions,
                page1 = firestoreFallback.response,
                debtors = firestoreFallback.debtors,
                loadedPages = 1,
                totalPages = 1,
                totalMatchingServer = firestoreFallback.debtors.size,
                isLoadingPages = false,
                isRefreshing = false,
                isOfflineData = true,
                isFirestoreFallback = true,
                lastSyncedLocalAtEpochMs = firestoreFallback.syncedAtEpochMs,
                offlineNoticeMessage = buildFirestoreNotice(
                    syncedAtEpochMs = firestoreFallback.syncedAtEpochMs,
                    laravelError = laravelError
                )
            )
            true
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: Throwable) {
            false
        }
    }

    private fun publishZeroOfflineState(errorMessage: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                isLoadingPages = false,
                loadedPages = 0,
                totalPages = 1,
                errorMessage = errorMessage,
                isOfflineData = true,
                isFirestoreFallback = false,
                lastSyncedLocalAtEpochMs = null,
                lastSyncedLocalLabel = null,
                offlineNoticeMessage = null,
                summary = SalesReportSummary(),
                statusMetrics = emptyList(),
                projectAnalytics = emptyList(),
                categoryAnalytics = emptyList(),
                monthlyTrend = emptyList(),
                debtors = emptyList(),
                totalMatchingServer = 0
            )
        }
    }

    private fun publishSnapshot(
        filterState: IfcaFilterState,
        filterOptions: IfcaFilterOptions,
        page1: SalesReportResponse,
        debtors: List<SalesDebtorDto>,
        loadedPages: Int,
        totalPages: Int,
        totalMatchingServer: Int,
        isLoadingPages: Boolean,
        isRefreshing: Boolean,
        isOfflineData: Boolean,
        isFirestoreFallback: Boolean,
        lastSyncedLocalAtEpochMs: Long?,
        offlineNoticeMessage: String?
    ) {
        val summary = page1.summary
        val statusMetrics = if (page1.statusBreakdown.isNotEmpty()) {
            IfcaDashboardAggregator.buildStatusMetricsFromServer(page1.statusBreakdown)
        } else {
            IfcaDashboardAggregator.buildStatusMetrics(debtors)
        }
        val projectAnalytics = if (page1.projectBreakdown.isNotEmpty()) {
            IfcaDashboardAggregator.buildProjectAnalyticsFromServer(
                projectBreakdown = page1.projectBreakdown,
                totalScheduledOverride = summary.totalScheduled
            )
        } else {
            IfcaDashboardAggregator.buildProjectAnalytics(debtors)
        }
        val categoryAnalytics = IfcaDashboardAggregator.buildCategoryAnalytics(debtors)
        val monthlyTrend = IfcaDashboardAggregator.buildMonthlyTrend(debtors)
        val wibLabel = lastSyncedLocalAtEpochMs?.let { IfcaLocalCacheStore.formatWibTimestamp(it) }

        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = isRefreshing,
                isLoadingPages = isLoadingPages,
                loadedPages = loadedPages,
                totalPages = totalPages,
                errorMessage = null,
                isOfflineData = isOfflineData,
                isFirestoreFallback = isFirestoreFallback,
                lastSyncedLocalAtEpochMs = lastSyncedLocalAtEpochMs,
                lastSyncedLocalLabel = wibLabel,
                offlineNoticeMessage = offlineNoticeMessage,
                filterState = filterState,
                filterOptions = filterOptions,
                summary = summary,
                statusMetrics = statusMetrics,
                projectAnalytics = projectAnalytics,
                categoryAnalytics = categoryAnalytics,
                monthlyTrend = monthlyTrend,
                debtors = debtors,
                totalMatchingServer = totalMatchingServer
            )
        }
    }

    private fun buildFirestoreNotice(
        syncedAtEpochMs: Long,
        @Suppress("UNUSED_PARAMETER") laravelError: Throwable
    ): String {
        val wibTime = IfcaLocalCacheStore.formatWibTimestamp(syncedAtEpochMs)
        return "Koneksi ke server IFCA terputus. Menampilkan data lama yang ditarik pada $wibTime (bukan data live)."
    }

    private fun mapDualFailureError(
        @Suppress("UNUSED_PARAMETER") laravelError: Throwable,
        @Suppress("UNUSED_PARAMETER") firestoreError: Throwable
    ): String {
        return "Koneksi ke server IFCA terputus dan data cadangan belum dapat dimuat. Pastikan internet aktif lalu coba lagi."
    }
}
