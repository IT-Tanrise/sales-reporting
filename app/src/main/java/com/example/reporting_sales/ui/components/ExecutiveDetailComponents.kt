package com.example.reporting_sales.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.MonthlyCollectionPoint
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.example.reporting_sales.ui.theme.Reporting_salesTheme
import com.example.reporting_sales.ui.theme.TanriseColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DetailDrillStep {
    SELECT_BU,
    SELECT_PROJECT,
    PROJECT_DETAIL
}

internal data class BuDetailOption(
    val entityCd: String,
    val entityName: String,
    val projectCount: Int,
    val unitCount: Int,
    val scheduled: Double,
    val cashRealized: Double,
    val cashOutstanding: Double,
    val hasLoadedData: Boolean,
    val logoHint: String
)

internal data class ProjectDetailOption(
    val projectNo: String,
    val projectName: String,
    val entityCd: String,
    val unitCount: Int,
    val stockCount: Int?,
    val scheduled: Double,
    val cashRealized: Double,
    val cashOutstanding: Double,
    val cashCollectionRate: Double,
    val hasLoadedData: Boolean,
    val accentColor: Color
)

internal data class BankFinancingItem(
    val bankCode: String,
    val termCount: Int,
    val totalAmount: Double,
    val cashRealized: Double,
    val waitingAmount: Double
)

internal data class ClusterDetailMetric(
    val clusterName: String,
    val unitCount: Int,
    val sales: Double,
    val cashIn: Double,
    val belumTerbayar: Double
)

internal data class ProjectDeepDetailMetrics(
    val entityCd: String,
    val entityName: String,
    val projectNo: String?,
    val projectName: String,
    val sales: Double,
    val realized: Double,
    val cashIn: Double,
    val belumTerbayar: Double,
    val belumBayarTagihan: Double,
    val menungguCair: Double,
    val cashInRate: Double,
    val belumMasukRate: Double,
    val realizedRate: Double,
    val unitCount: Int,
    val customerCount: Int,
    val stockCount: Int?,
    val absorptionRate: Double?,
    val avgPerUnit: Double,
    val totalTerms: Int,
    val hasScheduleDetails: Boolean,
    val paidTermsCount: Int,
    val paidTermsAmount: Double,
    val partialTermsCount: Int,
    val partialPaidAmount: Double,
    val partialRemainingAmount: Double,
    val unpaidTermsCount: Int,
    val unpaidTermsAmount: Double,
    val overdueTermsCount: Int,
    val overdueTermsAmount: Double,
    val waitingDisbursementTermsCount: Int,
    val waitingDisbursementAmount: Double,
    val nextDueDateLabel: String?,
    val nextDueAmount: Double,
    val kprTermsCount: Int,
    val kprTotalAmount: Double,
    val kprCashRealized: Double,
    val kprWaitingAmount: Double,
    val bankBreakdown: List<BankFinancingItem>,
    val clusterMetrics: List<ClusterDetailMetric>,
    val monthlyActivity: List<MonthlyCollectionPoint>,
    val debtors: List<SalesDebtorDto>,
    val todayYmd: String
)

private fun currentYmdDate(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}

private fun normalizeBuBaseKey(raw: String): String {
    return raw
        .replace(Regex("\\([^)]*\\)"), " ")
        .replace(Regex("(?i)\\b(pt|cv|tbk|persero)\\b\\.?"), " ")
        .replace(Regex("[^A-Za-z0-9]"), " ")
        .trim()
        .replace(Regex("\\s+"), " ")
        .uppercase(Locale.US)
}

internal fun buildBuDetailOptions(state: IfcaDashboardUiState): List<BuDetailOption> {
    val activeFilterCd = state.filterState.entityCd?.trim()?.takeIf { it.isNotBlank() }
    val entities = state.allEntities.ifEmpty { state.filterOptions.entities }
    val projects = state.allProjects.ifEmpty { state.filterOptions.projects }
    val hierarchyByCd = buildBuHierarchyGroups(state).associateBy { it.entityCd.trim().uppercase() }

    val optionsMap = linkedMapOf<String, BuDetailOption>()
    entities.forEach { entity ->
        val cd = entity.entityCd.trim()
        if (cd.isBlank()) return@forEach
        val key = cd.uppercase()
        val displayName = resolveEntityDisplayName(entity)
        val buProjects = projects.filter { it.entityCd.trim().equals(cd, ignoreCase = true) }
        val group = hierarchyByCd[key]
        val isDataInScope = activeFilterCd == null || activeFilterCd.equals(cd, ignoreCase = true)
        val hasLoaded = group != null && isDataInScope

        optionsMap[key] = BuDetailOption(
            entityCd = cd,
            entityName = displayName,
            projectCount = maxOf(buProjects.size, group?.projects?.size ?: 0),
            unitCount = if (hasLoaded) group.totalUnits else 0,
            scheduled = if (hasLoaded) group.totalScheduled else 0.0,
            cashRealized = if (hasLoaded) group.totalCashRealized else 0.0,
            cashOutstanding = if (hasLoaded) group.totalCashOutstanding else 0.0,
            hasLoadedData = hasLoaded,
            logoHint = buProjects.firstOrNull()?.projectName
                ?: group?.projects?.firstOrNull()?.projectName
                ?: ""
        )
    }

    hierarchyByCd.forEach { (key, group) ->
        if (key == "OTHER" || key in optionsMap) return@forEach
        val buProjects = projects.filter { it.entityCd.trim().equals(group.entityCd, ignoreCase = true) }
        val isDataInScope = activeFilterCd == null || activeFilterCd.equals(group.entityCd, ignoreCase = true)
        optionsMap[key] = BuDetailOption(
            entityCd = group.entityCd,
            entityName = group.entityName,
            projectCount = maxOf(buProjects.size, group.projects.size),
            unitCount = if (isDataInScope) group.totalUnits else 0,
            scheduled = if (isDataInScope) group.totalScheduled else 0.0,
            cashRealized = if (isDataInScope) group.totalCashRealized else 0.0,
            cashOutstanding = if (isDataInScope) group.totalCashOutstanding else 0.0,
            hasLoadedData = isDataInScope,
            logoHint = group.projects.firstOrNull()?.projectName.orEmpty()
        )
    }

    val sorted = optionsMap.values.sortedWith(
        compareByDescending<BuDetailOption> { it.hasLoadedData }
            .thenByDescending { it.scheduled }
            .thenBy { it.entityName }
    )

    val loadedBaseKeys = sorted
        .filter { it.hasLoadedData }
        .map { normalizeBuBaseKey(it.entityName) }
        .filter { it.isNotBlank() }
        .toSet()
    val loadedPhotoIds = sorted
        .filter { it.hasLoadedData }
        .mapNotNull { resolveBuPhotoRes(it.entityCd, it.entityName, it.logoHint) }
        .toSet()

    val seenUnloadedBaseKeys = mutableSetOf<String>()
    return sorted.filter { bu ->
        if (bu.hasLoadedData) {
            true
        } else {
            val baseKey = normalizeBuBaseKey(bu.entityName)
            val photoId = resolveBuPhotoRes(bu.entityCd, bu.entityName, bu.logoHint)
            val duplicatesLoaded = (baseKey.isNotBlank() && baseKey in loadedBaseKeys) ||
                (photoId != null && photoId in loadedPhotoIds)
            val duplicatesUnloaded = baseKey.isNotBlank() && !seenUnloadedBaseKeys.add(baseKey)
            !duplicatesLoaded && !duplicatesUnloaded
        }
    }
}

internal fun buildProjectDetailOptions(
    state: IfcaDashboardUiState,
    entityCd: String
): List<ProjectDetailOption> {
    val cleanCd = entityCd.trim()
    val palette = listOf(
        Color(0xFF0B7066),
        Color(0xFF0284C7),
        Color(0xFFD97706),
        Color(0xFF7C3AED),
        Color(0xFFE11D48)
    )
    val analyticsInBu = buildBuHierarchyGroups(state)
        .firstOrNull { it.entityCd.trim().equals(cleanCd, ignoreCase = true) }
        ?.projects
        .orEmpty()
        .associateBy { it.projectNo.trim().uppercase() }

    val catalogProjects = (state.allProjects + state.filterOptions.projects)
        .filter { it.entityCd.trim().equals(cleanCd, ignoreCase = true) && it.projectNo.isNotBlank() }
        .distinctBy { it.projectNo.trim().uppercase() }

    val result = linkedMapOf<String, ProjectDetailOption>()

    analyticsInBu.values.forEachIndexed { idx, item ->
        val key = item.projectNo.trim().uppercase()
        val cashOut = (item.scheduled - item.cashRealized).coerceAtLeast(0.0)
        val cashRate = if (item.scheduled > 0.0) (item.cashRealized / item.scheduled) * 100.0 else 0.0
        result[key] = ProjectDetailOption(
            projectNo = item.projectNo.trim(),
            projectName = item.projectName.trim(),
            entityCd = cleanCd,
            unitCount = item.unitCount,
            stockCount = item.stockCount,
            scheduled = item.scheduled,
            cashRealized = item.cashRealized,
            cashOutstanding = cashOut,
            cashCollectionRate = cashRate,
            hasLoadedData = true,
            accentColor = item.color
        )
        if (idx < 0) Unit
    }

    catalogProjects.forEachIndexed { idx, proj ->
        val key = proj.projectNo.trim().uppercase()
        if (key !in result) {
            result[key] = ProjectDetailOption(
                projectNo = proj.projectNo.trim(),
                projectName = proj.projectName.trim(),
                entityCd = cleanCd,
                unitCount = 0,
                stockCount = null,
                scheduled = 0.0,
                cashRealized = 0.0,
                cashOutstanding = 0.0,
                cashCollectionRate = 0.0,
                hasLoadedData = false,
                accentColor = palette[idx % palette.size]
            )
        }
    }

    return result.values.sortedWith(
        compareByDescending<ProjectDetailOption> { it.hasLoadedData }
            .thenByDescending { it.scheduled }
            .thenBy { it.projectName }
    )
}

internal fun buildProjectDeepDetailMetrics(
    state: IfcaDashboardUiState,
    entityCd: String,
    entityName: String,
    projectNo: String?,
    projectName: String,
    todayYmd: String = currentYmdDate()
): ProjectDeepDetailMetrics {
    val cleanCd = entityCd.trim()
    val cleanProj = projectNo?.trim()?.takeIf { it.isNotBlank() }

    val projectDebtors = state.debtors.filter { d ->
        val matchesEntity = d.entityCd.trim().equals(cleanCd, ignoreCase = true)
        val matchesProject = cleanProj == null || d.projectNo.trim().equals(cleanProj, ignoreCase = true)
        matchesEntity && matchesProject
    }

    val matchingAnalytics = state.projectAnalytics.filter { p ->
        val matchesEntity = p.entityCd.trim().isBlank() ||
            p.entityCd.trim().equals(cleanCd, ignoreCase = true)
        val matchesProject = cleanProj == null || p.projectNo.trim().equals(cleanProj, ignoreCase = true)
        matchesEntity && matchesProject
    }

    val sales = if (projectDebtors.isNotEmpty()) {
        projectDebtors.sumOf { it.totalScheduled }
    } else {
        matchingAnalytics.sumOf { it.scheduled }
    }
    val realized = if (projectDebtors.isNotEmpty()) {
        projectDebtors.sumOf { it.totalRealized }
    } else {
        matchingAnalytics.sumOf { it.realized }
    }
    val cashIn = realized

    val belumTerbayar = (sales - cashIn).coerceAtLeast(0.0)
    val rawOutstanding = if (projectDebtors.isNotEmpty()) {
        projectDebtors.sumOf { it.totalOutstanding }
    } else {
        matchingAnalytics.sumOf { it.outstanding }
    }
    val belumBayarTagihan = rawOutstanding.coerceAtMost(belumTerbayar)
    val menungguCair = (belumTerbayar - belumBayarTagihan).coerceAtLeast(0.0)

    val cashInRate = if (sales > 0.0) (cashIn / sales) * 100.0 else 0.0
    val belumMasukRate = if (sales > 0.0) (belumTerbayar / sales) * 100.0 else 0.0
    val realizedRate = if (sales > 0.0) (realized / sales) * 100.0 else 0.0

    val unitCount = if (projectDebtors.isNotEmpty()) {
        projectDebtors.size
    } else {
        matchingAnalytics.sumOf { it.unitCount }
    }

    val customerCount = projectDebtors
        .map { d ->
            val name = d.customerName.trim()
            if (name.isBlank() || name == "-") d.debtorAcct.trim() else name.uppercase(Locale.US)
        }
        .filter { it.isNotBlank() }
        .distinct()
        .size

    val stockCount = matchingAnalytics
        .mapNotNull { it.stockCount }
        .takeIf { it.isNotEmpty() }
        ?.sum()

    val absorptionRate = if (stockCount != null && (unitCount + stockCount) > 0) {
        (unitCount.toDouble() / (unitCount + stockCount).toDouble()) * 100.0
    } else {
        null
    }

    val avgPerUnit = if (unitCount > 0) sales / unitCount.toDouble() else 0.0

    val schedules = projectDebtors.flatMap { it.schedules }
    val hasScheduleDetails = schedules.isNotEmpty()
    val totalTerms = if (hasScheduleDetails) {
        schedules.size
    } else {
        projectDebtors.sumOf { it.totalTerms }
    }

    var paidTermsCount = 0
    var paidTermsAmount = 0.0
    var partialTermsCount = 0
    var partialPaidAmount = 0.0
    var partialRemainingAmount = 0.0
    var unpaidTermsCount = 0
    var unpaidTermsAmount = 0.0
    var overdueTermsCount = 0
    var overdueTermsAmount = 0.0
    var waitingDisbursementTermsCount = 0
    var waitingDisbursementAmount = 0.0

    val upcomingUnpaid = mutableListOf<Pair<String, Double>>()

    schedules.forEach { sched ->
        val status = PaymentStatusType.fromRaw(sched.status)
        val unpaidCash = (sched.totalAmt - sched.cashRealizedAmt).coerceAtLeast(0.0)
        val unpaidAlloc = sched.balAmt.coerceAtLeast(0.0)
        val waitingAmt = (sched.allocationAmt - sched.cashRealizedAmt).coerceAtLeast(0.0)

        when (status) {
            PaymentStatusType.LUNAS -> {
                paidTermsCount++
                paidTermsAmount += sched.totalAmt
            }
            PaymentStatusType.SEBAGIAN -> {
                partialTermsCount++
                partialPaidAmount += sched.allocationAmt
                partialRemainingAmount += unpaidAlloc
            }
            PaymentStatusType.BELUM_BAYAR -> {
                unpaidTermsCount++
                unpaidTermsAmount += unpaidAlloc.takeIf { it > 0.0 } ?: sched.totalAmt
            }
        }

        if (waitingAmt > 1.0) {
            waitingDisbursementTermsCount++
            waitingDisbursementAmount += waitingAmt
        }

        val dueYmd = sched.dueDate?.trim()?.take(10).orEmpty()
        val hasUnpaid = unpaidAlloc > 1.0 || unpaidCash > 1.0
        if (dueYmd.length == 10 && dueYmd[4] == '-' && dueYmd[7] == '-' && hasUnpaid) {
            val remainingForDue = if (unpaidAlloc > 0.0) unpaidAlloc else unpaidCash
            if (dueYmd < todayYmd) {
                overdueTermsCount++
                overdueTermsAmount += remainingForDue
            } else {
                upcomingUnpaid.add(dueYmd to remainingForDue)
            }
        }
    }

    val earliestUpcomingDate = upcomingUnpaid.minOfOrNull { it.first }
    val nextDueAmount = if (earliestUpcomingDate != null) {
        upcomingUnpaid.filter { it.first == earliestUpcomingDate }.sumOf { it.second }
    } else {
        0.0
    }
    val nextDueDateLabel = earliestUpcomingDate?.let { IfcaDashboardAggregator.formatDateReadable(it) }

    val kprSchedules = schedules.filter { sched ->
        val flag = sched.bankLoanFlag?.trim().orEmpty()
        val cat = sched.category?.trim().orEmpty()
        val hasTranches = !sched.realizations?.kprTranches.isNullOrEmpty()
        flag.equals("Y", ignoreCase = true) ||
            flag == "1" ||
            flag.equals("true", ignoreCase = true) ||
            cat.contains("KPR", ignoreCase = true) ||
            hasTranches
    }
    val kprTermsCount = kprSchedules.size
    val kprTotalAmount = kprSchedules.sumOf { it.totalAmt }
    val kprCashRealized = kprSchedules.sumOf { it.cashRealizedAmt }
    val kprWaitingAmount = (kprTotalAmount - kprCashRealized).coerceAtLeast(0.0)

    val bankBreakdown = kprSchedules
        .groupBy { sched ->
            sched.financierCd?.trim()?.takeIf { it.isNotBlank() }
                ?: sched.bankCd?.trim()?.takeIf { it.isNotBlank() }
                ?: sched.realizations?.kprTranches?.firstOrNull { !it.effectiveBankLabel.isNullOrBlank() }
                    ?.effectiveBankLabel
                ?: "BANK KPR"
        }
        .map { (bank, list) ->
            val tot = list.sumOf { it.totalAmt }
            val cash = list.sumOf { it.cashRealizedAmt }
            BankFinancingItem(
                bankCode = bank,
                termCount = list.size,
                totalAmount = tot,
                cashRealized = cash,
                waitingAmount = (tot - cash).coerceAtLeast(0.0)
            )
        }
        .sortedByDescending { it.totalAmount }

    val clusterMetrics = projectDebtors
        .filter { !it.clusterName.isNullOrBlank() && it.clusterName.trim() != "-" }
        .groupBy { it.clusterName!!.trim() }
        .map { (cluster, list) ->
            val cSales = list.sumOf { it.totalScheduled }
            val cCash = list.sumOf { it.totalRealized }
            ClusterDetailMetric(
                clusterName = cluster,
                unitCount = list.size,
                sales = cSales,
                cashIn = cCash,
                belumTerbayar = (cSales - cCash).coerceAtLeast(0.0)
            )
        }
        .sortedByDescending { it.sales }

    val monthlyActivity = IfcaDashboardAggregator.buildMonthlyTrend(
        debtors = projectDebtors,
        targetYear = state.filterState.year,
        targetMonth = if (state.filterState.year != null) state.filterState.month else null
    )
        .filter {
            it.scheduledMillions > 0.0 ||
                it.realizedMillions > 0.0 ||
                it.termCount > 0
        }

    val sortedDebtors = projectDebtors.sortedWith(
        compareByDescending<SalesDebtorDto> { (it.totalScheduled - it.totalRealized).coerceAtLeast(0.0) }
            .thenByDescending { it.totalScheduled }
            .thenBy { it.customerName }
    )

    return ProjectDeepDetailMetrics(
        entityCd = cleanCd,
        entityName = entityName,
        projectNo = cleanProj,
        projectName = projectName,
        sales = sales,
        realized = realized,
        cashIn = cashIn,
        belumTerbayar = belumTerbayar,
        belumBayarTagihan = belumBayarTagihan,
        menungguCair = menungguCair,
        cashInRate = cashInRate,
        belumMasukRate = belumMasukRate,
        realizedRate = realizedRate,
        unitCount = unitCount,
        customerCount = customerCount,
        stockCount = stockCount,
        absorptionRate = absorptionRate,
        avgPerUnit = avgPerUnit,
        totalTerms = totalTerms,
        hasScheduleDetails = hasScheduleDetails,
        paidTermsCount = paidTermsCount,
        paidTermsAmount = paidTermsAmount,
        partialTermsCount = partialTermsCount,
        partialPaidAmount = partialPaidAmount,
        partialRemainingAmount = partialRemainingAmount,
        unpaidTermsCount = unpaidTermsCount,
        unpaidTermsAmount = unpaidTermsAmount,
        overdueTermsCount = overdueTermsCount,
        overdueTermsAmount = overdueTermsAmount,
        waitingDisbursementTermsCount = waitingDisbursementTermsCount,
        waitingDisbursementAmount = waitingDisbursementAmount,
        nextDueDateLabel = nextDueDateLabel,
        nextDueAmount = nextDueAmount,
        kprTermsCount = kprTermsCount,
        kprTotalAmount = kprTotalAmount,
        kprCashRealized = kprCashRealized,
        kprWaitingAmount = kprWaitingAmount,
        bankBreakdown = bankBreakdown,
        clusterMetrics = clusterMetrics,
        monthlyActivity = monthlyActivity,
        debtors = sortedDebtors,
        todayYmd = todayYmd
    )
}

// =====================================================================
// TAB 2: DETAIL — 3-STEP DRILL-DOWN (Pilih BU -> Pilih Proyek -> Detail Spesifik)
// =====================================================================

@Suppress("UNUSED_PARAMETER")
@Composable
fun ExecutiveDetailTab(
    state: IfcaDashboardUiState,
    currentStep: DetailDrillStep,
    selectedEntityCd: String?,
    selectedEntityName: String?,
    selectedProjectNo: String?,
    selectedProjectName: String?,
    onSelectBu: (entityCd: String, entityName: String) -> Unit,
    onSelectProject: (projectNo: String?, projectName: String) -> Unit,
    onBackToBuList: () -> Unit,
    onBackToProjectList: () -> Unit,
    onRefreshClick: () -> Unit,
    onYearClick: () -> Unit,
    onMonthClick: () -> Unit,
    onStatusClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onResetClick: () -> Unit,
    offlineBanner: @Composable (() -> Unit)? = null
) {
    var buSearchQuery by remember { mutableStateOf("") }
    val pullState = rememberPullToRefreshState()

    val buOptions = remember(
        state.allEntities,
        state.allProjects,
        state.projectAnalytics,
        state.debtors,
        state.filterState.entityCd
    ) {
        buildBuDetailOptions(state)
    }

    val filteredBuOptions = remember(buOptions, buSearchQuery, state.allProjects) {
        if (buSearchQuery.isBlank()) {
            buOptions
        } else {
            val q = buSearchQuery.trim().lowercase()
            buOptions.filter { bu ->
                val matchesProj = state.allProjects.any { p ->
                    p.entityCd.trim().equals(bu.entityCd.trim(), ignoreCase = true) &&
                        p.projectName.lowercase().contains(q)
                }
                bu.entityName.lowercase().contains(q) ||
                    bu.entityCd.lowercase().contains(q) ||
                    matchesProj
            }
        }
    }

    val activeBuName = remember(selectedEntityCd, selectedEntityName, buOptions) {
        val raw = selectedEntityName?.takeIf { it.isNotBlank() }
            ?: buOptions.firstOrNull { it.entityCd.equals(selectedEntityCd, ignoreCase = true) }?.entityName
            ?: "Business Unit"
        stripPtPrefix(raw)
    }

    val projectOptions = remember(state, selectedEntityCd) {
        if (selectedEntityCd.isNullOrBlank()) {
            emptyList()
        } else {
            buildProjectDetailOptions(state, selectedEntityCd)
        }
    }

    val headerSubtitle = when (currentStep) {
        DetailDrillStep.SELECT_BU -> "Detail"
        DetailDrillStep.SELECT_PROJECT -> activeBuName
        DetailDrillStep.PROJECT_DETAIL -> selectedProjectName ?: activeBuName
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.86f),
            shadowElevation = 4.dp,
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                AppTopNameHeader(
                    subtitle = headerSubtitle
                )

                if (currentStep == DetailDrillStep.SELECT_BU) {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        OutlinedTextField(
                            value = buSearchQuery,
                            onValueChange = { buSearchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    text = "Search BU / company or project...",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = TanriseColors.TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (buSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { buSearchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = TanriseColors.TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            },
                            shape = RoundedCornerShape(15.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TanriseColors.TealPrimary,
                                unfocusedBorderColor = TanriseColors.SoftMintBorder,
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                                focusedTextColor = TanriseColors.TextPrimary,
                                unfocusedTextColor = TanriseColors.TextPrimary
                            ),
                            singleLine = true
                        )
                    }
                }

                TopUnifiedFilterStrip(
                    filterState = state.filterState,
                    onYearClick = onYearClick,
                    onMonthClick = onMonthClick,
                    onStatusClick = onStatusClick,
                    onCategoryClick = onCategoryClick,
                    showBuFilter = false,
                    showProjectFilter = false,
                    showCategoryFilter = false,
                    onResetClick = onResetClick
                )
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefreshClick,
            state = pullState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = state.isRefreshing,
                    containerColor = Color.White,
                    color = TanriseColors.TealDark,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            when (currentStep) {
                DetailDrillStep.SELECT_BU -> {
                    DetailStepBuList(
                        buOptions = filteredBuOptions,
                        offlineBanner = offlineBanner,
                        onSelectBu = onSelectBu
                    )
                }

                DetailDrillStep.SELECT_PROJECT -> {
                    DetailStepProjectList(
                        entityName = activeBuName,
                        projects = projectOptions,
                        isLoadingData = state.isLoading || state.isRefreshing,
                        offlineBanner = offlineBanner,
                        onSelectProject = onSelectProject
                    )
                }

                DetailDrillStep.PROJECT_DETAIL -> {
                    val metrics = remember(
                        state,
                        selectedEntityCd,
                        activeBuName,
                        selectedProjectNo,
                        selectedProjectName
                    ) {
                        buildProjectDeepDetailMetrics(
                            state = state,
                            entityCd = selectedEntityCd.orEmpty(),
                            entityName = activeBuName,
                            projectNo = selectedProjectNo,
                            projectName = selectedProjectName ?: activeBuName
                        )
                    }
                    DetailStepProjectAnalytics(
                        metrics = metrics,
                        filterState = state.filterState,
                        isLoading = state.isLoading || state.isRefreshing,
                        isLoadingPages = state.isLoadingPages,
                        loadedPages = state.loadedPages,
                        totalPages = state.totalPages,
                        offlineBanner = offlineBanner
                    )
                }
            }
        }
    }
}

// =====================================================================
// STEP 1: LIST BU (Full-image cards without logo/header clutter)
// =====================================================================

@Composable
private fun DetailStepBuList(
    buOptions: List<BuDetailOption>,
    offlineBanner: @Composable (() -> Unit)?,
    onSelectBu: (entityCd: String, entityName: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (offlineBanner != null) {
            item { offlineBanner() }
        }

        if (buOptions.isEmpty()) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 20.dp
                ) {
                    Text(
                        text = "No BU / company found matching that keyword.",
                        color = TanriseColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        } else {
            itemsIndexed(
                items = buOptions,
                key = { idx, bu -> "detail-bu-$idx-${bu.entityCd}" }
            ) { _, bu ->
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    DetailBuCard(
                        bu = bu,
                        onClick = { onSelectBu(bu.entityCd, bu.entityName) }
                    )
                }
            }
        }
    }
}

private fun stripPtPrefix(name: String): String {
    return name.trim().replace(Regex("^(?i)pt\\.?\\s+"), "").trim()
}

@Composable
private fun DetailBuCard(
    bu: BuDetailOption,
    onClick: () -> Unit
) {
    val displayName = remember(bu.entityName) { stripPtPrefix(bu.entityName) }
    val photoRes = remember(bu.entityCd, bu.entityName, bu.logoHint) {
        resolveBuPhotoRes(
            entityCd = bu.entityCd,
            displayName = bu.entityName,
            photoHint = bu.logoHint
        )
    }

    val projWord = if (bu.projectCount == 1) "Project" else "Projects"
    val unitWord = if (bu.unitCount == 1) "Unit" else "Units"
    val countLabel = if (bu.hasLoadedData && bu.unitCount > 0) {
        "${bu.projectCount} $projWord - ${bu.unitCount} $unitWord"
    } else {
        "${bu.projectCount} $projWord"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(244.dp)
                .background(
                    Brush.linearGradient(
                        listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                    )
                )
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.58f to Color(0x0D031715),
                            0.78f to Color(0xA6031715),
                            1.0f to Color(0xEC02110F)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = displayName,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = countLabel,
                    color = Color(0xFFD1FAE5),
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(5.dp))

                if (bu.hasLoadedData) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Sales",
                                color = Color(0xFFBFDBFE),
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = IfcaDashboardAggregator.formatRupiah(bu.scheduled, concise = true),
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Cash In",
                                color = Color(0xFFA7F3D0),
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = IfcaDashboardAggregator.formatRupiah(bu.cashRealized, concise = true),
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Outstanding",
                                color = if (bu.cashOutstanding > 0.0) Color(0xFFFCA5A5) else Color(0xFFA7F3D0),
                                fontSize = 9.sp,
                                lineHeight = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = IfcaDashboardAggregator.formatRupiah(bu.cashOutstanding, concise = true),
                                color = Color.White,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Tap to view projects",
                        color = Color(0xFFCCFBF1),
                        fontSize = 10.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// =====================================================================
// STEP 2: PROJECT LIST (Cards only, no header/BU summary/Detail button)
// =====================================================================

@Composable
private fun DetailStepProjectList(
    entityName: String,
    projects: List<ProjectDetailOption>,
    isLoadingData: Boolean,
    offlineBanner: @Composable (() -> Unit)?,
    onSelectProject: (projectNo: String?, projectName: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (offlineBanner != null) {
            item { offlineBanner() }
        }

        if (isLoadingData) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = TanriseColors.TealDark,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Loading project data for $entityName...",
                            color = TanriseColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (projects.isEmpty() && !isLoadingData) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 20.dp
                ) {
                    Text(
                        text = "No projects available for the active filter.",
                        color = TanriseColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        } else {
            itemsIndexed(
                items = projects,
                key = { idx, proj -> "detail-proj-$idx-${proj.entityCd}-${proj.projectNo}" }
            ) { _, proj ->
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    DetailProjectOptionCard(
                        project = proj,
                        onClick = { onSelectProject(proj.projectNo, proj.projectName) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailProjectOptionCard(
    project: ProjectDetailOption,
    onClick: () -> Unit
) {
    val photoRes = remember(project.projectNo, project.projectName, project.entityCd) {
        resolveProjectPhotoRes(
            projectNo = project.projectNo,
            projectName = project.projectName,
            entityCd = project.entityCd
        )
    }

    val unitWord = if (project.unitCount == 1) "Unit" else "Units"
    val subtitleParts = buildList {
        if (project.hasLoadedData) {
            add("${project.unitCount} $unitWord Sold")
        }
        if (project.stockCount != null) {
            add("Stock ${project.stockCount}")
        }
    }
    val subtitleText = if (subtitleParts.isNotEmpty()) {
        subtitleParts.joinToString(" - ")
    } else {
        "Tap to view details"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
        shadowElevation = 8.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(244.dp)
                .background(
                    Brush.linearGradient(
                        listOf(TanriseColors.TealDeepest, project.accentColor)
                    )
                )
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = project.projectName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.58f to Color(0x0D031715),
                            0.78f to Color(0xA6031715),
                            1.0f to Color(0xEC02110F)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BuLogoBadge(
                        entityCd = project.entityCd,
                        displayName = project.projectName,
                        sizeDp = 30,
                        logoHint = project.projectName
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = project.projectName,
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleText,
                            color = Color(0xFFD1FAE5),
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sales",
                            color = Color(0xFFBFDBFE),
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.scheduled, concise = true),
                            color = Color.White,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cash In",
                            color = Color(0xFFA7F3D0),
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.cashRealized, concise = true),
                            color = Color.White,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Outstanding",
                            color = if (project.cashOutstanding > 0.0) Color(0xFFFCA5A5) else Color(0xFFA7F3D0),
                            fontSize = 9.sp,
                            lineHeight = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.cashOutstanding, concise = true),
                            color = Color.White,
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
// STEP 3: PROJECT DETAIL (Concise: Units & Stock, Finance, KPR Banks, Cluster)
// =====================================================================

@Composable
private fun DetailStepProjectAnalytics(
    metrics: ProjectDeepDetailMetrics,
    filterState: IfcaFilterState,
    isLoading: Boolean,
    isLoadingPages: Boolean,
    loadedPages: Int,
    totalPages: Int,
    offlineBanner: @Composable (() -> Unit)?
) {
    val photoRes = remember(metrics.projectNo, metrics.projectName, metrics.entityCd) {
        if (metrics.projectNo != null) {
            resolveProjectPhotoRes(
                projectNo = metrics.projectNo,
                projectName = metrics.projectName,
                entityCd = metrics.entityCd
            )
        } else {
            resolveBuPhotoRes(
                entityCd = metrics.entityCd,
                displayName = metrics.entityName,
                photoHint = metrics.projectName
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (offlineBanner != null) {
            item { offlineBanner() }
        }

        if (isLoading || isLoadingPages) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 18.dp,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(
                            color = TanriseColors.TealDark,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isLoadingPages) {
                                "Loading details ($loadedPages/$totalPages)..."
                            } else {
                                "Loading project details..."
                            },
                            color = TanriseColors.TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // HERO PROJECT CARD
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, TanriseColors.GoldAccent.copy(alpha = 0.55f)),
                shadowElevation = 8.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(146.dp)
                        .background(
                            Brush.linearGradient(
                                listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                            )
                        )
                ) {
                    if (photoRes != null) {
                        Image(
                            painter = painterResource(id = photoRes),
                            contentDescription = metrics.projectName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x33000000),
                                        Color(0x88042F2A),
                                        Color(0xEE042F2A)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DetailHeroBadge(
                            text = filterState.year?.let { "Year $it" } ?: "All Years"
                        )
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (metrics.projectNo != null) {
                            BuLogoBadge(
                                entityCd = metrics.entityCd,
                                displayName = metrics.projectName,
                                sizeDp = 42,
                                logoHint = metrics.entityName
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = metrics.entityName,
                                color = TanriseColors.GoldSoft,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = metrics.projectName,
                                color = Color.White,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${metrics.unitCount} units sold • ${metrics.customerCount} buyers",
                                color = Color(0xFFCCFBF1),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // CARD 1 (TOP): UNITS SOLD & STOCK
        item {
            DetailInventoryTopCard(metrics = metrics)
        }

        // CARD 2: FINANCIAL BREAKDOWN
        item {
            DetailFinanceBreakdownCard(metrics = metrics)
        }

        // CARD 3: KPR FINANCING & BANK LIST
        if (metrics.kprTermsCount > 0 || metrics.bankBreakdown.isNotEmpty()) {
            item {
                DetailKprFinancingCard(metrics = metrics)
            }
        }

        // CARD 4: CLUSTER BREAKDOWN
        if (metrics.clusterMetrics.isNotEmpty()) {
            item {
                DetailClusterBreakdownCard(clusters = metrics.clusterMetrics)
            }
        }
    }
}

@Composable
private fun DetailInventoryTopCard(metrics: ProjectDeepDetailMetrics) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        GlassSurfaceCard(
            modifier = Modifier.weight(1f),
            cornerRadius = 20.dp,
            containerColor = Color(0xFFECFDF5),
            borderColor = Color(0xFFD1FAE5),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFFD1FAE5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "UNITS SOLD",
                    color = TanriseColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${metrics.unitCount} units",
                color = Color(0xFF0F766E),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${metrics.customerCount} buyers",
                color = TanriseColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        GlassSurfaceCard(
            modifier = Modifier.weight(1f),
            cornerRadius = 20.dp,
            containerColor = Color(0xFFECFDF5),
            borderColor = Color(0xFFD1FAE5),
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xFFD1FAE5)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "STOCK",
                    color = TanriseColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = metrics.stockCount?.let { "$it units" } ?: "—",
                color = Color(0xFF0F766E),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (metrics.stockCount != null) "Available" else "No data",
                color = TanriseColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DetailFinanceBreakdownCard(metrics: ProjectDeepDetailMetrics) {
    val cashRatio = if (metrics.sales > 0.0) (metrics.cashIn / metrics.sales).toFloat().coerceIn(0f, 1f) else 0f

    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.Default.AccountBalanceWallet,
            iconBg = TanriseColors.SalesBlueBg,
            iconTint = TanriseColors.SalesBlueDark,
            title = "Financial Breakdown"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF3FAF8))
                .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(16.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Sales", color = TanriseColors.TextMuted, fontSize = 10.sp)
                Text(
                    text = IfcaDashboardAggregator.formatRupiah(metrics.sales, concise = true),
                    color = TanriseColors.SalesBlueDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Cash In", color = TanriseColors.TextMuted, fontSize = 10.sp)
                Text(
                    text = IfcaDashboardAggregator.formatRupiah(metrics.cashIn, concise = true),
                    color = TanriseColors.CashInGreenDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(text = "Outstanding", color = TanriseColors.TextMuted, fontSize = 10.sp)
                Text(
                    text = IfcaDashboardAggregator.formatRupiah(metrics.belumTerbayar, concise = true),
                    color = if (metrics.belumTerbayar > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ReportStripedProgressTrack(
            ratio = cashRatio,
            fillColor = TanriseColors.CashInGreen,
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            DetailKeyValueRow(
                label = "Total Sales",
                value = IfcaDashboardAggregator.formatRupiah(metrics.sales, concise = false),
                valueColor = TanriseColors.SalesBlueDark
            )
            DetailKeyValueRow(
                label = "Cash In",
                value = IfcaDashboardAggregator.formatRupiah(metrics.cashIn, concise = false),
                valueColor = TanriseColors.CashInGreenDark
            )
            DetailKeyValueRow(
                label = "Unpaid Invoices",
                value = IfcaDashboardAggregator.formatRupiah(metrics.belumBayarTagihan, concise = false),
                valueColor = if (metrics.belumBayarTagihan > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
            )
            DetailKeyValueRow(
                label = "Pending Bank / Clearing",
                value = IfcaDashboardAggregator.formatRupiah(metrics.menungguCair, concise = false),
                valueColor = if (metrics.menungguCair > 0.0) TanriseColors.Danger else TanriseColors.TextSecondary
            )
        }
    }
}

@Composable
private fun DetailKprFinancingCard(metrics: ProjectDeepDetailMetrics) {
    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.Default.AccountBalance,
            iconBg = Color(0xFFEDE9FE),
            iconTint = Color(0xFF7C3AED),
            title = "KPR Bank"
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            DetailKeyValueRow(
                label = "Total Mortgage Financing",
                value = IfcaDashboardAggregator.formatRupiah(metrics.kprTotalAmount, concise = false),
                valueColor = TanriseColors.SalesBlueDark
            )
            DetailKeyValueRow(
                label = "Disbursed",
                value = IfcaDashboardAggregator.formatRupiah(metrics.kprCashRealized, concise = false),
                valueColor = TanriseColors.CashInGreenDark
            )
            DetailKeyValueRow(
                label = "Pending Bank Disbursement",
                value = IfcaDashboardAggregator.formatRupiah(metrics.kprWaitingAmount, concise = false),
                valueColor = if (metrics.kprWaitingAmount > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
            )
        }

        if (metrics.bankBreakdown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                metrics.bankBreakdown.forEach { bank ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FCFB))
                            .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = bank.bankCode,
                                color = TanriseColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "${IfcaDashboardAggregator.formatRupiah(bank.cashRealized, concise = true)} / ${IfcaDashboardAggregator.formatRupiah(bank.totalAmount, concise = true)}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = if (bank.waitingAmount > 0.0) {
                                "Outstanding ${IfcaDashboardAggregator.formatRupiah(bank.waitingAmount, concise = true)}"
                            } else {
                                "Paid"
                            },
                            color = if (bank.waitingAmount > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailClusterBreakdownCard(clusters: List<ClusterDetailMetric>) {
    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.Default.Layers,
            iconBg = TanriseColors.TealTint,
            iconTint = TanriseColors.TealDark,
            title = "By Cluster (${clusters.size})"
        )

        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            clusters.forEach { cluster ->
                val ratio = if (cluster.sales > 0.0) (cluster.cashIn / cluster.sales).toFloat().coerceIn(0f, 1f) else 0f

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FCFB),
                    border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cluster.clusterName,
                                color = TanriseColors.TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${cluster.unitCount} units",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ReportStripedProgressTrack(
                            ratio = ratio,
                            fillColor = TanriseColors.CashInGreen,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sales: ${IfcaDashboardAggregator.formatRupiah(cluster.sales, concise = true)}",
                                color = TanriseColors.SalesBlueDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cash In: ${IfcaDashboardAggregator.formatRupiah(cluster.cashIn, concise = true)}",
                                color = TanriseColors.CashInGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Outstanding: ${IfcaDashboardAggregator.formatRupiah(cluster.belumTerbayar, concise = true)}",
                                color = if (cluster.belumTerbayar > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// SHARED SMALL UI HELPERS FOR DETAIL TAB
// =====================================================================

@Composable
private fun DetailSectionHeader(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String = ""
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TanriseColors.TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun DetailKeyValueRow(
    label: String,
    value: String,
    valueColor: Color = TanriseColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TanriseColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun DetailHeroBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(Color(0x99042F2A))
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(9.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// =====================================================================
// PREVIEWS FOR ALL 3 DETAIL STEPS
// =====================================================================

private fun previewDetailSampleState(): IfcaDashboardUiState {
    val base = previewSampleUiState(withEntity = false)
    val sampleDebtors = listOf(
        SalesDebtorDto(
            entityCd = "0033",
            entityName = "PT Taman Dayu",
            projectNo = "0033010",
            projectName = "The Taman Dayu",
            clusterName = "Cluster Meranti",
            lotNo = "A-01",
            debtorAcct = "D001",
            customerName = "Sample 1",
            totalTerms = 3,
            totalScheduled = 1_500_000_000.0,
            totalRealized = 1_500_000_000.0,
            totalOutstanding = 0.0,
            totalCashRealized = 1_500_000_000.0,
            totalCashOutstanding = 0.0,
            collectionRate = 100.0,
            cashCollectionRate = 100.0,
            overallStatus = "lunas",
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    category = "Booking Fee",
                    dueDate = "2026-01-10",
                    totalAmt = 50_000_000.0,
                    allocationAmt = 50_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 50_000_000.0,
                    cashBalAmt = 0.0,
                    status = "lunas"
                ),
                SalesScheduleDto(
                    seqNo = 2,
                    category = "DP",
                    dueDate = "2026-02-10",
                    totalAmt = 250_000_000.0,
                    allocationAmt = 250_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 250_000_000.0,
                    cashBalAmt = 0.0,
                    status = "lunas"
                ),
                SalesScheduleDto(
                    seqNo = 3,
                    category = "KPR",
                    dueDate = "2026-03-15",
                    totalAmt = 1_200_000_000.0,
                    allocationAmt = 1_200_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 1_200_000_000.0,
                    cashBalAmt = 0.0,
                    bankLoanFlag = "Y",
                    financierCd = "BCA",
                    status = "lunas"
                )
            )
        ),
        SalesDebtorDto(
            entityCd = "0033",
            entityName = "PT Taman Dayu",
            projectNo = "0033010",
            projectName = "The Taman Dayu",
            clusterName = "Cluster Pine Hill",
            lotNo = "B-12",
            debtorAcct = "D002",
            customerName = "Sample 2",
            totalTerms = 3,
            totalScheduled = 2_000_000_000.0,
            totalRealized = 1_200_000_000.0,
            totalOutstanding = 800_000_000.0,
            totalCashRealized = 900_000_000.0,
            totalCashOutstanding = 1_100_000_000.0,
            collectionRate = 60.0,
            cashCollectionRate = 45.0,
            overallStatus = "sebagian",
            schedules = listOf(
                SalesScheduleDto(
                    seqNo = 1,
                    category = "DP",
                    dueDate = "2026-02-01",
                    totalAmt = 400_000_000.0,
                    allocationAmt = 400_000_000.0,
                    balAmt = 0.0,
                    cashRealizedAmt = 400_000_000.0,
                    cashBalAmt = 0.0,
                    status = "lunas"
                ),
                SalesScheduleDto(
                    seqNo = 2,
                    category = "KPR",
                    dueDate = "2026-05-01",
                    totalAmt = 1_000_000_000.0,
                    allocationAmt = 800_000_000.0,
                    balAmt = 200_000_000.0,
                    cashRealizedAmt = 500_000_000.0,
                    cashBalAmt = 500_000_000.0,
                    bankLoanFlag = "Y",
                    financierCd = "MANDIRI",
                    status = "sebagian"
                ),
                SalesScheduleDto(
                    seqNo = 3,
                    category = "Installment",
                    dueDate = "2026-08-01",
                    totalAmt = 600_000_000.0,
                    allocationAmt = 0.0,
                    balAmt = 600_000_000.0,
                    cashRealizedAmt = 0.0,
                    cashBalAmt = 600_000_000.0,
                    status = "belum_bayar"
                )
            )
        )
    )
    return base.copy(
        debtors = sampleDebtors,
        projectAnalytics = base.projectAnalytics.map {
            if (it.projectNo == "0033010") it.copy(stockCount = 42) else it.copy(stockCount = 18)
        }
    )
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun PreviewDetailStep1BuList() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveDetailTab(
                state = previewDetailSampleState(),
                currentStep = DetailDrillStep.SELECT_BU,
                selectedEntityCd = null,
                selectedEntityName = null,
                selectedProjectNo = null,
                selectedProjectName = null,
                onSelectBu = { _, _ -> },
                onSelectProject = { _, _ -> },
                onBackToBuList = {},
                onBackToProjectList = {},
                onRefreshClick = {},
                onYearClick = {},
                onMonthClick = {},
                onStatusClick = {},
                onCategoryClick = {},
                onResetClick = {}
            )
            ExecutiveBottomGlassDock(
                selectedTab = ExecutiveTab.DETAIL,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun PreviewDetailStep2ProjectList() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveDetailTab(
                state = previewDetailSampleState(),
                currentStep = DetailDrillStep.SELECT_PROJECT,
                selectedEntityCd = "0033",
                selectedEntityName = "PT Taman Dayu",
                selectedProjectNo = null,
                selectedProjectName = null,
                onSelectBu = { _, _ -> },
                onSelectProject = { _, _ -> },
                onBackToBuList = {},
                onBackToProjectList = {},
                onRefreshClick = {},
                onYearClick = {},
                onMonthClick = {},
                onStatusClick = {},
                onCategoryClick = {},
                onResetClick = {}
            )
            ExecutiveBottomGlassDock(
                selectedTab = ExecutiveTab.DETAIL,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1550)
@Composable
private fun PreviewDetailStep3Analytics() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveDetailTab(
                state = previewDetailSampleState(),
                currentStep = DetailDrillStep.PROJECT_DETAIL,
                selectedEntityCd = "0033",
                selectedEntityName = "PT Taman Dayu",
                selectedProjectNo = "0033010",
                selectedProjectName = "The Taman Dayu",
                onSelectBu = { _, _ -> },
                onSelectProject = { _, _ -> },
                onBackToBuList = {},
                onBackToProjectList = {},
                onRefreshClick = {},
                onYearClick = {},
                onMonthClick = {},
                onStatusClick = {},
                onCategoryClick = {},
                onResetClick = {}
            )
        }
    }
}
