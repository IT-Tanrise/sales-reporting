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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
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
import com.example.reporting_sales.ui.theme.TealBright
import kotlin.math.ceil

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
                .ifBlank { if (resolvedEntityCd == "OTHER") "Other Business Unit" else "BU $resolvedEntityCd" }

            val cashReal = if (proj.realized > 0.0 || projDebtors.isEmpty()) {
                proj.realized
            } else {
                projDebtors.sumOf { it.totalRealized }
            }
            val cashOut = (proj.scheduled - cashReal).coerceAtLeast(0.0)
            val cashRate = when {
                proj.collectionRate > 0.0 -> proj.collectionRate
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
                val cashOut = (sched - real).coerceAtLeast(0.0)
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
                    cashRealized = real,
                    cashOutstanding = cashOut,
                    cashCollectionRate = if (sched > 0.0) (real / sched) * 100.0 else 0.0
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
// SECTION 1: SUMMARY CARDS (Sales + Units Sold & Stock)
// =====================================================================

@Composable
internal fun ReportSummaryCards(
    summary: SalesReportSummary
) {
    val salesAmount = summary.totalScheduled
    val cashInAmount = summary.totalRealized
    val outstandingAmount = (salesAmount - cashInAmount).coerceAtLeast(0.0)
    val cashInRate = if (salesAmount > 0.0) (cashInAmount / salesAmount) * 100.0 else 0.0
    val cashInRatio = if (salesAmount > 0.0) (cashInAmount / salesAmount).toFloat().coerceIn(0f, 1f) else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // CARD 1: SALES (Tanrise Logo Teal Theme Hero Card)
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
                                TanriseColors.TealPrimary, // #0B7066 (Logo base)
                                TealBright,                // #149B8E (Logo mid)
                                TanriseColors.TealSoft     // #78C7BF (Logo peak)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                TanriseColors.TealSoft.copy(alpha = 0.90f),
                                Color(0x66FFFFFF)
                            )
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = Color(0x22FFFFFF),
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
                                    .background(Color(0x2EFFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = "SALES",
                                color = TanriseColors.TealTint,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = Color(0x45053832),
                            border = BorderStroke(1.dp, Color(0x66FFFFFF))
                        ) {
                            Text(
                                text = if (summary.totalUnits > 0) {
                                    "${summary.totalUnits} units sold"
                                } else {
                                    "Total Sales"
                                },
                                color = Color.White,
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
                            .background(Color(0x36FFFFFF))
                    ) {
                        if (cashInRatio > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(cashInRatio)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color.White)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Cash In ${IfcaDashboardAggregator.formatRupiah(cashInAmount, concise = true)} (${IfcaDashboardAggregator.formatPercent(cashInRate)}) • Outstanding ${IfcaDashboardAggregator.formatRupiah(outstandingAmount, concise = true)}",
                        color = TanriseColors.TealTint,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // UNITS SOLD & STOCK ROW
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // UNITS SOLD (Soft Pastel Mint: #ECFDF5 bg, #D1FAE5 icon box, #0F766E text & icon)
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${summary.totalUnits} units",
                    color = Color(0xFF0F766E),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${summary.totalCustomers} buyers",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // STOCK (Soft Pastel Mint: #ECFDF5 bg, #D1FAE5 icon box, #0F766E text & icon)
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

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = summary.totalStock?.let { "$it units" } ?: "—",
                    color = Color(0xFF0F766E),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (summary.totalStock != null) "Units available" else "Awaiting stock data",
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
// SECTION 2: BAR CHART (Sales [Soft Blue] vs Cash In [Soft Green], Y-Axis per 2B)
// =====================================================================

@Composable
internal fun SalesVsCashInBarChartCard(
    monthlyTrend: List<MonthlyCollectionPoint>
) {
    val salesBarColor = TanriseColors.SalesBlue
    val cashInBarColor = TanriseColors.CashInGreen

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
                    text = "Tap a month bar to view variance",
                    color = TanriseColors.TextMuted,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(TanriseColors.SalesBlueBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                    contentDescription = null,
                    tint = TanriseColors.SalesBlueDark,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(salesBarColor)
                )
                Text(
                    text = "Sales",
                    color = TanriseColors.SalesBlueDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(cashInBarColor)
                )
                Text(
                    text = "Cash In",
                    color = TanriseColors.CashInGreenDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (
            monthlyTrend.isEmpty() ||
            monthlyTrend.all {
                it.scheduledMillions <= 0.0 && it.realizedMillions <= 0.0
            }
        ) {
            Text(
                text = "No monthly data for the active filter.",
                color = TanriseColors.TextMuted,
                fontSize = 12.sp
            )
            return@GlassSurfaceCard
        }

        var selectedIdx by remember(monthlyTrend) { mutableStateOf<Int?>(null) }
        var showAllMonthsDropdown by remember(monthlyTrend) { mutableStateOf(false) }

        // Y-axis increments per 2B (2,000 millions)
        val stepMillions = 2_000.0
        val maxDataMillions = remember(monthlyTrend) {
            monthlyTrend.maxOfOrNull { maxOf(it.scheduledMillions, it.realizedMillions) } ?: 0.0
        }
        val totalSteps = remember(maxDataMillions) {
            ceil(maxOf(maxDataMillions, stepMillions) / stepMillions).toInt().coerceAtLeast(1)
        }
        val yAxisMax = totalSteps * stepMillions
        val labelStepInterval = remember(totalSteps) {
            if (totalSteps <= 11) 1 else ((totalSteps + 9) / 10)
        }
        val yAxisWidth = 34.dp
        val textMeasurer = rememberTextMeasurer()
        val yLabelStyle = remember {
            TextStyle(
                color = TanriseColors.TextMuted,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold
            )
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .pointerInput(monthlyTrend) {
                        val yAxisPx = yAxisWidth.toPx()
                        detectTapGestures { offset ->
                            val plotW = (size.width - yAxisPx).coerceAtLeast(1f)
                            val relX = (offset.x - yAxisPx).coerceIn(0f, plotW - 0.01f)
                            val idx = ((relX / plotW) * monthlyTrend.size)
                                .toInt()
                                .coerceIn(0, monthlyTrend.lastIndex)
                            selectedIdx = if (selectedIdx == idx) null else idx
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val yAxisPx = yAxisWidth.toPx()
                    val plotW = (size.width - yAxisPx).coerceAtLeast(10f)
                    val h = size.height
                    val topPad = 10.dp.toPx()
                    val bottomPad = 8.dp.toPx()
                    val chartH = (h - topPad - bottomPad).coerceAtLeast(10f)
                    val slotW = plotW / monthlyTrend.size.coerceAtLeast(1)

                    for (s in 0..totalSteps) {
                        val ratioFromBottom = s.toFloat() / totalSteps.toFloat()
                        val y = topPad + chartH * (1f - ratioFromBottom)
                        val isMajorTick = (s == 0) || (s == totalSteps) || (s % labelStepInterval == 0)

                        drawLine(
                            color = if (s == 0) Color(0xFFD5E3E0) else Color(0xFFEAF2F0),
                            start = Offset(yAxisPx, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.dp.toPx()
                        )

                        if (isMajorTick) {
                            val label = if (s == 0) "0" else "${s * 2}B"
                            val measured = textMeasurer.measure(text = label, style = yLabelStyle)
                            val textX = (yAxisPx - 6.dp.toPx() - measured.size.width).coerceAtLeast(0f)
                            val textY = (y - measured.size.height / 2f)
                                .coerceIn(0f, (h - measured.size.height).coerceAtLeast(0f))
                            drawText(
                                textLayoutResult = measured,
                                topLeft = Offset(textX, textY)
                            )
                        }
                    }

                    monthlyTrend.forEachIndexed { idx, pt ->
                        val slotLeft = yAxisPx + idx * slotW
                        if (idx == selectedIdx) {
                            drawRoundRect(
                                color = TanriseColors.SalesBlue.copy(alpha = 0.12f),
                                topLeft = Offset(slotLeft + 1.dp.toPx(), 0f),
                                size = Size((slotW - 2.dp.toPx()).coerceAtLeast(2f), h),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                        }

                        val barW = (slotW * 0.30f).coerceIn(3.5.dp.toPx(), 9.dp.toPx())
                        val gap = (slotW * 0.08f).coerceAtLeast(1.5.dp.toPx())
                        val groupW = barW * 2f + gap
                        val groupStart = slotLeft + (slotW - groupW) / 2f

                        val cashInMillions = pt.realizedMillions
                        val salesRatio = (pt.scheduledMillions / yAxisMax).toFloat().coerceIn(0f, 1f) * progress.value
                        val cashRatio = (cashInMillions / yAxisMax).toFloat().coerceIn(0f, 1f) * progress.value

                        val salesH = if (pt.scheduledMillions > 0.0) (chartH * salesRatio).coerceAtLeast(3.dp.toPx()) else 0f
                        val cashH = if (cashInMillions > 0.0) (chartH * cashRatio).coerceAtLeast(3.dp.toPx()) else 0f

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

            // Clickable 12-Month X-Axis Labels aligned with chart plot area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = yAxisWidth),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                monthlyTrend.forEachIndexed { idx, pt ->
                    val isSel = idx == selectedIdx
                    Text(
                        text = pt.label,
                        color = if (isSel) TanriseColors.SalesBlueDark else TanriseColors.TextMuted,
                        fontSize = 9.sp,
                        fontWeight = if (isSel) FontWeight.ExtraBold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSel) TanriseColors.SalesBlueBg else Color.Transparent)
                            .clickable { selectedIdx = if (selectedIdx == idx) null else idx }
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                    )
                }
            }

            // Inline Tapped Month Detail
            val tappedPt = selectedIdx?.let { monthlyTrend.getOrNull(it) }
            AnimatedVisibility(
                visible = tappedPt != null,
                enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                exit = shrinkVertically(tween(200)) + fadeOut(tween(180))
            ) {
                if (tappedPt != null) {
                    val salesRp = tappedPt.scheduledMillions * 1_000_000.0
                    val cashInRp = tappedPt.realizedMillions * 1_000_000.0
                    val diffRp = (salesRp - cashInRp).coerceAtLeast(0.0)
                    val excessRp = (cashInRp - salesRp).coerceAtLeast(0.0)
                    val paidRatio = when {
                        salesRp > 0.0 -> (cashInRp / salesRp).toFloat().coerceIn(0f, 1f)
                        cashInRp > 0.0 -> 1f
                        else -> 0f
                    }
                    val paidPct = if (salesRp > 0.0) (cashInRp / salesRp) * 100.0 else 0.0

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
                                    text = tappedPt.label,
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
                                            .background(TanriseColors.CashInGreenDark)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = when {
                                                salesRp > 0.0 -> "${IfcaDashboardAggregator.formatPercent(paidPct)} collected"
                                                cashInRp > 0.0 -> "Cash In"
                                                else -> "0.0% collected"
                                            },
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
                                            contentDescription = "Close month detail",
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
                                salesRp <= 0.0 && cashInRp > 0.0 ->
                                    "Cash In ${IfcaDashboardAggregator.formatRupiah(cashInRp, concise = true)} from prior-month schedules"
                                salesRp <= 0.0 ->
                                    "No sales recorded this month"
                                excessRp > 0.5 ->
                                    "Cash In exceeded monthly sales by +${IfcaDashboardAggregator.formatRupiah(excessRp, concise = true)} (${IfcaDashboardAggregator.formatPercent(paidPct)})"
                                diffRp <= 0.0 ->
                                    "100% collected of ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)} Sales"
                                else ->
                                    "Outstanding ${IfcaDashboardAggregator.formatRupiah(diffRp, concise = true)} of ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)} Sales"
                            }
                            Text(
                                text = gapCaption,
                                color = if (diffRp > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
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
                                        color = TanriseColors.SalesBlueDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(salesRp, concise = false),
                                        color = TanriseColors.TextMuted,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "Cash In", color = TanriseColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(cashInRp, concise = true),
                                        color = TanriseColors.CashInGreenDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(cashInRp, concise = false),
                                        color = TanriseColors.TextMuted,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(text = "Outstanding", color = TanriseColors.TextMuted, fontSize = 10.sp)
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(diffRp, concise = true),
                                        color = if (diffRp > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(diffRp, concise = false),
                                        color = TanriseColors.TextMuted,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Expandable 12-Month Breakdown Dropdown
            ReportExpandDropdownButton(
                expanded = showAllMonthsDropdown,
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
                            val cashInRp = pt.realizedMillions * 1_000_000.0
                            val diffRp = (salesRp - cashInRp).coerceAtLeast(0.0)
                            val excessRp = (cashInRp - salesRp).coerceAtLeast(0.0)
                            val ratio = when {
                                salesRp > 0.0 -> (cashInRp / salesRp).toFloat().coerceIn(0f, 1f)
                                cashInRp > 0.0 -> 1f
                                else -> 0f
                            }
                            val pct = if (salesRp > 0.0) (cashInRp / salesRp) * 100.0 else 0.0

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
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Sales ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = false)}",
                                            color = TanriseColors.SalesBlueDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Cash In ${IfcaDashboardAggregator.formatRupiah(cashInRp, concise = false)}",
                                            color = TanriseColors.CashInGreenDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                ReportStripedProgressTrack(
                                    ratio = ratio,
                                    fillColor = cashInBarColor,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                )
                                val rowNote = when {
                                    salesRp <= 0.0 && cashInRp > 0.0 ->
                                        "Cash In ${IfcaDashboardAggregator.formatRupiah(cashInRp, concise = true)} from prior-month schedules"
                                    salesRp <= 0.0 ->
                                        "No sales"
                                    excessRp > 0.5 ->
                                        "Exceeded monthly sales by +${IfcaDashboardAggregator.formatRupiah(excessRp, concise = true)} (${IfcaDashboardAggregator.formatPercent(pct)})"
                                    diffRp > 0.0 ->
                                        "Outstanding ${IfcaDashboardAggregator.formatRupiah(diffRp, concise = true)} of ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)} (${IfcaDashboardAggregator.formatPercent(pct)})"
                                    else ->
                                        "100% collected of ${IfcaDashboardAggregator.formatRupiah(salesRp, concise = true)}"
                                }
                                Text(
                                    text = rowNote,
                                    color = if (diffRp > 0.0) TanriseColors.TextSecondary else TanriseColors.CashInGreenDark,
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

@Composable
private fun ReportExpandDropdownButton(
    expanded: Boolean,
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
                text = if (expanded) "Hide monthly breakdown" else "View 12-month breakdown",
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
            MonthlyCollectionPoint(5, "May", 14100.0, 12600.0, 36, 12100.0),
            MonthlyCollectionPoint(6, "Jun", 15600.0, 14100.0, 40, 13400.0),
            MonthlyCollectionPoint(7, "Jul", 10580.0, 8100.0, 54, 7730.0),
            MonthlyCollectionPoint(8, "Aug", 16200.0, 14800.0, 42, 14200.0),
            MonthlyCollectionPoint(9, "Sep", 13000.0, 11200.0, 35, 10500.0),
            MonthlyCollectionPoint(10, "Oct", 11500.0, 10300.0, 29, 9800.0),
            MonthlyCollectionPoint(11, "Nov", 15000.0, 14200.0, 44, 13800.0),
            MonthlyCollectionPoint(12, "Dec", 9000.0, 7600.0, 30, 7200.0)
        )
    )

@Preview(showBackground = true, widthDp = 412, heightDp = 1280)
@Composable
private fun PreviewReportSectionsOnly() {
    val sample = previewSampleUiState(withEntity = false)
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
