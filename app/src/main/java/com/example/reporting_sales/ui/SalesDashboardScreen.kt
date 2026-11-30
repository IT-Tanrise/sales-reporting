package com.example.reporting_sales.ui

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.reporting_sales.R
import com.example.reporting_sales.data.IfcaSmartSearchHelper
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.ui.components.IfcaAnalyticsCard
import com.example.reporting_sales.ui.components.IfcaCategoryPickerDialog
import com.example.reporting_sales.ui.components.IfcaDebtorDetailDialog
import com.example.reporting_sales.ui.components.IfcaDebtorRowItem
import com.example.reporting_sales.ui.components.IfcaExecutiveHeader
import com.example.reporting_sales.ui.components.IfcaFilterBar
import com.example.reporting_sales.ui.components.IfcaHeroCard
import com.example.reporting_sales.ui.components.IfcaMonthPickerDialog
import com.example.reporting_sales.ui.components.IfcaProjectPickerDialog
import com.example.reporting_sales.ui.components.IfcaRekapDialog
import com.example.reporting_sales.ui.components.IfcaStatusPickerDialog
import com.example.reporting_sales.ui.components.IfcaStatusQuickRow
import com.example.reporting_sales.ui.components.IfcaYearPickerDialog
import com.example.reporting_sales.ui.theme.TanriseColors

@Composable
fun SalesDashboardScreen(
    viewModel: IfcaDashboardViewModel = viewModel(),
    userEmail: String = "",
    onSignOut: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var showAllDebtors by remember { mutableStateOf(false) }

    var showYearPicker by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showProjectPicker by remember { mutableStateOf(false) }
    var showStatusPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showRekapDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var selectedDebtor by remember { mutableStateOf<SalesDebtorDto?>(null) }

    val filteredDebtors = remember(state.debtors, searchQuery) {
        IfcaSmartSearchHelper.filterAndRank(state.debtors, searchQuery)
    }

    val displayedDebtors = remember(filteredDebtors, showAllDebtors, searchQuery) {
        if (showAllDebtors || searchQuery.isNotBlank()) {
            filteredDebtors
        } else {
            filteredDebtors.take(15)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(TanriseColors.Background),
        containerColor = TanriseColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        if (state.isLoading && state.debtors.isEmpty() && state.errorMessage == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(TanriseColors.Background),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, TanriseColors.Border),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 26.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(TanriseColors.SoftMintPanel)
                                .border(1.dp, TanriseColors.GoldAccent.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tanrise_logo),
                                contentDescription = "Tanrise Property Logo",
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        CircularProgressIndicator(
                            color = TanriseColors.TealDark,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = "Memuat data Sales Report IFCA...",
                            color = TanriseColors.TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Pinned Executive Top Header Bar
                IfcaExecutiveHeader(
                    userEmail = userEmail,
                    isRefreshing = state.isRefreshing,
                    isLoadingPages = state.isLoadingPages,
                    isOfflineData = state.isOfflineData,
                    isFirestoreFallback = state.isFirestoreFallback,
                    hasError = state.errorMessage != null,
                    loadedPages = state.loadedPages,
                    totalPages = state.totalPages,
                    totalUnits = state.summary.totalUnits,
                    onRefreshClick = viewModel::refresh,
                    onRekapClick = { showRekapDialog = true },
                    onLogoutClick = { showLogoutDialog = true }
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 36.dp)
                ) {
                    // 1. Filter Bar
                    item {
                        IfcaFilterBar(
                            filterState = state.filterState,
                            onYearClick = { showYearPicker = true },
                            onMonthClick = { showMonthPicker = true },
                            onProjectClick = { showProjectPicker = true },
                            onStatusClick = { showStatusPicker = true },
                            onCategoryClick = { showCategoryPicker = true },
                            onResetClick = viewModel::resetFilters
                        )
                    }

                    // Backup Notice Banner (when IFCA API is unreachable and backup data is shown)
                    state.offlineNoticeMessage?.let { offlineMsg ->
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            OfflineCacheBannerCard(
                                isFirestoreFallback = state.isFirestoreFallback,
                                lastSyncedWib = state.lastSyncedLocalLabel,
                                message = offlineMsg,
                                isRefreshing = state.isRefreshing,
                                onRetry = viewModel::refresh
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    // Error Banner (when truly offline or both IFCA & backup fail)
                    state.errorMessage?.let { errMsg ->
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            ErrorBannerCard(
                                message = errMsg,
                                onRetry = viewModel::refresh
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    // 2. Executive Hero Card
                    item {
                        IfcaHeroCard(state = state)
                    }

                    // 3. Status Quick Filter Cards (Lunas / Sebagian / Belum Bayar)
                    if (state.statusMetrics.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            IfcaStatusQuickRow(
                                metrics = state.statusMetrics,
                                selectedStatus = state.filterState.status,
                                isPartialSync = state.isLoadingPages,
                                onStatusToggle = { statusApi -> viewModel.selectStatus(statusApi) }
                            )
                        }
                    }

                    // 4. Tabbed Analytics Card (Proyek / Termin / Bulanan)
                    item {
                        Spacer(modifier = Modifier.height(14.dp))
                        IfcaAnalyticsCard(
                            projects = state.projectAnalytics,
                            categories = state.categoryAnalytics,
                            monthlyTrend = state.monthlyTrend,
                            selectedProjectNo = state.filterState.projectNo,
                            isPartialSync = state.isLoadingPages,
                            onProjectClick = { projectNo, projectName ->
                                viewModel.selectProject(projectNo, projectName)
                            },
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat)
                            }
                        )
                    }

                    // 5. Unit List Header + Smart Search
                    item {
                        Spacer(modifier = Modifier.height(18.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TanriseColors.TealDark),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Receipt,
                                            contentDescription = null,
                                            tint = TanriseColors.GoldSoft,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Daftar Unit & Tagihan",
                                            color = TanriseColors.TextPrimary,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "Ketuk unit untuk lihat rincian termin & realisasi",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(TanriseColors.TealTint)
                                        .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(9.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${filteredDebtors.size} Unit",
                                        color = TanriseColors.TealDark,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                shadowElevation = 2.dp
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text(
                                            text = "Cari customer, unit/lot, proyek, atau debitur...",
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
                                    shape = RoundedCornerShape(16.dp),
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
                            }

                            if (searchQuery.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ditemukan ${filteredDebtors.size} unit cocok untuk \"$searchQuery\"",
                                    color = TanriseColors.TealDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    // 6. Empty State or Debtor Rows
                    if (displayedDebtors.isEmpty() && state.errorMessage == null) {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, TanriseColors.Border),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Text(
                                    text = if (searchQuery.isNotBlank()) {
                                        "Tidak ada unit yang cocok dengan \"$searchQuery\" pada filter aktif."
                                    } else {
                                        "Belum ada data unit pada kombinasi filter yang dipilih."
                                    },
                                    color = TanriseColors.TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(22.dp)
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = displayedDebtors,
                            key = { idx, it -> "$idx-${it.entityCd}-${it.projectNo}-${it.debtorAcct}-${it.lotNo}" }
                        ) { idx, debtor ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                                IfcaDebtorRowItem(
                                    debtor = debtor,
                                    rowNumber = idx + 1,
                                    onClick = { selectedDebtor = debtor }
                                )
                            }
                        }
                    }

                    // 7. Show More Toggle
                    if (filteredDebtors.size > 15 && searchQuery.isBlank()) {
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                OutlinedButton(
                                    onClick = { showAllDebtors = !showAllDebtors },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, TanriseColors.TealPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = TanriseColors.TealDark
                                    )
                                ) {
                                    Text(
                                        text = if (showAllDebtors) {
                                            "Tampilkan 15 Teratas"
                                        } else {
                                            "Tampilkan Semua (${filteredDebtors.size} unit)"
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

        // Dialogs
        if (showYearPicker) {
            IfcaYearPickerDialog(
                years = state.filterOptions.years,
                selectedYear = state.filterState.year,
                onSelect = viewModel::selectYear,
                onDismiss = { showYearPicker = false }
            )
        }

        if (showMonthPicker) {
            IfcaMonthPickerDialog(
                selectedMonth = state.filterState.month,
                onSelect = viewModel::selectMonth,
                onDismiss = { showMonthPicker = false }
            )
        }

        if (showProjectPicker) {
            IfcaProjectPickerDialog(
                projects = state.filterOptions.projects,
                selectedProjectNo = state.filterState.projectNo,
                onSelect = viewModel::selectProject,
                onDismiss = { showProjectPicker = false }
            )
        }

        if (showStatusPicker) {
            IfcaStatusPickerDialog(
                statuses = state.filterOptions.statuses,
                selectedStatus = state.filterState.status,
                onSelect = viewModel::selectStatus,
                onDismiss = { showStatusPicker = false }
            )
        }

        if (showCategoryPicker) {
            IfcaCategoryPickerDialog(
                categories = state.filterOptions.categories,
                selectedCategory = state.filterState.category,
                onSelect = viewModel::selectCategory,
                onDismiss = { showCategoryPicker = false }
            )
        }

        if (showRekapDialog) {
            IfcaRekapDialog(
                state = state,
                onDismiss = { showRekapDialog = false }
            )
        }

        selectedDebtor?.let { debtor ->
            IfcaDebtorDetailDialog(
                debtor = debtor,
                onDismiss = { selectedDebtor = null }
            )
        }

        if (showLogoutDialog) {
            Dialog(
                onDismissRequest = { showLogoutDialog = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(0.88f),
                    shape = RoundedCornerShape(26.dp),
                    color = TanriseColors.Background,
                    shadowElevation = 24.dp,
                    border = BorderStroke(1.dp, TanriseColors.ModalBorder)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            TanriseColors.TealDeepest,
                                            TanriseColors.TealDark,
                                            TanriseColors.TealAccent
                                        )
                                    )
                                )
                                .padding(horizontal = 20.dp, vertical = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "KONFIRMASI SESI",
                                        color = TanriseColors.GoldSoft,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                    Text(
                                        text = "Keluar dari Akun",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x24FFFFFF))
                                        .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                        .clickable { showLogoutDialog = false },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            TanriseColors.TealDark,
                                            TanriseColors.GoldAccent,
                                            TanriseColors.TealDark
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                border = BorderStroke(1.dp, TanriseColors.Border)
                            ) {
                                val accountLabel = if (userEmail.isNotBlank()) " ($userEmail)" else ""
                                Text(
                                    text = "Apakah Anda yakin ingin keluar dari sesi akun$accountLabel?",
                                    color = TanriseColors.TextSecondary,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White,
                            shadowElevation = 8.dp
                        ) {
                            Column {
                                HorizontalDivider(color = TanriseColors.Border)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = { showLogoutDialog = false }) {
                                        Text(
                                            text = "Batal",
                                            color = TanriseColors.TextSecondary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            showLogoutDialog = false
                                            onSignOut()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.Danger),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = "Keluar",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineCacheBannerCard(
    isFirestoreFallback: Boolean,
    lastSyncedWib: String?,
    message: String,
    isRefreshing: Boolean,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, TanriseColors.Amber.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(TanriseColors.Amber)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TanriseColors.AmberBg.copy(alpha = 0.35f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = TanriseColors.Amber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isFirestoreFallback) {
                                "Koneksi IFCA Terputus"
                            } else {
                                "Bukan Data Live"
                            },
                            color = TanriseColors.Amber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    if (!lastSyncedWib.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White)
                                .border(
                                    1.dp,
                                    TanriseColors.Amber.copy(alpha = 0.4f),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = lastSyncedWib,
                                color = TanriseColors.Amber,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Text(
                    text = message,
                    color = TanriseColors.TextPrimary,
                    fontSize = 12.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onRetry,
                        enabled = !isRefreshing,
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRefreshing) "Menyambungkan..." else "Coba Sinkronisasi",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, TanriseColors.Danger.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(TanriseColors.Danger)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TanriseColors.DangerBg.copy(alpha = 0.35f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudOff,
                        contentDescription = null,
                        tint = TanriseColors.Danger,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Koneksi Terputus / Offline",
                        color = TanriseColors.Danger,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Text(
                    text = message,
                    color = TanriseColors.TextPrimary,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            "Coba Lagi",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
