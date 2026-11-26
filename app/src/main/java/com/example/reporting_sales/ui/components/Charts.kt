package com.example.reporting_sales.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.reporting_sales.data.CategoryShare
import com.example.reporting_sales.data.ChartDataPoint
import com.example.reporting_sales.data.SalesDummyData
import com.example.reporting_sales.ui.theme.TanriseColors
import kotlin.math.abs

@Composable
fun InteractiveAreaChart(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier,
    selectedMonthNumber: Int? = null,
    lineColor: Color = TanriseColors.TealPrimary,
    gradientStart: Color = Color(0x4D149B8E),
    gradientEnd: Color = Color(0x00149B8E),
    targetLineColor: Color = Color(0x99D97706)
) {
    if (data.isEmpty()) return

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    val animationProgress = remember { Animatable(0f) }

    LaunchedEffect(data, selectedMonthNumber) {
        selectedIndex = selectedMonthNumber?.let { m ->
            data.indexOfFirst { it.monthNumber == m }.takeIf { it >= 0 }
        }
        animationProgress.snapTo(0f)
        animationProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing)
        )
    }

    val isAllNegative = remember(data) { data.all { it.revenue <= 0.0 } && data.any { it.revenue < 0.0 } }
    val plotValue: (ChartDataPoint) -> Double = { pt ->
        if (isAllNegative) abs(pt.revenue) else pt.revenue.coerceAtLeast(0.0)
    }

    val maxVal = remember(data, isAllNegative) {
        val maxRevenue = data.maxOfOrNull { plotValue(it) } ?: 100.0
        val maxTarget = if (isAllNegative) 0.0 else (data.maxOfOrNull { it.target } ?: 100.0)
        (maxOf(maxRevenue, maxTarget) * 1.15).coerceAtLeast(10.0)
    }

    Column(modifier = modifier) {
        // Selected Tooltip Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (selectedIndex != null && selectedIndex in data.indices) {
                val point = data[selectedIndex!!]
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(TanriseColors.SubSurface)
                        .border(1.dp, TanriseColors.Border, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(lineColor)
                            )
                            Text(
                                text = "${point.label} 2026 (${point.orders} unit)",
                                color = TanriseColors.TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Total: ${SalesDummyData.formatRupiah((point.revenue * 1_000_000).toLong(), concise = true)}",
                            color = TanriseColors.TealPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "DPP: ${SalesDummyData.formatRupiah((point.dppMillions * 1_000_000).toLong(), concise = true)} • PPN: ${SalesDummyData.formatRupiah((point.ppnMillions * 1_000_000).toLong(), concise = true)}",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = TanriseColors.TealAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sentuh grafik untuk melihat rincian DPP, PPN & Total per bulan",
                        color = TanriseColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Canvas Chart
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(data) {
                        detectTapGestures { offset ->
                            val stepX = size.width / (data.size - 1).coerceAtLeast(1)
                            val index = ((offset.x + stepX / 2) / stepX).toInt()
                            selectedIndex = if (index in data.indices) index else null
                        }
                    }
            ) {
                val width = size.width
                val height = size.height - 20f
                val count = data.size
                val stepX = if (count > 1) width / (count - 1) else width

                val gridLines = 4
                val dashedEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                for (i in 0..gridLines) {
                    val y = height * (i.toFloat() / gridLines)
                    drawLine(
                        color = Color(0xFFE2ECEA),
                        start = Offset(0f, y),
                        end = Offset(width, y),
                        strokeWidth = 1f,
                        pathEffect = dashedEffect
                    )
                }

                val progress = animationProgress.value

                val revenuePoints = data.mapIndexed { index, item ->
                    val x = index * stepX
                    val normalizedY = ((1f - (plotValue(item) / maxVal).toFloat()) * height).coerceIn(0f, height)
                    val animatedY = height - (height - normalizedY) * progress
                    Offset(x, animatedY)
                }

                if (!isAllNegative && data.any { it.target > 0.0 }) {
                    val targetPoints = data.mapIndexed { index, item ->
                        val x = index * stepX
                        val normalizedY = ((1f - (item.target / maxVal).toFloat()) * height).coerceIn(0f, height)
                        val animatedY = height - (height - normalizedY) * progress
                        Offset(x, animatedY)
                    }

                    val targetPath = Path().apply {
                        if (targetPoints.isNotEmpty()) {
                            moveTo(targetPoints.first().x, targetPoints.first().y)
                            for (i in 1 until targetPoints.size) {
                                lineTo(targetPoints[i].x, targetPoints[i].y)
                            }
                        }
                    }
                    drawPath(
                        path = targetPath,
                        color = targetLineColor,
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            cap = StrokeCap.Round
                        )
                    )
                }

                if (revenuePoints.size > 1) {
                    val fillPath = Path().apply {
                        moveTo(revenuePoints.first().x, height)
                        lineTo(revenuePoints.first().x, revenuePoints.first().y)

                        for (i in 0 until revenuePoints.size - 1) {
                            val p0 = revenuePoints[i]
                            val p1 = revenuePoints[i + 1]
                            val c1 = Offset((p0.x + p1.x) / 2, p0.y)
                            val c2 = Offset((p0.x + p1.x) / 2, p1.y)
                            cubicTo(c1.x, c1.y, c2.x, c2.y, p1.x, p1.y)
                        }

                        lineTo(revenuePoints.last().x, height)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(gradientStart, gradientEnd),
                            startY = 0f,
                            endY = height
                        )
                    )

                    val strokePath = Path().apply {
                        moveTo(revenuePoints.first().x, revenuePoints.first().y)
                        for (i in 0 until revenuePoints.size - 1) {
                            val p0 = revenuePoints[i]
                            val p1 = revenuePoints[i + 1]
                            val c1 = Offset((p0.x + p1.x) / 2, p0.y)
                            val c2 = Offset((p0.x + p1.x) / 2, p1.y)
                            cubicTo(c1.x, c1.y, c2.x, c2.y, p1.x, p1.y)
                        }
                    }

                    drawPath(
                        path = strokePath,
                        color = lineColor,
                        style = Stroke(
                            width = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }

                revenuePoints.forEachIndexed { index, point ->
                    val isSelected = (index == selectedIndex)
                    if (isSelected) {
                        drawCircle(
                            color = lineColor.copy(alpha = 0.2f),
                            radius = 14.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 6.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 4.dp.toPx(),
                            center = point
                        )
                        drawLine(
                            color = lineColor.copy(alpha = 0.45f),
                            start = Offset(point.x, 0f),
                            end = Offset(point.x, height),
                            strokeWidth = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                    } else if (count <= 7 || index % 2 == 0 || index == count - 1) {
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = point
                        )
                        drawCircle(
                            color = lineColor,
                            radius = 2.5.dp.toPx(),
                            center = point
                        )
                    }
                }
            }
        }

        // X-Axis Labels Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            data.forEachIndexed { index, item ->
                val shouldShow = when {
                    data.size <= 7 -> true
                    data.size <= 12 -> index % 2 == 0 || index == data.size - 1 || index == selectedIndex
                    else -> index % 3 == 0 || index == data.size - 1 || index == selectedIndex
                }
                if (shouldShow) {
                    Text(
                        text = item.label,
                        color = if (index == selectedIndex) TanriseColors.TealPrimary else TanriseColors.TextMuted,
                        fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun InteractiveBarChart(
    data: List<ChartDataPoint>,
    modifier: Modifier = Modifier,
    selectedMonthNumber: Int? = null,
    barColor: Color = TanriseColors.TealAccent
) {
    if (data.isEmpty()) return

    val maxVal = remember(data) {
        val maxOrders = data.maxOfOrNull { it.orders.toDouble() } ?: 10.0
        (maxOrders * 1.2).coerceAtLeast(5.0)
    }

    val progress = remember { Animatable(0f) }
    LaunchedEffect(data) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val barCount = data.size
                val groupWidth = width / barCount
                val barWidth = (groupWidth * 0.45f).coerceIn(10f, 32f)

                data.forEachIndexed { index, point ->
                    val centerX = index * groupWidth + (groupWidth / 2)
                    val barHeight = if (point.orders == 0) 2f else ((point.orders / maxVal).toFloat() * height * progress.value).coerceAtLeast(6f)
                    val barTop = height - barHeight
                    val isHighlighted = selectedMonthNumber == null || point.monthNumber == selectedMonthNumber
                    val activeColor = if (isHighlighted) barColor else barColor.copy(alpha = 0.25f)

                    drawRoundRect(
                        color = TanriseColors.SubSurface,
                        topLeft = Offset(centerX - barWidth / 2, 0f),
                        size = Size(barWidth, height),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )

                    val brush = Brush.verticalGradient(
                        colors = listOf(TanriseColors.TealPrimary.copy(alpha = if (isHighlighted) 1f else 0.3f), activeColor),
                        startY = barTop,
                        endY = height
                    )
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(centerX - barWidth / 2, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            data.forEach { point ->
                val isHighlighted = selectedMonthNumber == point.monthNumber
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${point.orders}",
                        color = if (isHighlighted) TanriseColors.TealPrimary else TanriseColors.TextPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = point.label,
                        color = if (isHighlighted) TanriseColors.TealPrimary else TanriseColors.TextMuted,
                        fontSize = 10.sp,
                        fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryDonutChart(
    categories: List<CategoryShare>,
    modifier: Modifier = Modifier,
    selectedProject: String? = null,
    onProjectClick: (String) -> Unit = {}
) {
    if (categories.isEmpty()) return

    var showAllProjects by remember { mutableStateOf(false) }

    val donutSegments = remember(categories) {
        if (categories.size <= 6) {
            categories
        } else {
            val top5 = categories.take(5)
            val rest = categories.drop(5)
            val restPct = (100f - top5.sumOf { it.percentage.toDouble() }.toFloat()).coerceAtLeast(0f)
            top5 + CategoryShare(
                rawProjectName = "",
                name = "Lainnya (${rest.size} proyek)",
                percentage = (restPct * 10f).toInt() / 10f,
                dppAmount = rest.sumOf { it.dppAmount },
                ppnAmount = rest.sumOf { it.ppnAmount },
                totalAmount = rest.sumOf { it.totalAmount },
                jualUnits = rest.sumOf { it.jualUnits },
                sewaUnits = rest.sumOf { it.sewaUnits },
                cancelUnits = rest.sumOf { it.cancelUnits },
                dealsCount = rest.sumOf { it.dealsCount },
                color = Color(0xFF94A3B8)
            )
        }
    }

    val animationProgress = remember { Animatable(0f) }
    LaunchedEffect(categories) {
        animationProgress.snapTo(0f)
        animationProgress.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 16.dp.toPx()
                    var startAngle = -90f

                    donutSegments.forEach { category ->
                        val sweepAngle = (category.percentage / 100f * 360f) * animationProgress.value
                        if (sweepAngle > 1f) {
                            drawArc(
                                color = category.color,
                                startAngle = startAngle,
                                sweepAngle = (sweepAngle - 3f).coerceAtLeast(1f),
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        startAngle += sweepAngle
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${categories.size} Proyek",
                        color = TanriseColors.TextSecondary,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "${categories.sumOf { it.dealsCount }} Unit",
                        color = TanriseColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val visibleLegend = if (showAllProjects) categories else donutSegments
                visibleLegend.forEach { item ->
                    val isSelectable = item.rawProjectName.isNotBlank()
                    val isSelected = isSelectable && selectedProject == item.rawProjectName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) TanriseColors.TealTint else Color.Transparent)
                            .clickable(enabled = isSelectable) {
                                onProjectClick(item.rawProjectName)
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(item.color)
                            )
                            Column {
                                Text(
                                    text = item.name,
                                    color = if (isSelected) TanriseColors.TealPrimary else TanriseColors.TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${SalesDummyData.formatRupiah(item.totalAmount, concise = true)} • ${item.dealsCount} unit",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${item.percentage}%",
                            color = TanriseColors.TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        if (categories.size > 6) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                TextButton(onClick = { showAllProjects = !showAllProjects }) {
                    Text(
                        text = if (showAllProjects) "Ringkas Top 5 Proyek" else "Lihat Semua ${categories.size} Proyek",
                        color = TanriseColors.TealPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
