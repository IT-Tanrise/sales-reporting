package com.example.reporting_sales.ui

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.reporting_sales.data.CategoryShare
import com.example.reporting_sales.data.ChartDataPoint
import com.example.reporting_sales.data.MonthFilter
import com.example.reporting_sales.data.SalesDashboardState
import com.example.reporting_sales.data.SalesRepository
import com.example.reporting_sales.data.SalesRepresentative
import com.example.reporting_sales.data.StatusFilter
import com.example.reporting_sales.data.TransactionItem
import com.example.reporting_sales.data.TransactionStatus
import com.example.reporting_sales.data.local.SalesClosingEntity
import com.example.reporting_sales.data.local.SalesTargetEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

class SalesDashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SalesRepository(application)

    private val _selectedMonth = MutableStateFlow(MonthFilter.ALL)
    private val _selectedStatus = MutableStateFlow(StatusFilter.ALL)
    private val _selectedProject = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SalesDashboardState> = combine(
        repository.observeClosings(),
        repository.observeTarget(),
        _selectedMonth,
        _selectedStatus,
        _selectedProject
    ) { closings, target, month, status, project ->
        buildDashboardState(closings, target, month, status, project)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SalesDashboardState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repository.ensureLocalSeeded()
        }
    }

    fun selectMonth(month: MonthFilter) {
        _selectedMonth.value = month
    }

    fun selectStatus(status: StatusFilter) {
        _selectedStatus.value = status
    }

    fun selectProject(project: String?) {
        _selectedProject.value = if (_selectedProject.value == project) null else project
    }

    private fun buildDashboardState(
        allClosings: List<SalesClosingEntity>,
        target: SalesTargetEntity?,
        selectedMonth: MonthFilter,
        selectedStatus: StatusFilter,
        selectedProject: String?
    ): SalesDashboardState {
        if (allClosings.isEmpty()) {
            return SalesDashboardState(
                isLoading = true,
                selectedMonth = selectedMonth,
                selectedStatus = selectedStatus,
                selectedProject = selectedProject
            )
        }

        val availableProjects = allClosings
            .groupBy { it.projectName.ifBlank { "Lainnya" } }
            .entries
            .sortedByDescending { entry -> entry.value.sumOf { abs(it.totalAmount) } }
            .map { it.key }

        // Scope: Month + Project (for KPI Jual/Sewa/Cancel cards & Gross vs Cancel summary)
        val monthAndProjectScoped = allClosings.filter { item ->
            val monthMatch = selectedMonth.monthNumber == null || item.monthNumber == selectedMonth.monthNumber
            val projMatch = selectedProject == null || item.projectName == selectedProject
            monthMatch && projMatch
        }

        val activeRowsInScope = monthAndProjectScoped.filter { it.jenis != "CANCEL" }
        val cancelRowsInScope = monthAndProjectScoped.filter { it.jenis == "CANCEL" }
        val jualRowsInScope = monthAndProjectScoped.filter { it.jenis == "JUAL" }
        val sewaRowsInScope = monthAndProjectScoped.filter { it.jenis == "SEWA" }

        // Scope: Month + Project + Jenis (for hero net revenue, list, leaderboard)
        val filteredRows = when (selectedStatus.rawJenis) {
            null -> monthAndProjectScoped
            else -> monthAndProjectScoped.filter { it.jenis == selectedStatus.rawJenis }
        }

        val netDpp = filteredRows.sumOf { it.dppAmount }
        val netPpn = filteredRows.sumOf { it.ppnAmount }
        val netTotal = filteredRows.sumOf { it.totalAmount }

        val grossDpp = activeRowsInScope.sumOf { it.dppAmount }
        val grossPpn = activeRowsInScope.sumOf { it.ppnAmount }
        val grossTotal = activeRowsInScope.sumOf { it.totalAmount }

        val cancelDpp = cancelRowsInScope.sumOf { it.dppAmount }
        val cancelPpn = cancelRowsInScope.sumOf { it.ppnAmount }
        val cancelTotal = cancelRowsInScope.sumOf { it.totalAmount }

        val fullYearTargetExcl = target?.targetExclPpn ?: 320_412_023_125L
        val fullYearTargetIncl = target?.targetInclPpn ?: 355_657_345_669L

        val effectiveTargetIncl = if (selectedMonth.monthNumber == null) {
            fullYearTargetIncl
        } else {
            fullYearTargetIncl / 12L
        }
        val effectiveTargetExcl = if (selectedMonth.monthNumber == null) {
            fullYearTargetExcl
        } else {
            fullYearTargetExcl / 12L
        }

        val targetAchievedPercent = if (effectiveTargetIncl > 0L && selectedStatus != StatusFilter.CANCEL) {
            ((netTotal.toDouble() / effectiveTargetIncl.toDouble()) * 100.0).toInt().coerceAtLeast(0)
        } else {
            0
        }

        val jualUnits = jualRowsInScope.sumOf { it.qtyUnit }
        val sewaUnits = sewaRowsInScope.sumOf { it.qtyUnit }
        val cancelUnits = cancelRowsInScope.sumOf { abs(it.qtyUnit) }
        val netUnits = filteredRows.sumOf { it.qtyUnit }

        val activeUnitsInFilter = filteredRows.filter { it.jenis != "CANCEL" }.sumOf { it.qtyUnit }
        val aov = if (selectedStatus == StatusFilter.CANCEL) {
            val cnt = filteredRows.sumOf { abs(it.qtyUnit) }.coerceAtLeast(1)
            if (filteredRows.isNotEmpty()) abs(netTotal) / cnt else 0L
        } else if (activeUnitsInFilter > 0) {
            netTotal / activeUnitsInFilter
        } else {
            0L
        }

        // Monthly Chart Data (Jan..Des across selected project & status, showing full year trend!)
        val monthNames = listOf(
            1 to "Jan", 2 to "Feb", 3 to "Mar", 4 to "Apr",
            5 to "Mei", 6 to "Jun", 7 to "Jul", 8 to "Agu",
            9 to "Sep", 10 to "Okt", 11 to "Nov", 12 to "Des"
        )
        val monthlyTargetMillions = (fullYearTargetIncl.toDouble() / 12.0) / 1_000_000.0

        val chartSourceRows = allClosings.filter { item ->
            val projMatch = selectedProject == null || item.projectName == selectedProject
            val statusMatch = selectedStatus.rawJenis == null || item.jenis == selectedStatus.rawJenis
            projMatch && statusMatch
        }

        val chartData = monthNames.map { (mNum, mLabel) ->
            val rowsInMonth = chartSourceRows.filter { it.monthNumber == mNum }
            val mDpp = rowsInMonth.sumOf { it.dppAmount } / 1_000_000.0
            val mPpn = rowsInMonth.sumOf { it.ppnAmount } / 1_000_000.0
            val mTotal = rowsInMonth.sumOf { it.totalAmount } / 1_000_000.0
            val units = if (selectedStatus == StatusFilter.CANCEL) {
                rowsInMonth.sumOf { abs(it.qtyUnit) }
            } else {
                rowsInMonth.sumOf { it.qtyUnit }.coerceAtLeast(0)
            }
            ChartDataPoint(
                label = mLabel,
                monthNumber = mNum,
                dppMillions = mDpp,
                ppnMillions = mPpn,
                revenue = mTotal,
                target = monthlyTargetMillions,
                orders = units
            )
        }

        // Project Breakdown (following Rekap Proyek Jual - Sewa)
        val palette = listOf(
            Color(0xFF0B7066),
            Color(0xFF149B8E),
            Color(0xFF0284C7),
            Color(0xFFD97706),
            Color(0xFF10B981),
            Color(0xFF6366F1),
            Color(0xFFEC4899),
            Color(0xFF8B5CF6)
        )

        val monthScopedForBreakdown = allClosings.filter { item ->
            val monthMatch = selectedMonth.monthNumber == null || item.monthNumber == selectedMonth.monthNumber
            val statusMatch = selectedStatus.rawJenis == null || item.jenis == selectedStatus.rawJenis
            monthMatch && statusMatch
        }

        val groupedByProject = monthScopedForBreakdown
            .groupBy { it.projectName.ifBlank { "Lainnya" } }
            .map { (rawProj, list) ->
                val cleanName = rawProj.replace(Regex("^\\d+\\.\\s*"), "").trim()
                val sumDpp = list.sumOf { it.dppAmount }
                val sumPpn = list.sumOf { it.ppnAmount }
                val sumTotal = list.sumOf { it.totalAmount }
                val jUnits = list.filter { it.jenis == "JUAL" }.sumOf { it.qtyUnit }
                val sUnits = list.filter { it.jenis == "SEWA" }.sumOf { it.qtyUnit }
                val cUnits = list.filter { it.jenis == "CANCEL" }.sumOf { abs(it.qtyUnit) }
                val netU = if (selectedStatus == StatusFilter.CANCEL) cUnits else list.sumOf { it.qtyUnit }
                ProjectSummaryTemp(rawProj, cleanName, sumDpp, sumPpn, sumTotal, jUnits, sUnits, cUnits, netU)
            }
            .sortedByDescending { abs(it.totalAmount) }

        val breakdownDenom = groupedByProject.sumOf { it.totalAmount.coerceAtLeast(0L) }
            .let { if (it <= 0L) groupedByProject.sumOf { p -> abs(p.totalAmount) }.coerceAtLeast(1L) else it }

        val categoryShares = groupedByProject.mapIndexed { idx, p ->
            val basis = if (selectedStatus == StatusFilter.CANCEL) abs(p.totalAmount) else p.totalAmount.coerceAtLeast(0L)
            val pct = ((basis.toDouble() / breakdownDenom.toDouble()) * 100.0).toFloat()
            CategoryShare(
                rawProjectName = p.rawName,
                name = p.cleanName,
                percentage = (pct * 10f).toInt() / 10f,
                dppAmount = p.dppAmount,
                ppnAmount = p.ppnAmount,
                totalAmount = p.totalAmount,
                jualUnits = p.jualUnits,
                sewaUnits = p.sewaUnits,
                cancelUnits = p.cancelUnits,
                dealsCount = p.netUnits,
                color = palette[idx % palette.size]
            )
        }

        // Top Sales Performers (Active closing deals JUAL/SEWA unless CANCEL is selected)
        val rowsForSales = if (selectedStatus == StatusFilter.CANCEL) {
            filteredRows
        } else {
            filteredRows.filter { it.jenis != "CANCEL" }
        }
        val excludedSalesNames = setOf("", "-", "ADMIN", "BUSSINESS UNIT", "BUSINESS UNIT")
        val salesDenom = rowsForSales.sumOf { abs(it.totalAmount) }.coerceAtLeast(1L)

        val salesReps = rowsForSales
            .filter { it.salesName.trim().uppercase() !in excludedSalesNames }
            .groupBy { it.salesName.trim().uppercase() }
            .map { (name, list) ->
                val totalDpp = list.sumOf { it.dppAmount }
                val totalPpn = list.sumOf { it.ppnAmount }
                val totalIncTax = list.sumOf { it.totalAmount }
                val salesType = list.firstOrNull { it.salesType.isNotBlank() }?.salesType ?: "INHOUSE"
                val units = list.sumOf { abs(it.qtyUnit) }
                val sharePct = ((abs(totalIncTax).toDouble() / salesDenom.toDouble()) * 100.0).toInt()
                SalesRepresentative(
                    id = name,
                    name = name,
                    region = salesType,
                    totalDpp = totalDpp,
                    totalPpn = totalPpn,
                    totalSales = totalIncTax,
                    dealsClosed = units,
                    targetPercentage = sharePct,
                    rank = 0
                )
            }
            .sortedByDescending { abs(it.totalSales) }
            .take(5)
            .mapIndexed { idx, rep -> rep.copy(rank = idx + 1) }

        // Sorted Transactions (newest month & signDate first)
        val transactions = filteredRows
            .sortedWith(
                compareByDescending<SalesClosingEntity> { it.monthNumber }
                    .thenByDescending { it.signDate }
                    .thenByDescending { it.excelNo }
            )
            .map { entity ->
                val unitDesc = listOf(entity.unitNo, entity.unitType)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                TransactionItem(
                    id = entity.id,
                    rowNumber = entity.rowNumber,
                    excelNo = entity.excelNo,
                    unitSummary = unitDesc.ifBlank { "-" },
                    unitNo = entity.unitNo.ifBlank { "-" },
                    unitType = entity.unitType.ifBlank { "-" },
                    clientName = entity.clientName.ifBlank { "-" },
                    projectName = entity.projectName.ifBlank { "-" },
                    statusLabel = entity.statusLabel.ifBlank { "-" },
                    monthNumber = entity.monthNumber,
                    monthShort = entity.monthShort,
                    monthFull = entity.monthFull,
                    signDate = entity.signDate.ifBlank { "${entity.monthShort} 2026" },
                    weekOfMonth = entity.weekOfMonth,
                    rentStartDate = entity.rentStartDate,
                    rentEndDate = entity.rentEndDate,
                    rentDurationMonths = entity.rentDurationMonths,
                    qtyUnit = entity.qtyUnit,
                    dppAmount = entity.dppAmount,
                    ppnAmount = entity.ppnAmount,
                    amount = entity.totalAmount,
                    paymentMethod = entity.paymentMethod.ifBlank { "-" },
                    salesType = entity.salesType.ifBlank { "-" },
                    salesName = entity.salesName.ifBlank { "-" },
                    status = TransactionStatus.fromRaw(entity.jenis)
                )
            }

        return SalesDashboardState(
            isLoading = false,
            selectedMonth = selectedMonth,
            selectedStatus = selectedStatus,
            selectedProject = selectedProject,
            availableProjects = availableProjects,
            totalRecordsInDb = allClosings.size,
            netDpp = netDpp,
            netPpn = netPpn,
            totalRevenue = netTotal,
            grossDpp = grossDpp,
            grossPpn = grossPpn,
            grossTotalIncTax = grossTotal,
            cancelDpp = cancelDpp,
            cancelPpn = cancelPpn,
            cancelTotalIncTax = cancelTotal,
            targetExclPpn = effectiveTargetExcl,
            targetRevenue = effectiveTargetIncl,
            targetAchievedPercent = targetAchievedPercent,
            totalOrders = filteredRows.size,
            netUnits = netUnits,
            jualUnits = jualUnits,
            sewaUnits = sewaUnits,
            cancelUnits = cancelUnits,
            jualDpp = jualRowsInScope.sumOf { it.dppAmount },
            jualTotalIncTax = jualRowsInScope.sumOf { it.totalAmount },
            sewaDpp = sewaRowsInScope.sumOf { it.dppAmount },
            sewaTotalIncTax = sewaRowsInScope.sumOf { it.totalAmount },
            averageOrderValue = aov,
            chartData = chartData,
            categoryShares = categoryShares,
            topSalesReps = salesReps,
            recentTransactions = transactions
        )
    }

    private data class ProjectSummaryTemp(
        val rawName: String,
        val cleanName: String,
        val dppAmount: Long,
        val ppnAmount: Long,
        val totalAmount: Long,
        val jualUnits: Int,
        val sewaUnits: Int,
        val cancelUnits: Int,
        val netUnits: Int
    )
}
