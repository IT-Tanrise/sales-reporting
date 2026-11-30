package com.example.reporting_sales.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reporting_sales.R
import com.example.reporting_sales.data.CategoryAnalyticsItem
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.MonthlyCollectionPoint
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.ProjectAnalyticsItem
import com.example.reporting_sales.data.StatusSummaryMetric
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.ui.theme.TanriseColors

@Composable
fun IfcaExecutiveHeader(
    userEmail: String,
    isRefreshing: Boolean,
    isLoadingPages: Boolean,
    isOfflineData: Boolean = false,
    isFirestoreFallback: Boolean = false,
    hasError: Boolean = false,
    loadedPages: Int,
    totalPages: Int,
    totalUnits: Int,
    onRefreshClick: () -> Unit,
    onRekapClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(TanriseColors.SoftMintPanel)
                                .border(
                                    1.dp,
                                    TanriseColors.GoldAccent.copy(alpha = 0.55f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_tanrise_logo),
                                contentDescription = "Tanrise Property Logo",
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TANRISE PROPERTY",
                                color = TanriseColors.TealPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.2.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Sales Report",
                                color = TanriseColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(TanriseColors.SoftMintPanel)
                                .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(12.dp))
                                .clickable(enabled = !isRefreshing, onClick = onRefreshClick),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isRefreshing) {
                                CircularProgressIndicator(
                                    color = TanriseColors.TealPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh Data",
                                    tint = TanriseColors.TealDark,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(TanriseColors.TealDark)
                                .clickable(onClick = onRekapClick)
                                .padding(horizontal = 11.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = "Rekapitulasi",
                                    tint = TanriseColors.GoldSoft,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Rekap",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF5F6))
                                .border(
                                    1.dp,
                                    TanriseColors.Danger.copy(alpha = 0.25f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(onClick = onLogoutClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Keluar Akun",
                                tint = TanriseColors.Danger,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (userEmail.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .weight(1f, fill = false)
                                .clip(RoundedCornerShape(9.dp))
                                .background(TanriseColors.Background)
                                .border(1.dp, TanriseColors.Border, RoundedCornerShape(9.dp))
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = TanriseColors.TealPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = userEmail,
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val statusBg = when {
                        isLoadingPages || isFirestoreFallback -> TanriseColors.AmberBg
                        hasError || isOfflineData -> TanriseColors.DangerBg
                        else -> TanriseColors.SoftMintPanel
                    }
                    val statusBorder = when {
                        isLoadingPages || isFirestoreFallback -> TanriseColors.Amber.copy(alpha = 0.35f)
                        hasError || isOfflineData -> TanriseColors.Danger.copy(alpha = 0.35f)
                        else -> TanriseColors.SoftMintBorder
                    }
                    val statusDot = when {
                        isLoadingPages || isFirestoreFallback -> TanriseColors.Amber
                        hasError || isOfflineData -> TanriseColors.Danger
                        else -> TanriseColors.Positive
                    }
                    val statusTextColor = when {
                        isLoadingPages || isFirestoreFallback -> TanriseColors.Amber
                        hasError || isOfflineData -> TanriseColors.Danger
                        else -> TanriseColors.TealDark
                    }
                    val statusText = when {
                        isLoadingPages -> "Sync $loadedPages/$totalPages..."
                        isFirestoreFallback -> "Data Lama • $totalUnits Unit"
                        hasError || isOfflineData -> "Offline • 0 Unit"
                        else -> "IFCA Live • $totalUnits Unit"
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(statusBg)
                            .border(1.dp, statusBorder, RoundedCornerShape(9.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(statusDot)
                        )
                        Text(
                            text = statusText,
                            color = statusTextColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Champagne-gold hairline accent separating executive bar from dashboard canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                TanriseColors.TealTint,
                                TanriseColors.GoldAccent.copy(alpha = 0.75f),
                                TanriseColors.TealTint
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun IfcaFilterBar(
    filterState: IfcaFilterState,
    onYearClick: () -> Unit,
    onMonthClick: () -> Unit,
    onProjectClick: () -> Unit,
    onStatusClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onResetClick: () -> Unit
) {
    val hasCustomFilter = filterState.year != 2026 ||
        filterState.month != null ||
        filterState.projectNo != null ||
        filterState.status != null ||
        filterState.category != null

    val monthName = monthLabelShort(filterState.month)
    val statusLabel = when (filterState.status) {
        "lunas" -> "Lunas"
        "sebagian" -> "Sebagian"
        "belum_bayar" -> "Belum Bayar"
        else -> "Semua"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterDropdownPill(
            label = "Tahun",
            value = filterState.year?.toString() ?: "Semua",
            isActive = filterState.year != null,
            onClick = onYearClick
        )
        FilterDropdownPill(
            label = "Bulan",
            value = monthName,
            isActive = filterState.month != null,
            onClick = onMonthClick
        )
        FilterDropdownPill(
            label = "Proyek",
            value = filterState.projectLabel ?: "Semua",
            isActive = filterState.projectNo != null,
            onClick = onProjectClick
        )
        FilterDropdownPill(
            label = "Status",
            value = statusLabel,
            isActive = filterState.status != null,
            onClick = onStatusClick
        )
        FilterDropdownPill(
            label = "Termin",
            value = filterState.category ?: "Semua",
            isActive = filterState.category != null,
            onClick = onCategoryClick
        )

        if (hasCustomFilter) {
            Text(
                text = "Reset",
                color = TanriseColors.TealDark,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(TanriseColors.AmberBg)
                    .border(
                        1.dp,
                        TanriseColors.GoldAccent.copy(alpha = 0.55f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onResetClick)
                    .padding(horizontal = 11.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
private fun FilterDropdownPill(
    label: String,
    value: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) TanriseColors.TealDark else Color.White,
        border = BorderStroke(
            width = 1.dp,
            color = if (isActive) TanriseColors.TealDark else TanriseColors.Border
        ),
        shadowElevation = if (isActive) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "$label: ",
                color = if (isActive) Color(0xFFCCFBF1) else TanriseColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                color = if (isActive) Color.White else TanriseColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = if (isActive) TanriseColors.GoldSoft else TanriseColors.TextSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun IfcaHeroCard(
    state: IfcaDashboardUiState,
    modifier: Modifier = Modifier
) {
    val summary = state.summary
    val filter = state.filterState
    val periodBadge = buildString {
        append(filter.year?.toString() ?: "Semua Tahun")
        if (filter.year != null && filter.month != null) {
            append(" • ${monthLabelShort(filter.month)}")
        }
    }
    val avgPerUnit = if (summary.totalUnits > 0) {
        summary.totalScheduled / summary.totalUnits
    } else {
        0.0
    }
    val remainingReceivablePct = (100.0 - summary.collectionRate).coerceAtLeast(0.0)
    val remainingCashPct = (100.0 - summary.cashCollectionRate).coerceAtLeast(0.0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
    ) {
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
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            TanriseColors.GoldAccent.copy(alpha = 0.65f),
                            Color(0x44FFFFFF)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(TanriseColors.GoldSoft)
                            )
                            Text(
                                text = "TOTAL PENDAPATAN TERJADWAL",
                                color = Color(0xFFE0F2F0),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0x28FDE68A))
                                .border(1.dp, Color(0x66FDE68A), RoundedCornerShape(10.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = periodBadge,
                                color = TanriseColors.GoldSoft,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    if (!filter.projectLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0x26001D19))
                                .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                .padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Proyek: ${filter.projectLabel}",
                                color = TanriseColors.GoldSoft,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(summary.totalScheduled, concise = true),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.6).sp
                    )
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(summary.totalScheduled, concise = false),
                        color = Color(0xFFCCFBF1),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${summary.totalSchedules} baris jadwal • ${summary.totalUnits} unit • ${summary.totalCustomers} debitur",
                        color = Color(0xFFB2DFDB),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0x2E001D19))
                            .border(1.dp, Color(0x38FFFFFF), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "REALISASI PEMBAYARAN",
                            color = TanriseColors.GoldSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp
                        )

                        HeroFinancialRow(
                            label = "Realisasi Piutang (Alokasi)",
                            subLabel = "${IfcaDashboardAggregator.formatPercent(summary.collectionRate)} tertagih",
                            amount = IfcaDashboardAggregator.formatRupiah(summary.totalRealized, concise = false),
                            amountColor = Color(0xFFA7F3D0)
                        )

                        HeroFinancialRow(
                            label = "Realisasi Kas Cair",
                            subLabel = "${IfcaDashboardAggregator.formatPercent(summary.cashCollectionRate)} cair",
                            amount = IfcaDashboardAggregator.formatRupiah(summary.totalCashRealized, concise = false),
                            amountColor = Color(0xFFCCFBF1)
                        )

                        HorizontalDivider(color = Color(0x28FFFFFF), thickness = 1.dp)

                        HeroFinancialRow(
                            label = "Sisa Piutang",
                            subLabel = "${IfcaDashboardAggregator.formatPercent(remainingReceivablePct)} belum tertagih",
                            amount = IfcaDashboardAggregator.formatRupiah(summary.totalOutstanding, concise = false),
                            amountColor = if (summary.totalOutstanding > 0) TanriseColors.GoldSoft else Color.White
                        )

                        HeroFinancialRow(
                            label = "Sisa Belum Cair",
                            subLabel = "${IfcaDashboardAggregator.formatPercent(remainingCashPct)} belum cair",
                            amount = IfcaDashboardAggregator.formatRupiah(summary.totalCashOutstanding, concise = false),
                            amountColor = if (summary.totalCashOutstanding > 0) Color(0xFFFED7AA) else Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Collection Rate (Piutang Tertagih)",
                            color = Color(0xFFCCFBF1),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatPercent(summary.collectionRate),
                            color = Color(0xFFA7F3D0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { (summary.collectionRate / 100.0).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF6EE7B7),
                        trackColor = Color(0x33FFFFFF),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Color(0x33FFFFFF), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Customer / Debitur",
                                color = Color(0xFFCCFBF1),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${summary.totalCustomers} Debitur",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Unit & Jadwal",
                                color = Color(0xFFCCFBF1),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${summary.totalUnits} unit • ${summary.totalSchedules} jadwal",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Rata-rata / Unit",
                                color = Color(0xFFCCFBF1),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = IfcaDashboardAggregator.formatRupiah(avgPerUnit, concise = true),
                                color = TanriseColors.GoldSoft,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    if (state.isFirestoreFallback && !state.lastSyncedLocalLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Data lama (bukan live IFCA) • Ditarik ${state.lastSyncedLocalLabel}",
                            color = TanriseColors.GoldSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (state.isOfflineData && !state.lastSyncedLocalLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Mode Offline (Bukan Live) • Ditarik ${state.lastSyncedLocalLabel}",
                            color = TanriseColors.GoldSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (!summary.lastSyncedLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val localPullSuffix = state.lastSyncedLocalLabel?.let { " ($it)" }.orEmpty()
                        Text(
                            text = "Sync terakhir: ${summary.lastSyncedLabel}$localPullSuffix",
                            color = Color(0xFFB2DFDB),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Bottom champagne-gold accent rim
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
            }
        }
    }
}

@Composable
private fun HeroFinancialRow(
    label: String,
    subLabel: String,
    amount: String,
    amountColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                color = Color(0xFFCCFBF1),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = amount,
            color = amountColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun IfcaStatusQuickRow(
    metrics: List<StatusSummaryMetric>,
    selectedStatus: String?,
    isPartialSync: Boolean,
    onStatusToggle: (String) -> Unit
) {
    if (metrics.isEmpty()) return

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        metrics.forEach { metric ->
            val isSelected = selectedStatus == metric.type.apiValue
            val displayAmount = when (metric.type) {
                PaymentStatusType.LUNAS -> metric.totalRealized
                else -> metric.totalOutstanding
            }
            val amountCaption = when (metric.type) {
                PaymentStatusType.LUNAS -> "Masuk"
                else -> "Sisa"
            }

            Card(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onStatusToggle(metric.type.apiValue) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) metric.type.bgColor else Color.White
                ),
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = if (isSelected) metric.type.color else TanriseColors.Border
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 2.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(metric.type.color.copy(alpha = if (isSelected) 1f else 0.75f))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(metric.type.color)
                            )
                            Text(
                                text = metric.type.label,
                                color = metric.type.color,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = if (isPartialSync) "${metric.unitCount}+" else "${metric.unitCount} Unit",
                            color = TanriseColors.TextPrimary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Text(
                            text = "$amountCaption ${IfcaDashboardAggregator.formatRupiah(displayAmount, concise = true)}",
                            color = TanriseColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IfcaAnalyticsCard(
    projects: List<ProjectAnalyticsItem>,
    categories: List<CategoryAnalyticsItem>,
    monthlyTrend: List<MonthlyCollectionPoint>,
    selectedProjectNo: String?,
    isPartialSync: Boolean,
    onProjectClick: (projectNo: String, projectName: String) -> Unit,
    onCategoryClick: (category: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Proyek", "Termin", "Bulanan")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = TanriseColors.CardSurface),
        border = BorderStroke(1.dp, TanriseColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle executive teal-gold-teal accent line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                TanriseColors.TealPrimary,
                                TanriseColors.GoldAccent,
                                TanriseColors.TealPrimary
                            )
                        )
                    )
            )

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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (selectedTab) {
                                0 -> "Ringkasan per Proyek"
                                1 -> "Komposisi Termin"
                                else -> "Jadwal vs Realisasi Bulanan"
                            },
                            color = TanriseColors.TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isPartialSync) {
                                "Menyinkronkan seluruh halaman..."
                            } else {
                                when (selectedTab) {
                                    0 -> "Ketuk proyek untuk memfilter laporan"
                                    1 -> "Ketuk kategori untuk filter termin"
                                    else -> "Nilai terjadwal vs realisasi (dalam Miliar/Juta)"
                                }
                            },
                            color = TanriseColors.TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(TanriseColors.Background)
                            .border(1.dp, TanriseColors.Border, RoundedCornerShape(11.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        tabs.forEachIndexed { idx, title ->
                            val active = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) TanriseColors.TealDark else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = title,
                                    color = if (active) Color.White else TanriseColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Crossfade(targetState = selectedTab, label = "AnalyticsTab") { tab ->
                    when (tab) {
                        0 -> ProjectBreakdownSection(
                            projects = projects,
                            selectedProjectNo = selectedProjectNo,
                            onProjectClick = onProjectClick
                        )
                        1 -> CategoryBreakdownSection(
                            categories = categories,
                            onCategoryClick = onCategoryClick
                        )
                        else -> MonthlyCollectionBarChart(monthlyTrend = monthlyTrend)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectBreakdownSection(
    projects: List<ProjectAnalyticsItem>,
    selectedProjectNo: String?,
    onProjectClick: (String, String) -> Unit
) {
    if (projects.isEmpty()) {
        Text(
            text = "Tidak ada data proyek untuk filter ini.",
            color = TanriseColors.TextMuted,
            fontSize = 12.sp
        )
        return
    }

    var showAll by remember { mutableStateOf(false) }
    val donutSegments = remember(projects) {
        if (projects.size <= 5) {
            projects
        } else {
            val top4 = projects.take(4)
            val rest = projects.drop(4)
            val restPct = (100f - top4.sumOf { it.sharePercent.toDouble() }.toFloat()).coerceAtLeast(0f)
            val restSched = rest.sumOf { it.scheduled }
            val restReal = rest.sumOf { it.realized }
            top4 + ProjectAnalyticsItem(
                projectNo = "",
                projectName = "Lainnya (${rest.size} proyek)",
                unitCount = rest.sumOf { it.unitCount },
                termCount = rest.sumOf { it.termCount },
                scheduled = restSched,
                realized = restReal,
                outstanding = rest.sumOf { it.outstanding },
                collectionRate = if (restSched > 0) (restReal / restSched) * 100.0 else 0.0,
                sharePercent = (restPct * 10f).toInt() / 10f,
                color = Color(0xFF94A3B8)
            )
        }
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(projects) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .padding(6.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 15.dp.toPx()
                    var startAngle = -90f
                    donutSegments.forEach { seg ->
                        val sweep = (seg.sharePercent / 100f * 360f) * progress.value
                        if (sweep > 1f) {
                            drawArc(
                                color = seg.color,
                                startAngle = startAngle,
                                sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        startAngle += sweep
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${projects.size} Proyek",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "${projects.sumOf { it.unitCount }} Unit",
                        color = TanriseColors.TealDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val visible = if (showAll) projects else donutSegments
                visible.forEach { item ->
                    val selectable = item.projectNo.isNotBlank()
                    val isSelected = selectable && selectedProjectNo == item.projectNo
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) TanriseColors.SoftMintPanel else Color.Transparent)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        1.dp,
                                        TanriseColors.TealPrimary,
                                        RoundedCornerShape(10.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable(enabled = selectable) {
                                onProjectClick(item.projectNo, item.projectName)
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(item.color)
                            )
                            Column {
                                Text(
                                    text = item.projectName,
                                    color = if (isSelected) TanriseColors.TealDark else TanriseColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${IfcaDashboardAggregator.formatRupiah(item.scheduled, concise = true)} • Lunas ${IfcaDashboardAggregator.formatPercent(item.collectionRate)}",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.sharePercent}%",
                            color = TanriseColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        if (projects.size > 5) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = { showAll = !showAll }) {
                    Text(
                        text = if (showAll) "Ringkas Top 4 Proyek" else "Lihat Semua ${projects.size} Proyek",
                        color = TanriseColors.TealDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownSection(
    categories: List<CategoryAnalyticsItem>,
    onCategoryClick: (String) -> Unit
) {
    if (categories.isEmpty()) {
        Text(
            text = "Tidak ada rincian termin untuk filter ini.",
            color = TanriseColors.TextMuted,
            fontSize = 12.sp
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        categories.forEach { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(TanriseColors.SoftMintPanel)
                    .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(14.dp))
                    .clickable { onCategoryClick(item.category) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(item.color)
                        )
                        Text(
                            text = item.category,
                            color = TanriseColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "(${item.termCount} termin)",
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(item.scheduled, concise = true),
                        color = TanriseColors.TealDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                LinearProgressIndicator(
                    progress = { (item.collectionRate / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = item.color,
                    trackColor = Color.White,
                    strokeCap = StrokeCap.Round
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Masuk: ${IfcaDashboardAggregator.formatRupiah(item.realized, concise = true)} (${IfcaDashboardAggregator.formatPercent(item.collectionRate)})",
                        color = TanriseColors.TealPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Sisa: ${IfcaDashboardAggregator.formatRupiah(item.outstanding, concise = true)}",
                        color = if (item.outstanding > 0) TanriseColors.Danger else TanriseColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyCollectionBarChart(
    monthlyTrend: List<MonthlyCollectionPoint>
) {
    if (monthlyTrend.isEmpty() || monthlyTrend.all { it.scheduledMillions <= 0.0 }) {
        Text(
            text = "Belum ada jadwal termin bulanan pada filter ini.",
            color = TanriseColors.TextMuted,
            fontSize = 12.sp
        )
        return
    }

    val maxVal = remember(monthlyTrend) {
        (monthlyTrend.maxOfOrNull { maxOf(it.scheduledMillions, it.realizedMillions) } ?: 10.0) * 1.15
    }
    val progress = remember { Animatable(0f) }
    LaunchedEffect(monthlyTrend) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
    }

    val totalYearScheduled = monthlyTrend.sumOf { it.scheduledMillions } * 1_000_000.0
    val totalYearRealized = monthlyTrend.sumOf { it.realizedMillions } * 1_000_000.0

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(TanriseColors.TealSoft.copy(alpha = 0.65f))
                    )
                    Text(
                        text = "Tagihan (${IfcaDashboardAggregator.formatRupiah(totalYearScheduled, concise = true)})",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(TanriseColors.TealPrimary)
                    )
                    Text(
                        text = "Masuk (${IfcaDashboardAggregator.formatRupiah(totalYearRealized, concise = true)})",
                        color = TanriseColors.TealPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val groupWidth = width / monthlyTrend.size
                val barWidth = (groupWidth * 0.56f).coerceIn(10f, 24f)

                monthlyTrend.forEachIndexed { idx, pt ->
                    val centerX = idx * groupWidth + (groupWidth / 2f)
                    val schedHeight = if (pt.scheduledMillions <= 0.0) 2f
                    else ((pt.scheduledMillions / maxVal).toFloat() * height * progress.value).coerceAtLeast(4f)
                    val realHeight = if (pt.realizedMillions <= 0.0) 0f
                    else ((pt.realizedMillions / maxVal).toFloat() * height * progress.value).coerceAtLeast(4f)

                    drawRoundRect(
                        color = TanriseColors.TealSoft.copy(alpha = 0.55f),
                        topLeft = Offset(centerX - barWidth / 2f, height - schedHeight),
                        size = Size(barWidth, schedHeight),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )

                    if (realHeight > 0f) {
                        drawRoundRect(
                            color = TanriseColors.TealPrimary,
                            topLeft = Offset(centerX - barWidth / 2f, height - realHeight),
                            size = Size(barWidth, realHeight),
                            cornerRadius = CornerRadius(4.dp.toPx())
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            monthlyTrend.forEach { pt ->
                Text(
                    text = pt.label,
                    color = if (pt.termCount > 0) TanriseColors.TextPrimary else TanriseColors.TextMuted,
                    fontSize = 10.sp,
                    fontWeight = if (pt.termCount > 0) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun IfcaDebtorRowItem(
    debtor: SalesDebtorDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rowNumber: Int? = null
) {
    val statusType = PaymentStatusType.fromRaw(debtor.overallStatus)
    val displayName = debtor.customerName.trim().let {
        if (it.isBlank() || it == "-") "Customer (${debtor.debtorAcct})" else it
    }
    val cleanEntity = debtor.entityName
        ?.replace("\r", "")
        ?.replace("\n", " ")
        ?.trim()
        .orEmpty()
    val projectLabel = buildString {
        if (debtor.projectNo.isNotBlank()) {
            append("[${debtor.projectNo.trim()}] ")
        }
        append(debtor.projectName.trim())
    }
    val periodLabel = if (!debtor.startDate.isNullOrBlank() || !debtor.endDate.isNullOrBlank()) {
        "${IfcaDashboardAggregator.formatDateSlash(debtor.startDate)} — ${IfcaDashboardAggregator.formatDateSlash(debtor.endDate)}"
    } else {
        null
    }
    val progressRatio = (debtor.collectionRate / 100.0).toFloat().coerceIn(0f, 1f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TanriseColors.CardSurface),
        border = BorderStroke(1.dp, TanriseColors.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle top status accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(statusType.color.copy(alpha = 0.85f))
            )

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
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (rowNumber != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(TanriseColors.TealDark)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "#$rowNumber",
                                        color = Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = displayName,
                                color = TanriseColors.TextPrimary,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (cleanEntity.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = cleanEntity,
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "$projectLabel • Lot ${debtor.lotNo}",
                            color = TanriseColors.TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                append("Debitur: ${debtor.debtorAcct}")
                                if (!periodLabel.isNullOrBlank()) {
                                    append(" • $periodLabel")
                                }
                            },
                            color = TanriseColors.TextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusType.bgColor)
                            .border(
                                1.dp,
                                statusType.color.copy(alpha = 0.25f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(statusType.color)
                            )
                            Text(
                                text = statusType.label,
                                color = statusType.color,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(TanriseColors.SoftMintPanel)
                        .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    DebtorLabeledAmountRow(
                        label = "Total Tanggungan",
                        value = IfcaDashboardAggregator.formatRupiah(debtor.totalScheduled, concise = false),
                        valueColor = TanriseColors.TealDark
                    )
                    DebtorLabeledAmountRow(
                        label = "Realisasi Masuk (${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)})",
                        value = IfcaDashboardAggregator.formatRupiah(debtor.totalRealized, concise = false),
                        valueColor = TanriseColors.Positive
                    )
                    DebtorLabeledAmountRow(
                        label = "Sisa Piutang",
                        value = IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding, concise = false),
                        valueColor = if (debtor.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive
                    )
                    HorizontalDivider(
                        color = Color(0xFFDCEAE7),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                    DebtorLabeledAmountRow(
                        label = "Realisasi Cair (${IfcaDashboardAggregator.formatPercent(debtor.cashCollectionRate)})",
                        value = IfcaDashboardAggregator.formatRupiah(debtor.totalCashRealized, concise = false),
                        valueColor = TanriseColors.InfoBlue
                    )
                    if (debtor.totalCashOutstanding > 0.0 || debtor.totalCashOutstanding != debtor.totalOutstanding) {
                        DebtorLabeledAmountRow(
                            label = "Sisa Belum Cair",
                            value = IfcaDashboardAggregator.formatRupiah(debtor.totalCashOutstanding, concise = false),
                            valueColor = if (debtor.totalCashOutstanding > 0.0) TanriseColors.Amber else TanriseColors.Positive
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = statusType.color,
                        trackColor = Color(0xFFE6EFED),
                        strokeCap = StrokeCap.Round
                    )

                    Text(
                        text = "Piutang ${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)} • ${debtor.totalTerms} termin",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(TanriseColors.TealTint)
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Detail",
                            color = TanriseColors.TealDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = TanriseColors.TealDark,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DebtorLabeledAmountRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TanriseColors.TextSecondary,
            fontSize = 10.sp,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = value,
            color = valueColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun monthLabelShort(month: Int?): String = when (month) {
    1 -> "Jan"
    2 -> "Feb"
    3 -> "Mar"
    4 -> "Apr"
    5 -> "Mei"
    6 -> "Jun"
    7 -> "Jul"
    8 -> "Agu"
    9 -> "Sep"
    10 -> "Okt"
    11 -> "Nov"
    12 -> "Des"
    else -> "Semua"
}

fun monthLabelFull(month: Int?): String = when (month) {
    1 -> "Januari"
    2 -> "Februari"
    3 -> "Maret"
    4 -> "April"
    5 -> "Mei"
    6 -> "Juni"
    7 -> "Juli"
    8 -> "Agustus"
    9 -> "September"
    10 -> "Oktober"
    11 -> "November"
    12 -> "Desember"
    else -> "Semua Bulan"
}
