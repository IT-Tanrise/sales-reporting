package com.example.reporting_sales.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.ui.theme.TanriseColors
import java.util.Locale

enum class ExecutiveTab(
    val label: String,
    val icon: ImageVector
) {
    REPORT("Report", Icons.Default.BarChart),
    DETAIL("Detail", Icons.Default.Insights),
    ACCOUNT("Account", Icons.Default.Person)
}

internal fun resolveOwnerName(displayName: String, userEmail: String): String {
    val cleanDisplay = displayName.trim()
    if (cleanDisplay.isNotBlank()) return cleanDisplay
    val raw = userEmail.substringBefore("@").trim()
    if (raw.isBlank()) return "Owner"
    return raw.split(".", "_", "-")
        .filter { it.isNotBlank() }
        .joinToString(" ") { part ->
            part.replaceFirstChar { ch ->
                if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString()
            }
        }
        .ifBlank { "Owner" }
}

internal fun resolveEntityDisplayName(entity: EntityOptionDto): String {
    val name = entity.entityName?.trim().orEmpty()
    return if (name.isNotBlank()) name else "BU ${entity.entityCd}"
}

internal fun ownerStatusLabel(type: PaymentStatusType): String = when (type) {
    PaymentStatusType.LUNAS -> "Lunas"
    PaymentStatusType.SEBAGIAN -> "Cicilan"
    PaymentStatusType.BELUM_BAYAR -> "Belum Bayar"
}

// =====================================================================
// AMBIENT BLUR GLASS BACKGROUND & FROSTED SURFACE CONTAINERS
// =====================================================================

@Composable
fun GlassAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val blurModifier = if (!isPreview && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(56.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF3F8F7))
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x38149B8E), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.08f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.88f, h * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x2C2DD4BF), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.36f),
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.10f, h * 0.36f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x22D4AF37), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.76f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.82f, h * 0.76f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x240B7066), Color.Transparent),
                    center = Offset(w * 0.16f, h * 0.92f),
                    radius = w * 0.56f
                ),
                radius = w * 0.56f,
                center = Offset(w * 0.16f, h * 0.92f)
            )
        }
        content()
    }
}

@Composable
fun GlassSurfaceCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    alpha: Float = 0.86f,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.White.copy(alpha = alpha),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = 0.95f),
                    TanriseColors.SoftMintBorder.copy(alpha = 0.85f)
                )
            )
        ),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun OwnerAvatarCircle(
    displayName: String,
    avatarUri: String?,
    sizeDp: Int,
    fontSizeSp: Int = 18
) {
    val initial = remember(displayName) {
        displayName.trim().firstOrNull()?.uppercase() ?: "T"
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(TanriseColors.TealDark, Color(0xFF149B8E))
                )
            )
            .border(2.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(avatarUri),
                contentDescription = "Foto Profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                color = Color.White,
                fontSize = fontSizeSp.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// =====================================================================
// UNIFIED TOP EXECUTIVE FILTER CARD STRIP (Always at Top!)
// =====================================================================

@Composable
internal fun TopUnifiedFilterStrip(
    filterState: IfcaFilterState,
    buLogoHint: String = "",
    onBuClick: () -> Unit = {},
    onYearClick: () -> Unit,
    onMonthClick: () -> Unit,
    onProjectClick: () -> Unit = {},
    onStatusClick: () -> Unit,
    onCategoryClick: () -> Unit = {},
    showBuFilter: Boolean = true,
    showProjectFilter: Boolean = true,
    showCategoryFilter: Boolean = false,
    onResetClick: () -> Unit
) {
    val hasCustomFilter = filterState.year != 2026 ||
        filterState.month != null ||
        (showBuFilter && !filterState.entityCd.isNullOrBlank()) ||
        (showProjectFilter && filterState.projectNo != null) ||
        filterState.status != null ||
        (showCategoryFilter && filterState.category != null)

    val isBuActive = !filterState.entityCd.isNullOrBlank()
    val buValueLabel = remember(filterState.entityLabel, filterState.entityCd, isBuActive) {
        val raw = filterState.entityLabel?.trim().orEmpty()
        val code = filterState.entityCd?.trim().orEmpty()
        when {
            !isBuActive -> "Semua BU"
            raw.isNotBlank() -> raw
            code.isNotBlank() -> "BU $code"
            else -> "BU Aktif"
        }
    }

    val monthName = monthLabelShort(filterState.month)
    val statusLabel = when (filterState.status) {
        "lunas" -> "Lunas"
        "sebagian" -> "Cicilan"
        "belum_bayar" -> "Belum Bayar"
        else -> "Semua"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TopFilterCardPill(
            label = "TAHUN",
            value = filterState.year?.toString() ?: "Semua",
            icon = Icons.Default.CalendarToday,
            accentColor = TanriseColors.TealPrimary,
            isActive = filterState.year != null,
            onClick = onYearClick
        )
        TopFilterCardPill(
            label = "BULAN",
            value = monthName,
            icon = Icons.Default.DateRange,
            accentColor = TanriseColors.InfoBlue,
            isActive = filterState.month != null,
            onClick = onMonthClick
        )
        if (showBuFilter) {
            TopBuFilterCardPill(
                entityCd = filterState.entityCd,
                value = buValueLabel,
                logoHint = buLogoHint,
                isActive = isBuActive,
                onClick = onBuClick
            )
        }
        if (showProjectFilter) {
            TopFilterCardPill(
                label = "PROYEK",
                value = filterState.projectLabel ?: "Semua",
                icon = Icons.Default.Apartment,
                accentColor = Color(0xFF0F766E),
                isActive = filterState.projectNo != null,
                onClick = onProjectClick
            )
        }
        TopFilterCardPill(
            label = "STATUS",
            value = statusLabel,
            icon = Icons.Default.Verified,
            accentColor = TanriseColors.Positive,
            isActive = filterState.status != null,
            onClick = onStatusClick
        )
        if (showCategoryFilter) {
            TopFilterCardPill(
                label = "SKEMA",
                value = filterState.category ?: "Semua",
                icon = Icons.Default.Payments,
                accentColor = TanriseColors.Amber,
                isActive = filterState.category != null,
                onClick = onCategoryClick
            )
        }

        if (hasCustomFilter) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(15.dp))
                    .clickable(onClick = onResetClick),
                shape = RoundedCornerShape(15.dp),
                color = TanriseColors.AmberBg,
                border = BorderStroke(1.dp, TanriseColors.GoldAccent.copy(alpha = 0.65f)),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = "Reset filter",
                        tint = TanriseColors.TealDeepest,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Reset",
                        color = TanriseColors.TealDeepest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBuFilterCardPill(
    entityCd: String?,
    value: String,
    logoHint: String = "",
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isActive) 1.3.dp else 1.dp,
            brush = Brush.linearGradient(
                if (isActive) {
                    listOf(TanriseColors.GoldAccent.copy(alpha = 0.90f), TanriseColors.GoldSoft.copy(alpha = 0.75f))
                } else {
                    listOf(Color.White, TanriseColors.SoftMintBorder)
                }
            )
        ),
        shadowElevation = if (isActive) 5.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isActive) {
                        Brush.linearGradient(
                            listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFFF3FAF8))
                        )
                    }
                )
                .padding(start = 7.dp, end = 9.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                BuLogoBadge(
                    entityCd = if (isActive) entityCd else null,
                    displayName = value,
                    sizeDp = 26,
                    logoHint = if (isActive) logoHint else ""
                )

                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(
                        text = "FILTER BU",
                        color = if (isActive) TanriseColors.GoldSoft else TanriseColors.TealPrimary,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        lineHeight = 9.sp
                    )
                    Text(
                        text = value,
                        color = if (isActive) Color.White else TanriseColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 13.sp,
                        modifier = Modifier.widthIn(max = 112.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Pilih BU",
                    tint = if (isActive) TanriseColors.GoldSoft else TanriseColors.TealDark,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun TopFilterCardPill(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(15.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (isActive) 1.3.dp else 1.dp,
            brush = Brush.linearGradient(
                if (isActive) {
                    listOf(TanriseColors.GoldAccent.copy(alpha = 0.85f), TanriseColors.GoldSoft.copy(alpha = 0.70f))
                } else {
                    listOf(Color.White, TanriseColors.SoftMintBorder)
                }
            )
        ),
        shadowElevation = if (isActive) 5.dp else 2.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    if (isActive) {
                        Brush.linearGradient(
                            listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFFF6FAF9))
                        )
                    }
                )
                .padding(start = 7.dp, end = 9.dp, top = 6.dp, bottom = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (isActive) Color(0x28FDE68A) else accentColor.copy(alpha = 0.13f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isActive) TanriseColors.GoldSoft else accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    Text(
                        text = label,
                        color = if (isActive) TanriseColors.GoldSoft else TanriseColors.TextMuted,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.6.sp,
                        lineHeight = 9.sp
                    )
                    Text(
                        text = value,
                        color = if (isActive) Color.White else TanriseColors.TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 13.sp,
                        modifier = Modifier.widthIn(max = 104.dp)
                    )
                }

                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (isActive) TanriseColors.GoldSoft else TanriseColors.TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

// =====================================================================
// TAB 1: REPORT — Summary Cards + Sales vs Cash In Bar Chart + Simple BU -> Proyek Dropdown
// =====================================================================

@Suppress("UNUSED_PARAMETER")
@Composable
fun ExecutiveReportTab(
    userEmail: String,
    userDisplayName: String,
    avatarUri: String?,
    state: IfcaDashboardUiState,
    onOpenEntitySheet: () -> Unit,
    onRefreshClick: () -> Unit,
    onOpenYearPicker: () -> Unit,
    onOpenMonthPicker: () -> Unit,
    onOpenProjectPicker: () -> Unit,
    onOpenStatusPicker: () -> Unit,
    onOpenCategoryPicker: () -> Unit = {},
    onResetFilters: () -> Unit,
    offlineBanner: @Composable (() -> Unit)? = null,
    errorBanner: @Composable (() -> Unit)? = null
) {
    val summary = state.summary
    val isPreview = LocalInspectionMode.current
    var showContent by remember { mutableStateOf(isPreview) }
    val pullState = rememberPullToRefreshState()

    LaunchedEffect(Unit) {
        showContent = true
    }

    val buHierarchy = remember(
        state.projectAnalytics,
        state.allProjects,
        state.allEntities,
        state.debtors
    ) {
        buildBuHierarchyGroups(state)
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
                AppTopNameHeader()

                val buLogoHint = remember(state.filterState.entityCd, state.allProjects) {
                    val activeCd = state.filterState.entityCd?.trim().orEmpty()
                    if (activeCd.isBlank()) ""
                    else state.allProjects
                        .filter { it.entityCd.trim().equals(activeCd, ignoreCase = true) }
                        .joinToString(" ") { it.projectName }
                }
                TopUnifiedFilterStrip(
                    filterState = state.filterState,
                    buLogoHint = buLogoHint,
                    onBuClick = onOpenEntitySheet,
                    onYearClick = onOpenYearPicker,
                    onMonthClick = onOpenMonthPicker,
                    onProjectClick = onOpenProjectPicker,
                    onStatusClick = onOpenStatusPicker,
                    onCategoryClick = onOpenCategoryPicker,
                    showCategoryFilter = false,
                    onResetClick = onResetFilters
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 14.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (offlineBanner != null) {
                    item { offlineBanner() }
                }
                if (errorBanner != null) {
                    item { errorBanner() }
                }

                // SECTION 1: Summary Cards (Sales -> Cash In -> Belum Terbayar -> Unit Terjual & Stok)
                item {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showContent,
                        enter = fadeIn(tween(420)) + slideInVertically(tween(420)) { -16 }
                    ) {
                        ReportSummaryCards(summary = summary)
                    }
                }

                // SECTION 2: Bar Chart (Sales vs Cash In)
                item {
                    SalesVsCashInBarChartCard(
                        monthlyTrend = state.monthlyTrend
                    )
                }

                // SECTION 3: Simple Indented BU -> Proyek Dropdown
                item {
                    SimpleBuProjectDropdownCard(
                        buGroups = buHierarchy,
                        singleBuFilter = !state.filterState.entityCd.isNullOrBlank()
                    )
                }
            }
        }
    }
}
