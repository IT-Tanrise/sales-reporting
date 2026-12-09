package com.example.reporting_sales

import com.example.reporting_sales.data.IfcaFilterOptions
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.local.IfcaLocalCacheStore
import com.example.reporting_sales.data.remote.ApiConfig
import com.example.reporting_sales.data.remote.ProjectBreakdownDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportMeta
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.data.remote.StatusBreakdownDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class IfcaLocalCacheStoreTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun saveAndLoadReportJsonRoundTrip() {
        val cacheDir = tempFolder.newFolder("ifca_cache")
        val store = IfcaLocalCacheStore(cacheDir)

        val filter = IfcaFilterState(
            year = 2026,
            month = 11,
            projectNo = "0033010",
            projectLabel = "ELEVARE BOULEVARD"
        )
        val response = SalesReportResponse(
            status = "ok",
            summary = SalesReportSummary(
                totalScheduled = 947_052_000.0,
                totalRealized = 853_200_000.0,
                totalOutstanding = 93_852_000.0,
                collectionRate = 90.1,
                totalCustomers = 1,
                totalUnits = 1,
                totalSchedules = 4,
                lastSyncedLabel = "10 minutes ago"
            ),
            meta = SalesReportMeta(currentPage = 1, lastPage = 1, perPage = 100, total = 1),
            projectBreakdown = listOf(
                ProjectBreakdownDto(
                    projectNo = "0033010",
                    projectName = "ELEVARE BOULEVARD",
                    unitCount = 1,
                    totalScheduled = 947_052_000.0
                )
            ),
            statusBreakdown = mapOf(
                "sebagian" to StatusBreakdownDto(count = 1, totalScheduled = 947_052_000.0)
            )
        )
        val debtors = listOf(
            SalesDebtorDto(
                entityCd = "0033",
                projectNo = "0033010",
                projectName = "ELEVARE BOULEVARD",
                lotNo = "LWS. B - 05",
                debtorAcct = "E001/LWS. B - 05/1",
                customerName = "AAN AINUR ROFIQ",
                totalScheduled = 947_052_000.0,
                totalRealized = 853_200_000.0,
                totalOutstanding = 93_852_000.0,
                overallStatus = "sebagian"
            )
        )
        val syncEpochMs = 1_796_027_220_000L // 2026-11-30T15:27:00+07:00

        store.saveReport(
            filter = filter,
            page1 = response,
            debtors = debtors,
            isCompletePages = true,
            cachedAtEpochMs = syncEpochMs
        )

        val loaded = store.loadReport(filter)
        assertNotNull(loaded)
        assertEquals(2026, loaded!!.year)
        assertEquals(11, loaded.month)
        assertEquals("ELEVARE BOULEVARD", loaded.projectLabel)
        assertEquals(syncEpochMs, loaded.cachedAtEpochMs)
        assertEquals(947_052_000.0, loaded.summary.totalScheduled, 0.01)
        assertEquals(1, loaded.debtors.size)
        assertEquals("AAN AINUR ROFIQ", loaded.debtors.first().customerName)
        assertEquals(1, loaded.projectBreakdown.size)
        assertTrue(loaded.isCompletePages)

        val latest = store.loadLatestReport()
        assertNotNull(latest)
        assertEquals(filter, latest!!.toFilterState())

        val missing = store.loadReport(IfcaFilterState(year = 2023))
        assertNull(missing)
    }

    @Test
    fun saveAndLoadFiltersJsonRoundTrip() {
        val cacheDir = tempFolder.newFolder("ifca_filters_cache")
        val store = IfcaLocalCacheStore(cacheDir)

        val options = IfcaFilterOptions(
            years = listOf(2026, 2025),
            projects = listOf(
                ProjectOptionDto(
                    projectNo = "0033010",
                    projectName = "ELEVARE BOULEVARD",
                    entityCd = "0033"
                )
            )
        )

        store.saveFilters(year = 2026, entityCd = null, options = options)

        val loaded = store.loadFilters(year = 2026, entityCd = null)
        assertNotNull(loaded)
        assertEquals(listOf(2026, 2025), loaded!!.years)
        assertEquals("ELEVARE BOULEVARD", loaded.projects.single().projectName)
        assertNotNull(store.loadLatestFilters())
    }

    @Test
    fun formatWibTimestampUsesJakartaTimezone() {
        // 2026-11-30T08:27:00Z == 15:27 WIB
        val epochMs = 1_796_027_220_000L
        val formatted = IfcaLocalCacheStore.formatWibTimestamp(epochMs)
        assertTrue(formatted.contains("30"))
        assertTrue(formatted.contains("2026"))
        assertTrue(formatted.contains("15:27"))
        assertTrue(formatted.endsWith("WIB"))
    }

    @Test
    fun apiConfigNormalizesBaseUrl() {
        assertEquals("https://time.tanrise.id/", ApiConfig.PROD_BASE_URL)
        assertEquals("https://time.tanrise.id/", ApiConfig.BASE_URL)
        assertEquals("http://192.168.1.50:8000/", ApiConfig.normalizeBaseUrl("192.168.1.50:8000"))
        assertEquals("https://time.tanrise.id/", ApiConfig.normalizeBaseUrl("https://time.tanrise.id"))
    }
}
