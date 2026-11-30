package com.example.reporting_sales.data.local

import android.content.Context
import com.example.reporting_sales.data.IfcaFilterOptions
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.data.remote.ProjectBreakdownDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportMeta
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.data.remote.StatusBreakdownDto
import com.example.reporting_sales.data.remote.StatusOptionDto
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@JsonClass(generateAdapter = true)
data class CachedSalesReportPayload(
    val year: Int? = null,
    val month: Int? = null,
    @Json(name = "entity_cd") val entityCd: String? = null,
    @Json(name = "project_no") val projectNo: String? = null,
    @Json(name = "project_label") val projectLabel: String? = null,
    val status: String? = null,
    val category: String? = null,
    @Json(name = "cached_at_epoch_ms") val cachedAtEpochMs: Long = 0L,
    val summary: SalesReportSummary = SalesReportSummary(),
    val meta: SalesReportMeta = SalesReportMeta(),
    @Json(name = "project_breakdown") val projectBreakdown: List<ProjectBreakdownDto> = emptyList(),
    @Json(name = "status_breakdown") val statusBreakdown: Map<String, StatusBreakdownDto> = emptyMap(),
    val debtors: List<SalesDebtorDto> = emptyList(),
    @Json(name = "total_matching_server") val totalMatchingServer: Int = 0,
    @Json(name = "is_complete_pages") val isCompletePages: Boolean = false
) {
    fun toFilterState(): IfcaFilterState = IfcaFilterState(
        year = year,
        month = month,
        entityCd = entityCd,
        projectNo = projectNo,
        projectLabel = projectLabel,
        status = status,
        category = category
    )

    fun toSalesReportResponse(): SalesReportResponse = SalesReportResponse(
        status = "cached",
        summary = summary,
        data = debtors,
        meta = meta,
        projectBreakdown = projectBreakdown,
        statusBreakdown = statusBreakdown
    )
}

@JsonClass(generateAdapter = true)
data class CachedFiltersPayload(
    val year: Int? = null,
    @Json(name = "entity_cd") val entityCd: String? = null,
    @Json(name = "cached_at_epoch_ms") val cachedAtEpochMs: Long = 0L,
    val years: List<Int> = emptyList(),
    val entities: List<EntityOptionDto> = emptyList(),
    val projects: List<ProjectOptionDto> = emptyList(),
    val categories: List<String> = emptyList(),
    val statuses: List<StatusOptionDto> = emptyList()
) {
    fun toFilterOptions(): IfcaFilterOptions = IfcaFilterOptions(
        years = years.ifEmpty { IfcaFilterOptions().years },
        entities = entities,
        projects = projects,
        categories = categories.ifEmpty { IfcaFilterOptions().categories },
        statuses = statuses.ifEmpty { IfcaFilterOptions().statuses }
    )
}

class IfcaLocalCacheStore(
    private val cacheDir: File,
    moshi: Moshi = defaultMoshi()
) {

    private val reportAdapter = moshi.adapter(CachedSalesReportPayload::class.java)
    private val filtersAdapter = moshi.adapter(CachedFiltersPayload::class.java)

    private val writeLock = Any()

    fun saveReport(
        filter: IfcaFilterState,
        page1: SalesReportResponse,
        debtors: List<SalesDebtorDto>,
        isCompletePages: Boolean,
        cachedAtEpochMs: Long = System.currentTimeMillis()
    ): CachedSalesReportPayload {
        val payload = CachedSalesReportPayload(
            year = filter.year,
            month = if (filter.year != null) filter.month else null,
            entityCd = filter.entityCd,
            projectNo = filter.projectNo,
            projectLabel = filter.projectLabel,
            status = filter.status,
            category = filter.category,
            cachedAtEpochMs = cachedAtEpochMs,
            summary = page1.summary,
            meta = page1.meta,
            projectBreakdown = page1.projectBreakdown,
            statusBreakdown = page1.statusBreakdown,
            debtors = debtors,
            totalMatchingServer = page1.meta.total,
            isCompletePages = isCompletePages
        )
        val json = reportAdapter.toJson(payload)
        val key = filterCacheKey(filter)
        synchronized(writeLock) {
            ensureDir()
            writeAtomic(File(cacheDir, "report_$key.json"), json)
            writeAtomic(File(cacheDir, LATEST_REPORT_FILE), json)
        }
        return payload
    }

    fun loadReport(filter: IfcaFilterState): CachedSalesReportPayload? {
        val key = filterCacheKey(filter)
        return readReportFile(File(cacheDir, "report_$key.json"))
    }

    fun loadLatestReport(): CachedSalesReportPayload? {
        return readReportFile(File(cacheDir, LATEST_REPORT_FILE))
    }

    fun saveFilters(
        year: Int?,
        entityCd: String?,
        options: IfcaFilterOptions,
        cachedAtEpochMs: Long = System.currentTimeMillis()
    ) {
        val payload = CachedFiltersPayload(
            year = year,
            entityCd = entityCd,
            cachedAtEpochMs = cachedAtEpochMs,
            years = options.years,
            entities = options.entities,
            projects = options.projects,
            categories = options.categories,
            statuses = options.statuses
        )
        val json = filtersAdapter.toJson(payload)
        val key = filtersCacheKey(year, entityCd)
        synchronized(writeLock) {
            ensureDir()
            writeAtomic(File(cacheDir, "filters_$key.json"), json)
            writeAtomic(File(cacheDir, LATEST_FILTERS_FILE), json)
        }
    }

    fun loadFilters(year: Int?, entityCd: String?): IfcaFilterOptions? {
        val key = filtersCacheKey(year, entityCd)
        return readFiltersFile(File(cacheDir, "filters_$key.json"))?.toFilterOptions()
    }

    fun loadLatestFilters(): IfcaFilterOptions? {
        return readFiltersFile(File(cacheDir, LATEST_FILTERS_FILE))?.toFilterOptions()
    }

    private fun readReportFile(file: File): CachedSalesReportPayload? {
        if (!file.exists()) return null
        return runCatching {
            val content = file.readText(Charsets.UTF_8)
            if (content.isBlank()) null else reportAdapter.fromJson(content)
        }.getOrNull()
    }

    private fun readFiltersFile(file: File): CachedFiltersPayload? {
        if (!file.exists()) return null
        return runCatching {
            val content = file.readText(Charsets.UTF_8)
            if (content.isBlank()) null else filtersAdapter.fromJson(content)
        }.getOrNull()
    }

    private fun ensureDir() {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    private fun writeAtomic(target: File, content: String) {
        val tmp = File(cacheDir, "${target.name}.tmp")
        tmp.writeText(content, Charsets.UTF_8)
        if (target.exists() && !target.delete()) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
            return
        }
        if (!tmp.renameTo(target)) {
            target.writeText(content, Charsets.UTF_8)
            tmp.delete()
        }
    }

    companion object {
        private const val CACHE_DIR_NAME = "ifca_local_cache"
        private const val LATEST_REPORT_FILE = "report_latest.json"
        private const val LATEST_FILTERS_FILE = "filters_latest.json"

        fun fromContext(context: Context): IfcaLocalCacheStore {
            return IfcaLocalCacheStore(File(context.filesDir, CACHE_DIR_NAME))
        }

        fun defaultMoshi(): Moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        fun formatWibTimestamp(epochMs: Long): String {
            if (epochMs <= 0L) return "-"
            val formatter = SimpleDateFormat(
                "dd MMM yyyy, HH:mm 'WIB'",
                Locale.forLanguageTag("id-ID")
            )
            formatter.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            return formatter.format(Date(epochMs))
        }

        internal fun filterCacheKey(filter: IfcaFilterState): String {
            val raw = listOf(
                filter.year?.toString() ?: "ALL",
                if (filter.year != null) filter.month?.toString() ?: "ALL" else "ALL",
                filter.entityCd.orEmpty().ifBlank { "ALL" },
                filter.projectNo.orEmpty().ifBlank { "ALL" },
                filter.status.orEmpty().ifBlank { "ALL" },
                filter.category.orEmpty().ifBlank { "ALL" }
            ).joinToString("|")
            return sha256Short(raw)
        }

        internal fun filtersCacheKey(year: Int?, entityCd: String?): String {
            val raw = "${year?.toString() ?: "ALL"}|${entityCd.orEmpty().ifBlank { "ALL" }}"
            return sha256Short(raw)
        }

        private fun sha256Short(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(input.toByteArray(Charsets.UTF_8))
            return digest.take(12).joinToString("") { "%02x".format(it) }
        }
    }
}
