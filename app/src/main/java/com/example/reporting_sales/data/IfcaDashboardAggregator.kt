package com.example.reporting_sales.data

import androidx.compose.ui.graphics.Color
import com.example.reporting_sales.data.remote.ProjectBreakdownDto
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesReportMeta
import com.example.reporting_sales.data.remote.SalesReportResponse
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.example.reporting_sales.data.remote.StatusBreakdownDto
import com.example.reporting_sales.ui.theme.TanriseColors
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToLong

object IfcaDashboardAggregator {

    private val projectPalette = listOf(
        Color(0xFF0B7066),
        Color(0xFF149B8E),
        Color(0xFF0284C7),
        Color(0xFFD97706),
        Color(0xFF10B981),
        Color(0xFF6366F1),
        Color(0xFFEC4899),
        Color(0xFF8B5CF6)
    )

    private val categoryColors = mapOf(
        "Installment" to TanriseColors.TealPrimary,
        "KPR" to TanriseColors.InfoBlue,
        "DP" to TanriseColors.TealAccent,
        "Booking Fee" to TanriseColors.Amber,
        "Pelunasan" to TanriseColors.Positive,
        "Lainnya" to Color(0xFF64748B),
        "Other" to Color(0xFF64748B)
    )

    private val nonSalesProjectRegex = Regex("\\bjoint?\\s*cost\\b", RegexOption.IGNORE_CASE)

    private val monthLabels = listOf(
        1 to "Jan", 2 to "Feb", 3 to "Mar", 4 to "Apr",
        5 to "May", 6 to "Jun", 7 to "Jul", 8 to "Aug",
        9 to "Sep", 10 to "Oct", 11 to "Nov", 12 to "Dec"
    )

    private val monthShortNames = mapOf(
        1 to "Jan", 2 to "Feb", 3 to "Mar", 4 to "Apr",
        5 to "May", 6 to "Jun", 7 to "Jul", 8 to "Aug",
        9 to "Sep", 10 to "Oct", 11 to "Nov", 12 to "Dec"
    )

    private val monthFullNames = mapOf(
        1 to "January", 2 to "February", 3 to "March", 4 to "April",
        5 to "May", 6 to "June", 7 to "July", 8 to "August",
        9 to "September", 10 to "October", 11 to "November", 12 to "December"
    )

    fun isDisplayableProject(projectName: String): Boolean {
        val trimmed = projectName.trim()
        return trimmed.isNotBlank() && !nonSalesProjectRegex.containsMatchIn(trimmed)
    }

    fun filterSnapshotForFilterState(
        header: SalesReportResponse,
        allDebtors: List<SalesDebtorDto>,
        snapshotYear: Int?,
        filter: IfcaFilterState
    ): Pair<SalesReportResponse, List<SalesDebtorDto>> {
        val displayableDebtors = allDebtors.filter { isDisplayableProject(it.projectName) }

        val needsYearFilter = filter.year != null && snapshotYear != filter.year
        val needsMonthFilter = filter.year != null && filter.month != null
        val needsCategoryFilter = !filter.category.isNullOrBlank()
        val needsScheduleFilter = needsYearFilter || needsMonthFilter || needsCategoryFilter
        val needsDebtorFilter = !filter.entityCd.isNullOrBlank() ||
            !filter.projectNo.isNullOrBlank() ||
            !filter.status.isNullOrBlank()

        if (!needsScheduleFilter && !needsDebtorFilter && displayableDebtors.isNotEmpty()) {
            val normalizedHeader = header.copy(data = displayableDebtors)
            return normalizedHeader to displayableDebtors
        }

        val afterEntityAndProject = displayableDebtors.filter { debtor ->
            val entityMatches = filter.entityCd.isNullOrBlank() ||
                debtor.entityCd.trim().equals(filter.entityCd.trim(), ignoreCase = true)
            val projectMatches = filter.projectNo.isNullOrBlank() ||
                debtor.projectNo.trim().equals(filter.projectNo.trim(), ignoreCase = true)
            entityMatches && projectMatches
        }

        val afterSchedules = if (needsScheduleFilter) {
            val periodYear = filter.year
            val periodMonth = if (filter.year != null) filter.month else null
            val hasPeriodFilter = needsYearFilter || needsMonthFilter

            afterEntityAndProject.mapNotNull { debtor ->
                var totalScheduled = 0.0
                var totalRealized = 0.0
                var totalOutstanding = 0.0
                var totalCashRealized = 0.0
                var totalCashOutstanding = 0.0
                val matchingSchedules = mutableListOf<SalesScheduleDto>()

                debtor.schedules.forEach { sched ->
                    val catOk = !needsCategoryFilter ||
                        sched.category?.trim().equals(filter.category?.trim(), ignoreCase = true)
                    if (!catOk) return@forEach

                    if (hasPeriodFilter) {
                        val dueMatches = matchesPeriod(sched.dueDate, periodYear, periodMonth)
                        val periodTotalAmt = if (dueMatches) sched.totalAmt else 0.0
                        val periodBalAmt = if (dueMatches) sched.balAmt else 0.0
                        val periodCashBal = if (dueMatches) sched.cashBalAmt else 0.0

                        val allocations = sched.realizations?.allocations.orEmpty()
                        val kprTranches = sched.realizations?.kprTranches.orEmpty()

                        val periodAllocAmt = if (allocations.isNotEmpty()) {
                            allocations.sumOf { al ->
                                val dateStr = al.allocDate?.takeIf { it.isNotBlank() }
                                    ?: al.creditDate?.takeIf { it.isNotBlank() }
                                if (matchesPeriod(dateStr, periodYear, periodMonth)) al.allocAmt else 0.0
                            }
                        } else {
                            if (dueMatches) sched.allocationAmt else 0.0
                        }

                        val periodCashRealized = if (isKprSchedule(sched)) {
                            if (kprTranches.isNotEmpty()) {
                                kprTranches.sumOf { tr ->
                                    val dateStr = tr.allocDate?.takeIf { it.isNotBlank() }
                                        ?: tr.creditDate?.takeIf { it.isNotBlank() }
                                    if (matchesPeriod(dateStr, periodYear, periodMonth)) tr.allocAmt else 0.0
                                }
                            } else {
                                if (dueMatches) sched.cashRealizedAmt else 0.0
                            }
                        } else {
                            if (allocations.isNotEmpty()) {
                                allocations.sumOf { al ->
                                    val dateStr = al.creditDate?.takeIf { it.isNotBlank() }
                                        ?: al.allocDate?.takeIf { it.isNotBlank() }
                                    if (matchesPeriod(dateStr, periodYear, periodMonth)) al.allocAmt else 0.0
                                }
                            } else {
                                if (dueMatches) sched.cashRealizedAmt else 0.0
                            }
                        }

                        if (periodTotalAmt == 0.0 && periodAllocAmt == 0.0 && periodCashRealized == 0.0) {
                            return@forEach
                        }

                        matchingSchedules.add(sched)
                        totalScheduled += periodTotalAmt
                        totalRealized += periodAllocAmt
                        totalOutstanding += periodBalAmt
                        totalCashRealized += periodCashRealized
                        totalCashOutstanding += periodCashBal
                    } else {
                        matchingSchedules.add(sched)
                        totalScheduled += sched.totalAmt
                        totalRealized += sched.allocationAmt
                        totalOutstanding += sched.balAmt
                        totalCashRealized += sched.cashRealizedAmt
                        totalCashOutstanding += sched.cashBalAmt
                    }
                }

                if (matchingSchedules.isEmpty()) {
                    null
                } else {
                    val collectionRate = if (totalScheduled > 0.0) {
                        (totalRealized / totalScheduled) * 100.0
                    } else {
                        0.0
                    }
                    val cashCollectionRate = if (totalScheduled > 0.0) {
                        (totalCashRealized / totalScheduled) * 100.0
                    } else {
                        0.0
                    }
                    val statusType = when {
                        totalRealized <= 0.0 && totalScheduled > 0.0 -> PaymentStatusType.BELUM_BAYAR
                        totalOutstanding <= 0.0 -> PaymentStatusType.LUNAS
                        else -> PaymentStatusType.SEBAGIAN
                    }
                    debtor.copy(
                        totalTerms = matchingSchedules.size,
                        totalScheduled = totalScheduled,
                        totalRealized = totalRealized,
                        totalOutstanding = totalOutstanding,
                        totalCashRealized = totalCashRealized,
                        totalCashOutstanding = totalCashOutstanding,
                        schedules = matchingSchedules,
                        collectionRate = collectionRate,
                        cashCollectionRate = cashCollectionRate,
                        overallStatus = statusType.apiValue,
                        overallStatusLabel = statusType.label
                    )
                }
            }
        } else {
            afterEntityAndProject
        }

        val filteredDebtors = if (!filter.status.isNullOrBlank()) {
            afterSchedules.filter {
                it.overallStatus.equals(filter.status.trim(), ignoreCase = true)
            }
        } else {
            afterSchedules
        }

        val totalScheduled = filteredDebtors.sumOf { it.totalScheduled }
        val totalRealized = filteredDebtors.sumOf { it.totalRealized }
        val totalOutstanding = filteredDebtors.sumOf { it.totalOutstanding }
        val totalCashRealized = filteredDebtors.sumOf { it.totalCashRealized }
        val totalCashOutstanding = filteredDebtors.sumOf { it.totalCashOutstanding }
        val collectionRate = if (totalScheduled > 0.0) (totalRealized / totalScheduled) * 100.0 else 0.0
        val cashCollectionRate = if (totalScheduled > 0.0) (totalCashRealized / totalScheduled) * 100.0 else 0.0

        val distinctCustomers = filteredDebtors
            .map { d ->
                val name = d.customerName.trim()
                if (name.isBlank() || name == "-") d.debtorAcct.trim() else name.uppercase(Locale.US)
            }
            .filter { it.isNotBlank() }
            .distinct()
            .size

        val totalSchedulesCount = filteredDebtors.sumOf {
            if (it.schedules.isNotEmpty()) it.schedules.size else it.totalTerms
        }

        val matchingHeaderProjects = header.projectBreakdown.filter { pb ->
            (filter.entityCd.isNullOrBlank() || pb.entityCd.trim().equals(filter.entityCd.trim(), ignoreCase = true)) &&
                (filter.projectNo.isNullOrBlank() || pb.projectNo.trim().equals(filter.projectNo.trim(), ignoreCase = true))
        }
        val projectStockMap = matchingHeaderProjects
            .filter { it.effectiveStock != null }
            .associateBy { "${it.entityCd.trim()}|${it.projectNo.trim()}" }
        val resolvedTotalStock = when {
            filter.entityCd.isNullOrBlank() && filter.projectNo.isNullOrBlank() && header.summary.effectiveTotalStock != null ->
                header.summary.effectiveTotalStock
            matchingHeaderProjects.any { it.effectiveStock != null } ->
                matchingHeaderProjects.sumOf { it.effectiveStock ?: 0 }
            else -> null
        }

        val recomputedSummary = SalesReportSummary(
            totalScheduled = totalScheduled,
            totalRealized = totalRealized,
            totalOutstanding = totalOutstanding,
            collectionRate = (collectionRate * 10.0).roundToLong() / 10.0,
            totalCashRealized = totalCashRealized,
            totalCashOutstanding = totalCashOutstanding,
            cashCollectionRate = (cashCollectionRate * 10.0).roundToLong() / 10.0,
            totalCustomers = distinctCustomers,
            totalUnits = filteredDebtors.size,
            totalStock = resolvedTotalStock,
            totalAvailableStock = resolvedTotalStock,
            totalSchedules = totalSchedulesCount,
            lastSyncedAt = header.summary.lastSyncedAt ?: header.meta.lastSyncedAt,
            lastSyncedLabel = header.summary.lastSyncedLabel ?: header.meta.lastSyncedLabel
        )

        val recomputedStatusBreakdown = buildStatusMetrics(filteredDebtors).associate { metric ->
            metric.type.apiValue to StatusBreakdownDto(
                count = metric.unitCount,
                totalScheduled = metric.totalScheduled,
                totalRealized = metric.totalRealized,
                totalOutstanding = metric.totalOutstanding
            )
        }

        val recomputedProjectBreakdown = filteredDebtors
            .groupBy { it.projectNo.ifBlank { it.projectName } }
            .values
            .map { group ->
                val sample = group.first()
                val sched = group.sumOf { it.totalScheduled }
                val real = group.sumOf { it.totalRealized }
                val out = group.sumOf { it.totalOutstanding }
                val cashReal = group.sumOf { it.totalCashRealized }
                val cashOut = group.sumOf { it.totalCashOutstanding }
                val stock = projectStockMap["${sample.entityCd.trim()}|${sample.projectNo.trim()}"]?.effectiveStock
                ProjectBreakdownDto(
                    projectNo = sample.projectNo,
                    projectName = sample.projectName.trim().ifBlank { "Other Project" },
                    entityCd = sample.entityCd,
                    entityName = sample.entityName,
                    unitCount = group.size,
                    totalStock = stock,
                    availableStock = stock,
                    totalScheduled = sched,
                    totalRealized = real,
                    totalOutstanding = out,
                    totalCashRealized = cashReal,
                    totalCashOutstanding = cashOut,
                    collectionRate = if (sched > 0.0) (real / sched) * 100.0 else 0.0,
                    cashCollectionRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                )
            }
            .sortedByDescending { it.totalScheduled }

        val recomputedResponse = SalesReportResponse(
            status = header.status.ifBlank { "firestore_backup" },
            summary = recomputedSummary,
            data = filteredDebtors,
            meta = SalesReportMeta(
                currentPage = 1,
                lastPage = 1,
                perPage = filteredDebtors.size.coerceAtLeast(1),
                total = filteredDebtors.size,
                lastSyncedAt = recomputedSummary.lastSyncedAt,
                lastSyncedLabel = recomputedSummary.lastSyncedLabel
            ),
            projectBreakdown = recomputedProjectBreakdown,
            statusBreakdown = recomputedStatusBreakdown
        )
        return recomputedResponse to filteredDebtors
    }

    fun buildStatusMetricsFromServer(
        statusBreakdown: Map<String, StatusBreakdownDto>
    ): List<StatusSummaryMetric> {
        return listOf(
            PaymentStatusType.LUNAS,
            PaymentStatusType.SEBAGIAN,
            PaymentStatusType.BELUM_BAYAR
        ).map { statusType ->
            val dto = statusBreakdown[statusType.apiValue]
            StatusSummaryMetric(
                type = statusType,
                unitCount = dto?.count ?: 0,
                totalScheduled = dto?.totalScheduled ?: 0.0,
                totalRealized = dto?.totalRealized ?: 0.0,
                totalOutstanding = dto?.totalOutstanding ?: 0.0
            )
        }
    }

    fun buildProjectAnalyticsFromServer(
        projectBreakdown: List<ProjectBreakdownDto>,
        totalScheduledOverride: Double? = null
    ): List<ProjectAnalyticsItem> {
        if (projectBreakdown.isEmpty()) return emptyList()
        val totalAll = (totalScheduledOverride ?: projectBreakdown.sumOf { it.totalScheduled })
            .coerceAtLeast(1.0)

        return projectBreakdown
            .sortedByDescending { it.totalScheduled }
            .mapIndexed { idx, item ->
                val share = ((item.totalScheduled / totalAll) * 100.0).toFloat()
                ProjectAnalyticsItem(
                    projectNo = item.projectNo,
                    projectName = item.projectName.trim().ifBlank { "Other Project" },
                    unitCount = item.unitCount,
                    termCount = 0,
                    scheduled = item.totalScheduled,
                    realized = item.totalRealized,
                    outstanding = item.totalOutstanding,
                    collectionRate = (item.collectionRate * 10.0).roundToLong() / 10.0,
                    sharePercent = (share * 10f).toInt() / 10f,
                    color = projectPalette[idx % projectPalette.size],
                    entityCd = item.entityCd.trim(),
                    entityName = item.entityName?.replace("\r", "")?.replace("\n", " ")?.trim().orEmpty(),
                    cashRealized = item.totalCashRealized,
                    cashOutstanding = (item.totalScheduled - item.totalCashRealized).coerceAtLeast(0.0),
                    cashCollectionRate = (item.cashCollectionRate * 10.0).roundToLong() / 10.0,
                    stockCount = item.effectiveStock
                )
            }
    }

    fun buildStatusMetrics(debtors: List<SalesDebtorDto>): List<StatusSummaryMetric> {
        val grouped = debtors.groupBy { PaymentStatusType.fromRaw(it.overallStatus) }
        return listOf(
            PaymentStatusType.LUNAS,
            PaymentStatusType.SEBAGIAN,
            PaymentStatusType.BELUM_BAYAR
        ).map { statusType ->
            val items = grouped[statusType].orEmpty()
            StatusSummaryMetric(
                type = statusType,
                unitCount = items.size,
                totalScheduled = items.sumOf { it.totalScheduled },
                totalRealized = items.sumOf { it.totalRealized },
                totalOutstanding = items.sumOf { it.totalOutstanding }
            )
        }
    }

    fun buildProjectAnalytics(
        debtors: List<SalesDebtorDto>,
        serverProjectBreakdown: List<ProjectBreakdownDto> = emptyList()
    ): List<ProjectAnalyticsItem> {
        if (debtors.isEmpty()) return emptyList()
        val totalAll = debtors.sumOf { it.totalScheduled }.coerceAtLeast(1.0)
        val stockByEntityProject = serverProjectBreakdown
            .filter { it.effectiveStock != null }
            .associate {
                "${it.entityCd.trim().uppercase(Locale.US)}|${it.projectNo.trim().uppercase(Locale.US)}" to it.effectiveStock
            }
        val stockByProjectNo = serverProjectBreakdown
            .filter { it.effectiveStock != null && it.projectNo.isNotBlank() }
            .associate { it.projectNo.trim().uppercase(Locale.US) to it.effectiveStock }

        return debtors
            .groupBy { it.projectNo.ifBlank { it.projectName } }
            .values
            .map { group ->
                val sample = group.first()
                val sched = group.sumOf { it.totalScheduled }
                val real = group.sumOf { it.totalRealized }
                val out = group.sumOf { it.totalOutstanding }
                val cashReal = group.sumOf { it.totalCashRealized }
                val cashOut = (sched - cashReal).coerceAtLeast(0.0)
                val terms = group.sumOf { it.totalTerms }
                val rate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
                val cashRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                val share = ((sched / totalAll) * 100.0).toFloat()
                val entityKey = "${sample.entityCd.trim().uppercase(Locale.US)}|${sample.projectNo.trim().uppercase(Locale.US)}"
                val stockCount = stockByEntityProject[entityKey]
                    ?: stockByProjectNo[sample.projectNo.trim().uppercase(Locale.US)]
                ProjectAnalyticsItem(
                    projectNo = sample.projectNo,
                    projectName = sample.projectName.trim().ifBlank { "Other Project" },
                    unitCount = group.size,
                    termCount = terms,
                    scheduled = sched,
                    realized = real,
                    outstanding = out,
                    collectionRate = (rate * 10.0).roundToLong() / 10.0,
                    sharePercent = (share * 10f).toInt() / 10f,
                    color = TanriseColors.TealPrimary,
                    entityCd = sample.entityCd.trim(),
                    entityName = sample.entityName?.replace("\r", "")?.replace("\n", " ")?.trim().orEmpty(),
                    cashRealized = cashReal,
                    cashOutstanding = cashOut,
                    cashCollectionRate = (cashRate * 10.0).roundToLong() / 10.0,
                    stockCount = stockCount
                )
            }
            .sortedByDescending { it.scheduled }
            .mapIndexed { idx, item ->
                item.copy(color = projectPalette[idx % projectPalette.size])
            }
    }

    fun buildCategoryAnalytics(debtors: List<SalesDebtorDto>): List<CategoryAnalyticsItem> {
        val allSchedules = debtors.flatMap { it.schedules }
        if (allSchedules.isEmpty()) return emptyList()

        return allSchedules
            .groupBy { it.category?.trim().orEmpty().ifBlank { "Other" } }
            .map { (cat, list) ->
                val sched = list.sumOf { it.totalAmt }
                val real = list.sumOf { it.allocationAmt }
                val cash = list.sumOf { it.cashRealizedAmt }
                val out = list.sumOf { it.balAmt }
                val rate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
                CategoryAnalyticsItem(
                    category = cat,
                    termCount = list.size,
                    scheduled = sched,
                    realized = real,
                    cashRealized = cash,
                    outstanding = out,
                    collectionRate = (rate * 10.0).roundToLong() / 10.0,
                    color = categoryColors[cat] ?: Color(0xFF64748B)
                )
            }
            .sortedByDescending { it.scheduled }
    }

    fun buildMonthlyTrend(
        debtors: List<SalesDebtorDto>,
        targetYear: Int? = null,
        targetMonth: Int? = null
    ): List<MonthlyCollectionPoint> {
        val scheduledByMonth = DoubleArray(13)
        val realizedByMonth = DoubleArray(13)
        val cashRealizedByMonth = DoubleArray(13)
        val termCountByMonth = IntArray(13)

        fun resolveTargetMonth(dateStr: String?): Int? {
            val month = extractMonth(dateStr) ?: return null
            if (targetYear != null) {
                val yr = extractYear(dateStr) ?: return null
                if (yr != targetYear) return null
            }
            if (targetMonth != null && month != targetMonth) return null
            return month
        }

        debtors.forEach { debtor ->
            debtor.schedules.forEach { sched ->
                // 1. Jadwal / Sales (total_amt) -> attributed strictly by due_date
                val dueMonth = resolveTargetMonth(sched.dueDate)
                if (dueMonth != null) {
                    scheduledByMonth[dueMonth] += sched.totalAmt
                    termCountByMonth[dueMonth] += 1
                }

                val allocations = sched.realizations?.allocations.orEmpty()
                val kprTranches = sched.realizations?.kprTranches.orEmpty()
                val isKpr = isKprSchedule(sched)

                // 2. Realisasi P (Piutang) -> SUM(al.alloc_amt) by al.alloc_date ?? al.credit_date
                //    (fallback to sched.allocation_amt via due_date ONLY when allocations is empty)
                if (allocations.isNotEmpty()) {
                    allocations.forEach { alloc ->
                        val dateStr = alloc.allocDate?.takeIf { it.isNotBlank() }
                            ?: alloc.creditDate?.takeIf { it.isNotBlank() }
                        val month = resolveTargetMonth(dateStr)
                        if (month != null) {
                            realizedByMonth[month] += alloc.allocAmt
                        }
                    }
                } else if (sched.allocationAmt != 0.0 && dueMonth != null) {
                    realizedByMonth[dueMonth] += sched.allocationAmt
                }

                // 3. Realisasi C (Cash In):
                //    - KPR: SUM(tr.alloc_amt) from kpr_tranches[] by tr.alloc_date ?? tr.credit_date
                //      (fallback to sched.cash_realized_amt via due_date only if kpr_tranches is empty)
                //    - Non-KPR: SUM(al.alloc_amt) from allocations[] by al.credit_date ?? al.alloc_date
                //      (fallback to sched.cash_realized_amt via due_date only if allocations is empty)
                if (isKpr) {
                    if (kprTranches.isNotEmpty()) {
                        kprTranches.forEach { tranche ->
                            val dateStr = tranche.allocDate?.takeIf { it.isNotBlank() }
                                ?: tranche.creditDate?.takeIf { it.isNotBlank() }
                            val month = resolveTargetMonth(dateStr)
                            if (month != null) {
                                cashRealizedByMonth[month] += tranche.allocAmt
                            }
                        }
                    } else if (sched.cashRealizedAmt != 0.0) {
                        if (dueMonth != null) {
                            cashRealizedByMonth[dueMonth] += sched.cashRealizedAmt
                        }
                    }
                } else {
                    if (allocations.isNotEmpty()) {
                        allocations.forEach { alloc ->
                            val dateStr = alloc.creditDate?.takeIf { it.isNotBlank() }
                                ?: alloc.allocDate?.takeIf { it.isNotBlank() }
                            val month = resolveTargetMonth(dateStr)
                            if (month != null) {
                                cashRealizedByMonth[month] += alloc.allocAmt
                            }
                        }
                    } else if (sched.cashRealizedAmt != 0.0) {
                        if (dueMonth != null) {
                            cashRealizedByMonth[dueMonth] += sched.cashRealizedAmt
                        }
                    }
                }
            }
        }

        return monthLabels.map { (mNum, label) ->
            MonthlyCollectionPoint(
                monthNumber = mNum,
                label = label,
                scheduledMillions = scheduledByMonth[mNum] / 1_000_000.0,
                realizedMillions = realizedByMonth[mNum] / 1_000_000.0,
                termCount = termCountByMonth[mNum],
                cashRealizedMillions = cashRealizedByMonth[mNum] / 1_000_000.0
            )
        }
    }

    private fun isKprSchedule(sched: SalesScheduleDto): Boolean {
        val kprTranches = sched.realizations?.kprTranches.orEmpty()
        return sched.bankLoanFlag.equals("Y", ignoreCase = true) ||
            sched.category.equals("KPR", ignoreCase = true) ||
            kprTranches.isNotEmpty() ||
            (sched.descs?.contains("KPR", ignoreCase = true) == true) ||
            (sched.descs?.contains("KPA", ignoreCase = true) == true)
    }

    private fun matchesPeriod(dateStr: String?, targetYear: Int?, targetMonth: Int?): Boolean {
        if (targetYear == null && targetMonth == null) return true
        val yr = extractYear(dateStr) ?: return false
        val mo = extractMonth(dateStr) ?: return false
        if (targetYear != null && yr != targetYear) return false
        return targetMonth == null || mo == targetMonth
    }

    private fun extractYear(dateStr: String?): Int? {
        val trimmed = dateStr?.trim().orEmpty()
        if (trimmed.length < 4) return null
        return trimmed.substring(0, 4).toIntOrNull()
    }

    private fun extractMonth(dateStr: String?): Int? {
        val trimmed = dateStr?.trim().orEmpty()
        if (trimmed.length < 7) return null
        val part = trimmed.substring(5, 7).toIntOrNull() ?: return null
        return part.takeIf { it in 1..12 }
    }

    fun formatRupiah(amount: Double, concise: Boolean = false): String {
        return SalesDummyData.formatRupiah(amount.roundToLong(), concise = concise)
    }

    fun formatPercent(value: Double): String {
        return String.format(Locale.US, "%.1f%%", value)
    }

    fun formatDateSlash(dateStr: String?): String {
        val raw = dateStr?.trim().orEmpty()
        if (raw.length >= 10 && raw[4] == '-' && raw[7] == '-') {
            val yyyy = raw.substring(0, 4)
            val mm = raw.substring(5, 7)
            val dd = raw.substring(8, 10)
            return "$dd/$mm/$yyyy"
        }
        return raw.ifBlank { "-" }
    }

    fun formatDateReadable(dateStr: String?): String {
        val raw = dateStr?.trim().orEmpty()
        if (raw.length >= 10 && raw[4] == '-' && raw[7] == '-') {
            val yyyy = raw.substring(0, 4)
            val monthNum = raw.substring(5, 7).toIntOrNull()
            val dayNum = raw.substring(8, 10).toIntOrNull()
            val monthName = monthShortNames[monthNum]
            if (monthName != null && dayNum != null) {
                return "$dayNum $monthName $yyyy"
            }
        }
        return raw.ifBlank { "-" }
    }

    fun formatMonthYear(dateStr: String?): String {
        val raw = dateStr?.trim().orEmpty()
        if (raw.length >= 7 && raw[4] == '-') {
            val yyyy = raw.substring(0, 4)
            val monthNum = raw.substring(5, 7).toIntOrNull()
            val monthName = monthFullNames[monthNum]
            if (monthName != null) {
                return "$monthName $yyyy"
            }
        }
        return ""
    }
}

object IfcaSmartSearchHelper {

    private val punctuationRegex = Regex("[^a-z0-9\\s]+")
    private val whitespaceRegex = Regex("\\s+")

    fun filterAndRank(
        items: List<SalesDebtorDto>,
        rawQuery: String
    ): List<SalesDebtorDto> {
        val normalizedQuery = normalize(rawQuery)
        if (normalizedQuery.isBlank()) return items

        val tokens = normalizedQuery.split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return items

        val compactQuery = normalizedQuery.replace(" ", "")

        return items.mapNotNull { item ->
            val score = scoreMatch(item, normalizedQuery, compactQuery, tokens)
            if (score > 0) item to score else null
        }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    private fun scoreMatch(
        item: SalesDebtorDto,
        normalizedQuery: String,
        compactQuery: String,
        tokens: List<String>
    ): Int {
        val normalizedCustomer = normalize(item.customerName)
        val compactCustomer = normalizedCustomer.replace(" ", "")
        val normalizedProject = normalize(item.projectName)
        val normalizedLot = normalize(item.lotNo)
        val normalizedAcct = normalize(item.debtorAcct)

        val scheduleDescs = item.schedules.joinToString(" ") {
            "${it.descs} ${it.category} ${it.orNo.orEmpty()} ${it.creditDoc.orEmpty()}"
        }

        val searchableFields = listOf(
            item.customerName,
            item.projectName,
            item.lotNo,
            item.debtorAcct,
            item.entityName.orEmpty(),
            item.clusterName.orEmpty(),
            item.overallStatusLabel,
            item.startDate.orEmpty(),
            item.endDate.orEmpty(),
            scheduleDescs
        )

        val normalizedJoined = searchableFields.joinToString(" ") { normalize(it) }
        val compactJoined = normalizedJoined.replace(" ", "")
        val words = normalizedJoined.split(" ").filter { it.isNotBlank() }.distinct()

        var totalScore = 0
        for (token in tokens) {
            val tokenScore = when {
                normalizedCustomer.contains(token) -> 120
                compactCustomer.contains(token) -> 100
                normalizedLot.contains(token) || normalizedAcct.contains(token) -> 95
                normalizedProject.contains(token) -> 80
                normalizedJoined.contains(token) -> 60
                compactJoined.contains(token) -> 50
                token.length >= 4 && matchesFuzzyWord(token, words) -> 25
                else -> 0
            }
            if (tokenScore == 0) return 0
            totalScore += tokenScore
        }

        if (normalizedCustomer.contains(normalizedQuery) || compactCustomer.contains(compactQuery)) {
            totalScore += 200
        }
        if (normalizedCustomer.startsWith(normalizedQuery)) {
            totalScore += 100
        }

        return totalScore
    }

    private fun matchesFuzzyWord(token: String, words: List<String>): Boolean {
        val maxDistance = if (token.length >= 7) 2 else 1
        return words.any { word ->
            if (abs(word.length - token.length) > maxDistance) {
                false
            } else {
                levenshtein(token, word) <= maxDistance
            }
        }
    }

    internal fun normalize(text: String): String {
        return text
            .lowercase()
            .replace(punctuationRegex, " ")
            .replace(whitespaceRegex, " ")
            .trim()
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)

        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }
}

/**
 * Pembatasan sementara (hardcode) agar hanya menampilkan data dan filter
 * dari proyek / BU Grand Sunrise dan Taman Dayu saja.
 */
object IfcaProjectWhitelist {
    private val tamanDayuRegex = Regex("taman\\s*dayu", RegexOption.IGNORE_CASE)
    private val grandSunriseRegex = Regex("grand\\s*sunrise", RegexOption.IGNORE_CASE)

    fun matchesName(raw: String?): Boolean {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return false
        return tamanDayuRegex.containsMatchIn(text) || grandSunriseRegex.containsMatchIn(text)
    }

    fun isAllowedProject(
        projectName: String?,
        entityCd: String? = null,
        entityName: String? = null
    ): Boolean {
        if (matchesName(projectName) || matchesName(entityName)) return true
        return entityCd?.trim() == "0033"
    }

    fun isAllowedDebtor(debtor: SalesDebtorDto): Boolean =
        isAllowedProject(
            projectName = debtor.projectName,
            entityCd = debtor.entityCd,
            entityName = debtor.entityName
        )

    fun isAllowedEntity(
        entityCd: String?,
        entityName: String?,
        allowedEntityCodesFromProjects: Set<String> = emptySet()
    ): Boolean {
        val cd = entityCd?.trim().orEmpty()
        if (matchesName(entityName) || cd == "0033") return true
        return cd.isNotBlank() && allowedEntityCodesFromProjects.any { it.equals(cd, ignoreCase = true) }
    }
}
