package com.example.reporting_sales.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.reporting_sales.data.local.CachedSalesReportPayload
import com.example.reporting_sales.data.local.IfcaLocalCacheStore
import com.example.reporting_sales.data.remote.ApiConfig
import com.example.reporting_sales.data.remote.ApiEnvironment
import com.example.reporting_sales.data.remote.IfcaFirestoreSnapshotDataSource
import com.example.reporting_sales.data.remote.SalesApiService
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.ConnectException
import java.net.SocketTimeoutException

data class FirestoreFallbackResult(
    val snapshotKey: String,
    val response: SalesReportResponse,
    val debtors: List<SalesDebtorDto>,
    val filterOptions: IfcaFilterOptions?,
    val syncedAtEpochMs: Long
)

class IfcaRepository(
    context: Context,
    private val localCacheStore: IfcaLocalCacheStore = IfcaLocalCacheStore.fromContext(context),
    private val firestoreDataSource: IfcaFirestoreSnapshotDataSource = IfcaFirestoreSnapshotDataSource(),
    private val apiFactory: (String) -> SalesApiService = { baseUrl -> SalesApiService.create(baseUrl) }
) {

    private val appContext: Context = context.applicationContext

    @Volatile
    private var activeBaseUrl: String = ApiConfig.BASE_URL

    @Volatile
    private var cachedApiService: Pair<String, SalesApiService>? = null

    @Volatile
    private var cachedFilters: MutableMap<Pair<Int?, String?>, IfcaFilterOptions> = mutableMapOf()

    fun hasInternetConnection(): Boolean {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun getApiService(baseUrl: String = activeBaseUrl): SalesApiService {
        val normalized = ApiConfig.normalizeBaseUrl(baseUrl)
        val existing = cachedApiService
        if (existing != null && existing.first == normalized) {
            return existing.second
        }
        val created = apiFactory(normalized)
        cachedApiService = normalized to created
        return created
    }

    suspend fun fetchFilters(
        year: Int? = null,
        entityCd: String? = null,
        forceRefresh: Boolean = false
    ): IfcaFilterOptions = withContext(Dispatchers.IO) {
        val cacheKey = year to entityCd
        val existing = cachedFilters[cacheKey]
        if (!forceRefresh && existing != null) return@withContext existing
        if (forceRefresh) {
            cachedFilters.clear()
        }

        val api = getApiService()
        val response = api.getFilters(year = year, entityCd = entityCd)
        val raw = response.data
        val cleanedEntities = raw.entities
            .map { it.copy(entityName = it.entityName?.trim()) }
            .filter { it.entityCd.isNotBlank() }
        val cleanedProjects = raw.projects
            .map { it.copy(projectName = it.projectName.trim()) }
            .filter {
                it.projectNo.isNotBlank() &&
                    IfcaDashboardAggregator.isDisplayableProject(it.projectName)
            }

        val options = IfcaFilterOptions(
            years = raw.years.sortedDescending(),
            entities = cleanedEntities,
            projects = cleanedProjects,
            categories = raw.categories.ifEmpty { IfcaFilterOptions().categories },
            statuses = raw.statuses.ifEmpty { IfcaFilterOptions().statuses }
        )
        cachedFilters[cacheKey] = options
        localCacheStore.saveFilters(year = year, entityCd = entityCd, options = options)
        options
    }

    suspend fun fetchPageWithDevFallback(
        filter: IfcaFilterState,
        page: Int,
        perPage: Int = 100,
        includeSchedules: Boolean = true
    ): SalesReportResponse = withContext(Dispatchers.IO) {
        try {
            fetchPage(
                filter = filter,
                page = page,
                perPage = perPage,
                includeSchedules = includeSchedules
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (primaryError: Throwable) {
            if (ApiConfig.CURRENT_ENV != ApiEnvironment.DEVELOPMENT) {
                throw primaryError
            }
            if (primaryError !is ConnectException && primaryError !is SocketTimeoutException) {
                throw primaryError
            }

            val currentNormalized = ApiConfig.normalizeBaseUrl(activeBaseUrl)
            val fallbackNormalized = when (currentNormalized) {
                ApiConfig.normalizeBaseUrl(ApiConfig.DEV_BASE_URL) ->
                    ApiConfig.normalizeBaseUrl(ApiConfig.EMULATOR_FALLBACK_URL)
                ApiConfig.normalizeBaseUrl(ApiConfig.EMULATOR_FALLBACK_URL) ->
                    ApiConfig.normalizeBaseUrl(ApiConfig.DEV_BASE_URL)
                else -> null
            } ?: throw primaryError

            try {
                activeBaseUrl = fallbackNormalized
                fetchPage(
                    filter = filter,
                    page = page,
                    perPage = perPage,
                    includeSchedules = includeSchedules
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (_: Throwable) {
                activeBaseUrl = currentNormalized
                throw primaryError
            }
        }
    }

    suspend fun fetchPage(
        filter: IfcaFilterState,
        page: Int,
        perPage: Int = 100,
        includeSchedules: Boolean = true
    ): SalesReportResponse = withContext(Dispatchers.IO) {
        val api = getApiService()
        api.getSalesReport(
            year = filter.year,
            month = if (filter.year != null) filter.month else null,
            entityCd = filter.entityCd,
            projectNo = filter.projectNo,
            status = filter.status,
            category = filter.category,
            includeSchedules = if (includeSchedules) 1 else 0,
            page = page,
            perPage = perPage
        )
    }

    suspend fun fetchRemainingPages(
        filter: IfcaFilterState,
        startPage: Int,
        lastPage: Int,
        perPage: Int = 100,
        includeSchedules: Boolean = true,
        onBatchLoaded: suspend (loadedPageCount: Int, accumulatedBatch: List<SalesDebtorDto>) -> Unit
    ) = withContext(Dispatchers.IO) {
        if (startPage > lastPage) return@withContext
        val api = getApiService()

        for (pageNum in startPage..lastPage) {
            val response = api.getSalesReport(
                year = filter.year,
                month = if (filter.year != null) filter.month else null,
                entityCd = filter.entityCd,
                projectNo = filter.projectNo,
                status = filter.status,
                category = filter.category,
                includeSchedules = if (includeSchedules) 1 else 0,
                page = pageNum,
                perPage = perPage
            )
            onBatchLoaded(pageNum, response.data)
        }
    }

    suspend fun fetchFirestoreReportFallback(
        filter: IfcaFilterState
    ): FirestoreFallbackResult = withContext(Dispatchers.IO) {
        val reportSnap = firestoreDataSource.fetchReportSnapshot(filter)
        val filtersSnap = runCatching { firestoreDataSource.fetchFiltersSnapshot() }.getOrNull()

        val (filteredResponse, filteredDebtors) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = reportSnap.header,
            allDebtors = reportSnap.debtors,
            snapshotYear = reportSnap.snapshotYear,
            filter = filter
        )

        FirestoreFallbackResult(
            snapshotKey = reportSnap.snapshotKey,
            response = filteredResponse,
            debtors = filteredDebtors,
            filterOptions = filtersSnap?.options,
            syncedAtEpochMs = reportSnap.syncedAtEpochMs
        )
    }

    suspend fun fetchFirestoreFiltersFallback(): IfcaFilterOptions? = withContext(Dispatchers.IO) {
        runCatching { firestoreDataSource.fetchFiltersSnapshot()?.options }.getOrNull()
    }

    suspend fun saveCachedReport(
        filter: IfcaFilterState,
        page1: SalesReportResponse,
        debtors: List<SalesDebtorDto>,
        isCompletePages: Boolean,
        cachedAtEpochMs: Long = System.currentTimeMillis()
    ): CachedSalesReportPayload = withContext(Dispatchers.IO) {
        localCacheStore.saveReport(
            filter = filter,
            page1 = page1,
            debtors = debtors,
            isCompletePages = isCompletePages,
            cachedAtEpochMs = cachedAtEpochMs
        )
    }

    suspend fun loadCachedReport(filter: IfcaFilterState): CachedSalesReportPayload? =
        withContext(Dispatchers.IO) {
            localCacheStore.loadReport(filter)
        }

    suspend fun loadLatestCachedReport(): CachedSalesReportPayload? =
        withContext(Dispatchers.IO) {
            localCacheStore.loadLatestReport()
        }

    suspend fun loadCachedFilters(year: Int?, entityCd: String?): IfcaFilterOptions? =
        withContext(Dispatchers.IO) {
            localCacheStore.loadFilters(year, entityCd) ?: localCacheStore.loadLatestFilters()
        }
}
