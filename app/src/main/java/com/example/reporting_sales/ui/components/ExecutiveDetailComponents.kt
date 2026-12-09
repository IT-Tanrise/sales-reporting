package com.example.reporting_sales.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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

    return optionsMap.values.sortedWith(
        compareByDescending<BuDetailOption> { it.hasLoadedData }
            .thenByDescending { it.scheduled }
            .thenBy { it.entityName }
    )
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
    val cashIn = if (projectDebtors.isNotEmpty()) {
        projectDebtors.sumOf { it.totalCashRealized }
    } else {
        matchingAnalytics.sumOf { it.cashRealized }
    }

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
                ?: sched.realizations?.kprTranches?.firstOrNull()?.bankCd?.trim()?.takeIf { it.isNotBlank() }
                ?: "Bank / KPR"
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
            val cCash = list.sumOf { it.totalCashRealized }
            ClusterDetailMetric(
                clusterName = cluster,
                unitCount = list.size,
                sales = cSales,
                cashIn = cCash,
                belumTerbayar = (cSales - cCash).coerceAtLeast(0.0)
            )
        }
        .sortedByDescending { it.sales }

    val monthlyActivity = IfcaDashboardAggregator.buildMonthlyTrend(projectDebtors)
        .filter { it.scheduledMillions > 0.0 || it.cashRealizedMillions > 0.0 || it.termCount > 0 }

    val sortedDebtors = projectDebtors.sortedWith(
        compareByDescending<SalesDebtorDto> { (it.totalScheduled - it.totalCashRealized).coerceAtLeast(0.0) }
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

@OptIn(ExperimentalMaterial3Api::class)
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
        selectedEntityName?.takeIf { it.isNotBlank() }
            ?: buOptions.firstOrNull { it.entityCd.equals(selectedEntityCd, ignoreCase = true) }?.entityName
            ?: "Business Unit"
    }

    val projectOptions = remember(state, selectedEntityCd) {
        if (selectedEntityCd.isNullOrBlank()) {
            emptyList()
        } else {
            buildProjectDetailOptions(state, selectedEntityCd)
        }
    }

    val headerSubtitle = when (currentStep) {
        DetailDrillStep.SELECT_BU -> "Detail • Pilih BU (${buOptions.size})"
        DetailDrillStep.SELECT_PROJECT -> "$activeBuName • Pilih Proyek (${projectOptions.size})"
        DetailDrillStep.PROJECT_DETAIL -> "${selectedProjectName ?: activeBuName} • Rincian Lengkap"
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
                                    text = "Cari nama BU / PT atau proyek...",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Cari",
                                    tint = TanriseColors.TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            trailingIcon = {
                                if (buSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { buSearchQuery = "" }) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Hapus",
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
                    showCategoryFilter = true,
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
                    val buOption = buOptions.firstOrNull {
                        it.entityCd.equals(selectedEntityCd, ignoreCase = true)
                    }
                    DetailStepProjectList(
                        entityCd = selectedEntityCd.orEmpty(),
                        entityName = activeBuName,
                        buSummary = buOption,
                        projects = projectOptions,
                        isLoadingData = state.isLoading || state.isRefreshing,
                        offlineBanner = offlineBanner,
                        onBackToBu = onBackToBuList,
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
                        offlineBanner = offlineBanner,
                        onBackToProjects = onBackToProjectList,
                        onBackToBu = onBackToBuList
                    )
                }
            }
        }
    }
}

// =====================================================================
// STEP 1: LIST FILTER BU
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

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Pilih Business Unit (BU)",
                    color = TanriseColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Ketuk BU untuk melihat pilihan proyek & rincian lengkap",
                    color = TanriseColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        if (buOptions.isEmpty()) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 20.dp
                ) {
                    Text(
                        text = "BU / PT tidak ditemukan untuk kata kunci tersebut.",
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

@Composable
private fun DetailBuCard(
    bu: BuDetailOption,
    onClick: () -> Unit
) {
    val photoRes = remember(bu.entityCd, bu.entityName, bu.logoHint) {
        resolveBuPhotoRes(
            entityCd = bu.entityCd,
            displayName = bu.entityName,
            photoHint = bu.logoHint
        )
    }
    val cashRate = if (bu.scheduled > 0.0) (bu.cashRealized / bu.scheduled) * 100.0 else 0.0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder),
        shadowElevation = 5.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(116.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                        )
                    )
            ) {
                if (photoRes != null) {
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = bu.entityName,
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
                                    Color(0x22000000),
                                    Color(0x66042F2A),
                                    Color(0xDC042F2A)
                                )
                            )
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x99042F2A))
                        .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (bu.hasLoadedData && bu.unitCount > 0) {
                            "${bu.projectCount} Proyek • ${bu.unitCount} Unit"
                        } else {
                            "${bu.projectCount} Proyek"
                        },
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xCCFFFFFF))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Pilih Proyek",
                            color = TanriseColors.TealDeepest,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TanriseColors.TealDeepest,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BuLogoBadge(
                        entityCd = bu.entityCd,
                        displayName = bu.entityName,
                        sizeDp = 40,
                        logoHint = bu.logoHint
                    )
                    Text(
                        text = bu.entityName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (bu.hasLoadedData) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF6FAF9))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sales",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(bu.scheduled, concise = true),
                            color = TanriseColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cash In (${IfcaDashboardAggregator.formatPercent(cashRate)})",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(bu.cashRealized, concise = true),
                            color = TanriseColors.TealDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Belum Terbayar",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(bu.cashOutstanding, concise = true),
                            color = if (bu.cashOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF6FAF9))
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ketuk untuk memuat daftar proyek & rincian lengkap",
                        color = TanriseColors.TealDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = TanriseColors.TealDark,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// =====================================================================
// STEP 2: OPSI PILIH PROYEK
// =====================================================================

@Composable
private fun DetailStepProjectList(
    entityCd: String,
    entityName: String,
    buSummary: BuDetailOption?,
    projects: List<ProjectDetailOption>,
    isLoadingData: Boolean,
    offlineBanner: @Composable (() -> Unit)?,
    onBackToBu: () -> Unit,
    onSelectProject: (projectNo: String?, projectName: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (offlineBanner != null) {
            item { offlineBanner() }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DetailBackChip(
                    label = "Daftar BU",
                    onClick = onBackToBu
                )
                Text(
                    text = "Langkah 2 dari 3 • Pilih Proyek",
                    color = TanriseColors.TealPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            GlassSurfaceCard(
                modifier = Modifier.padding(horizontal = 18.dp),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BuLogoBadge(
                        entityCd = entityCd,
                        displayName = entityName,
                        sizeDp = 42,
                        logoHint = projects.firstOrNull()?.projectName.orEmpty()
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BUSINESS UNIT DIPILIH",
                            color = TanriseColors.TealPrimary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = entityName,
                            color = TanriseColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (buSummary != null && buSummary.hasLoadedData) {
                            Text(
                                text = "Sales ${IfcaDashboardAggregator.formatRupiah(buSummary.scheduled, concise = true)} • Belum terbayar ${IfcaDashboardAggregator.formatRupiah(buSummary.cashOutstanding, concise = true)}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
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
                            text = "Memuat data proyek $entityName...",
                            color = TanriseColors.TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (projects.size > 1) {
            item {
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectProject(null, "Semua Proyek • $entityName") },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, TanriseColors.GoldAccent.copy(alpha = 0.6f)),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                                    )
                                )
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(Color(0x28FDE68A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Domain,
                                    contentDescription = null,
                                    tint = TanriseColors.GoldSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Gabungan Semua Proyek (${projects.size})",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Lihat rincian lengkap gabungan seluruh proyek di $entityName",
                                    color = Color(0xFFCCFBF1),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = TanriseColors.GoldSoft,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Pilih Proyek (${projects.size})",
                color = TanriseColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        if (projects.isEmpty() && !isLoadingData) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 20.dp
                ) {
                    Text(
                        text = "Belum ada proyek yang tersedia untuk filter aktif.",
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
    val progressRatio = (project.cashCollectionRate / 100.0).toFloat().coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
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
                                listOf(
                                    Color(0x1E000000),
                                    Color(0x55042F2A),
                                    Color(0xD9042F2A)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (project.hasLoadedData) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x99042F2A))
                                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "${project.unitCount} unit terjual",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (project.stockCount != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x990F766E))
                                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Stok ${project.stockCount}",
                                color = Color(0xFFCCFBF1),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = project.projectName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = Color.White.copy(alpha = 0.92f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Detail",
                                color = TanriseColors.TealDeepest,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = TanriseColors.TealDeepest,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF6FAF9))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Sales", color = TanriseColors.TextMuted, fontSize = 10.sp)
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.scheduled, concise = true),
                            color = TanriseColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cash In (${IfcaDashboardAggregator.formatPercent(project.cashCollectionRate)})",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.cashRealized, concise = true),
                            color = TanriseColors.TealDark,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(text = "Belum Terbayar", color = TanriseColors.TextMuted, fontSize = 10.sp)
                        Text(
                            text = IfcaDashboardAggregator.formatRupiah(project.cashOutstanding, concise = true),
                            color = if (project.cashOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                ReportStripedProgressTrack(
                    ratio = progressRatio,
                    fillColor = TanriseColors.TealPrimary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                )
            }
        }
    }
}

// =====================================================================
// STEP 3: DETAIL SPESIFIK PROYEK (Unit & Stok di Atas, Rincian Keuangan,
//         Rincian Termin + Per Bulan, dan Dropdown Per Pembeli -> Per Termin)
// =====================================================================

@Composable
private fun DetailStepProjectAnalytics(
    metrics: ProjectDeepDetailMetrics,
    filterState: IfcaFilterState,
    isLoading: Boolean,
    isLoadingPages: Boolean,
    loadedPages: Int,
    totalPages: Int,
    offlineBanner: @Composable (() -> Unit)?,
    onBackToProjects: () -> Unit,
    onBackToBu: () -> Unit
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

    var buyerSearchQuery by remember(metrics.entityCd, metrics.projectNo) { mutableStateOf("") }
    var buyerStatusFilter by remember(metrics.entityCd, metrics.projectNo) { mutableStateOf<String?>(null) }
    var showAllBuyers by remember(metrics.entityCd, metrics.projectNo) { mutableStateOf(false) }

    val filteredBuyers = remember(metrics.debtors, buyerSearchQuery, buyerStatusFilter) {
        val q = buyerSearchQuery.trim().lowercase(Locale.US)
        metrics.debtors.filter { debtor ->
            val statusMatches = buyerStatusFilter == null ||
                debtor.overallStatus.equals(buyerStatusFilter, ignoreCase = true)
            val queryMatches = q.isBlank() ||
                debtor.customerName.lowercase(Locale.US).contains(q) ||
                debtor.lotNo.lowercase(Locale.US).contains(q) ||
                debtor.debtorAcct.lowercase(Locale.US).contains(q) ||
                (debtor.clusterName?.lowercase(Locale.US)?.contains(q) == true)
            statusMatches && queryMatches
        }
    }

    val displayedBuyers = remember(filteredBuyers, showAllBuyers, buyerSearchQuery) {
        if (showAllBuyers || buyerSearchQuery.isNotBlank() || filteredBuyers.size <= 15) {
            filteredBuyers
        } else {
            filteredBuyers.take(15)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (offlineBanner != null) {
            item { offlineBanner() }
        }

        // Navigation Breadcrumb Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DetailBackChip(
                    label = "Pilih Proyek",
                    onClick = onBackToProjects
                )
                DetailSecondaryChip(
                    label = "Ganti BU",
                    onClick = onBackToBu
                )
            }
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
                                "Menarik rincian termin lengkap ($loadedPages/$totalPages)..."
                            } else {
                                "Memuat detail proyek..."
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
                            text = filterState.year?.let { "Tahun $it" } ?: "Semua Tahun"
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
                        BuLogoBadge(
                            entityCd = metrics.entityCd,
                            displayName = metrics.entityName,
                            sizeDp = 44,
                            logoHint = metrics.projectName
                        )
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
                                text = "${metrics.unitCount} unit terjual • ${metrics.customerCount} pembeli • ${metrics.totalTerms} termin",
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

        // CARD 1 (DI ATAS): UNIT TERJUAL & SISA STOK
        item {
            DetailInventoryTopCard(metrics = metrics)
        }

        // CARD 2: RINCIAN KEUANGAN & POSISI DANA
        item {
            DetailFinanceBreakdownCard(metrics = metrics)
        }

        // CARD 3: RINCIAN TERMIN, JATUH TEMPO & PER BULAN
        item {
            DetailTerminBreakdownCard(metrics = metrics)
        }

        // CARD 4: PENCAIRAN BANK / KPR
        if (metrics.kprTermsCount > 0) {
            item {
                DetailKprFinancingCard(metrics = metrics)
            }
        }

        // CARD 5: RINCIAN PER CLUSTER
        if (metrics.clusterMetrics.isNotEmpty()) {
            item {
                DetailClusterBreakdownCard(clusters = metrics.clusterMetrics)
            }
        }

        // CARD 6: RINCIAN TERMIN PER PEMBELI / UNIT (NESTED DROPDOWN)
        item {
            DetailBuyerTerminHeaderCard(
                totalBuyers = metrics.debtors.size,
                filteredCount = filteredBuyers.size,
                debtors = metrics.debtors,
                searchQuery = buyerSearchQuery,
                onSearchQueryChange = {
                    buyerSearchQuery = it
                    showAllBuyers = false
                },
                selectedStatus = buyerStatusFilter,
                onSelectStatus = { nextStatus ->
                    buyerStatusFilter = if (buyerStatusFilter == nextStatus) null else nextStatus
                    showAllBuyers = false
                }
            )
        }

        if (displayedBuyers.isEmpty()) {
            item {
                GlassSurfaceCard(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    cornerRadius = 20.dp
                ) {
                    Text(
                        text = if (buyerSearchQuery.isNotBlank() || buyerStatusFilter != null) {
                            "Tidak ada pembeli / unit yang cocok dengan pencarian atau status tersebut."
                        } else {
                            "Belum ada data pembeli pada proyek ini untuk filter aktif."
                        },
                        color = TanriseColors.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    )
                }
            }
        } else {
            itemsIndexed(
                items = displayedBuyers,
                key = { idx, d -> "detail-buyer-$idx-${d.entityCd}-${d.projectNo}-${d.debtorAcct}-${d.lotNo}" }
            ) { _, debtor ->
                Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                    DetailBuyerTerminDropdownCard(
                        debtor = debtor,
                        todayYmd = metrics.todayYmd
                    )
                }
            }

            if (filteredBuyers.size > 15 && buyerSearchQuery.isBlank()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        OutlinedButton(
                            onClick = { showAllBuyers = !showAllBuyers },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, TanriseColors.TealPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.White.copy(alpha = 0.94f),
                                contentColor = TanriseColors.TealDark
                            )
                        ) {
                            Text(
                                text = if (showAllBuyers) {
                                    "Tampilkan 15 Teratas"
                                } else {
                                    "Tampilkan Semua (${filteredBuyers.size} pembeli)"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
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
                        .background(TanriseColors.TealTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = TanriseColors.TealDark,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "UNIT TERJUAL",
                    color = TanriseColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${metrics.unitCount} unit",
                color = TanriseColors.TealDeepest,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${metrics.customerCount} pembeli • ${metrics.totalTerms} termin",
                color = TanriseColors.TextMuted,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        GlassSurfaceCard(
            modifier = Modifier.weight(1f),
            cornerRadius = 20.dp,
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
                        .background(TanriseColors.AmberBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = TanriseColors.Amber,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "STOK",
                    color = TanriseColors.TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = metrics.stockCount?.let { "$it unit" } ?: "—",
                color = TanriseColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = metrics.absorptionRate?.let {
                    "Serapan ${IfcaDashboardAggregator.formatPercent(it)}"
                } ?: if (metrics.stockCount != null) {
                    "Unit siap jual"
                } else {
                    "Menunggu data stok"
                },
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
            iconBg = TanriseColors.TealTint,
            iconTint = TanriseColors.TealDark,
            title = "Rincian Keuangan & Posisi Dana",
            subtitle = "Perbandingan Sales, Cash In, dan dana yang belum masuk"
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Main 3-Number Grid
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
                    color = TanriseColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Cash In", color = TanriseColors.TextMuted, fontSize = 10.sp)
                Text(
                    text = IfcaDashboardAggregator.formatRupiah(metrics.cashIn, concise = true),
                    color = TanriseColors.TealDark,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.End
            ) {
                Text(text = "Belum Terbayar", color = TanriseColors.TextMuted, fontSize = 10.sp)
                Text(
                    text = IfcaDashboardAggregator.formatRupiah(metrics.belumTerbayar, concise = true),
                    color = if (metrics.belumTerbayar > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ReportStripedProgressTrack(
            ratio = cashRatio,
            fillColor = TanriseColors.TealPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cash In ${IfcaDashboardAggregator.formatPercent(metrics.cashInRate)}",
                color = TanriseColors.TealDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Belum masuk ${IfcaDashboardAggregator.formatPercent(metrics.belumMasukRate)}",
                color = if (metrics.belumTerbayar > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            DetailKeyValueRow(
                label = "Total Sales (Nominal Penuh)",
                value = IfcaDashboardAggregator.formatRupiah(metrics.sales, concise = false)
            )
            DetailKeyValueRow(
                label = "Cash In Cair di Bank (${IfcaDashboardAggregator.formatPercent(metrics.cashInRate)})",
                value = IfcaDashboardAggregator.formatRupiah(metrics.cashIn, concise = false),
                valueColor = TanriseColors.TealDark
            )
            DetailKeyValueRow(
                label = "Tagihan Belum Dibayar Pembeli",
                value = IfcaDashboardAggregator.formatRupiah(metrics.belumBayarTagihan, concise = false),
                valueColor = if (metrics.belumBayarTagihan > 0.0) TanriseColors.Danger else TanriseColors.Positive
            )
            DetailKeyValueRow(
                label = "Menunggu Cair (Bank / KPR / Kliring)",
                value = IfcaDashboardAggregator.formatRupiah(metrics.menungguCair, concise = false),
                valueColor = if (metrics.menungguCair > 0.0) TanriseColors.Amber else TanriseColors.TextSecondary
            )
            if (metrics.unitCount > 0) {
                DetailKeyValueRow(
                    label = "Rata-rata Nilai Sales / Unit",
                    value = IfcaDashboardAggregator.formatRupiah(metrics.avgPerUnit, concise = true)
                )
            }
        }
    }
}

@Composable
private fun DetailTerminBreakdownCard(metrics: ProjectDeepDetailMetrics) {
    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.AutoMirrored.Filled.ReceiptLong,
            iconBg = TanriseColors.AmberBg,
            iconTint = TanriseColors.Amber,
            title = "Rincian Termin & Jatuh Tempo",
            subtitle = "Ringkasan status termin, tunggakan, dan sebaran per bulan"
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (!metrics.hasScheduleDetails) {
            Text(
                text = "Total ${metrics.totalTerms} termin terjadwal pada proyek ini. Rincian jadwal per termin belum tersedia pada ringkasan saat ini.",
                color = TanriseColors.TextSecondary,
                fontSize = 12.sp
            )
            return@GlassSurfaceCard
        }

        // 3 Highlight Tiles for Termin Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DetailTerminMiniTile(
                title = "Termin Lunas",
                count = metrics.paidTermsCount,
                amount = metrics.paidTermsAmount,
                accent = TanriseColors.Positive,
                bg = TanriseColors.PositiveBg,
                modifier = Modifier.weight(1f)
            )
            DetailTerminMiniTile(
                title = "Cicilan",
                count = metrics.partialTermsCount,
                amount = metrics.partialRemainingAmount,
                accent = TanriseColors.Amber,
                bg = TanriseColors.AmberBg,
                modifier = Modifier.weight(1f)
            )
            DetailTerminMiniTile(
                title = "Belum Bayar",
                count = metrics.unpaidTermsCount,
                amount = metrics.unpaidTermsAmount,
                accent = TanriseColors.Danger,
                bg = TanriseColors.DangerBg,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Overdue Warning Box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = if (metrics.overdueTermsCount > 0) TanriseColors.DangerBg.copy(alpha = 0.65f) else TanriseColors.PositiveBg.copy(alpha = 0.6f),
            border = BorderStroke(
                1.dp,
                if (metrics.overdueTermsCount > 0) TanriseColors.Danger.copy(alpha = 0.3f) else TanriseColors.Positive.copy(alpha = 0.3f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (metrics.overdueTermsCount > 0) Icons.Default.EventBusy else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (metrics.overdueTermsCount > 0) TanriseColors.Danger else TanriseColors.Positive,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (metrics.overdueTermsCount > 0) {
                            "${metrics.overdueTermsCount} Termin Lewat Jatuh Tempo"
                        } else {
                            "Tidak Ada Termin Lewat Jatuh Tempo"
                        },
                        color = if (metrics.overdueTermsCount > 0) TanriseColors.Danger else TanriseColors.Positive,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (metrics.overdueTermsCount > 0) {
                            "Total tagihan lewat tempo sebesar ${IfcaDashboardAggregator.formatRupiah(metrics.overdueTermsAmount, concise = false)}"
                        } else {
                            "Semua jadwal termin yang telah jatuh tempo sudah tertagih"
                        },
                        color = TanriseColors.TextPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        if (metrics.monthlyActivity.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = TanriseColors.TealPrimary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Sebaran Termin Per Bulan (${metrics.monthlyActivity.size} bulan aktif)",
                    color = TanriseColors.TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.monthlyActivity.forEachIndexed { idx, pt ->
                    val salesRp = pt.scheduledMillions * 1_000_000.0
                    val cashRp = pt.cashRealizedMillions * 1_000_000.0
                    val diffRp = (salesRp - cashRp).coerceAtLeast(0.0)
                    val ratio = if (salesRp > 0.0) (cashRp / salesRp).toFloat().coerceIn(0f, 1f) else 0f

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${pt.label} (${pt.termCount} termin)",
                                color = TanriseColors.TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (diffRp > 0.0) {
                                    "Kurang ${IfcaDashboardAggregator.formatRupiah(diffRp, concise = true)}"
                                } else {
                                    "Penuh"
                                },
                                color = if (diffRp > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        ReportStripedProgressTrack(
                            ratio = ratio,
                            fillColor = TanriseColors.TealPrimary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Sales ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "Cash In ${IfcaDashboardAggregator.formatRupiah(cashRp, concise = true)}",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (idx < metrics.monthlyActivity.lastIndex) {
                        HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailTerminMiniTile(
    title: String,
    count: Int,
    amount: Double,
    accent: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = "$count termin",
                color = TanriseColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = IfcaDashboardAggregator.formatRupiah(amount, concise = true),
                color = TanriseColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DetailKprFinancingCard(metrics: ProjectDeepDetailMetrics) {
    val kprRate = if (metrics.kprTotalAmount > 0.0) {
        (metrics.kprCashRealized / metrics.kprTotalAmount) * 100.0
    } else {
        0.0
    }

    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.Default.AccountBalance,
            iconBg = Color(0xFFEDE9FE),
            iconTint = Color(0xFF7C3AED),
            title = "Informasi Pencairan KPR / Bank",
            subtitle = "${metrics.kprTermsCount} termin pembiayaan bank"
        )

        Spacer(modifier = Modifier.height(12.dp))

        DetailKeyValueRow(
            label = "Total Nilai Pembiayaan KPR",
            value = IfcaDashboardAggregator.formatRupiah(metrics.kprTotalAmount, concise = true)
        )
        Spacer(modifier = Modifier.height(5.dp))
        DetailKeyValueRow(
            label = "Sudah Cair dari Bank (${IfcaDashboardAggregator.formatPercent(kprRate)})",
            value = IfcaDashboardAggregator.formatRupiah(metrics.kprCashRealized, concise = true),
            valueColor = TanriseColors.TealDark
        )
        Spacer(modifier = Modifier.height(5.dp))
        DetailKeyValueRow(
            label = "Menunggu Pencairan Bank",
            value = IfcaDashboardAggregator.formatRupiah(metrics.kprWaitingAmount, concise = true),
            valueColor = if (metrics.kprWaitingAmount > 0.0) TanriseColors.Amber else TanriseColors.Positive
        )

        if (metrics.bankBreakdown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.65f))
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                metrics.bankBreakdown.forEach { bank ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFF8FCFB))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${bank.bankCode} (${bank.termCount} termin)",
                                color = TanriseColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cair ${IfcaDashboardAggregator.formatRupiah(bank.cashRealized, concise = true)} / ${IfcaDashboardAggregator.formatRupiah(bank.totalAmount, concise = true)}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                        Text(
                            text = if (bank.waitingAmount > 0.0) {
                                "Sisa ${IfcaDashboardAggregator.formatRupiah(bank.waitingAmount, concise = true)}"
                            } else {
                                "Cair penuh"
                            },
                            color = if (bank.waitingAmount > 0.0) TanriseColors.Amber else TanriseColors.Positive,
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
            title = "Rincian Per Cluster / Tipe (${clusters.size})",
            subtitle = "Performa penjualan dan penagihan tiap cluster"
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            clusters.forEach { cluster ->
                val pct = if (cluster.sales > 0.0) (cluster.cashIn / cluster.sales) * 100.0 else 0.0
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
                                text = "${cluster.unitCount} unit • ${IfcaDashboardAggregator.formatPercent(pct)}",
                                color = TanriseColors.TealDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        ReportStripedProgressTrack(
                            ratio = ratio,
                            fillColor = TanriseColors.TealPrimary,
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
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "Cash In: ${IfcaDashboardAggregator.formatRupiah(cluster.cashIn, concise = true)}",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Sisa: ${IfcaDashboardAggregator.formatRupiah(cluster.belumTerbayar, concise = true)}",
                                color = if (cluster.belumTerbayar > 0.0) TanriseColors.Danger else TanriseColors.Positive,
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

@Composable
private fun DetailBuyerTerminHeaderCard(
    totalBuyers: Int,
    filteredCount: Int,
    debtors: List<SalesDebtorDto>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedStatus: String?,
    onSelectStatus: (String?) -> Unit
) {
    val unpaidCount = remember(debtors) {
        debtors.count { it.overallStatus.equals(PaymentStatusType.BELUM_BAYAR.apiValue, ignoreCase = true) }
    }
    val partialCount = remember(debtors) {
        debtors.count { it.overallStatus.equals(PaymentStatusType.SEBAGIAN.apiValue, ignoreCase = true) }
    }
    val paidCount = remember(debtors) {
        debtors.count { it.overallStatus.equals(PaymentStatusType.LUNAS.apiValue, ignoreCase = true) }
    }

    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 22.dp
    ) {
        DetailSectionHeader(
            icon = Icons.Default.Person,
            iconBg = TanriseColors.TealTint,
            iconTint = TanriseColors.TealDark,
            title = "Rincian Termin Per Pembeli ($filteredCount)",
            subtitle = "Ketuk pembeli untuk membuka daftar & detail tiap termin"
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Cari nama pembeli, lot/unit, atau cluster...",
                    color = TanriseColors.TextMuted,
                    fontSize = 12.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Cari pembeli",
                    tint = TanriseColors.TealPrimary,
                    modifier = Modifier.size(17.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Hapus",
                            tint = TanriseColors.TextSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = TanriseColors.TealPrimary,
                unfocusedBorderColor = TanriseColors.SoftMintBorder,
                focusedContainerColor = Color(0xFFF9FCFB),
                unfocusedContainerColor = Color(0xFFF9FCFB),
                focusedTextColor = TanriseColors.TextPrimary,
                unfocusedTextColor = TanriseColors.TextPrimary
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DetailBuyerFilterChip(
                label = "Semua ($totalBuyers)",
                selected = selectedStatus == null,
                onClick = { onSelectStatus(null) }
            )
            DetailBuyerFilterChip(
                label = "Belum Bayar ($unpaidCount)",
                selected = selectedStatus == PaymentStatusType.BELUM_BAYAR.apiValue,
                onClick = { onSelectStatus(PaymentStatusType.BELUM_BAYAR.apiValue) }
            )
            DetailBuyerFilterChip(
                label = "Cicilan ($partialCount)",
                selected = selectedStatus == PaymentStatusType.SEBAGIAN.apiValue,
                onClick = { onSelectStatus(PaymentStatusType.SEBAGIAN.apiValue) }
            )
            DetailBuyerFilterChip(
                label = "Lunas ($paidCount)",
                selected = selectedStatus == PaymentStatusType.LUNAS.apiValue,
                onClick = { onSelectStatus(PaymentStatusType.LUNAS.apiValue) }
            )
        }
    }
}

@Composable
private fun DetailBuyerFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(99.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(99.dp),
        color = if (selected) TanriseColors.TealDark else Color(0xFFF2F7F6),
        border = BorderStroke(
            1.dp,
            if (selected) TanriseColors.TealDark else TanriseColors.SoftMintBorder
        )
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else TanriseColors.TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DetailBuyerTerminDropdownCard(
    debtor: SalesDebtorDto,
    todayYmd: String
) {
    var expanded by remember(debtor.debtorAcct, debtor.lotNo) { mutableStateOf(false) }

    val displayName = debtor.customerName.trim().let {
        if (it.isBlank() || it == "-") "Pembeli (${debtor.debtorAcct})" else it
    }
    val statusType = PaymentStatusType.fromRaw(debtor.overallStatus)
    val salesAmt = debtor.totalScheduled
    val cashInAmt = debtor.totalCashRealized
    val belumTerbayarAmt = (salesAmt - cashInAmt).coerceAtLeast(0.0)
    val cashRate = if (salesAmt > 0.0) (cashInAmt / salesAmt) * 100.0 else 0.0
    val cashRatio = if (salesAmt > 0.0) (cashInAmt / salesAmt).toFloat().coerceIn(0f, 1f) else 0f

    val sortedSchedules = remember(debtor.schedules) {
        debtor.schedules.sortedWith(
            compareBy<SalesScheduleDto> { it.seqNo }
                .thenBy { it.dueDate.orEmpty() }
        )
    }
    val overdueCount = remember(sortedSchedules, todayYmd) {
        sortedSchedules.count { sched ->
            val dueYmd = sched.dueDate?.trim()?.take(10).orEmpty()
            val unpaidCash = (sched.totalAmt - sched.cashRealizedAmt).coerceAtLeast(0.0)
            val hasUnpaid = sched.balAmt > 1.0 || unpaidCash > 1.0
            dueYmd.length == 10 && dueYmd[4] == '-' && dueYmd[7] == '-' && hasUnpaid && dueYmd < todayYmd
        }
    }

    val unitSubtitle = buildString {
        if (debtor.lotNo.isNotBlank()) append("Lot ${debtor.lotNo.trim()}")
        val cluster = debtor.clusterName?.trim().orEmpty()
        if (cluster.isNotBlank() && cluster != "-") {
            if (isNotEmpty()) append(" • ")
            append(cluster)
        }
        val proj = debtor.projectName.trim()
        if (proj.isNotBlank() && isEmpty()) append(proj)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { expanded = !expanded },
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.94f),
        border = BorderStroke(
            1.dp,
            if (expanded) TanriseColors.TealPrimary.copy(alpha = 0.55f) else TanriseColors.SoftMintBorder
        ),
        shadowElevation = if (expanded) 5.dp else 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayName,
                        color = TanriseColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (unitSubtitle.isNotBlank()) {
                        Text(
                            text = unitSubtitle,
                            color = TanriseColors.TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(statusType.bgColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ownerStatusLabel(statusType),
                            color = statusType.color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "Tutup termin" else "Lihat termin",
                        tint = TanriseColors.TealDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF4FAF8))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Sales", color = TanriseColors.TextMuted, fontSize = 9.sp)
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(salesAmt, concise = true),
                        color = TanriseColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cash In (${IfcaDashboardAggregator.formatPercent(cashRate)})",
                        color = TanriseColors.TextMuted,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(cashInAmt, concise = true),
                        color = TanriseColors.TealDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(text = "Belum Terbayar", color = TanriseColors.TextMuted, fontSize = 9.sp)
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(belumTerbayarAmt, concise = true),
                        color = if (belumTerbayarAmt > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportStripedProgressTrack(
                    ratio = cashRatio,
                    fillColor = statusType.color,
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TanriseColors.SoftMintPanel
                ) {
                    Text(
                        text = "${sortedSchedules.size.takeIf { it > 0 } ?: debtor.totalTerms} termin",
                        color = TanriseColors.TealDark,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (overdueCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = TanriseColors.DangerBg
                    ) {
                        Text(
                            text = "$overdueCount lewat tempo",
                            color = TanriseColors.Danger,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.7f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Termin (${sortedSchedules.size})",
                            color = TanriseColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "Ketuk termin untuk rincian",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp
                        )
                    }

                    if (sortedSchedules.isEmpty()) {
                        Text(
                            text = "Detail jadwal termin belum tersedia pada filter atau halaman aktif.",
                            color = TanriseColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    } else {
                        // Indented nested list ("menjorok ke dalam")
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 10.dp)
                                .border(
                                    width = 1.dp,
                                    color = TanriseColors.SoftMintBorder,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .background(
                                    color = Color(0xFFF9FCFB),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            sortedSchedules.forEach { sched ->
                                DetailScheduleNestedDropdownRow(
                                    schedule = sched,
                                    todayYmd = todayYmd
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailScheduleNestedDropdownRow(
    schedule: SalesScheduleDto,
    todayYmd: String
) {
    var open by remember(schedule.seqNo, schedule.dueDate, schedule.totalAmt) { mutableStateOf(false) }

    val statusType = PaymentStatusType.fromRaw(schedule.status)
    val terminLabel = schedule.descs?.trim()?.ifBlank { null }
        ?: schedule.category?.trim()?.ifBlank { null }
        ?: "Termin #${schedule.seqNo}"
    val categoryLabel = schedule.category?.trim().orEmpty()
    val cashInAmt = schedule.cashRealizedAmt
    val belumTerbayarAmt = (schedule.totalAmt - cashInAmt).coerceAtLeast(0.0)
    val waitingCairAmt = (schedule.allocationAmt - cashInAmt).coerceAtLeast(0.0)
    val dueYmd = schedule.dueDate?.trim()?.take(10).orEmpty()
    val isOverdue = dueYmd.length == 10 &&
        dueYmd[4] == '-' &&
        dueYmd[7] == '-' &&
        (schedule.balAmt > 1.0 || belumTerbayarAmt > 1.0) &&
        dueYmd < todayYmd

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { open = !open },
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(
            1.dp,
            if (open) TanriseColors.TealPrimary.copy(alpha = 0.45f) else TanriseColors.Border.copy(alpha = 0.85f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "#${schedule.seqNo} • $terminLabel",
                        color = TanriseColors.TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = if (isOverdue) TanriseColors.Danger else TanriseColors.TextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatDateReadable(schedule.dueDate),
                            color = if (isOverdue) TanriseColors.Danger else TanriseColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal
                        )
                        if (isOverdue) {
                            Text(
                                text = "• Lewat Tempo",
                                color = TanriseColors.Danger,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusType.bgColor)
                            .padding(horizontal = 7.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ownerStatusLabel(statusType),
                            color = statusType.color,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Icon(
                        imageVector = if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (open) "Tutup detail termin" else "Buka detail termin",
                        tint = TanriseColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tagihan: ${IfcaDashboardAggregator.formatRupiah(schedule.totalAmt, concise = true)}",
                    color = TanriseColors.TextSecondary,
                    fontSize = 10.sp
                )
                Text(
                    text = "Cash In: ${IfcaDashboardAggregator.formatRupiah(cashInAmt, concise = true)}",
                    color = TanriseColors.TealDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (belumTerbayarAmt > 0.0) {
                        "Sisa: ${IfcaDashboardAggregator.formatRupiah(belumTerbayarAmt, concise = true)}"
                    } else {
                        "Lunas"
                    },
                    color = if (belumTerbayarAmt > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(
                visible = open,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF3FAF8))
                        .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (categoryLabel.isNotBlank()) {
                        DetailKeyValueRow(
                            label = "Skema Pembayaran",
                            value = categoryLabel
                        )
                    }
                    DetailKeyValueRow(
                        label = "Nominal Tagihan",
                        value = IfcaDashboardAggregator.formatRupiah(schedule.totalAmt, concise = false)
                    )
                    DetailKeyValueRow(
                        label = "Cash In Cair di Bank",
                        value = IfcaDashboardAggregator.formatRupiah(cashInAmt, concise = false),
                        valueColor = TanriseColors.TealDark
                    )
                    DetailKeyValueRow(
                        label = "Belum Terbayar",
                        value = IfcaDashboardAggregator.formatRupiah(belumTerbayarAmt, concise = false),
                        valueColor = if (belumTerbayarAmt > 0.0) TanriseColors.Danger else TanriseColors.Positive
                    )
                    if (waitingCairAmt > 1.0) {
                        DetailKeyValueRow(
                            label = "Menunggu Cair Bank",
                            value = IfcaDashboardAggregator.formatRupiah(waitingCairAmt, concise = false),
                            valueColor = TanriseColors.Amber
                        )
                    }
                    if (!schedule.realizationDate.isNullOrBlank()) {
                        DetailKeyValueRow(
                            label = "Tanggal Realisasi",
                            value = IfcaDashboardAggregator.formatDateReadable(schedule.realizationDate)
                        )
                    }
                    val bankLabel = schedule.financierCd?.trim()?.takeIf { it.isNotBlank() }
                        ?: schedule.realizations?.kprTranches?.firstOrNull()?.bankCd?.trim()?.takeIf { it.isNotBlank() }
                    if (!bankLabel.isNullOrBlank()) {
                        DetailKeyValueRow(
                            label = "Bank / Pembiayaan",
                            value = bankLabel
                        )
                    }
                    val docNo = schedule.orNo?.trim()?.takeIf { it.isNotBlank() }
                        ?: schedule.creditDoc?.trim()?.takeIf { it.isNotBlank() }
                    if (!docNo.isNullOrBlank()) {
                        DetailKeyValueRow(
                            label = "No. Bukti / OR",
                            value = docNo
                        )
                    }
                    val allocations = schedule.realizations?.allocations.orEmpty()
                    if (allocations.isNotEmpty()) {
                        HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.6f))
                        Text(
                            text = "Riwayat Bukti Pembayaran (${allocations.size})",
                            color = TanriseColors.TextPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        allocations.forEach { alloc ->
                            val allocLabel = alloc.orNo?.trim()?.takeIf { it.isNotBlank() }
                                ?: alloc.allocNo?.trim()?.takeIf { it.isNotBlank() }
                                ?: alloc.type?.trim()?.takeIf { it.isNotBlank() }
                                ?: "Pembayaran"
                            val dateSuffix = alloc.allocDate?.trim()?.takeIf { it.isNotBlank() }
                                ?.let { " • ${IfcaDashboardAggregator.formatDateReadable(it)}" }
                                .orEmpty()
                            DetailKeyValueRow(
                                label = "$allocLabel$dateSuffix",
                                value = IfcaDashboardAggregator.formatRupiah(alloc.allocAmt, concise = true),
                                valueColor = TanriseColors.TealDark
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
    subtitle: String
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
            Text(
                text = subtitle,
                color = TanriseColors.TextMuted,
                fontSize = 11.sp
            )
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
private fun DetailBackChip(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = TanriseColors.TealDark,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                color = TanriseColors.TealDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun DetailSecondaryChip(
    label: String = "Ganti BU",
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = TanriseColors.SoftMintPanel,
        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Apartment,
                contentDescription = label,
                tint = TanriseColors.TealDark,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = TanriseColors.TealDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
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
