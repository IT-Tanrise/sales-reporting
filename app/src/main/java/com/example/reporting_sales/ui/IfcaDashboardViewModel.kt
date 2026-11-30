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
            val cachedForFilter = repository.loadCachedReport(currentFilter)
            val hasExistingData = _uiState.value.debtors.isNotEmpty()

            if (!hasExistingData && cachedForFilter != null) {
                val cachedFilters = repository.loadCachedFilters(
                    year = currentFilter.year,
                    entityCd = currentFilter.entityCd
                ) ?: _uiState.value.filterOptions
                publishSnapshot(
                    filterState = currentFilter,
                    filterOptions = cachedFilters,
                    page1 = cachedForFilter.toSalesReportResponse(),
                    debtors = cachedForFilter.debtors,
                    loadedPages = cachedForFilter.meta.lastPage.coerceAtLeast(1),
                    totalPages = cachedForFilter.meta.lastPage.coerceAtLeast(1),
                    totalMatchingServer = cachedForFilter.totalMatchingServer,
                    isLoadingPages = false,
                    isRefreshing = true,
                    isOfflineData = false,
                    lastSyncedLocalAtEpochMs = cachedForFilter.cachedAtEpochMs,
                    offlineNoticeMessage = null
                )
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = !hasExistingData && !isUserRefresh,
                        isRefreshing = hasExistingData || isUserRefresh,
                        isLoadingPages = false,
                        errorMessage = null
                    )
                }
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
                    repository.loadCachedFilters(currentFilter.year, currentFilter.entityCd)
                        ?: _uiState.value.filterOptions
                }

                val syncEpochMs = System.currentTimeMillis()
                val accumulated = page1.data.toMutableList()
                val lastPage = page1.meta.lastPage.coerceAtLeast(1)

                repository.saveCachedReport(
                    filter = currentFilter,
                    page1 = page1,
                    debtors = accumulated,
                    isCompletePages = lastPage <= 1,
                    cachedAtEpochMs = syncEpochMs
                )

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
                            if (isDone) {
                                repository.saveCachedReport(
                                    filter = currentFilter,
                                    page1 = page1,
                                    debtors = accumulated.toList(),
                                    isCompletePages = true,
                                    cachedAtEpochMs = syncEpochMs
                                )
                            }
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
                                lastSyncedLocalAtEpochMs = syncEpochMs,
                                offlineNoticeMessage = null
                            )
                        }
                    } catch (ce: CancellationException) {
                        throw ce
                    } catch (pageError: Throwable) {
                        val wibLabel = IfcaLocalCacheStore.formatWibTimestamp(syncEpochMs)
                        val reason = describeFailureReason(pageError)
                        _uiState.update {
                            it.copy(
                                isLoadingPages = false,
                                isRefreshing = false,
                                isOfflineData = true,
                                offlineNoticeMessage = "Sinkronisasi halaman lanjutan terputus ($reason). Menampilkan sebagian data yang ditarik pada $wibLabel."
                            )
                        }
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (throwable: Throwable) {
                val fallbackCache = cachedForFilter ?: repository.loadLatestCachedReport()
                if (fallbackCache != null) {
                    val resolvedFilter = fallbackCache.toFilterState()
                    val filterReverted = resolvedFilter != currentFilter
                    val fallbackFilters = repository.loadCachedFilters(
                        year = resolvedFilter.year,
                        entityCd = resolvedFilter.entityCd
                    ) ?: _uiState.value.filterOptions

                    publishSnapshot(
                        filterState = resolvedFilter,
                        filterOptions = fallbackFilters,
                        page1 = fallbackCache.toSalesReportResponse(),
                        debtors = fallbackCache.debtors,
                        loadedPages = fallbackCache.meta.lastPage.coerceAtLeast(1),
                        totalPages = fallbackCache.meta.lastPage.coerceAtLeast(1),
                        totalMatchingServer = fallbackCache.totalMatchingServer,
                        isLoadingPages = false,
                        isRefreshing = false,
                        isOfflineData = true,
                        lastSyncedLocalAtEpochMs = fallbackCache.cachedAtEpochMs,
                        offlineNoticeMessage = buildOfflineNotice(
                            cachedAtEpochMs = fallbackCache.cachedAtEpochMs,
                            throwable = throwable,
                            filterReverted = filterReverted
                        )
                    )
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingPages = false,
                            isOfflineData = false,
                            offlineNoticeMessage = null,
                            errorMessage = mapFatalNetworkError(throwable)
                        )
                    }
                }
            }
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

    private fun buildOfflineNotice(
        cachedAtEpochMs: Long,
        throwable: Throwable,
        filterReverted: Boolean
    ): String {
        val wibTime = IfcaLocalCacheStore.formatWibTimestamp(cachedAtEpochMs)
        val reason = describeFailureReason(throwable)
        return if (filterReverted) {
            "Data untuk filter yang dipilih belum tersimpan secara offline. Menampilkan data terakhir yang ditarik pada $wibTime karena $reason (bukan data live)."
        } else {
            "Data ini ditarik pada $wibTime. Karena $reason, aplikasi tidak dapat mengambil data live terbaru (sedang menampilkan data offline)."
        }
    }

    private fun describeFailureReason(throwable: Throwable): String {
        return when (throwable) {
            is ConnectException -> "koneksi ke server API terputus"
            is SocketTimeoutException -> "koneksi ke server timeout"
            is UnknownHostException -> "server API tidak terjangkau"
            is HttpException -> "server API bermasalah (HTTP ${throwable.code()})"
            else -> "terjadi kendala koneksi / API server"
        }
    }

    private fun mapFatalNetworkError(throwable: Throwable): String {
        val reason = describeFailureReason(throwable)
        return "Gagal mengambil data karena $reason dan belum ada data cache lokal yang tersimpan. Silakan coba sinkronisasi ulang saat koneksi pulih."
    }
}
