package com.example.reporting_sales.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterOptions
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.IfcaProjectWhitelist
import com.example.reporting_sales.data.IfcaRepository
import com.example.reporting_sales.data.local.IfcaLocalCacheStore
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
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
import java.util.Locale
import kotlin.math.roundToLong

class IfcaDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = IfcaRepository(application)

    private val _uiState = MutableStateFlow(IfcaDashboardUiState(isLoading = true))
    val uiState: StateFlow<IfcaDashboardUiState> = _uiState.asStateFlow()

    private var activeLoadJob: Job? = null

    init {
        loadReport(isUserRefresh = false)
    }

    fun selectEntity(
        entityCd: String?,
        entityLabel: String?
    ) {
        val normalizedCd = entityCd?.trim()?.takeIf { it.isNotBlank() }
        val normalizedLabel = entityLabel?.trim()?.takeIf { it.isNotBlank() }
        val current = _uiState.value.filterState

        if (current.entityCd == normalizedCd) {
            return
        }

        val next = current.copy(
            entityCd = normalizedCd,
            entityLabel = normalizedLabel,
            projectNo = null,
            projectLabel = null
        )
        _uiState.update { state ->
            state.copy(filterState = next)
        }
        loadReport(isUserRefresh = false, forceRefreshFilters = false)
    }

    fun ensureEntityScopeForDetail(
        entityCd: String,
        entityLabel: String
    ) {
        val normalizedCd = entityCd.trim().takeIf { it.isNotBlank() } ?: return
        val normalizedLabel = entityLabel.trim().takeIf { it.isNotBlank() }
        val current = _uiState.value.filterState

        if (current.entityCd.isNullOrBlank() && current.projectNo.isNullOrBlank()) {
            return
        }
        if (current.entityCd?.trim().equals(normalizedCd, ignoreCase = true) &&
            current.projectNo.isNullOrBlank()
        ) {
            return
        }

        val next = current.copy(
            entityCd = normalizedCd,
            entityLabel = normalizedLabel,
            projectNo = null,
            projectLabel = null
        )
        _uiState.update { state ->
            state.copy(filterState = next)
        }
        loadReport(isUserRefresh = false, forceRefreshFilters = false)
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
        val current = _uiState.value.filterState
        applyFilter(
            IfcaFilterState(
                year = 2026,
                entityCd = current.entityCd,
                entityLabel = current.entityLabel
            )
        )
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
                    errorMessage = "No internet connection. Connect your device to load data."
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
                    throw IllegalStateException("API server returned an error status.")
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
                                    offlineNoticeMessage = "Connection to IFCA server dropped mid-sync. Showing partial data fetched at $wibLabel."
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

    @Suppress("UNUSED_PARAMETER")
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
        val prevEntities = _uiState.value.allEntities
        val entityNameLookup = buildMap {
            prevEntities.forEach { e ->
                val cd = e.entityCd.trim()
                val name = e.entityName?.trim()
                if (cd.isNotBlank() && !name.isNullOrBlank()) put(cd, name)
            }
            filterOptions.entities.forEach { e ->
                val cd = e.entityCd.trim()
                val name = e.entityName?.trim()
                if (cd.isNotBlank() && !name.isNullOrBlank()) put(cd, name)
            }
            page1.projectBreakdown.forEach { b ->
                val cd = b.entityCd.trim()
                val name = b.entityName?.trim()
                if (cd.isNotBlank() && !name.isNullOrBlank()) put(cd, name)
            }
            debtors.forEach { d ->
                val cd = d.entityCd.trim()
                val name = d.entityName?.trim()
                if (cd.isNotBlank() && !name.isNullOrBlank()) put(cd, name)
            }
        }

        val allowedDebtors = debtors.filter { debtor ->
            IfcaDashboardAggregator.isDisplayableProject(debtor.projectName) &&
                IfcaProjectWhitelist.isAllowedProject(
                    projectName = debtor.projectName,
                    entityCd = debtor.entityCd,
                    entityName = debtor.entityName ?: entityNameLookup[debtor.entityCd.trim()]
                )
        }

        val allowedBreakdowns = page1.projectBreakdown.filter { item ->
            IfcaDashboardAggregator.isDisplayableProject(item.projectName) &&
                IfcaProjectWhitelist.isAllowedProject(
                    projectName = item.projectName,
                    entityCd = item.entityCd,
                    entityName = item.entityName ?: entityNameLookup[item.entityCd.trim()]
                )
        }

        val hasSpecificBuOrProject = !filterState.entityCd.isNullOrBlank() || !filterState.projectNo.isNullOrBlank()
        val resolvedStock = if (hasSpecificBuOrProject) {
            page1.summary.effectiveTotalStock
                ?: allowedBreakdowns.mapNotNull { it.effectiveStock }.takeIf { it.isNotEmpty() }?.sum()
        } else {
            allowedBreakdowns
                .mapNotNull { it.effectiveStock }
                .takeIf { it.isNotEmpty() }
                ?.sum()
        }

        val distinctCustomers = allowedDebtors
            .map { d ->
                val name = d.customerName.trim()
                if (name.isBlank() || name == "-") d.debtorAcct.trim() else name.uppercase(Locale.US)
            }
            .filter { it.isNotBlank() }
            .distinct()
            .size

        val totalSchedulesFromDebtors = allowedDebtors.sumOf {
            if (it.schedules.isNotEmpty()) it.schedules.size else it.totalTerms
        }

        val summary = when {
            isLoadingPages && allowedBreakdowns.isNotEmpty() -> {
                val sched = allowedBreakdowns.sumOf { it.totalScheduled }
                val real = allowedBreakdowns.sumOf { it.totalRealized }
                val out = allowedBreakdowns.sumOf { it.totalOutstanding }
                val cashReal = allowedBreakdowns.sumOf { it.totalCashRealized }
                val cashOut = (sched - cashReal).coerceAtLeast(0.0)
                val units = allowedBreakdowns.sumOf { it.unitCount }
                val rate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
                val cashRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                SalesReportSummary(
                    totalScheduled = sched,
                    totalRealized = real,
                    totalOutstanding = out,
                    collectionRate = (rate * 10.0).roundToLong() / 10.0,
                    totalCashRealized = cashReal,
                    totalCashOutstanding = cashOut,
                    cashCollectionRate = (cashRate * 10.0).roundToLong() / 10.0,
                    totalCustomers = distinctCustomers,
                    totalUnits = units,
                    totalStock = resolvedStock,
                    totalAvailableStock = resolvedStock,
                    totalSchedules = totalSchedulesFromDebtors,
                    lastSyncedAt = page1.summary.lastSyncedAt,
                    lastSyncedLabel = page1.summary.lastSyncedLabel
                )
            }

            allowedDebtors.isNotEmpty() -> {
                val sched = allowedDebtors.sumOf { it.totalScheduled }
                val real = allowedDebtors.sumOf { it.totalRealized }
                val out = allowedDebtors.sumOf { it.totalOutstanding }
                val cashReal = allowedDebtors.sumOf { it.totalCashRealized }
                val cashOut = (sched - cashReal).coerceAtLeast(0.0)
                val rate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
                val cashRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                SalesReportSummary(
                    totalScheduled = sched,
                    totalRealized = real,
                    totalOutstanding = out,
                    collectionRate = (rate * 10.0).roundToLong() / 10.0,
                    totalCashRealized = cashReal,
                    totalCashOutstanding = cashOut,
                    cashCollectionRate = (cashRate * 10.0).roundToLong() / 10.0,
                    totalCustomers = distinctCustomers,
                    totalUnits = allowedDebtors.size,
                    totalStock = resolvedStock,
                    totalAvailableStock = resolvedStock,
                    totalSchedules = totalSchedulesFromDebtors,
                    lastSyncedAt = page1.summary.lastSyncedAt,
                    lastSyncedLabel = page1.summary.lastSyncedLabel
                )
            }

            allowedBreakdowns.isNotEmpty() -> {
                val sched = allowedBreakdowns.sumOf { it.totalScheduled }
                val real = allowedBreakdowns.sumOf { it.totalRealized }
                val out = allowedBreakdowns.sumOf { it.totalOutstanding }
                val cashReal = allowedBreakdowns.sumOf { it.totalCashRealized }
                val cashOut = (sched - cashReal).coerceAtLeast(0.0)
                val units = allowedBreakdowns.sumOf { it.unitCount }
                val rate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
                val cashRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                SalesReportSummary(
                    totalScheduled = sched,
                    totalRealized = real,
                    totalOutstanding = out,
                    collectionRate = (rate * 10.0).roundToLong() / 10.0,
                    totalCashRealized = cashReal,
                    totalCashOutstanding = cashOut,
                    cashCollectionRate = (cashRate * 10.0).roundToLong() / 10.0,
                    totalCustomers = distinctCustomers,
                    totalUnits = units,
                    totalStock = resolvedStock,
                    totalAvailableStock = resolvedStock,
                    totalSchedules = totalSchedulesFromDebtors,
                    lastSyncedAt = page1.summary.lastSyncedAt,
                    lastSyncedLabel = page1.summary.lastSyncedLabel
                )
            }

            else -> SalesReportSummary(
                lastSyncedAt = page1.summary.lastSyncedAt,
                lastSyncedLabel = page1.summary.lastSyncedLabel
            )
        }

        val statusMetrics = IfcaDashboardAggregator.buildStatusMetrics(allowedDebtors)
        val projectAnalytics = if (!isLoadingPages && allowedDebtors.isNotEmpty()) {
            IfcaDashboardAggregator.buildProjectAnalytics(
                debtors = allowedDebtors,
                serverProjectBreakdown = allowedBreakdowns
            )
        } else if (allowedBreakdowns.isNotEmpty()) {
            IfcaDashboardAggregator.buildProjectAnalyticsFromServer(
                projectBreakdown = allowedBreakdowns,
                totalScheduledOverride = summary.totalScheduled
            )
        } else {
            IfcaDashboardAggregator.buildProjectAnalytics(
                debtors = allowedDebtors,
                serverProjectBreakdown = allowedBreakdowns
            )
        }
        val categoryAnalytics = IfcaDashboardAggregator.buildCategoryAnalytics(allowedDebtors)
        val monthlyTrend = IfcaDashboardAggregator.buildMonthlyTrend(
            debtors = allowedDebtors,
            targetYear = filterState.year,
            targetMonth = if (filterState.year != null) filterState.month else null
        )
        val wibLabel = lastSyncedLocalAtEpochMs?.let { IfcaLocalCacheStore.formatWibTimestamp(it) }
        val allowedUnitTotal = if (isLoadingPages && allowedBreakdowns.isNotEmpty()) {
            summary.totalUnits
        } else {
            allowedDebtors.size
        }

        _uiState.update { prev ->
            val derivedProjectsFromBreakdowns = allowedBreakdowns
                .filter { it.projectNo.isNotBlank() }
                .map {
                    ProjectOptionDto(
                        projectNo = it.projectNo.trim(),
                        projectName = it.projectName.trim(),
                        entityCd = it.entityCd.trim()
                    )
                }
            val derivedProjectsFromDebtors = allowedDebtors
                .filter { it.projectNo.isNotBlank() }
                .map {
                    ProjectOptionDto(
                        projectNo = it.projectNo.trim(),
                        projectName = it.projectName.trim(),
                        entityCd = it.entityCd.trim()
                    )
                }

            val mergedProjects = linkedMapOf<String, ProjectOptionDto>()
            (prev.allProjects + filterOptions.projects + derivedProjectsFromBreakdowns + derivedProjectsFromDebtors)
                .forEach { proj ->
                    val key = "${proj.entityCd.trim()}|${proj.projectNo.trim()}"
                    val entName = entityNameLookup[proj.entityCd.trim()]
                    if (proj.projectNo.isNotBlank() &&
                        IfcaDashboardAggregator.isDisplayableProject(proj.projectName) &&
                        IfcaProjectWhitelist.isAllowedProject(proj.projectName, proj.entityCd, entName)
                    ) {
                        mergedProjects[key] = proj
                    }
                }

            val allowedEntityCodes = buildSet {
                mergedProjects.values.forEach { p ->
                    val cd = p.entityCd.trim()
                    if (cd.isNotBlank()) add(cd)
                }
                allowedBreakdowns.forEach { b ->
                    val cd = b.entityCd.trim()
                    if (cd.isNotBlank()) add(cd)
                }
                allowedDebtors.forEach { d ->
                    val cd = d.entityCd.trim()
                    if (cd.isNotBlank()) add(cd)
                }
            }

            val derivedFromBreakdown = allowedBreakdowns
                .filter { it.entityCd.isNotBlank() }
                .map { EntityOptionDto(entityCd = it.entityCd.trim(), entityName = it.entityName?.trim()) }
            val derivedFromDebtors = allowedDebtors
                .filter { it.entityCd.isNotBlank() }
                .map { EntityOptionDto(entityCd = it.entityCd.trim(), entityName = it.entityName?.trim()) }

            val mergedEntities = linkedMapOf<String, EntityOptionDto>()
            (prev.allEntities + filterOptions.entities + derivedFromBreakdown + derivedFromDebtors)
                .forEach { entity ->
                    val cd = entity.entityCd.trim()
                    val cleanName = entity.entityName?.trim()?.takeIf { it.isNotBlank() }
                        ?: entityNameLookup[cd]
                    if (cd.isNotBlank() &&
                        IfcaProjectWhitelist.isAllowedEntity(cd, cleanName, allowedEntityCodes)
                    ) {
                        val existing = mergedEntities[cd]
                        mergedEntities[cd] = EntityOptionDto(
                            entityCd = cd,
                            entityName = cleanName ?: existing?.entityName
                        )
                    }
                }

            val filteredOptions = filterOptions.copy(
                entities = filterOptions.entities.filter { entity ->
                    val cd = entity.entityCd.trim()
                    val cleanName = entity.entityName?.trim() ?: entityNameLookup[cd]
                    cd.isNotBlank() && IfcaProjectWhitelist.isAllowedEntity(cd, cleanName, allowedEntityCodes)
                },
                projects = filterOptions.projects.filter { proj ->
                    val entName = entityNameLookup[proj.entityCd.trim()]
                    proj.projectNo.isNotBlank() &&
                        IfcaDashboardAggregator.isDisplayableProject(proj.projectName) &&
                        IfcaProjectWhitelist.isAllowedProject(proj.projectName, proj.entityCd, entName)
                }
            )

            prev.copy(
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
                filterOptions = filteredOptions,
                allEntities = mergedEntities.values.toList(),
                allProjects = mergedProjects.values.toList(),
                summary = summary,
                statusMetrics = statusMetrics,
                projectAnalytics = projectAnalytics,
                categoryAnalytics = categoryAnalytics,
                monthlyTrend = monthlyTrend,
                debtors = allowedDebtors,
                totalMatchingServer = allowedUnitTotal
            )
        }
    }

    private fun buildFirestoreNotice(
        syncedAtEpochMs: Long,
        laravelError: Throwable
    ): String {
        val wibTime = IfcaLocalCacheStore.formatWibTimestamp(syncedAtEpochMs)
        return if (laravelError is HttpException) {
            "IFCA server returned an issue (HTTP ${laravelError.code()}). Showing backup snapshot as of $wibTime."
        } else {
            "Connection to IFCA server lost. Showing cached data synced on $wibTime (not live data)."
        }
    }

    private fun mapDualFailureError(
        laravelError: Throwable,
        @Suppress("UNUSED_PARAMETER") firestoreError: Throwable
    ): String {
        return if (laravelError is HttpException) {
            "IFCA server returned an error (HTTP ${laravelError.code()}) and backup data is not available."
        } else {
            "Connection to IFCA server lost and backup data could not be loaded. Check your internet connection and try again."
        }
    }
}
