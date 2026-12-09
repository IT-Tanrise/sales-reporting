package com.example.reporting_sales.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reporting_sales.data.IfcaDashboardAggregator
import com.example.reporting_sales.data.IfcaDashboardUiState
import com.example.reporting_sales.data.IfcaFilterState
import com.example.reporting_sales.data.MonthlyCollectionPoint
import com.example.reporting_sales.data.PaymentStatusType
import com.example.reporting_sales.data.ProjectAnalyticsItem
import com.example.reporting_sales.data.StatusSummaryMetric
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.data.remote.SalesReportSummary
import com.example.reporting_sales.ui.theme.Reporting_salesTheme
import com.example.reporting_sales.ui.theme.TanriseColors

private val SectionProjectColors = listOf(
    Color(0xFF0B7066),
    Color(0xFF0284C7),
    Color(0xFFD97706),
    Color(0xFF7C3AED),
    Color(0xFFE11D48)
)

internal data class BuHierarchyGroup(
    val entityCd: String,
    val entityName: String,
    val totalScheduled: Double,
    val totalCashRealized: Double,
    val totalCashOutstanding: Double,
    val totalUnits: Int,
    val projects: List<ProjectAnalyticsItem>
)

internal fun buildBuHierarchyGroups(state: IfcaDashboardUiState): List<BuHierarchyGroup> {
    val entityNameByCd = state.allEntities.associate {
        it.entityCd.trim() to resolveEntityDisplayName(it)
    }
    val projectToEntityCd = state.allProjects.associate {
        it.projectNo.trim() to it.entityCd.trim()
    }
    val debtorsByProject = state.debtors.groupBy { it.projectNo.trim() }

    val enrichedProjects = if (state.projectAnalytics.isNotEmpty()) {
        state.projectAnalytics.map { proj ->
            val projNo = proj.projectNo.trim()
            val projDebtors = debtorsByProject[projNo].orEmpty()
            val resolvedEntityCd = proj.entityCd.trim()
                .ifBlank { projectToEntityCd[projNo].orEmpty() }
                .ifBlank { projDebtors.firstOrNull()?.entityCd?.trim().orEmpty() }
                .ifBlank { "OTHER" }
            val resolvedEntityName = proj.entityName
                .replace("\r", "")
                .replace("\n", " ")
                .trim()
                .ifBlank { entityNameByCd[resolvedEntityCd].orEmpty() }
                .ifBlank {
                    projDebtors.firstOrNull()?.entityName
                        ?.replace("\r", "")
                        ?.replace("\n", " ")
                        ?.trim()
                        .orEmpty()
                }
                .ifBlank { if (resolvedEntityCd == "OTHER") "Unit Bisnis Lainnya" else "BU $resolvedEntityCd" }

            val cashReal = if (proj.cashRealized > 0.0 || projDebtors.isEmpty()) {
                proj.cashRealized
            } else {
                projDebtors.sumOf { it.totalCashRealized }
            }
            val cashOut = (proj.scheduled - cashReal).coerceAtLeast(0.0)
            val cashRate = when {
                proj.cashCollectionRate > 0.0 -> proj.cashCollectionRate
                proj.scheduled > 0.0 && cashReal > 0.0 -> (cashReal / proj.scheduled) * 100.0
                else -> 0.0
            }

            proj.copy(
                entityCd = resolvedEntityCd,
                entityName = resolvedEntityName,
                cashRealized = cashReal,
                cashOutstanding = cashOut,
                cashCollectionRate = cashRate
            )
        }
    } else if (state.debtors.isNotEmpty()) {
        val totalSchedAll = state.debtors.sumOf { it.totalScheduled }.coerceAtLeast(1.0)
        state.debtors
            .groupBy { it.projectNo.trim() }
            .filterKeys { it.isNotBlank() }
            .entries
            .mapIndexed { idx, (projNo, list) ->
                val sched = list.sumOf { it.totalScheduled }
                val real = list.sumOf { it.totalRealized }
                val out = list.sumOf { it.totalOutstanding }
                val cashReal = list.sumOf { it.totalCashRealized }
                val cashOut = (sched - cashReal).coerceAtLeast(0.0)
                val cd = list.firstOrNull()?.entityCd?.trim().orEmpty().ifBlank { "OTHER" }
                val entName = list.firstOrNull()?.entityName?.trim().orEmpty()
                    .ifBlank { entityNameByCd[cd] ?: "BU $cd" }
                val pName = list.firstOrNull()?.projectName?.trim().orEmpty().ifBlank { projNo }
                ProjectAnalyticsItem(
                    projectNo = projNo,
                    projectName = pName,
                    unitCount = list.size,
                    termCount = list.sumOf { it.totalTerms },
                    scheduled = sched,
                    realized = real,
                    outstanding = out,
                    collectionRate = if (sched > 0.0) (real / sched) * 100.0 else 0.0,
                    sharePercent = ((sched / totalSchedAll) * 100.0).toFloat(),
                    color = SectionProjectColors[idx % SectionProjectColors.size],
                    entityCd = cd,
                    entityName = entName,
                    cashRealized = cashReal,
                    cashOutstanding = cashOut,
                    cashCollectionRate = if (sched > 0.0) (cashReal / sched) * 100.0 else 0.0
                )
            }
    } else {
        emptyList()
    }

    return enrichedProjects
        .groupBy { it.entityCd }
        .map { (cd, projs) ->
            val sortedProjs = projs.sortedByDescending { it.scheduled }
            BuHierarchyGroup(
                entityCd = cd,
                entityName = sortedProjs.firstOrNull()?.entityName ?: "BU $cd",
                totalScheduled = sortedProjs.sumOf { it.scheduled },
                totalCashRealized = sortedProjs.sumOf { it.cashRealized },
                totalCashOutstanding = sortedProjs.sumOf { proj ->
                    (proj.scheduled - proj.cashRealized).coerceAtLeast(0.0)
                },
                totalUnits = sortedProjs.sumOf { it.unitCount },
                projects = sortedProjs
            )
        }
        .sortedByDescending { it.totalScheduled }
}

// =====================================================================
// SECTION 1: 5 SUMMARY CARDS (Sales, Cash In, Belum Terbayar, Unit Terjual, Stok)
// =====================================================================

@Composable
internal fun ReportSummaryCards(
    summary: SalesReportSummary
) {
    val salesAmount = summary.totalScheduled
    val cashInAmount = summary.totalCashRealized
    val belumMasukAmount = (salesAmount - cashInAmount).coerceAtLeast(0.0)
    val cashInRate = if (salesAmount > 0.0) (cashInAmount / salesAmount) * 100.0 else 0.0
    val belumMasukRate = if (salesAmount > 0.0) (belumMasukAmount / salesAmount) * 100.0 else 0.0
    val cashInRatio = if (salesAmount > 0.0) (cashInAmount / salesAmount).toFloat().coerceIn(0f, 1f) else 0f

    val belumBayarTagihan = summary.totalOutstanding.coerceAtMost(belumMasukAmount)
    val menungguCairAmount = (belumMasukAmount - belumBayarTagihan).coerceAtLeast(0.0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // CARD 1: SALES (Bersih tanpa sapaan, tanpa foto PP, tanpa termin)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 7.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xF5053832),
                                Color(0xF00A5C53),
                                Color(0xEB149B8E)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                TanriseColors.GoldAccent.copy(alpha = 0.72f),
                                Color(0x44FFFFFF)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = Color(0x18FFFFFF),
                        radius = h * 0.65f,
                        center = Offset(w * 0.92f, h * 0.2f)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp)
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
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(0x28FDE68A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = TanriseColors.GoldSoft,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "SALES",
                                color = TanriseColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0x24FDE68A),
                            border = BorderStroke(1.dp, TanriseColors.GoldSoft.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = if (summary.totalUnits > 0) {
                                    "${summary.totalUnits} unit terjual"
                                } else {
                                    "Total Penjualan"
                                },
                                color = TanriseColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = IfcaDashboardAggregator.formatRupiah(salesAmount, concise = true),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0x2EFFFFFF))
                    ) {
                        if (cashInRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(cashInRatio)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xFF5EEAD4),
                                                TanriseColors.GoldSoft
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Cash In ${IfcaDashboardAggregator.formatRupiah(cashInAmount, concise = true)} (${IfcaDashboardAggregator.formatPercent(cashInRate)}) • Belum terbayar ${IfcaDashboardAggregator.formatRupiah(belumMasukAmount, concise = true)}",
                        color = Color(0xFFCCFBF1),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // CARD 2: CASH IN (Uang yang sudah benar-benar masuk)
        GlassSurfaceCard(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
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
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(TanriseColors.TealTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = TanriseColors.TealDark,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "CASH IN",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = TanriseColors.PositiveBg,
                    border = BorderStroke(1.dp, TanriseColors.Positive.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "${IfcaDashboardAggregator.formatPercent(cashInRate)} masuk",
                        color = TanriseColors.Positive,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = IfcaDashboardAggregator.formatRupiah(cashInAmount, concise = true),
                color = TanriseColors.TealDeepest,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            ReportStripedProgressTrack(
                ratio = cashInRatio,
                fillColor = TanriseColors.TealPrimary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Uang sudah masuk dari total Sales ${IfcaDashboardAggregator.formatRupiah(salesAmount, concise = true)}",
                color = TanriseColors.TextMuted,
                fontSize = 11.sp
            )
        }

        // CARD 3: BELUM TERBAYAR (Uang yang belum masuk, termasuk yang masih menunggu cair)
        GlassSurfaceCard(
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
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
                            .size(28.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(TanriseColors.DangerBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = TanriseColors.Danger,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = "BELUM TERBAYAR",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.7.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = TanriseColors.DangerBg,
                    border = BorderStroke(1.dp, TanriseColors.Danger.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = "${IfcaDashboardAggregator.formatPercent(belumMasukRate)} belum masuk",
                        color = TanriseColors.Danger,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = IfcaDashboardAggregator.formatRupiah(belumMasukAmount, concise = true),
                color = TanriseColors.Danger,
                fontSize = 25.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            val unpaidSubtitle = when {
                menungguCairAmount > 0.0 && belumBayarTagihan > 0.0 ->
                    "Belum bayar ${IfcaDashboardAggregator.formatRupiah(belumBayarTagihan, concise = true)} • Menunggu cair ${IfcaDashboardAggregator.formatRupiah(menungguCairAmount, concise = true)}"
                menungguCairAmount > 0.0 ->
                    "Masih menunggu pencairan bank / KPR"
                else ->
                    "Kurang ${IfcaDashboardAggregator.formatRupiah(belumMasukAmount, concise = true)} dari Sales ${IfcaDashboardAggregator.formatRupiah(salesAmount, concise = true)}"
            }
            Text(
                text = unpaidSubtitle,
                color = TanriseColors.TextMuted,
                fontSize = 11.sp
            )
        }

        // CARD 4 & CARD 5: UNIT TERJUAL & STOK
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // UNIT TERJUAL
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${summary.totalUnits} unit",
                    color = TanriseColors.TealDeepest,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${summary.totalCustomers} pembeli",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // STOK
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = summary.totalStock?.let { "$it unit" } ?: "—",
                    color = TanriseColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (summary.totalStock != null) "Unit siap jual" else "Menunggu data stok",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// =====================================================================
// SECTION 2: BAR CHART (Sales vs Cash In + Plain Shortfall Text)
// =====================================================================

@Composable
internal fun SalesVsCashInBarChartCard(
    monthlyTrend: List<MonthlyCollectionPoint>
) {
    val salesBarColor = TanriseColors.Amber
    val cashInBarColor = TanriseColors.TealPrimary

    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Sales vs Cash In",
                    color = TanriseColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Ketuk batang bulan untuk lihat selisihnya",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TanriseColors.SoftMintPanel),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = TanriseColors.TealDark,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(salesBarColor)
                )
                Text(
                    text = "Sales",
                    color = TanriseColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(cashInBarColor)
                )
                Text(
                    text = "Cash In",
                    color = TanriseColors.TealDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (monthlyTrend.isEmpty() || monthlyTrend.all { it.scheduledMillions <= 0.0 && it.cashRealizedMillions <= 0.0 }) {
            Text(
                text = "Belum ada data bulanan pada filter aktif.",
                color = TanriseColors.TextMuted,
                fontSize = 12.sp
            )
            return@GlassSurfaceCard
        }

        var selectedIdx by remember(monthlyTrend) { mutableStateOf<Int?>(null) }
        var showAllMonthsDropdown by remember(monthlyTrend) { mutableStateOf(false) }

        val maxVal = remember(monthlyTrend) {
            (monthlyTrend.maxOfOrNull { maxOf(it.scheduledMillions, it.cashRealizedMillions) } ?: 10.0) * 1.12
        }

        val isPreview = LocalInspectionMode.current
        val progress = remember { Animatable(if (isPreview) 1f else 0f) }
        LaunchedEffect(monthlyTrend, isPreview) {
            if (isPreview) {
                progress.snapTo(1f)
            } else {
                progress.snapTo(0f)
                progress.animateTo(1f, tween(700, easing = FastOutSlowInEasing))
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp)
                    .pointerInput(monthlyTrend) {
                        detectTapGestures { offset ->
                            val idx = ((offset.x / size.width) * monthlyTrend.size)
                                .toInt()
                                .coerceIn(0, monthlyTrend.lastIndex)
                            selectedIdx = if (selectedIdx == idx) null else idx
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val topPad = 10.dp.toPx()
                    val bottomPad = 4.dp.toPx()
                    val chartH = (h - topPad - bottomPad).coerceAtLeast(10f)
                    val slotW = w / monthlyTrend.size.coerceAtLeast(1)

                    for (i in 0..3) {
                        val y = topPad + (chartH / 3f) * i
                        drawLine(
                            color = Color(0xFFEAF2F0),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    monthlyTrend.forEachIndexed { idx, pt ->
                        val slotLeft = idx * slotW
                        if (idx == selectedIdx) {
                            drawRoundRect(
                                color = Color(0x180B7066),
                                topLeft = Offset(slotLeft + 1.dp.toPx(), 0f),
                                size = Size((slotW - 2.dp.toPx()).coerceAtLeast(2f), h),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                        }

                        val barW = (slotW * 0.30f).coerceIn(4.dp.toPx(), 10.dp.toPx())
                        val gap = (slotW * 0.08f).coerceAtLeast(1.5.dp.toPx())
                        val groupW = barW * 2f + gap
                        val groupStart = slotLeft + (slotW - groupW) / 2f

                        val salesRatio = (pt.scheduledMillions / maxVal).toFloat().coerceIn(0f, 1f) * progress.value
                        val cashRatio = (pt.cashRealizedMillions / maxVal).toFloat().coerceIn(0f, 1f) * progress.value

                        val salesH = if (pt.scheduledMillions > 0.0) (chartH * salesRatio).coerceAtLeast(3.dp.toPx()) else 0f
                        val cashH = if (pt.cashRealizedMillions > 0.0) (chartH * cashRatio).coerceAtLeast(3.dp.toPx()) else 0f

                        if (salesH > 0f) {
                            drawRoundRect(
                                color = salesBarColor,
                                topLeft = Offset(groupStart, topPad + chartH - salesH),
                                size = Size(barW, salesH),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }
                        if (cashH > 0f) {
                            drawRoundRect(
                                color = cashInBarColor,
                                topLeft = Offset(groupStart + barW + gap, topPad + chartH - cashH),
                                size = Size(barW, cashH),
                                cornerRadius = CornerRadius(3.dp.toPx())
                            )
                        }
                    }
                }
            }

            // Clickable 12-Month X-Axis Labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                monthlyTrend.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIdx
                    Text(
                        text = pt.label,
                        color = if (isSel) TanriseColors.TealDark else TanriseColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) TanriseColors.TealTint else Color.Transparent)
                            .clickable { selectedIdx = if (selectedIdx == idx) null else idx }
                            .padding(horizontal = 3.dp, vertical = 2.dp)
                    )
                }
            }

            // Inline Tapped Month Detail (No jadwal count + Clear shortfall)
            val tappedPt = selectedIdx?.let { monthlyTrend.getOrNull(it) }
            AnimatedVisibility(
                visible = tappedPt != null,
                enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
            ) {
                if (tappedPt != null) {
                    val salesRp = tappedPt.scheduledMillions * 1_000_000.0
                    val cashRp = tappedPt.cashRealizedMillions * 1_000_000.0
                    val diffRp = (salesRp - cashRp).coerceAtLeast(0.0)
                    val paidRatio = if (salesRp > 0.0) (cashRp / salesRp).toFloat().coerceIn(0f, 1f) else 0f
                    val paidPct = if (salesRp > 0.0) (cashRp / salesRp) * 100.0 else 0.0

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF6FAF9),
                        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bulan ${tappedPt.label}",
                                    color = TanriseColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(TanriseColors.TealDeepest)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${IfcaDashboardAggregator.formatPercent(paidPct)} masuk",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFE7EFEF))
                                            .clickable { selectedIdx = null },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Tutup detail bulan",
                                            tint = TanriseColors.TextSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            ReportStripedProgressTrack(
                                ratio = paidRatio,
                                fillColor = cashInBarColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                            )

                            val gapCaption = when {
                                salesRp <= 0.0 -> "Belum ada penjualan pada bulan ini"
                                diffRp <= 0.0 -> "Sudah masuk penuh 100% dari Sales ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}"
                                else -> "Kurang ${IfcaDashboardAggregator.formatRupiah(diffRp, concise = true)} dari Sales ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}"
                            }
                            Text(
                                text = gapCaption,
                                color = if (diffRp > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Sales", color = TanriseColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(salesRp, concise = true),
                                        color = salesBarColor,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Cash In", color = TanriseColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(cashRp, concise = true),
                                        color = TanriseColors.TealDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Kurang", color = TanriseColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(diffRp, concise = true),
                                        color = if (diffRp > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expandable 12-Month Breakdown Dropdown (No jadwal count + Clear shortfall text)
            ReportExpandDropdownButton(
                expanded = showAllMonthsDropdown,
                expandLabel = "Lihat rincian 12 bulan",
                collapseLabel = "Tutup rincian bulanan",
                onClick = { showAllMonthsDropdown = !showAllMonthsDropdown }
            )

            AnimatedVisibility(
                visible = showAllMonthsDropdown,
                enter = expandVertically(tween(260)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(220)) + fadeOut(tween(180))
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF6FAF9),
                    border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        monthlyTrend.forEachIndexed { idx, pt ->
                            val salesRp = pt.scheduledMillions * 1_000_000.0
                            val cashRp = pt.cashRealizedMillions * 1_000_000.0
                            val diffRp = (salesRp - cashRp).coerceAtLeast(0.0)
                            val ratio = if (salesRp > 0.0) (cashRp / salesRp).toFloat().coerceIn(0f, 1f) else 0f
                            val pct = if (salesRp > 0.0) (cashRp / salesRp) * 100.0 else 0.0

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedIdx = idx }
                                    .padding(vertical = 3.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = pt.label,
                                        color = TanriseColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Cash In ${IfcaDashboardAggregator.formatRupiah(cashRp, concise = true)} / Sales ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}",
                                        color = TanriseColors.TealDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                ReportStripedProgressTrack(
                                    ratio = ratio,
                                    fillColor = cashInBarColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                                val rowNote = when {
                                    salesRp <= 0.0 -> "Belum ada penjualan"
                                    diffRp > 0.0 -> "Kurang ${IfcaDashboardAggregator.formatRupiah(diffRp, concise = true)} dari ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)} (${IfcaDashboardAggregator.formatPercent(pct)})"
                                    else -> "Penuh 100% dari ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}"
                                }
                                Text(
                                    text = rowNote,
                                    color = if (diffRp > 0.0) TanriseColors.TextSecondary else TanriseColors.Positive,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (idx < monthlyTrend.lastIndex) {
                                HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.6f))
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// SECTION 3: SIMPLE INDENTED BU -> PROYEK DROPDOWN (No Popups, Minimalist)
// =====================================================================

@Composable
internal fun SimpleBuProjectDropdownCard(
    buGroups: List<BuHierarchyGroup>,
    singleBuFilter: Boolean,
    initialExpandAll: Boolean = false
) {
    var expandedBuCds by remember(buGroups, singleBuFilter, initialExpandAll) {
        mutableStateOf(
            if (initialExpandAll || buGroups.size == 1 || singleBuFilter) {
                buGroups.map { it.entityCd }.toSet()
            } else {
                emptySet()
            }
        )
    }
    var expandedProjectKeys by remember(buGroups, initialExpandAll) {
        mutableStateOf(
            if (initialExpandAll) {
                buGroups.flatMap { bu ->
                    bu.projects.map { proj -> "${bu.entityCd}:${proj.projectNo}" }
                }.toSet()
            } else {
                emptySet()
            }
        )
    }
    var showAllBus by remember(buGroups, initialExpandAll) { mutableStateOf(initialExpandAll) }

    val allBuCds = remember(buGroups) { buGroups.map { it.entityCd }.toSet() }
    val allProjectKeys = remember(buGroups) {
        buGroups.flatMap { bu ->
            bu.projects.map { proj -> "${bu.entityCd}:${proj.projectNo}" }
        }.toSet()
    }
    val isViewAllActive = allBuCds.isNotEmpty() &&
        expandedBuCds.containsAll(allBuCds) &&
        expandedProjectKeys.containsAll(allProjectKeys)

    val visibleBus = if (showAllBus || buGroups.size <= 5) buGroups else buGroups.take(5)

    GlassSurfaceCard(
        modifier = Modifier.padding(horizontal = 18.dp),
        cornerRadius = 24.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Per BU & Proyek",
                    color = TanriseColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Ketuk BU / Proyek atau Buka Semua",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            if (buGroups.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (isViewAllActive) {
                                expandedBuCds = emptySet()
                                expandedProjectKeys = emptySet()
                            } else {
                                showAllBus = true
                                expandedBuCds = allBuCds
                                expandedProjectKeys = allProjectKeys
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isViewAllActive) TanriseColors.TealDark else TanriseColors.SoftMintPanel,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isViewAllActive) TanriseColors.TealDark else TanriseColors.SoftMintBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isViewAllActive) "Tutup Semua" else "Buka Semua",
                            color = if (isViewAllActive) Color.White else TanriseColors.TealDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = if (isViewAllActive) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isViewAllActive) "Tutup Semua" else "Buka Semua",
                            tint = if (isViewAllActive) Color.White else TanriseColors.TealDark,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (buGroups.isEmpty()) {
            Text(
                text = "Belum ada data BU / Proyek untuk filter aktif.",
                color = TanriseColors.TextMuted,
                fontSize = 12.sp
            )
            return@GlassSurfaceCard
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            visibleBus.forEach { bu ->
                val isBuExpanded = bu.entityCd in expandedBuCds
                val buLogoHint = bu.projects.firstOrNull()?.projectName.orEmpty()
                val buPhotoRes = remember(bu.entityCd, bu.entityName, buLogoHint) {
                    resolveBuPhotoRes(
                        entityCd = if (bu.entityCd == "OTHER") "" else bu.entityCd,
                        displayName = bu.entityName,
                        photoHint = buLogoHint
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isBuExpanded) Color(0xFFF6FAF9) else Color(0xFFFAFDFC),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isBuExpanded) TanriseColors.TealPrimary.copy(alpha = 0.45f) else TanriseColors.SoftMintBorder
                    )
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // LEVEL 1: BU dengan Foto Kawasan + Logo Resmi
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .clip(
                                    if (isBuExpanded) {
                                        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)
                                    } else {
                                        RoundedCornerShape(18.dp)
                                    }
                                )
                                .background(
                                    Brush.linearGradient(
                                        listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                                    )
                                )
                                .clickable {
                                    expandedBuCds = if (isBuExpanded) {
                                        expandedBuCds - bu.entityCd
                                    } else {
                                        expandedBuCds + bu.entityCd
                                    }
                                }
                        ) {
                            if (buPhotoRes != null) {
                                Image(
                                    painter = painterResource(id = buPhotoRes),
                                    contentDescription = bu.entityName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color(0xE0042F2A),
                                                Color(0xBF064E3B),
                                                Color(0x55042F2A)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                BuLogoBadge(
                                    entityCd = if (bu.entityCd == "OTHER") null else bu.entityCd,
                                    displayName = bu.entityName,
                                    sizeDp = 38,
                                    logoHint = buLogoHint
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = bu.entityName,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${bu.projects.size} proyek",
                                            color = Color(0xFFCCFBF1),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.94f))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (bu.totalCashOutstanding > 0.0) {
                                                    "Belum terbayar ${IfcaDashboardAggregator.formatRupiah(bu.totalCashOutstanding, concise = true)}"
                                                } else {
                                                    "Sudah lunas"
                                                },
                                                color = if (bu.totalCashOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isBuExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Buka ${bu.entityName}",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // LEVEL 2: PROYEK (Menjorok ke dalam di bawah BU, dengan thumbnail foto proyek)
                        AnimatedVisibility(
                            visible = isBuExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                bu.projects.forEach { proj ->
                                    val projectKey = "${bu.entityCd}:${proj.projectNo}"
                                    val isProjExpanded = projectKey in expandedProjectKeys
                                    val projUnpaid = (proj.scheduled - proj.cashRealized).coerceAtLeast(0.0)
                                    val projPhotoRes = remember(proj.projectNo, proj.projectName, bu.entityCd) {
                                        resolveProjectPhotoRes(
                                            projectNo = proj.projectNo,
                                            projectName = proj.projectName,
                                            entityCd = if (bu.entityCd == "OTHER") "" else bu.entityCd
                                        )
                                    }
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.White,
                                        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        expandedProjectKeys = if (isProjExpanded) {
                                                            expandedProjectKeys - projectKey
                                                        } else {
                                                            expandedProjectKeys + projectKey
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(54.dp)
                                                        .height(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(proj.color.copy(alpha = 0.16f))
                                                        .border(
                                                            1.dp,
                                                            TanriseColors.SoftMintBorder,
                                                            RoundedCornerShape(10.dp)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (projPhotoRes != null) {
                                                        Image(
                                                            painter = painterResource(id = projPhotoRes),
                                                            contentDescription = proj.projectName,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Default.HomeWork,
                                                            contentDescription = null,
                                                            tint = proj.color,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = proj.projectName,
                                                        color = TanriseColors.TextPrimary,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = if (projUnpaid > 0.0) {
                                                            "Belum terbayar ${IfcaDashboardAggregator.formatRupiah(projUnpaid, concise = true)}"
                                                        } else {
                                                            "Sudah lunas"
                                                        },
                                                        color = if (projUnpaid > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Icon(
                                                    imageVector = if (isProjExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                                    contentDescription = "Rincian ${proj.projectName}",
                                                    tint = TanriseColors.TextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            // LEVEL 3: RINGKASAN PROYEK (Menjorok lebih ke dalam: Unit Terjual, Sales, Revenue, Belum Terbayar)
                                            AnimatedVisibility(
                                                visible = isProjExpanded,
                                                enter = expandVertically(tween(200)) + fadeIn(tween(160)),
                                                exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(start = 22.dp, end = 12.dp, bottom = 10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    HorizontalDivider(color = TanriseColors.Border.copy(alpha = 0.65f))
                                                    ReportStatRow(
                                                        label = "Unit Terjual",
                                                        value = "${proj.unitCount} unit"
                                                    )
                                                    ReportStatRow(
                                                        label = "Sales",
                                                        value = IfcaDashboardAggregator.formatRupiah(proj.scheduled, concise = true)
                                                    )
                                                    ReportStatRow(
                                                        label = "Revenue",
                                                        value = IfcaDashboardAggregator.formatRupiah(proj.cashRealized, concise = true),
                                                        valueColor = TanriseColors.TealDark
                                                    )
                                                    ReportStatRow(
                                                        label = "Belum Terbayar",
                                                        value = IfcaDashboardAggregator.formatRupiah(projUnpaid, concise = true),
                                                        valueColor = if (projUnpaid > 0.0) TanriseColors.Danger else TanriseColors.Positive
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

            if (buGroups.size > 5) {
                ReportExpandDropdownButton(
                    expanded = showAllBus,
                    expandLabel = "Lihat semua BU (${buGroups.size})",
                    collapseLabel = "Tampilkan ringkas",
                    onClick = { showAllBus = !showAllBus }
                )
            }
        }
    }
}

@Composable
private fun ReportStatRow(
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
private fun ReportExpandDropdownButton(
    expanded: Boolean,
    expandLabel: String,
    collapseLabel: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = TanriseColors.SoftMintPanel,
        border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (expanded) collapseLabel else expandLabel,
                color = TanriseColors.TealDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = TanriseColors.TealDark,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
internal fun ReportStripedProgressTrack(
    ratio: Float,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.clip(RoundedCornerShape(5.dp))
    ) {
        val w = size.width
        val h = size.height
        drawRect(color = Color(0xFFEAEFEF))
        val stripeStep = 7.dp.toPx()
        var x = -h
        while (x < w + h) {
            drawLine(
                color = Color(0xFFD7E2E0),
                start = Offset(x, h),
                end = Offset(x + h, 0f),
                strokeWidth = 2.dp.toPx()
            )
            x += stripeStep
        }
        val fillW = (w * ratio.coerceIn(0f, 1f))
        if (fillW > 0f) {
            drawRoundRect(
                color = fillColor,
                size = Size(fillW, h),
                cornerRadius = CornerRadius(5.dp.toPx())
            )
        }
    }
}

// =====================================================================
// PREVIEWS
// =====================================================================

internal fun previewSampleUiState(withEntity: Boolean = false): IfcaDashboardUiState =
    IfcaDashboardUiState(
        isLoading = false,
        filterState = IfcaFilterState(
            year = 2026,
            entityCd = if (withEntity) "0033" else null,
            entityLabel = if (withEntity) "PT Taman Dayu" else null
        ),
        allEntities = listOf(
            EntityOptionDto("0033", "PT Taman Dayu"),
            EntityOptionDto("0027", "Grand Sunrise")
        ),
        allProjects = listOf(
            ProjectOptionDto("0033010", "The Taman Dayu", "0033"),
            ProjectOptionDto("0033011", "Elevare Boulevard", "0033"),
            ProjectOptionDto("0027001", "Grand Sunrise", "0027")
        ),
        summary = SalesReportSummary(
            totalScheduled = 283_780_000_000.0,
            totalRealized = 273_920_000_000.0,
            totalOutstanding = 9_860_000_000.0,
            collectionRate = 96.5,
            totalCashRealized = 268_600_000_000.0,
            totalCashOutstanding = 15_180_000_000.0,
            cashCollectionRate = 94.6,
            totalCustomers = 248,
            totalUnits = 312,
            totalStock = 148,
            totalSchedules = 425
        ),
        statusMetrics = listOf(
            StatusSummaryMetric(PaymentStatusType.LUNAS, 184, 210_000_000_000.0, 210_000_000_000.0, 0.0),
            StatusSummaryMetric(PaymentStatusType.SEBAGIAN, 96, 63_920_000_000.0, 58_600_000_000.0, 5_320_000_000.0),
            StatusSummaryMetric(PaymentStatusType.BELUM_BAYAR, 32, 9_860_000_000.0, 0.0, 9_860_000_000.0)
        ),
        projectAnalytics = listOf(
            ProjectAnalyticsItem(
                projectNo = "0033010",
                projectName = "The Taman Dayu",
                unitCount = 160,
                termCount = 210,
                scheduled = 150_000_000_000.0,
                realized = 146_000_000_000.0,
                outstanding = 4_000_000_000.0,
                collectionRate = 97.3,
                sharePercent = 52.8f,
                color = Color(0xFF0B7066),
                entityCd = "0033",
                entityName = "PT Taman Dayu",
                cashRealized = 144_200_000_000.0,
                cashOutstanding = 5_800_000_000.0,
                cashCollectionRate = 96.1
            ),
            ProjectAnalyticsItem(
                projectNo = "0033011",
                projectName = "Elevare Boulevard",
                unitCount = 92,
                termCount = 135,
                scheduled = 82_500_000_000.0,
                realized = 79_000_000_000.0,
                outstanding = 3_500_000_000.0,
                collectionRate = 95.8,
                sharePercent = 29.1f,
                color = Color(0xFF0284C7),
                entityCd = "0033",
                entityName = "PT Taman Dayu",
                cashRealized = 77_400_000_000.0,
                cashOutstanding = 5_100_000_000.0,
                cashCollectionRate = 93.8
            ),
            ProjectAnalyticsItem(
                projectNo = "0027001",
                projectName = "Grand Sunrise",
                unitCount = 60,
                termCount = 80,
                scheduled = 51_280_000_000.0,
                realized = 48_920_000_000.0,
                outstanding = 2_360_000_000.0,
                collectionRate = 95.4,
                sharePercent = 18.1f,
                color = Color(0xFFD97706),
                entityCd = "0027",
                entityName = "Grand Sunrise",
                cashRealized = 47_000_000_000.0,
                cashOutstanding = 4_280_000_000.0,
                cashCollectionRate = 91.7
            )
        ),
        monthlyTrend = listOf(
            MonthlyCollectionPoint(1, "Jan", 11000.0, 9800.0, 25, 9200.0),
            MonthlyCollectionPoint(2, "Feb", 12500.0, 11200.0, 30, 10800.0),
            MonthlyCollectionPoint(3, "Mar", 11800.0, 10200.0, 28, 9800.0),
            MonthlyCollectionPoint(4, "Apr", 13200.0, 12000.0, 32, 11400.0),
            MonthlyCollectionPoint(5, "Mei", 14100.0, 12600.0, 36, 12100.0),
            MonthlyCollectionPoint(6, "Jun", 15600.0, 14100.0, 40, 13400.0),
            MonthlyCollectionPoint(7, "Jul", 10580.0, 8100.0, 54, 7730.0),
            MonthlyCollectionPoint(8, "Agu", 16200.0, 14800.0, 42, 14200.0),
            MonthlyCollectionPoint(9, "Sep", 13000.0, 11200.0, 35, 10500.0),
            MonthlyCollectionPoint(10, "Okt", 11500.0, 10300.0, 29, 9800.0),
            MonthlyCollectionPoint(11, "Nov", 15000.0, 14200.0, 44, 13800.0),
            MonthlyCollectionPoint(12, "Des", 9000.0, 7600.0, 30, 7200.0)
        )
    )

@Preview(showBackground = true, widthDp = 412, heightDp = 1280)
@Composable
private fun PreviewReportSectionsOnly() {
    val sample = previewSampleUiState(withEntity = false)
    val buHierarchy = buildBuHierarchyGroups(sample)
    Reporting_salesTheme {
        GlassAmbientBackground {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ReportSummaryCards(summary = sample.summary)
                SalesVsCashInBarChartCard(monthlyTrend = sample.monthlyTrend)
                SimpleBuProjectDropdownCard(
                    buGroups = buHierarchy,
                    singleBuFilter = false
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 1280)
@Composable
private fun PreviewReportGlassDashboard() {
    Reporting_salesTheme {
        GlassAmbientBackground {
            ExecutiveReportTab(
                userEmail = "owner@tanrise.com",
                userDisplayName = "Pak Hermanto",
                avatarUri = null,
                state = previewSampleUiState(withEntity = false),
                onOpenEntitySheet = {},
                onRefreshClick = {},
                onOpenYearPicker = {},
                onOpenMonthPicker = {},
                onOpenProjectPicker = {},
                onOpenStatusPicker = {},
                onOpenCategoryPicker = {},
                onResetFilters = {}
            )
            ExecutiveBottomGlassDock(
                selectedTab = ExecutiveTab.REPORT,
                onSelectTab = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 960)
@Composable
private fun PreviewBuProjectDropdownExpanded() {
    val sample = previewSampleUiState(withEntity = false)
    val buHierarchy = buildBuHierarchyGroups(sample)
    Reporting_salesTheme {
        GlassAmbientBackground {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            ) {
                SimpleBuProjectDropdownCard(
                    buGroups = buHierarchy,
                    singleBuFilter = false,
                    initialExpandAll = true
                )
            }
        }
    }
}
