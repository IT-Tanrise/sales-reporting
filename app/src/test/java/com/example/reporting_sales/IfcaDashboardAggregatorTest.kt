package com.example.reporting_sales

import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaSmartSearchHelper
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesFiltersResponse
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IfcaDashboardAggregatorTest {

    private fun sampleDebtor(
        debtorAcct: String,
        customerName: String,
        projectNo: String = "0500",
        projectName: String = "ARC100",
        lotNo: String = "A101",
        status: String = "lunas",
        scheduled: Double = 1_000_000_000.0,
        realized: Double = 1_000_000_000.0,
        outstanding: Double = 0.0,
        schedules: List<SalesScheduleDto> = emptyList()
    ) = SalesDebtorDto(
        entityCd = "01",
        entityName = "PT TANRISE",
        projectNo = projectNo,
        projectName = projectName,
        lotNo = lotNo,
        debtorAcct = debtorAcct,
        customerName = customerName,
        totalTerms = schedules.size,
        totalScheduled = scheduled,
        totalRealized = realized,
        totalOutstanding = outstanding,
        schedules = schedules,
        collectionRate = if (scheduled > 0.0) (realized / scheduled) * 100.0 else 0.0,
        overallStatus = status
    )

    @Test
    fun aggregatorsComputeStatusProjectCategoryAndMonthlyMetrics() {
        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "DB001",
                customerName = "BUDI SANTOSO",
                projectNo = "P01",
                projectName = "KYO SOCIETY",
                status = "lunas",
                scheduled = 500_000_000.0,
                realized = 500_000_000.0,
                outstanding = 0.0,
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        descs = "Booking Fee",
                        category = "Booking Fee",
                        dueDate = "2026-01-15",
                        totalAmt = 50_000_000.0,
                        allocationAmt = 50_000_000.0,
                        balAmt = 0.0,
                        status = "lunas",
                        orNo = "OR-2026-001"
                    ),
                    SalesScheduleDto(
                        seqNo = 2,
                        descs = "KPR Bank BCA",
                        category = "KPR",
                        dueDate = "2026-03-20",
                        totalAmt = 450_000_000.0,
                        allocationAmt = 450_000_000.0,
                        balAmt = 0.0,
                        status = "lunas"
                    )
                )
            ),
            sampleDebtor(
                debtorAcct = "DB002",
                customerName = "PT MAJU JAYA",
                projectNo = "P02",
                projectName = "TRITON POINT",
                status = "sebagian",
                scheduled = 1_500_000_000.0,
                realized = 750_000_000.0,
                outstanding = 750_000_000.0,
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        descs = "DP 1",
                        category = "DP",
                        dueDate = "2026-03-10",
                        totalAmt = 750_000_000.0,
                        allocationAmt = 750_000_000.0,
                        balAmt = 0.0,
                        status = "lunas"
                    ),
                    SalesScheduleDto(
                        seqNo = 2,
                        descs = "Angsuran 1",
                        category = "Installment",
                        dueDate = "2026-04-10",
                        totalAmt = 750_000_000.0,
                        allocationAmt = 0.0,
                        balAmt = 750_000_000.0,
                        status = "belum_bayar"
                    )
                )
            )
        )

        val statuses = IfcaDashboardAggregator.buildStatusMetrics(debtors)
        assertEquals(3, statuses.size)
        assertEquals(1, statuses.first { it.type == PaymentStatusType.LUNAS }.unitCount)
        assertEquals(1, statuses.first { it.type == PaymentStatusType.SEBAGIAN }.unitCount)
        assertEquals(0, statuses.first { it.type == PaymentStatusType.BELUM_BAYAR }.unitCount)

        val projects = IfcaDashboardAggregator.buildProjectAnalytics(debtors)
        assertEquals(2, projects.size)
        assertEquals("TRITON POINT", projects.first().projectName)
        assertEquals(75.0f, projects.first().sharePercent, 0.1f)

        val categories = IfcaDashboardAggregator.buildCategoryAnalytics(debtors)
        assertEquals(4, categories.size)
        assertEquals(750_000_000.0, categories.first { it.category == "DP" }.realized, 0.01)

        val monthly = IfcaDashboardAggregator.buildMonthlyTrend(debtors)
        assertEquals(12, monthly.size)
        // Month 3 (Mar) has KPR 450M + DP 750M = 1200M
        val march = monthly.first { it.monthNumber == 3 }
        assertEquals(1200.0, march.scheduledMillions, 0.01)
        assertEquals(1200.0, march.realizedMillions, 0.01)
    }

    @Test
    fun smartSearchMatchesCustomerLotProjectOrNumberAndFuzzy() {
        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "DB001",
                customerName = "PT AVIA AVIAN, TBK",
                projectName = "VOZA TOWER",
                lotNo = "16-I",
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        descs = "DP",
                        category = "DP",
                        orNo = "OR998877"
                    )
                )
            ),
            sampleDebtor(
                debtorAcct = "DB002",
                customerName = "ANDI WIJAYA",
                projectName = "KYO SOCIETY",
                lotNo = "O-312"
            )
        )

        assertEquals(listOf("DB001"), IfcaSmartSearchHelper.filterAndRank(debtors, "avian").map { it.debtorAcct })
        assertEquals(listOf("DB001"), IfcaSmartSearchHelper.filterAndRank(debtors, "avina").map { it.debtorAcct })
        assertEquals(listOf("DB001"), IfcaSmartSearchHelper.filterAndRank(debtors, "OR998877").map { it.debtorAcct })
        assertEquals(listOf("DB002"), IfcaSmartSearchHelper.filterAndRank(debtors, "kyo o-312").map { it.debtorAcct })
    }

    @Test
    fun moshiParsesIfcaReportAndFiltersJson() {
        val reportJson = """
            {
              "status": "success",
              "summary": {
                "total_scheduled": 232494916454.51,
                "total_realized": 219500000000.0,
                "total_outstanding": 12994916454.51,
                "collection_rate": 94.4,
                "total_cash_realized": 218000000000.0,
                "total_cash_outstanding": 14494916454.51,
                "cash_collection_rate": 93.8,
                "total_customers": 85,
                "total_units": 89,
                "total_schedules": 425
              },
              "data": [
                {
                  "entity_cd": "01",
                  "entity_name": null,
                  "project_no": "0501",
                  "project_name": "TRITON POINT",
                  "lot_no": "B-08",
                  "debtor_acct": "010501B08",
                  "customer_name": "SITI AMINAH",
                  "total_terms": 1,
                  "total_scheduled": 1000000000.0,
                  "total_realized": 1000000000.0,
                  "total_outstanding": 0.0,
                  "collection_rate": 100.0,
                  "overall_status": "lunas",
                  "overall_status_label": "Lunas",
                  "schedules": [
                    {
                      "seq_no": 1,
                      "descs": "Pelunasan",
                      "category": "Pelunasan",
                      "due_date": "2026-02-10",
                      "total_amt": 1000000000.0,
                      "allocation_amt": 1000000000.0,
                      "bal_amt": 0.0,
                      "status": "lunas",
                      "realizations": {
                        "allocations": [
                          {
                            "type": "OR",
                            "or_no": "OR-001",
                            "alloc_amt": 1000000000.0
                          }
                        ],
                        "kpr_tranches": []
                      }
                    }
                  ]
                }
              ],
              "meta": {
                "current_page": 1,
                "last_page": 1,
                "per_page": 100,
                "total": 1
              }
            }
        """.trimIndent()

        val filtersJson = """
            {
              "status": "success",
              "data": {
                "years": [2026, 2025],
                "entities": [{"entity_cd": "01", "entity_name": null}],
                "projects": [{"project_no": "0501", "project_name": "TRITON POINT", "entity_cd": "01"}],
                "categories": ["Booking Fee", "DP", "KPR"],
                "statuses": [{"value": "lunas", "label": "Lunas"}]
              }
            }
        """.trimIndent()

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val parsedReport = moshi.adapter(SalesReportResponse::class.java).fromJson(reportJson)!!
        val parsedFilters = moshi.adapter(SalesFiltersResponse::class.java).fromJson(filtersJson)!!

        assertEquals(89, parsedReport.summary.totalUnits)
        assertEquals(1, parsedReport.data.size)
        assertEquals("OR-001", parsedReport.data[0].schedules[0].realizations?.allocations?.first()?.orNo)
        assertTrue(parsedFilters.data.years.contains(2026))
        assertEquals("TRITON POINT", parsedFilters.data.projects.first().projectName)
    }

    @Test
    fun filtersJoinCostProjectsAndFormatsDatesCleanly() {
        assertFalse(IfcaDashboardAggregator.isDisplayableProject("JOIN COST"))
        assertFalse(IfcaDashboardAggregator.isDisplayableProject("Joint Cost"))
        assertFalse(IfcaDashboardAggregator.isDisplayableProject("JOIN COST VILLA UBUD"))
        assertFalse(IfcaDashboardAggregator.isDisplayableProject("Joint Cost Vasa Hotel"))
        assertFalse(IfcaDashboardAggregator.isDisplayableProject("   "))

        assertTrue(IfcaDashboardAggregator.isDisplayableProject("ELEVARE BOULEVARD"))
        assertTrue(IfcaDashboardAggregator.isDisplayableProject("KYO SOCIETY"))
        assertTrue(IfcaDashboardAggregator.isDisplayableProject("TRITON POINT"))

        assertEquals("01/11/2026", IfcaDashboardAggregator.formatDateSlash("2026-11-01"))
        assertEquals("19 Jun 2026", IfcaDashboardAggregator.formatDateReadable("2026-06-19"))
        assertEquals("November 2026", IfcaDashboardAggregator.formatMonthYear("2026-11-01"))
        assertEquals("-", IfcaDashboardAggregator.formatDateSlash(null))
        assertEquals("-", IfcaDashboardAggregator.formatDateReadable(""))
        assertEquals("", IfcaDashboardAggregator.formatMonthYear(null))
    }

    @Test
    fun parsesAndAggregatesServerProjectAndStatusBreakdowns() {
        val json = """
            {
              "status": "success",
              "summary": {
                "total_scheduled": 1000000000.0,
                "total_realized": 800000000.0,
                "total_outstanding": 200000000.0,
                "collection_rate": 80.0,
                "total_customers": 2,
                "total_units": 2,
                "total_schedules": 3,
                "last_synced_at": "2026-11-30T15:08:09+07:00",
                "last_synced_label": "0 seconds ago"
              },
              "data": [],
              "meta": { "current_page": 1, "last_page": 1, "per_page": 100, "total": 2 },
              "project_breakdown": [
                {
                  "project_no": "0004003",
                  "project_name": "TRITAN POINT GEDANGAN",
                  "entity_cd": "0004",
                  "entity_name": "PT MILLENIUM MEGA MULIA",
                  "unit_count": 1,
                  "total_scheduled": 700000000.0,
                  "total_realized": 700000000.0,
                  "total_outstanding": 0.0,
                  "collection_rate": 100.0
                },
                {
                  "project_no": "0033010",
                  "project_name": "ELEVARE BOULEVARD",
                  "entity_cd": "0033",
                  "entity_name": "PT TAMAN DAYU",
                  "unit_count": 1,
                  "total_scheduled": 300000000.0,
                  "total_realized": 100000000.0,
                  "total_outstanding": 200000000.0,
                  "collection_rate": 33.3
                }
              ],
              "status_breakdown": {
                "lunas": { "count": 1, "total_scheduled": 700000000.0, "total_realized": 700000000.0, "total_outstanding": 0.0 },
                "sebagian": { "count": 1, "total_scheduled": 300000000.0, "total_realized": 100000000.0, "total_outstanding": 200000000.0 },
                "belum_bayar": { "count": 0, "total_scheduled": 0.0, "total_realized": 0.0, "total_outstanding": 0.0 }
              }
            }
        """.trimIndent()

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val parsed = moshi.adapter(SalesReportResponse::class.java).fromJson(json)!!

        assertEquals("0 seconds ago", parsed.summary.lastSyncedLabel)
        val statusMetrics = IfcaDashboardAggregator.buildStatusMetricsFromServer(parsed.statusBreakdown)
        assertEquals(1, statusMetrics.first { it.type == PaymentStatusType.LUNAS }.unitCount)
        assertEquals(1, statusMetrics.first { it.type == PaymentStatusType.SEBAGIAN }.unitCount)

        val projectAnalytics = IfcaDashboardAggregator.buildProjectAnalyticsFromServer(
            parsed.projectBreakdown,
            parsed.summary.totalScheduled
        )
        assertEquals(2, projectAnalytics.size)
        assertEquals("TRITAN POINT GEDANGAN", projectAnalytics.first().projectName)
        assertEquals(70.0f, projectAnalytics.first().sharePercent, 0.1f)
    }
}
