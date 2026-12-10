package com.example.reporting_sales

import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.IfcaProjectWhitelist
import com.example.reporting_sales.data.IfcaSmartSearchHelper
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesFiltersResponse
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.example.reporting_sales.ui.components.buildProjectDeepDetailMetrics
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

    @Test
    fun filterSnapshotForFilterStateRecomputesMetricsAcrossYearMonthProjectAndStatus() {
        val header = SalesReportResponse(
            status = "ok",
            summary = SalesReportSummary(
                totalScheduled = 1_500_000_000.0,
                totalRealized = 1_000_000_000.0,
                totalOutstanding = 500_000_000.0,
                collectionRate = 66.7,
                totalCustomers = 2,
                totalUnits = 2,
                totalSchedules = 4,
                lastSyncedAt = "2026-11-30T15:00:00+07:00",
                lastSyncedLabel = "1 minute ago"
            )
        )
        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "DB-1",
                customerName = "AAN AINUR ROFIQ",
                projectNo = "0033010",
                projectName = "ELEVARE BOULEVARD",
                status = "sebagian",
                scheduled = 900_000_000.0,
                realized = 800_000_000.0,
                outstanding = 100_000_000.0,
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        descs = "UTJ",
                        category = "Installment",
                        dueDate = "2026-11-01",
                        totalAmt = 100_000_000.0,
                        allocationAmt = 100_000_000.0,
                        balAmt = 0.0,
                        cashRealizedAmt = 100_000_000.0,
                        cashBalAmt = 0.0,
                        status = "lunas"
                    ),
                    SalesScheduleDto(
                        seqNo = 2,
                        descs = "KPR",
                        category = "KPR",
                        dueDate = "2026-11-26",
                        totalAmt = 800_000_000.0,
                        allocationAmt = 700_000_000.0,
                        balAmt = 100_000_000.0,
                        cashRealizedAmt = 700_000_000.0,
                        cashBalAmt = 100_000_000.0,
                        status = "sebagian"
                    )
                )
            ),
            sampleDebtor(
                debtorAcct = "DB-2",
                customerName = "ABDULLAH YUSUF",
                projectNo = "0004005",
                projectName = "JUMANA RESIDENCE",
                status = "lunas",
                scheduled = 600_000_000.0,
                realized = 600_000_000.0,
                outstanding = 0.0,
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        descs = "UTJ",
                        category = "Booking Fee",
                        dueDate = "2025-12-05",
                        totalAmt = 600_000_000.0,
                        allocationAmt = 600_000_000.0,
                        balAmt = 0.0,
                        cashRealizedAmt = 600_000_000.0,
                        cashBalAmt = 0.0,
                        status = "lunas"
                    )
                )
            ),
            sampleDebtor(
                debtorAcct = "DB-JC",
                customerName = "INTERNAL",
                projectNo = "9999",
                projectName = "JOIN COST PROJECT",
                status = "lunas",
                scheduled = 100_000_000.0,
                realized = 100_000_000.0,
                outstanding = 0.0
            )
        )

        // Exact snapshot year with no extra filters keeps header summary but strips JOIN COST
        val (unfilteredResp, unfilteredDebtors) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = header,
            allDebtors = debtors,
            snapshotYear = 2026,
            filter = IfcaFilterState(year = 2026)
        )
        assertEquals(2, unfilteredDebtors.size)
        assertEquals(1_500_000_000.0, unfilteredResp.summary.totalScheduled, 0.01)

        // Filtering from an all-year snapshot (snapshotYear = null) by year=2026 & month=11 & category=KPR
        val (kprResp, kprDebtors) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = header,
            allDebtors = debtors,
            snapshotYear = null,
            filter = IfcaFilterState(year = 2026, month = 11, category = "KPR")
        )
        assertEquals(1, kprDebtors.size)
        assertEquals("DB-1", kprDebtors.single().debtorAcct)
        assertEquals(1, kprDebtors.single().totalTerms)
        assertEquals(800_000_000.0, kprResp.summary.totalScheduled, 0.01)
        assertEquals(700_000_000.0, kprResp.summary.totalRealized, 0.01)
        assertEquals(100_000_000.0, kprResp.summary.totalOutstanding, 0.01)
        assertEquals(1, kprResp.statusBreakdown["sebagian"]?.count)
        assertEquals(1, kprResp.projectBreakdown.size)
        assertEquals("ELEVARE BOULEVARD", kprResp.projectBreakdown.single().projectName)

        // Filtering by status=lunas on 2025 schedule
        val (lunasResp, lunasDebtors) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = header,
            allDebtors = debtors,
            snapshotYear = null,
            filter = IfcaFilterState(year = 2025, status = "lunas")
        )
        assertEquals(1, lunasDebtors.size)
        assertEquals("DB-2", lunasDebtors.single().debtorAcct)
        assertEquals(600_000_000.0, lunasResp.summary.totalRealized, 0.01)
    }

    @Test
    fun whitelistRestrictsToGrandSunriseAndTamanDayu() {
        assertTrue(IfcaProjectWhitelist.isAllowedProject("THE TAMAN DAYU", "0033", "PT TAMAN DAYU"))
        assertTrue(IfcaProjectWhitelist.isAllowedProject("ELEVARE BOULEVARD", "0033", "PT TAMAN DAYU"))
        assertTrue(IfcaProjectWhitelist.isAllowedProject("27. GRAND SUNRISE", "0027", "PT JAYA"))
        assertFalse(IfcaProjectWhitelist.isAllowedProject("TRITON POINT", "0004", "PT MILLENIUM"))
        assertFalse(IfcaProjectWhitelist.isAllowedProject("KYO SOCIETY", "0034", "PT TANRISE"))

        val tdDebtor = sampleDebtor(
            debtorAcct = "TD-1",
            customerName = "ANDI",
            projectNo = "0033010",
            projectName = "ELEVARE BOULEVARD"
        ).copy(entityCd = "0033", entityName = "PT TAMAN DAYU")
        val gsDebtor = sampleDebtor(
            debtorAcct = "GS-1",
            customerName = "BUDI",
            projectNo = "0027001",
            projectName = "27. GRAND SUNRISE"
        ).copy(entityCd = "0027", entityName = "PT SUNRISE")
        val otherDebtor = sampleDebtor(
            debtorAcct = "OT-1",
            customerName = "CICI",
            projectNo = "0034001",
            projectName = "KYO SOCIETY"
        ).copy(entityCd = "0034", entityName = "PT TANRISE")

        assertTrue(IfcaProjectWhitelist.isAllowedDebtor(tdDebtor))
        assertTrue(IfcaProjectWhitelist.isAllowedDebtor(gsDebtor))
        assertFalse(IfcaProjectWhitelist.isAllowedDebtor(otherDebtor))

        assertTrue(IfcaProjectWhitelist.isAllowedEntity("0033", "PT TAMAN DAYU", setOf("0027")))
        assertTrue(IfcaProjectWhitelist.isAllowedEntity("0027", "PT SUNRISE", setOf("0027")))
        assertFalse(IfcaProjectWhitelist.isAllowedEntity("0034", "PT TANRISE", setOf("0027", "0033")))
    }

    @Test
    fun projectAnalyticsMatchesSalesEqualsCashInPlusUnpaid() {
        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "TD-OVER",
                customerName = "OVERPAY BUYER",
                projectNo = "0033010",
                projectName = "THE TAMAN DAYU",
                scheduled = 10_000_000_000.0,
                realized = 10_230_000_000.0,
                outstanding = 0.0
            ).copy(
                entityCd = "0033",
                entityName = "PT TAMAN DAYU",
                totalCashRealized = 10_230_000_000.0,
                totalCashOutstanding = 0.0
            ),
            sampleDebtor(
                debtorAcct = "TD-UNPAID",
                customerName = "UNPAID BUYER",
                projectNo = "0033010",
                projectName = "THE TAMAN DAYU",
                scheduled = 15_840_000_000.0,
                realized = 13_990_000_000.0,
                outstanding = 1_850_000_000.0
            ).copy(
                entityCd = "0033",
                entityName = "PT TAMAN DAYU",
                totalCashRealized = 8_900_000_000.0,
                totalCashOutstanding = 6_940_000_000.0
            )
        )

        val analytics = IfcaDashboardAggregator.buildProjectAnalytics(debtors)
        val project = analytics.single()
        assertEquals(25_840_000_000.0, project.scheduled, 0.01)
        assertEquals(19_130_000_000.0, project.cashRealized, 0.01)
        assertEquals(6_710_000_000.0, project.cashOutstanding, 0.01)
        assertEquals(project.scheduled, project.cashRealized + project.cashOutstanding, 0.01)
    }

    @Test
    fun projectDeepDetailMetricsComputesTerminsOverdueKprAndClusters() {
        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "TD-01",
                customerName = "BUYER 1",
                projectNo = "0033010",
                projectName = "THE TAMAN DAYU",
                status = "sebagian",
                scheduled = 1_500_000_000.0,
                realized = 1_000_000_000.0,
                outstanding = 500_000_000.0,
                schedules = listOf(
                    SalesScheduleDto(
                        seqNo = 1,
                        category = "DP",
                        dueDate = "2026-01-10",
                        totalAmt = 500_000_000.0,
                        allocationAmt = 500_000_000.0,
                        balAmt = 0.0,
                        cashRealizedAmt = 500_000_000.0,
                        cashBalAmt = 0.0,
                        status = "lunas"
                    ),
                    SalesScheduleDto(
                        seqNo = 2,
                        category = "KPR",
                        dueDate = "2026-03-01",
                        totalAmt = 500_000_000.0,
                        allocationAmt = 500_000_000.0,
                        balAmt = 0.0,
                        cashRealizedAmt = 200_000_000.0,
                        cashBalAmt = 300_000_000.0,
                        bankLoanFlag = "Y",
                        financierCd = "BCA",
                        status = "lunas"
                    ),
                    SalesScheduleDto(
                        seqNo = 3,
                        category = "Installment",
                        dueDate = "2026-02-01",
                        totalAmt = 500_000_000.0,
                        allocationAmt = 0.0,
                        balAmt = 500_000_000.0,
                        cashRealizedAmt = 0.0,
                        cashBalAmt = 500_000_000.0,
                        status = "belum_bayar"
                    )
                )
            ).copy(
                entityCd = "0033",
                entityName = "PT TAMAN DAYU",
                clusterName = "Cluster Meranti",
                totalCashRealized = 700_000_000.0,
                totalCashOutstanding = 800_000_000.0
            )
        )

        val state = IfcaDashboardUiState(
            isLoading = false,
            debtors = debtors
        )

        val detail = buildProjectDeepDetailMetrics(
            state = state,
            entityCd = "0033",
            entityName = "PT Taman Dayu",
            projectNo = "0033010",
            projectName = "The Taman Dayu",
            todayYmd = "2026-04-01"
        )

        assertEquals(1_500_000_000.0, detail.sales, 0.01)
        assertEquals(1_000_000_000.0, detail.cashIn, 0.01)
        assertEquals(500_000_000.0, detail.belumTerbayar, 0.01)
        assertEquals(500_000_000.0, detail.belumBayarTagihan, 0.01)
        assertEquals(0.0, detail.menungguCair, 0.01)

        assertEquals(3, detail.totalTerms)
        assertEquals(2, detail.paidTermsCount)
        assertEquals(1, detail.unpaidTermsCount)
        assertEquals(2, detail.overdueTermsCount)
        assertEquals(800_000_000.0, detail.overdueTermsAmount, 0.01)
        assertEquals(1, detail.waitingDisbursementTermsCount)
        assertEquals(300_000_000.0, detail.waitingDisbursementAmount, 0.01)

        assertEquals(1, detail.kprTermsCount)
        assertEquals(500_000_000.0, detail.kprTotalAmount, 0.01)
        assertEquals(200_000_000.0, detail.kprCashRealized, 0.01)
        assertEquals(300_000_000.0, detail.kprWaitingAmount, 0.01)
        assertEquals("BCA", detail.bankBreakdown.single().bankCode)
        assertEquals("Cluster Meranti", detail.clusterMetrics.single().clusterName)
        assertEquals(1, detail.debtors.size)
        assertEquals(3, detail.debtors.single().schedules.size)
        assertEquals("2026-04-01", detail.todayYmd)
        assertTrue(detail.monthlyActivity.isNotEmpty())
    }

    @Test
    fun availableStockJsonAndProjectAnalyticsPreserveStockCount() {
        val rawJson = """
            {
              "status": "success",
              "summary": {
                "total_scheduled": 19631715161,
                "total_realized": 17268373821,
                "total_outstanding": 2363341340,
                "total_cash_realized": 14100567821,
                "total_cash_outstanding": 5754947340,
                "total_customers": 29,
                "total_units": 29,
                "total_schedules": 159,
                "total_available_stock": 37
              },
              "data": [],
              "project_breakdown": [
                {
                  "project_no": "0047001",
                  "project_name": "GRAND SUNRISE",
                  "entity_cd": "0047",
                  "entity_name": "PT JAYA SUKSES MAKMUR SENTOSA (GRAND SUNRISE)",
                  "unit_count": 29,
                  "available_stock": 37,
                  "total_scheduled": 19631715161,
                  "total_realized": 17268373821,
                  "total_outstanding": 2363341340,
                  "total_cash_realized": 14100567821,
                  "total_cash_outstanding": 5754947340
                }
              ]
            }
        """.trimIndent()

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val parsed = moshi.adapter(SalesReportResponse::class.java).fromJson(rawJson)!!

        assertEquals(37, parsed.summary.totalAvailableStock)
        assertEquals(37, parsed.summary.effectiveTotalStock)
        assertEquals(37, parsed.projectBreakdown.single().availableStock)
        assertEquals(37, parsed.projectBreakdown.single().effectiveStock)

        val debtors = listOf(
            sampleDebtor(
                debtorAcct = "GS-1",
                customerName = "ANDI",
                projectNo = "0047001",
                projectName = "GRAND SUNRISE"
            ).copy(entityCd = "0047", entityName = "PT JAYA SUKSES MAKMUR SENTOSA (GRAND SUNRISE)")
        )
        val analytics = IfcaDashboardAggregator.buildProjectAnalytics(
            debtors = debtors,
            serverProjectBreakdown = parsed.projectBreakdown
        )
        assertEquals(37, analytics.single().stockCount)
    }

    @Test
    fun parsesScheduledAndPendingKprTranchesFromServerPayload() {
        val rawJson = """
            {
              "status": "success",
              "summary": {
                "total_scheduled": 1000000000.0,
                "total_realized": 1000000000.0,
                "total_outstanding": 0.0,
                "total_cash_realized": 400000000.0,
                "total_cash_outstanding": 600000000.0
              },
              "data": [
                {
                  "entity_cd": "0047",
                  "project_no": "0047001",
                  "project_name": "GRAND SUNRISE",
                  "lot_no": "A-01",
                  "debtor_acct": "GS-KPR-1",
                  "customer_name": "BUDI SANTOSO",
                  "total_terms": 1,
                  "total_scheduled": 1000000000.0,
                  "total_realized": 1000000000.0,
                  "total_outstanding": 0.0,
                  "total_cash_realized": 400000000.0,
                  "total_cash_outstanding": 600000000.0,
                  "schedules": [
                    {
                      "seq_no": 1,
                      "descs": "KPR Bank BCA",
                      "category": "KPR",
                      "due_date": "2026-03-10",
                      "total_amt": 1000000000.0,
                      "allocation_amt": 1000000000.0,
                      "bal_amt": 0.0,
                      "cash_realized_amt": 400000000.0,
                      "cash_bal_amt": 600000000.0,
                      "bank_loan_flag": "Y",
                      "financier_cd": "BANK BCA",
                      "bank_cd": "BANK BCA",
                      "financier_cd_raw": "BCA01",
                      "status": "lunas",
                      "realizations": {
                        "allocations": [],
                        "kpr_tranches": [
                          {
                            "seq": 1,
                            "percen": 40.0,
                            "due_date": "2026-03-15",
                            "bill_no": "BL-001",
                            "bill_date": "2026-03-01",
                            "scheduled_amt": 400000000.0,
                            "type": "Pencairan Bank KPR (BANK BCA)",
                            "alloc_no": "LA-001",
                            "alloc_date": "2026-03-20",
                            "credit_date": "2026-03-20",
                            "alloc_amt": 400000000.0,
                            "bal_amt": 0.0,
                            "is_disbursed": true,
                            "bank_cd": "BANK BCA",
                            "financier_cd": "BANK BCA",
                            "bank_cd_raw": "BCA",
                            "financier_cd_raw": "BCA01",
                            "descs": "Tahap 1 Pondasi",
                            "loan_bal_amt": 600000000.0
                          },
                          {
                            "seq": 2,
                            "percen": 60.0,
                            "due_date": "2026-06-15",
                            "bill_no": null,
                            "bill_date": null,
                            "scheduled_amt": 600000000.0,
                            "type": "Pencairan Bank KPR (BANK BCA)",
                            "alloc_no": null,
                            "alloc_date": null,
                            "credit_date": null,
                            "alloc_amt": 0.0,
                            "bal_amt": 600000000.0,
                            "is_disbursed": false,
                            "bank_cd": "BANK BCA",
                            "financier_cd": "BANK BCA",
                            "bank_cd_raw": null,
                            "financier_cd_raw": "BCA01",
                            "descs": "Pencairan Bank KPR",
                            "loan_bal_amt": 600000000.0
                          }
                        ],
                        "loan_bal_amt": 600000000.0
                      }
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
        val parsed = moshi.adapter(SalesReportResponse::class.java).fromJson(rawJson)!!
        val schedule = parsed.data.single().schedules.single()
        val tranches = schedule.realizations?.kprTranches.orEmpty()

        assertEquals(2, tranches.size)
        assertEquals(40.0, tranches[0].percen ?: 0.0, 0.01)
        assertEquals(true, tranches[0].effectiveIsDisbursed)
        assertEquals(400_000_000.0, tranches[0].effectiveScheduledAmt, 0.01)
        assertEquals(0.0, tranches[0].effectiveBalAmt, 0.01)
        assertEquals("BL-001", tranches[0].billNo)

        assertEquals(false, tranches[1].effectiveIsDisbursed)
        assertEquals(600_000_000.0, tranches[1].effectiveScheduledAmt, 0.01)
        assertEquals(600_000_000.0, tranches[1].effectiveBalAmt, 0.01)
        assertEquals("BANK BCA", tranches[1].effectiveBankLabel)
    }

    @Test
    fun monthlyTrendAttributesSalesByDueDateAndCashInByAllocationDate() {
        val debtor = sampleDebtor(
            debtorAcct = "GS1/CE09/1",
            customerName = "DEKI SATRIAWAN, SH. MH.",
            projectNo = "0047001",
            projectName = "GRAND SUNRISE",
            scheduled = 592_750_000.0,
            realized = 592_750_000.0,
            outstanding = 0.0,
            schedules = listOf(
                // May due date (5M), realized in June (alloc_date = 2026-06-09)
                SalesScheduleDto(
                    seqNo = 1,
                    descs = "UANG TANDA JADI",
                    category = "DP",
                    dueDate = "2026-05-25",
                    totalAmt = 5_000_000.0,
                    allocationAmt = 5_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 5_000_000.0,
                    cashBalAmt = 0.0,
                    status = "lunas",
                    realizationDate = "2026-06-09",
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-06-09",
                                creditDate = "2026-06-09",
                                allocAmt = 5_000_000.0
                            )
                        )
                    )
                ),
                // June due date (587.75M), realized in June (alloc_date = 2026-06-18)
                SalesScheduleDto(
                    seqNo = 2,
                    descs = "DP LUNAS",
                    category = "DP",
                    dueDate = "2026-06-18",
                    totalAmt = 587_750_000.0,
                    allocationAmt = 587_750_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 587_750_000.0,
                    cashBalAmt = 0.0,
                    status = "lunas",
                    realizationDate = "2026-06-18",
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-06-18",
                                creditDate = "2026-06-18",
                                allocAmt = 587_750_000.0
                            )
                        )
                    )
                )
            )
        )

        val monthly = IfcaDashboardAggregator.buildMonthlyTrend(listOf(debtor), targetYear = 2026)
        val may = monthly.first { it.monthNumber == 5 }
        val june = monthly.first { it.monthNumber == 6 }

        // May: Sales = 5.0M, P = 0, Cash In = 0
        assertEquals(5.0, may.scheduledMillions, 0.001)
        assertEquals(0.0, may.realizedMillions, 0.001)
        assertEquals(0.0, may.cashRealizedMillions, 0.001)

        // June: Sales = 587.75M, P = 592.75M, Cash In = 592.75M
        assertEquals(587.75, june.scheduledMillions, 0.001)
        assertEquals(592.75, june.realizedMillions, 0.001)
        assertEquals(592.75, june.cashRealizedMillions, 0.001)
    }

    @Test
    fun monthlyTrendSeparatesRealizedPByAllocDateAndCashInCByCreditDateAndKprTranches() {
        val nonKprDifferentCreditMonth = sampleDebtor(
            debtorAcct = "DB-NONKPR",
            customerName = "NON KPR BUYER",
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    descs = "Angsuran 1",
                    category = "Installment",
                    dueDate = "2026-04-10",
                    totalAmt = 100_000_000.0,
                    allocationAmt = 100_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 100_000_000.0,
                    cashBalAmt = 0.0,
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-05-05",
                                creditDate = "2026-06-02",
                                allocAmt = 100_000_000.0
                            )
                        )
                    )
                )
            )
        )

        val kprWithDisbursedAndPendingTranches = sampleDebtor(
            debtorAcct = "DB-KPR",
            customerName = "KPR BUYER",
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    descs = "KPR Bank Mandiri",
                    category = "KPR",
                    bankLoanFlag = "Y",
                    dueDate = "2026-04-15",
                    totalAmt = 500_000_000.0,
                    allocationAmt = 500_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 200_000_000.0,
                    cashBalAmt = 300_000_000.0,
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-04-20",
                                creditDate = "2026-04-20",
                                allocAmt = 500_000_000.0
                            )
                        ),
                        kprTranches = listOf(
                            com.example.reporting_sales.data.remote.KprTrancheDto(
                                seq = 1,
                                allocDate = "2026-07-10",
                                creditDate = "2026-07-12",
                                allocAmt = 200_000_000.0,
                                isDisbursed = true
                            ),
                            com.example.reporting_sales.data.remote.KprTrancheDto(
                                seq = 2,
                                allocDate = null,
                                creditDate = null,
                                allocAmt = 0.0,
                                isDisbursed = false
                            )
                        )
                    )
                )
            )
        )

        val kprPendingOnly = sampleDebtor(
            debtorAcct = "DB-KPR-PENDING",
            customerName = "KPR PENDING BUYER",
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    descs = "KPR Bank BCA",
                    category = "KPR",
                    bankLoanFlag = "Y",
                    dueDate = "2026-08-01",
                    totalAmt = 300_000_000.0,
                    allocationAmt = 300_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 50_000_000.0, // stale summary must NOT be used when kprTranches is non-empty
                    cashBalAmt = 300_000_000.0,
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-08-05",
                                allocAmt = 300_000_000.0
                            )
                        ),
                        kprTranches = listOf(
                            com.example.reporting_sales.data.remote.KprTrancheDto(
                                seq = 1,
                                allocDate = null,
                                creditDate = null,
                                allocAmt = 0.0,
                                isDisbursed = false
                            )
                        )
                    )
                )
            )
        )

        val monthly = IfcaDashboardAggregator.buildMonthlyTrend(
            listOf(nonKprDifferentCreditMonth, kprWithDisbursedAndPendingTranches, kprPendingOnly),
            targetYear = 2026
        )

        val apr = monthly.first { it.monthNumber == 4 }
        val may = monthly.first { it.monthNumber == 5 }
        val jun = monthly.first { it.monthNumber == 6 }
        val jul = monthly.first { it.monthNumber == 7 }
        val aug = monthly.first { it.monthNumber == 8 }

        // April: Sales = 100M + 500M = 600M, P = 500M (KPR akad alloc_date), C = 0
        assertEquals(600.0, apr.scheduledMillions, 0.001)
        assertEquals(500.0, apr.realizedMillions, 0.001)
        assertEquals(0.0, apr.cashRealizedMillions, 0.001)

        // May: P = 100M (non-KPR alloc_date), C = 0
        assertEquals(0.0, may.scheduledMillions, 0.001)
        assertEquals(100.0, may.realizedMillions, 0.001)
        assertEquals(0.0, may.cashRealizedMillions, 0.001)

        // June: C = 100M (non-KPR credit_date)
        assertEquals(0.0, jun.scheduledMillions, 0.001)
        assertEquals(0.0, jun.realizedMillions, 0.001)
        assertEquals(100.0, jun.cashRealizedMillions, 0.001)

        // July: C = 200M (KPR tranche 1 alloc_date)
        assertEquals(0.0, jul.scheduledMillions, 0.001)
        assertEquals(0.0, jul.realizedMillions, 0.001)
        assertEquals(200.0, jul.cashRealizedMillions, 0.001)

        // August: Sales = 300M, P = 300M, C = 0 (pending tranche only, no fallback to cashRealizedAmt)
        assertEquals(300.0, aug.scheduledMillions, 0.001)
        assertEquals(300.0, aug.realizedMillions, 0.001)
        assertEquals(0.0, aug.cashRealizedMillions, 0.001)

        // Filtering by targetMonth = 6 returns only June data
        val juneOnly = IfcaDashboardAggregator.buildMonthlyTrend(
            listOf(nonKprDifferentCreditMonth, kprWithDisbursedAndPendingTranches, kprPendingOnly),
            targetYear = 2026,
            targetMonth = 6
        )
        assertEquals(0.0, juneOnly.first { it.monthNumber == 4 }.scheduledMillions, 0.001)
        assertEquals(0.0, juneOnly.first { it.monthNumber == 5 }.realizedMillions, 0.001)
        assertEquals(100.0, juneOnly.first { it.monthNumber == 6 }.cashRealizedMillions, 0.001)
    }

    @Test
    fun filterSnapshotUsesPeriodAttributionForCrossMonthRealizations() {
        val debtor = sampleDebtor(
            debtorAcct = "GS1/CE09/1",
            customerName = "DEKI SATRIAWAN",
            projectNo = "0047001",
            projectName = "GRAND SUNRISE",
            scheduled = 592_750_000.0,
            realized = 592_750_000.0,
            outstanding = 0.0,
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    category = "DP",
                    dueDate = "2026-05-25",
                    totalAmt = 5_000_000.0,
                    allocationAmt = 5_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 5_000_000.0,
                    cashBalAmt = 0.0,
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-06-09",
                                creditDate = "2026-06-09",
                                allocAmt = 5_000_000.0
                            )
                        )
                    )
                ),
                SalesScheduleDto(
                    seqNo = 2,
                    category = "DP",
                    dueDate = "2026-06-18",
                    totalAmt = 587_750_000.0,
                    allocationAmt = 587_750_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 587_750_000.0,
                    cashBalAmt = 0.0,
                    realizations = com.example.reporting_sales.data.remote.ScheduleRealizationsDto(
                        allocations = listOf(
                            com.example.reporting_sales.data.remote.AllocationItemDto(
                                allocDate = "2026-06-18",
                                creditDate = "2026-06-18",
                                allocAmt = 587_750_000.0
                            )
                        )
                    )
                )
            )
        )
        val header = SalesReportResponse(
            status = "success",
            summary = SalesReportSummary(
                totalScheduled = 592_750_000.0,
                totalRealized = 592_750_000.0,
                totalCashRealized = 592_750_000.0
            )
        )

        val (mayResp, _) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = header,
            allDebtors = listOf(debtor),
            snapshotYear = 2026,
            filter = IfcaFilterState(year = 2026, month = 5)
        )
        assertEquals(5_000_000.0, mayResp.summary.totalScheduled, 0.01)
        assertEquals(0.0, mayResp.summary.totalRealized, 0.01)
        assertEquals(0.0, mayResp.summary.totalCashRealized, 0.01)

        val (juneResp, _) = IfcaDashboardAggregator.filterSnapshotForFilterState(
            header = header,
            allDebtors = listOf(debtor),
            snapshotYear = 2026,
            filter = IfcaFilterState(year = 2026, month = 6)
        )
        assertEquals(587_750_000.0, juneResp.summary.totalScheduled, 0.01)
        assertEquals(592_750_000.0, juneResp.summary.totalRealized, 0.01)
        assertEquals(592_750_000.0, juneResp.summary.totalCashRealized, 0.01)
    }
}
