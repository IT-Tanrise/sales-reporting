package com.example.reporting_sales.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.reporting_sales.R
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.example.reporting_sales.ui.theme.Reporting_salesTheme
import com.example.reporting_sales.ui.theme.TanriseColors

// =====================================================================
// TAB 2: LIST — Clean App Header + BU Icon + Top Filter + Pull-to-Refresh + List
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExecutiveListTab(
    state: IfcaDashboardUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    filteredDebtors: List<SalesDebtorDto>,
    displayedDebtors: List<SalesDebtorDto>,
    showAllDebtors: Boolean,
    onToggleShowAll: () -> Unit,
    onOpenEntitySheet: () -> Unit,
    onRefreshClick: () -> Unit,
    onYearClick: () -> Unit,
    onMonthClick: () -> Unit,
    onProjectClick: () -> Unit,
    onStatusClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onResetClick: () -> Unit,
    onDebtorClick: (SalesDebtorDto) -> Unit,
    offlineBanner: @Composable (() -> Unit)? = null
) {
    val buTitle = state.filterState.entityLabel?.takeIf { it.isNotBlank() } ?: "Semua BU / PT"
    val pullState = rememberPullToRefreshState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Pinned Frosted Glass Header (App Name + Search + Top Filters with BU First)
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
                    subtitle = "$buTitle • ${filteredDebtors.size} Unit"
                )

                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Cari pembeli, unit/lot, atau proyek...",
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
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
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

                // ALL FILTERS AT THE TOP (Tahun -> Bulan -> BU -> Proyek -> Status -> Skema)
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
                    onYearClick = onYearClick,
                    onMonthClick = onMonthClick,
                    onProjectClick = onProjectClick,
                    onStatusClick = onStatusClick,
                    onCategoryClick = onCategoryClick,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (offlineBanner != null) {
                    item { offlineBanner() }
                }

                if (displayedDebtors.isEmpty() && state.errorMessage == null) {
                    item {
                        GlassSurfaceCard(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            cornerRadius = 20.dp
                        ) {
                            Text(
                                text = if (searchQuery.isNotBlank()) {
                                    "Tidak ada unit yang cocok dengan \"$searchQuery\"."
                                } else {
                                    "Belum ada data unit pada kombinasi filter ini."
                                },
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
                        items = displayedDebtors,
                        key = { idx, it -> "$idx-${it.entityCd}-${it.projectNo}-${it.debtorAcct}-${it.lotNo}" }
                    ) { _, debtor ->
                        Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                            OwnerDebtorAccordionCard(
                                debtor = debtor,
                                onOpenPopupDetail = { onDebtorClick(debtor) }
                            )
                        }
                    }
                }

                if (filteredDebtors.size > 15 && searchQuery.isBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            OutlinedButton(
                                onClick = onToggleShowAll,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, TanriseColors.TealPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = Color.White.copy(alpha = 0.92f),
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
}

@Composable
private fun OwnerDebtorAccordionCard(
    debtor: SalesDebtorDto,
    onOpenPopupDetail: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val statusType = PaymentStatusType.fromRaw(debtor.overallStatus)
    val displayName = debtor.customerName.trim().let {
        if (it.isBlank() || it == "-") "Pembeli (${debtor.debtorAcct})" else it
    }
    val cleanEntity = debtor.entityName
        ?.replace("\r", "")
        ?.replace("\n", " ")
        ?.trim()
        .orEmpty()
    val progressRatio = (debtor.collectionRate / 100.0).toFloat().coerceIn(0f, 1f)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenPopupDetail),
        shape = RoundedCornerShape(22.dp),
        color = Color.White.copy(alpha = 0.88f),
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(listOf(Color.White, TanriseColors.SoftMintBorder))
        ),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    Text(
                        text = "${debtor.projectName.trim()} • Lot ${debtor.lotNo}",
                        color = TanriseColors.TealPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(statusType.bgColor)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = ownerStatusLabel(statusType),
                        color = statusType.color,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF3FAF8))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sudah Masuk",
                        color = TanriseColors.TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(debtor.totalRealized, concise = true),
                        color = TanriseColors.TealDark,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Belum Terbayar",
                        color = TanriseColors.TextMuted,
                        fontSize = 10.sp
                    )
                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding, concise = true),
                        color = if (debtor.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    text = IfcaDashboardAggregator.formatPercent(debtor.collectionRate),
                    color = TanriseColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { expanded = !expanded },
                    shape = RoundedCornerShape(10.dp),
                    color = TanriseColors.TealTint
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = if (expanded) "Tutup" else "Rincian",
                            color = TanriseColors.TealDark,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = "Rincian ringkas",
                            tint = TanriseColors.TealDark,
                            modifier = Modifier.size(14.dp)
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
                    HorizontalDivider(color = TanriseColors.Border)

                    if (cleanEntity.isNotBlank()) {
                        OwnerDetailInfoRow("Perusahaan / BU", cleanEntity)
                    }
                    OwnerDetailInfoRow(
                        "Nilai Penjualan",
                        IfcaDashboardAggregator.formatRupiah(debtor.totalScheduled, concise = false)
                    )
                    OwnerDetailInfoRow(
                        "Sudah Masuk",
                        IfcaDashboardAggregator.formatRupiah(debtor.totalRealized, concise = false)
                    )
                    OwnerDetailInfoRow(
                        "Belum Terbayar",
                        IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding, concise = false)
                    )
                    OwnerDetailInfoRow(
                        "Dana Cair Bank",
                        IfcaDashboardAggregator.formatRupiah(debtor.totalCashRealized, concise = false)
                    )
                    OwnerDetailInfoRow("Jumlah Cicilan", "${debtor.totalTerms} termin")

                    Button(
                        onClick = onOpenPopupDetail,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Lihat Jadwal Cicilan Lengkap",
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
private fun OwnerDetailInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = TanriseColors.TextSecondary,
            fontSize = 11.sp
        )
        Text(
            text = value,
            color = TanriseColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun OwnerDebtorDetailPopup(
    debtor: SalesDebtorDto,
    onDismiss: () -> Unit
) {
    val statusType = PaymentStatusType.fromRaw(debtor.overallStatus)
    val displayName = debtor.customerName.trim().let {
        if (it.isBlank() || it == "-") "Pembeli (${debtor.debtorAcct})" else it
    }
    val cleanEntity = debtor.entityName
        ?.replace("\r", "")
        ?.replace("\n", " ")
        ?.trim()
        .orEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFF6FAF9),
            shadowElevation = 24.dp,
            border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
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
                                    Color(0xFF149B8E)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${ownerStatusLabel(statusType)} • ${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)}",
                                    color = statusType.color,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28FFFFFF))
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Text(
                            text = displayName,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = buildString {
                                if (cleanEntity.isNotBlank()) append("$cleanEntity • ")
                                append("${debtor.projectName.trim()} • Lot ${debtor.lotNo}")
                            },
                            color = Color(0xFFCCFBF1),
                            fontSize = 12.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, TanriseColors.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OwnerDetailInfoRow(
                                "Total Nilai Penjualan",
                                IfcaDashboardAggregator.formatRupiah(debtor.totalScheduled, concise = false)
                            )
                            OwnerDetailInfoRow(
                                "Uang Sudah Masuk",
                                IfcaDashboardAggregator.formatRupiah(debtor.totalRealized, concise = false)
                            )
                            OwnerDetailInfoRow(
                                "Belum Terbayar",
                                IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding, concise = false)
                            )
                            HorizontalDivider(color = TanriseColors.Border)
                            OwnerDetailInfoRow(
                                "Dana Sudah Cair",
                                IfcaDashboardAggregator.formatRupiah(debtor.totalCashRealized, concise = false)
                            )
                        }
                    }

                    Text(
                        text = "Jadwal Pembayaran (${debtor.schedules.size} Termin)",
                        color = TanriseColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (debtor.schedules.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, TanriseColors.Border)
                        ) {
                            Text(
                                text = "Detail termin tidak tersedia untuk filter aktif.",
                                color = TanriseColors.TextMuted,
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        debtor.schedules.forEach { sched ->
                            OwnerScheduleAccordionRow(schedule = sched)
                        }
                    }
                }

                Surface(
                    color = Color.White,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Tutup",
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

@Composable
private fun OwnerScheduleAccordionRow(schedule: SalesScheduleDto) {
    var open by remember { mutableStateOf(false) }
    val statusType = PaymentStatusType.fromRaw(schedule.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { open = !open },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, TanriseColors.Border)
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schedule.descs?.trim()?.ifBlank { schedule.category } ?: "Termin #${schedule.seqNo}",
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
                            tint = TanriseColors.TextMuted,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = IfcaDashboardAggregator.formatDateSlash(schedule.dueDate),
                            color = TanriseColors.TextSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusType.bgColor)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = ownerStatusLabel(statusType),
                            color = statusType.color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = if (open) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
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
                    fontSize = 11.sp
                )
                Text(
                    text = "Masuk: ${IfcaDashboardAggregator.formatRupiah(schedule.allocationAmt, concise = true)}",
                    color = TanriseColors.TealDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            AnimatedVisibility(visible = open) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HorizontalDivider(color = TanriseColors.Border)
                    OwnerDetailInfoRow(
                        "Belum Terbayar",
                        IfcaDashboardAggregator.formatRupiah(schedule.balAmt, concise = false)
                    )
                    OwnerDetailInfoRow(
                        "Dana Cair",
                        IfcaDashboardAggregator.formatRupiah(schedule.cashRealizedAmt, concise = false)
                    )
                    if (!schedule.realizationDate.isNullOrBlank()) {
                        OwnerDetailInfoRow(
                            "Tanggal Pembayaran",
                            IfcaDashboardAggregator.formatDateSlash(schedule.realizationDate)
                        )
                    }
                    if (!schedule.orNo.isNullOrBlank()) {
                        OwnerDetailInfoRow("No. Bukti / OR", schedule.orNo)
                    }
                }
            }
        }
    }
}

// =====================================================================
// TAB 3: ACCOUNT — Clean App Name Header + Frosted Profile Page
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExecutiveAccountTab(
    userEmail: String,
    userDisplayName: String,
    avatarUri: String?,
    isUpdatingProfile: Boolean,
    profileMessage: String?,
    onUpdateDisplayName: (String) -> Unit,
    onUpdateAvatar: (Uri) -> Unit,
    onRemoveAvatar: () -> Unit,
    onClearProfileMessage: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val ownerName = remember(userDisplayName, userEmail) {
        resolveOwnerName(userDisplayName, userEmail)
    }
    var showEditNameDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUpdateAvatar(uri)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.86f),
            shadowElevation = 4.dp,
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.9f))
        ) {
            AppTopNameHeader(
                subtitle = "Akun Saya"
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!profileMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = TanriseColors.PositiveBg,
                        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = TanriseColors.Positive,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = profileMessage,
                                    color = TanriseColors.TealDark,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = onClearProfileMessage,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Tutup",
                                    tint = TanriseColors.TealDark,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                GlassSurfaceCard(
                    cornerRadius = 26.dp,
                    contentPadding = PaddingValues(22.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            OwnerAvatarCircle(
                                displayName = ownerName,
                                avatarUri = avatarUri,
                                sizeDp = 96,
                                fontSizeSp = 36
                            )

                            Surface(
                                modifier = Modifier
                                    .offset(x = 2.dp, y = 2.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = !isUpdatingProfile) {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                shape = CircleShape,
                                color = TanriseColors.TealDark,
                                border = BorderStroke(2.dp, Color.White),
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isUpdatingProfile) {
                                        CircularProgressIndicator(
                                            color = Color.White,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = "Ganti Foto Profil",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = ownerName,
                                color = TanriseColors.TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = userEmail.ifBlank { "owner@tanrise.com" },
                                color = TanriseColors.TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = TanriseColors.SoftMintPanel,
                                    border = BorderStroke(
                                        1.dp,
                                        TanriseColors.GoldAccent.copy(alpha = 0.55f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Verified,
                                            contentDescription = null,
                                            tint = TanriseColors.TealDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Executive Access • Tanrise Group",
                                            color = TanriseColors.TealDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color(0xFFF6FAF9),
                                    border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CloudDone,
                                            contentDescription = null,
                                            tint = TanriseColors.TealPrimary,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Portal: IFCA Live",
                                            color = TanriseColors.TealDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showEditNameDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TanriseColors.TealPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TanriseColors.TealDark)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ganti Nama",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, TanriseColors.Border),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = TanriseColors.TextPrimary)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Ganti Foto",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!avatarUri.isNullOrBlank()) {
                            TextButton(onClick = onRemoveAvatar) {
                                Text(
                                    text = "Hapus Foto Profil",
                                    color = TanriseColors.Danger,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Executive Portal Highlights & App Info
            item {
                GlassSurfaceCard(
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Report Sales Tanrise",
                                    color = TanriseColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Portal Laporan Penjualan",
                                    color = TanriseColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Image(
                                painter = painterResource(id = R.drawable.ic_tanrise_logo),
                                contentDescription = null,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        HorizontalDivider(color = TanriseColors.Border)

                        AccountExecutiveMetaRow(
                            icon = Icons.Default.CloudDone,
                            title = "Integrasi Data",
                            subtitle = "IFCA Sales & Collection Real-Time",
                            accentColor = TanriseColors.TealPrimary
                        )
                        AccountExecutiveMetaRow(
                            icon = Icons.Default.Security,
                            title = "Keamanan Sesi",
                            subtitle = "Akses terproteksi & terenkripsi",
                            accentColor = TanriseColors.Positive
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = TanriseColors.SoftMintPanel,
                            border = BorderStroke(0.8.dp, TanriseColors.SoftMintBorder)
                        ) {
                            Text(
                                text = "Tanrise Property 2026 • Version 1.0.1",
                                color = TanriseColors.TealDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 9.dp, horizontal = 12.dp)
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onLogoutClick),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF6F6),
                    shadowElevation = 2.dp,
                    border = BorderStroke(
                        width = 1.dp,
                        color = TanriseColors.Danger.copy(alpha = 0.30f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(TanriseColors.DangerBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Keluar dari Akun",
                                tint = TanriseColors.Danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Keluar dari Akun",
                                color = TanriseColors.Danger,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Akhiri sesi aktif pada perangkat ini",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditNameDialog) {
        EditDisplayNameDialog(
            currentName = ownerName,
            onSave = { newName ->
                onUpdateDisplayName(newName)
                showEditNameDialog = false
            },
            onDismiss = { showEditNameDialog = false }
        )
    }
}

@Composable
private fun AccountExecutiveMetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = TanriseColors.TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                color = TanriseColors.TextSecondary,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun EditDisplayNameDialog(
    currentName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameText by remember { mutableStateOf(currentName) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, TanriseColors.Border),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Ganti Nama Tampilan",
                    color = TanriseColors.TextPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Nama Anda") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TanriseColors.TealPrimary,
                        unfocusedBorderColor = TanriseColors.Border
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Batal", color = TanriseColors.TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(nameText) },
                        enabled = nameText.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun PreviewListGlassTab() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveListTab(
                state = previewSampleUiState(withEntity = false),
                searchQuery = "",
                onSearchQueryChange = {},
                filteredDebtors = emptyList(),
                displayedDebtors = emptyList(),
                showAllDebtors = false,
                onToggleShowAll = {},
                onOpenEntitySheet = {},
                onRefreshClick = {},
                onYearClick = {},
                onMonthClick = {},
                onProjectClick = {},
                onStatusClick = {},
                onCategoryClick = {},
                onResetClick = {},
                onDebtorClick = {}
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
private fun PreviewAccountGlassTab() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveAccountTab(
                userEmail = "owner@tanrise.com",
                userDisplayName = "Pak Hermanto",
                avatarUri = null,
                isUpdatingProfile = false,
                profileMessage = null,
                onUpdateDisplayName = {},
                onUpdateAvatar = {},
                onRemoveAvatar = {},
                onClearProfileMessage = {},
                onLogoutClick = {}
            )
            ExecutiveBottomGlassDock(
                selectedTab = ExecutiveTab.ACCOUNT,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
