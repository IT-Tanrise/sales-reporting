package com.example.reporting_sales.ui

import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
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
import com.example.reporting_sales.ui.components.DetailDrillStep
import com.example.reporting_sales.ui.components.EntityPickerFullPageDialog
import com.example.reporting_sales.ui.components.ExecutiveAccountTab
import com.example.reporting_sales.ui.components.ExecutiveBottomGlassDock
import com.example.reporting_sales.ui.components.ExecutiveDetailTab
import com.example.reporting_sales.ui.components.ExecutiveReportTab
import com.example.reporting_sales.ui.components.ExecutiveTab
import com.example.reporting_sales.ui.components.GlassAmbientBackground
import com.example.reporting_sales.ui.components.GlassSurfaceCard
import com.example.reporting_sales.ui.components.IfcaCategoryPickerDialog
import com.example.reporting_sales.ui.components.IfcaMonthPickerDialog
import com.example.reporting_sales.ui.components.IfcaProjectPickerDialog
import com.example.reporting_sales.ui.components.IfcaStatusPickerDialog
import com.example.reporting_sales.ui.components.IfcaYearPickerDialog
import com.example.reporting_sales.ui.theme.TanriseColors

@Composable
fun SalesDashboardScreen(
    viewModel: IfcaDashboardViewModel = viewModel(),
    userEmail: String = "",
    userDisplayName: String = "",
    avatarUri: String? = null,
    isUpdatingProfile: Boolean = false,
    profileMessage: String? = null,
    onUpdateDisplayName: (String) -> Unit = {},
    onUpdateAvatar: (Uri) -> Unit = {},
    onRemoveAvatar: () -> Unit = {},
    onClearProfileMessage: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableStateOf(ExecutiveTab.REPORT) }
    var detailStep by rememberSaveable { mutableStateOf(DetailDrillStep.SELECT_BU) }
    var detailEntityCd by rememberSaveable { mutableStateOf<String?>(null) }
    var detailEntityName by rememberSaveable { mutableStateOf<String?>(null) }
    var detailProjectNo by rememberSaveable { mutableStateOf<String?>(null) }
    var detailProjectName by rememberSaveable { mutableStateOf<String?>(null) }

    var showEntitySheet by remember { mutableStateOf(false) }
    var showYearPicker by remember { mutableStateOf(false) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showProjectPicker by remember { mutableStateOf(false) }
    var showStatusPicker by remember { mutableStateOf(false) }
    var showCategoryPicker by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val anyModalOpen = showEntitySheet ||
        showYearPicker ||
        showMonthPicker ||
        showProjectPicker ||
        showStatusPicker ||
        showCategoryPicker ||
        showLogoutDialog

    val activeEntityProjects = remember(
        state.allProjects,
        state.filterOptions.projects,
        state.filterState.entityCd
    ) {
        val base = state.filterOptions.projects.ifEmpty { state.allProjects }
        val cd = state.filterState.entityCd
        if (cd.isNullOrBlank()) {
            base
        } else {
            base.filter { it.entityCd.trim().equals(cd.trim(), ignoreCase = true) }
                .ifEmpty { base }
        }
    }

    BackHandler(enabled = selectedTab != ExecutiveTab.REPORT) {
        if (selectedTab == ExecutiveTab.DETAIL) {
            when (detailStep) {
                DetailDrillStep.PROJECT_DETAIL -> {
                    detailStep = DetailDrillStep.SELECT_PROJECT
                }
                DetailDrillStep.SELECT_PROJECT -> {
                    detailStep = DetailDrillStep.SELECT_BU
                    detailEntityCd = null
                    detailEntityName = null
                    detailProjectNo = null
                    detailProjectName = null
                }
                DetailDrillStep.SELECT_BU -> {
                    selectedTab = ExecutiveTab.REPORT
                }
            }
        } else {
            selectedTab = ExecutiveTab.REPORT
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F8F6)),
        containerColor = Color(0xFFF3F8F6),
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        GlassAmbientBackground(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && anyModalOpen) {
                            Modifier.blur(12.dp)
                        } else {
                            Modifier
                        }
                    )
            ) {
                val offlineBannerComposable: (@Composable () -> Unit)? =
                    state.offlineNoticeMessage?.let { msg ->
                        {
                            OfflineCacheBannerCard(
                                isFirestoreFallback = state.isFirestoreFallback,
                                lastSyncedWib = state.lastSyncedLocalLabel,
                                message = msg,
                                isRefreshing = state.isRefreshing,
                                onRetry = viewModel::refresh
                            )
                        }
                    }
                val errorBannerComposable: (@Composable () -> Unit)? =
                    state.errorMessage?.let { msg ->
                        {
                            ErrorBannerCard(
                                message = msg,
                                onRetry = viewModel::refresh
                            )
                        }
                    }

                val showInitialBlockingLoader = state.isLoading &&
                    state.debtors.isEmpty() &&
                    state.errorMessage == null &&
                    selectedTab != ExecutiveTab.ACCOUNT

                if (showInitialBlockingLoader) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp)
                            .padding(bottom = 84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurfaceCard(
                            cornerRadius = 26.dp,
                            alpha = 0.88f
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(TanriseColors.SoftMintPanel)
                                        .border(
                                            1.dp,
                                            TanriseColors.GoldAccent.copy(alpha = 0.55f),
                                            RoundedCornerShape(18.dp)
                                        )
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
                                    text = "Memuat ringkasan ${state.filterState.entityLabel ?: "Semua BU / PT"}...",
                                    color = TanriseColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    Crossfade(
                        targetState = selectedTab,
                        label = "executive_tab_switch"
                    ) { tab ->
                        when (tab) {
                            ExecutiveTab.REPORT -> {
                                ExecutiveReportTab(
                                    userEmail = userEmail,
                                    userDisplayName = userDisplayName,
                                    avatarUri = avatarUri,
                                    state = state,
                                    onOpenEntitySheet = { showEntitySheet = true },
                                    onRefreshClick = viewModel::refresh,
                                    onOpenYearPicker = { showYearPicker = true },
                                    onOpenMonthPicker = { showMonthPicker = true },
                                    onOpenProjectPicker = { showProjectPicker = true },
                                    onOpenStatusPicker = { showStatusPicker = true },
                                    onOpenCategoryPicker = { showCategoryPicker = true },
                                    onResetFilters = viewModel::resetFilters,
                                    offlineBanner = offlineBannerComposable,
                                    errorBanner = errorBannerComposable
                                )
                            }

                            ExecutiveTab.DETAIL -> {
                                ExecutiveDetailTab(
                                    state = state,
                                    currentStep = detailStep,
                                    selectedEntityCd = detailEntityCd,
                                    selectedEntityName = detailEntityName,
                                    selectedProjectNo = detailProjectNo,
                                    selectedProjectName = detailProjectName,
                                    onSelectBu = { cd, name ->
                                        detailEntityCd = cd
                                        detailEntityName = name
                                        detailProjectNo = null
                                        detailProjectName = null
                                        detailStep = DetailDrillStep.SELECT_PROJECT
                                        viewModel.ensureEntityScopeForDetail(cd, name)
                                    },
                                    onSelectProject = { projNo, projName ->
                                        detailProjectNo = projNo
                                        detailProjectName = projName
                                        detailStep = DetailDrillStep.PROJECT_DETAIL
                                    },
                                    onBackToBuList = {
                                        detailStep = DetailDrillStep.SELECT_BU
                                        detailEntityCd = null
                                        detailEntityName = null
                                        detailProjectNo = null
                                        detailProjectName = null
                                    },
                                    onBackToProjectList = {
                                        detailStep = DetailDrillStep.SELECT_PROJECT
                                    },
                                    onRefreshClick = viewModel::refresh,
                                    onYearClick = { showYearPicker = true },
                                    onMonthClick = { showMonthPicker = true },
                                    onStatusClick = { showStatusPicker = true },
                                    onCategoryClick = { showCategoryPicker = true },
                                    onResetClick = viewModel::resetFilters,
                                    offlineBanner = offlineBannerComposable
                                )
                            }

                            ExecutiveTab.ACCOUNT -> {
                                ExecutiveAccountTab(
                                    userEmail = userEmail,
                                    userDisplayName = userDisplayName,
                                    avatarUri = avatarUri,
                                    isUpdatingProfile = isUpdatingProfile,
                                    profileMessage = profileMessage,
                                    onUpdateDisplayName = onUpdateDisplayName,
                                    onUpdateAvatar = onUpdateAvatar,
                                    onRemoveAvatar = onRemoveAvatar,
                                    onClearProfileMessage = onClearProfileMessage,
                                    onLogoutClick = { showLogoutDialog = true }
                                )
                            }
                        }
                    }
                }

                // Centered 3-Tab Frosted Glass Capsule (Report | Detail | Account)
                ExecutiveBottomGlassDock(
                    selectedTab = selectedTab,
                    onSelectTab = { newTab ->
                        if (newTab == ExecutiveTab.DETAIL && selectedTab != ExecutiveTab.DETAIL) {
                            detailStep = DetailDrillStep.SELECT_BU
                            detailEntityCd = null
                            detailEntityName = null
                            detailProjectNo = null
                            detailProjectName = null
                        }
                        selectedTab = newTab
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }

        // Full-Page Choose BU Pop-Up with Full-Bleed Image Cards
        if (showEntitySheet) {
            EntityPickerFullPageDialog(
                entities = state.allEntities.ifEmpty { state.filterOptions.entities },
                allProjects = state.allProjects.ifEmpty { state.filterOptions.projects },
                selectedEntityCd = state.filterState.entityCd,
                onSelectEntity = { cd, label ->
                    viewModel.selectEntity(cd, label)
                },
                onDismiss = { showEntitySheet = false }
            )
        }

        // Filter & Detail Dialogs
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
                projects = activeEntityProjects,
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
