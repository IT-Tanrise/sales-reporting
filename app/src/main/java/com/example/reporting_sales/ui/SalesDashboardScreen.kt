package com.example.reporting_sales.ui

import androidx.compose.animation.Crossfade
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reporting_sales.R
import com.example.reporting_sales.data.MonthFilter
import com.example.reporting_sales.data.SalesDummyData
import com.example.reporting_sales.data.SmartSearchHelper
import com.example.reporting_sales.data.StatusFilter
import com.example.reporting_sales.data.TransactionItem
import com.example.reporting_sales.ui.components.CategoryDonutChart
import com.example.reporting_sales.ui.components.ExecutiveHeader
import com.example.reporting_sales.ui.components.FilterSelectorSection
import com.example.reporting_sales.ui.components.HeroRevenueCard
import com.example.reporting_sales.ui.components.InteractiveAreaChart
import com.example.reporting_sales.ui.components.InteractiveBarChart
import com.example.reporting_sales.ui.components.SalesRepLeaderboard
import com.example.reporting_sales.ui.components.StatMetricCard
import com.example.reporting_sales.ui.components.TransactionRowItem
import com.example.reporting_sales.ui.theme.TanriseColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalesDashboardScreen(
    viewModel: SalesDashboardViewModel = viewModel(),
    userEmail: String = "",
    onSignOut: () -> Unit = {}
) {
    val dashboardState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedChartTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var showAllTransactions by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedTransaction by remember { mutableStateOf<TransactionItem?>(null) }

    val filteredTransactions = remember(dashboardState.recentTransactions, searchQuery) {
        SmartSearchHelper.filterAndRank(dashboardState.recentTransactions, searchQuery)
    }

    val displayedTransactions = remember(filteredTransactions, showAllTransactions, searchQuery) {
        if (showAllTransactions || searchQuery.isNotBlank()) {
            filteredTransactions
        } else {
            filteredTransactions.take(15)
        }
    }

    val hasActiveFilter = dashboardState.selectedMonth != MonthFilter.ALL ||
        dashboardState.selectedStatus != StatusFilter.ALL ||
        dashboardState.selectedProject != null

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(TanriseColors.Background),
        containerColor = TanriseColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (dashboardState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tanrise_logo),
                        contentDescription = "Tanrise Property Logo",
                        modifier = Modifier.size(56.dp)
                    )
                    CircularProgressIndicator(color = TanriseColors.TealPrimary)
                    Text(
                        text = "Memuat data Sales Report...",
                        color = TanriseColors.TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 36.dp)
        ) {
            // 1. Executive Header with Tanrise Logo
            item {
                ExecutiveHeader(
                    userEmail = userEmail,
                    onExportClick = { showSummaryDialog = true },
                    onLogoutClick = { showLogoutDialog = true }
                )
            }

            // 2. Month, Jenis & Project Filters
            item {
                FilterSelectorSection(
                    selectedMonth = dashboardState.selectedMonth,
                    selectedStatus = dashboardState.selectedStatus,
                    selectedProject = dashboardState.selectedProject,
                    availableProjects = dashboardState.availableProjects,
                    onMonthSelected = viewModel::selectMonth,
                    onStatusSelected = viewModel::selectStatus,
                    onProjectSelected = viewModel::selectProject
                )

                if (hasActiveFilter) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Reset Filter",
                            color = TanriseColors.TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    viewModel.selectMonth(MonthFilter.ALL)
                                    viewModel.selectStatus(StatusFilter.ALL)
                                    viewModel.selectProject(null)
                                }
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 3. Hero Card with Tanrise Teal Gradient + DPP + PPN + Total + Target 2026
            item {
                Spacer(modifier = Modifier.height(4.dp))
                HeroRevenueCard(state = dashboardState)
            }

            // 4. Executive 2x2 KPI Grid
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            title = "Penjualan (JUAL)",
                            value = "${dashboardState.jualUnits} Unit",
                            badgeText = SalesDummyData.formatRupiah(dashboardState.jualTotalIncTax, concise = true),
                            isPositive = true,
                            icon = Icons.Default.HomeWork,
                            iconTint = TanriseColors.TealPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            title = "Sewa (SEWA)",
                            value = "${dashboardState.sewaUnits} Unit",
                            badgeText = SalesDummyData.formatRupiah(dashboardState.sewaTotalIncTax, concise = true),
                            isPositive = true,
                            icon = Icons.Default.Apartment,
                            iconTint = TanriseColors.InfoBlue,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            title = "Pembatalan (BATAL)",
                            value = "${dashboardState.cancelUnits} Unit",
                            badgeText = SalesDummyData.formatRupiah(dashboardState.cancelTotalIncTax, concise = true),
                            isPositive = false,
                            icon = Icons.Default.Cancel,
                            iconTint = TanriseColors.Danger,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            title = "Net Unit & Avg Deal",
                            value = "${dashboardState.netUnits} Net Unit",
                            badgeText = SalesDummyData.formatRupiah(dashboardState.averageOrderValue, concise = true),
                            isPositive = true,
                            icon = Icons.Default.Timeline,
                            iconTint = TanriseColors.Amber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. Monthly Chart Section
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = TanriseColors.CardSurface),
                    border = BorderStroke(1.dp, TanriseColors.Border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Tren Bulanan 2026",
                                    color = TanriseColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Total Harga (inc. TAX) vs target bulanan",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 11.sp
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TanriseColors.SubSurface)
                                    .border(1.dp, TanriseColors.Border, RoundedCornerShape(10.dp))
                                    .padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedChartTab == 0) TanriseColors.TealPrimary else Color.Transparent)
                                        .clickable { selectedChartTab = 0 }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Omset",
                                        color = if (selectedChartTab == 0) Color.White else TanriseColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (selectedChartTab == 1) TanriseColors.TealPrimary else Color.Transparent)
                                        .clickable { selectedChartTab = 1 }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Unit",
                                        color = if (selectedChartTab == 1) Color.White else TanriseColors.TextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Crossfade(targetState = selectedChartTab, label = "ChartCrossfade") { tab ->
                            if (tab == 0) {
                                InteractiveAreaChart(
                                    data = dashboardState.chartData,
                                    selectedMonthNumber = dashboardState.selectedMonth.monthNumber,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                InteractiveBarChart(
                                    data = dashboardState.chartData,
                                    selectedMonthNumber = dashboardState.selectedMonth.monthNumber,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 6. Project Contribution Breakdown Donut Chart
            if (dashboardState.categoryShares.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(14.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = TanriseColors.CardSurface),
                        border = BorderStroke(1.dp, TanriseColors.Border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TanriseColors.TealTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Category,
                                        contentDescription = null,
                                        tint = TanriseColors.TealPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Kontribusi per Proyek",
                                        color = TanriseColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    Text(
                                        text = "Ketuk proyek untuk memfilter laporan (${dashboardState.selectedMonth.fullLabel})",
                                        color = TanriseColors.TextMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            CategoryDonutChart(
                                categories = dashboardState.categoryShares,
                                selectedProject = dashboardState.selectedProject,
                                onProjectClick = viewModel::selectProject,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 7. Sales Leaderboard
            item {
                Spacer(modifier = Modifier.height(14.dp))
                SalesRepLeaderboard(reps = dashboardState.topSalesReps)
            }

            // 8. Transactions Header & Smart Search
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TanriseColors.TealTint),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Receipt,
                                    contentDescription = null,
                                    tint = TanriseColors.TealPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Daftar Sold & Rent 2026 (${filteredTransactions.size})",
                                    color = TanriseColors.TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Smart Search aktif • Ketuk baris untuk detail lengkap Excel",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Search",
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
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus pencarian",
                                        tint = TanriseColors.TextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TanriseColors.TealPrimary,
                            unfocusedBorderColor = TanriseColors.Border,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = TanriseColors.TextPrimary,
                            unfocusedTextColor = TanriseColors.TextPrimary,
                            cursorColor = TanriseColors.TealPrimary
                        ),
                        singleLine = true
                    )

                    if (searchQuery.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ditemukan ${filteredTransactions.size} transaksi cocok untuk \"$searchQuery\"",
                            color = TanriseColors.TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // 9. Empty state or Transaction Rows
            if (displayedTransactions.isEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .border(1.dp, TanriseColors.Border, RoundedCornerShape(14.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) {
                                "Tidak ada data yang cocok dengan \"$searchQuery\" pada filter ${dashboardState.selectedMonth.fullLabel} (${dashboardState.selectedStatus.label})."
                            } else {
                                "Belum ada transaksi pada filter ${dashboardState.selectedMonth.fullLabel} (${dashboardState.selectedStatus.label})."
                            },
                            color = TanriseColors.TextSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(displayedTransactions, key = { it.id }) { item ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        TransactionRowItem(
                            item = item,
                            onClick = { selectedTransaction = item }
                        )
                    }
                }
            }

            // 10. Show All Button if truncated
            if (filteredTransactions.size > 15 && searchQuery.isBlank()) {
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { showAllTransactions = !showAllTransactions }) {
                            Text(
                                text = if (showAllTransactions) {
                                    "Tampilkan 15 Terbaru"
                                } else {
                                    "Tampilkan Semua (${filteredTransactions.size} transaksi)"
                                },
                                color = TanriseColors.TealPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // Executive Summary Dialog
        if (showSummaryDialog) {
            AlertDialog(
                onDismissRequest = { showSummaryDialog = false },
                containerColor = Color.White,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_tanrise_logo),
                            contentDescription = "Tanrise Property Logo",
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Rekapitulasi 2026",
                            color = TanriseColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DetailRow("Periode", "${dashboardState.selectedMonth.fullLabel} 2026")
                        DetailRow("Filter Jenis", dashboardState.selectedStatus.label)
                        DetailRow(
                            "Filter Proyek",
                            dashboardState.selectedProject?.replace(Regex("^\\d+\\.\\s*"), "")?.trim()
                                ?: "Semua Proyek"
                        )
                        DetailRow("Jumlah Baris", "${dashboardState.totalOrders} transaksi")
                        DetailRow(
                            "Rincian Unit",
                            "Jual ${dashboardState.jualUnits} • Sewa ${dashboardState.sewaUnits} • Batal ${dashboardState.cancelUnits}"
                        )
                        DetailRow("Net Unit", "${dashboardState.netUnits} unit")
                        HorizontalDivider(color = TanriseColors.Border)
                        DetailRow("Total DPP", SalesDummyData.formatRupiah(dashboardState.netDpp))
                        DetailRow("Total PPN (Tax)", SalesDummyData.formatRupiah(dashboardState.netPpn))
                        DetailRow("Grand Total (inc. TAX)", SalesDummyData.formatRupiah(dashboardState.totalRevenue), highlight = true)
                        HorizontalDivider(color = TanriseColors.Border)
                        DetailRow("Gross Closing (inc. TAX)", SalesDummyData.formatRupiah(dashboardState.grossTotalIncTax))
                        DetailRow("Total Batal (inc. TAX)", SalesDummyData.formatRupiah(dashboardState.cancelTotalIncTax))
                        HorizontalDivider(color = TanriseColors.Border)
                        DetailRow("Target Excl. PPN", SalesDummyData.formatRupiah(dashboardState.targetExclPpn))
                        DetailRow("Target Incl. PPN", SalesDummyData.formatRupiah(dashboardState.targetRevenue))
                        DetailRow("Realisasi Target", "${dashboardState.targetAchievedPercent}%", highlight = true)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showSummaryDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Tutup", color = Color.White)
                    }
                }
            )
        }

        // Complete Excel-grade Transaction Detail Dialog (Sheet 2026 columns A..T)
        selectedTransaction?.let { tx ->
            val hasRentPeriod = tx.rentStartDate.isNotBlank() ||
                tx.rentEndDate.isNotBlank() ||
                tx.rentDurationMonths > 0.0

            val durationText = when {
                tx.rentDurationMonths <= 0.0 -> "-"
                tx.rentDurationMonths % 1.0 == 0.0 -> "${tx.rentDurationMonths.toInt()} bln"
                else -> "${tx.rentDurationMonths} bln"
            }

            AlertDialog(
                onDismissRequest = { selectedTransaction = null },
                containerColor = Color.White,
                title = {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(tx.status.bgColor)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${tx.status.label} • ${tx.statusLabel} • ${tx.monthFull} 2026",
                                    color = tx.status.color,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "No. ${tx.excelNo} (Row #${tx.rowNumber})",
                                color = TanriseColors.TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tx.clientName,
                            color = TanriseColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "${tx.projectName} • ${tx.unitSummary}",
                            color = TanriseColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SectionTitle("DATA UNIT & TRANSAKSI")
                        DetailRow("Proyek", tx.projectName)
                        DetailRow("Jenis / Status", "${tx.status.label} (${tx.statusLabel})")
                        DetailRow("Blok / No Unit", tx.unitNo)
                        DetailRow("Tipe Unit", tx.unitType)
                        DetailRow("Qty Unit", "${tx.qtyUnit} unit")
                        DetailRow("Bulan & Minggu", "${tx.monthFull} • Minggu ke-${tx.weekOfMonth}")
                        DetailRow("Tgl Sign SP", tx.signDate)

                        if (hasRentPeriod) {
                            HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                            SectionTitle("PERIODE SEWA")
                            DetailRow("Mulai Sewa", tx.rentStartDate.ifBlank { "-" })
                            DetailRow("Akhir Sewa", tx.rentEndDate.ifBlank { "-" })
                            DetailRow("Durasi Sewa", durationText)
                        }

                        HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                        SectionTitle("HARGA & PEMBAYARAN")
                        DetailRow("Harga Jual (DPP)", SalesDummyData.formatRupiah(tx.dppAmount))
                        DetailRow("PPN (Tax)", SalesDummyData.formatRupiah(tx.ppnAmount))
                        DetailRow("Total Harga (inc. TAX)", SalesDummyData.formatRupiah(tx.amount), highlight = true)
                        DetailRow("Cara Bayar", tx.paymentMethod)

                        HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                        SectionTitle("TIM SALES")
                        DetailRow("Tipe Sales", tx.salesType)
                        DetailRow("Nama Sales", tx.salesName)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { selectedTransaction = null },
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Tutup", color = Color.White)
                    }
                }
            )
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                containerColor = Color.White,
                title = {
                    Text(
                        text = "Keluar dari Akun",
                        color = TanriseColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                text = {
                    val accountLabel = if (userEmail.isNotBlank()) " ($userEmail)" else ""
                    Text(
                        text = "Apakah Anda yakin ingin keluar dari sesi Firebase Auth$accountLabel?",
                        color = TanriseColors.TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            onSignOut()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.Danger),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(text = "Keluar", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(text = "Batal", color = TanriseColors.TextSecondary)
                    }
                }
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = TanriseColors.TealPrimary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
    )
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            color = TanriseColors.TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            color = if (highlight) TanriseColors.TealPrimary else TanriseColors.TextPrimary,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}
