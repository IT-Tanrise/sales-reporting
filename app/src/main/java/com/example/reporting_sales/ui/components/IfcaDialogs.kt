package com.example.reporting_sales.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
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
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.data.remote.SalesDebtorDto
import com.example.reporting_sales.data.remote.SalesScheduleDto
import com.example.reporting_sales.data.remote.StatusOptionDto
import com.example.reporting_sales.ui.theme.Reporting_salesTheme
import com.example.reporting_sales.ui.theme.TanriseColors

/**
 * Pemetaan foto/render proyek untuk Filter Proyek (card bergambar).
 * Cara menambahkan foto proyek:
 * 1. Taruh file gambar (jpg / png / webp) ke folder: app/src/main/res/drawable/
 * 2. Hubungkan `projectNo` atau kata kunci `projectName` ke `R.drawable.nama_file` di bawah ini.
 */
@DrawableRes
fun resolveProjectPhotoRes(
    projectNo: String,
    projectName: String,
    entityCd: String = ""
): Int? {
    val code = projectNo.trim().uppercase()
    val entity = entityCd.trim().uppercase()
    val name = projectName.trim().lowercase()
    val tamanDayuGallery = listOf(
        R.drawable.bu_taman_dayu,
        R.drawable.proj_taman_dayu_cluster,
        R.drawable.proj_taman_dayu_villas
    )
    return when {
        name.contains("grand sunrise") || name.contains("grandsunrise") ->
            R.drawable.proj_grand_sunrise
        name.contains("halimun") ->
            R.drawable.proj_halimun_fajar
        name.contains("elevare") ->
            R.drawable.proj_elevare_boulevard
        name.contains("villa") || name.contains("hill") ->
            R.drawable.proj_taman_dayu_villas
        name.contains("cluster") ->
            R.drawable.proj_taman_dayu_cluster
        name.contains("taman dayu") || name.contains("tamandayu") ->
            R.drawable.bu_taman_dayu
        entity == "0033" || code.startsWith("0033") ->
            tamanDayuGallery[((code + name).hashCode() and 0x7fffffff) % tamanDayuGallery.size]
        else -> null
    }
}

@Composable
fun IfcaDebtorDetailDialog(
    debtor: SalesDebtorDto,
    onDismiss: () -> Unit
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
    val firstRealizationIdx = remember(debtor.schedules) {
        debtor.schedules.indexOfFirst {
            !it.realizations?.allocations.isNullOrEmpty() ||
                !it.realizations?.kprTranches.isNullOrEmpty()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 740.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFEEF3F2),
            shadowElevation = 24.dp,
            border = BorderStroke(1.dp, Color(0xFF9AC2BD))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // VIP Executive Gradient Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF053832),
                                    Color(0xFF0A5C53),
                                    Color(0xFF107E73)
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            FlowRow(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(statusType.color)
                                        )
                                        Text(
                                            text = "${statusType.label} • ${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)} Billed",
                                            color = statusType.color,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(TanriseColors.CashInGreenBg)
                                        .border(1.dp, TanriseColors.CashInGreenBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${IfcaDashboardAggregator.formatPercent(debtor.cashCollectionRate)} Cash In",
                                        color = TanriseColors.CashInGreenDark,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x24FFFFFF))
                                    .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = displayName,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.2).sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cleanEntity.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = cleanEntity,
                                color = Color(0xFFCDEBE7),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x26001D19))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Unit: ${debtor.lotNo} • $projectLabel",
                                    color = Color(0xFFCCFBF1),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x26001D19))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Debtor: ${debtor.debtorAcct}",
                                    color = Color(0xFFE0F2F0),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Warm champagne-gold accent hairline separating header & canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF0A5C53),
                                    Color(0xFFD4AF37),
                                    Color(0xFF0A5C53)
                                )
                            )
                        )
                )

                // Scrollable Content on Alabaster Canvas
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .background(Color(0xFFEEF3F2))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Executive Summary Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                            border = BorderStroke(1.dp, Color(0xFFD5E3E0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "TOTAL CONTRACT VALUE",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.7.sp
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalScheduled),
                                            color = TanriseColors.SalesBlueDark,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = (-0.3).sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(statusType.bgColor)
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = IfcaDashboardAggregator.formatPercent(debtor.collectionRate),
                                            color = statusType.color,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }

                                // Two-column Billed Realization vs Cash In cards
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(TanriseColors.SalesBlueBg)
                                            .border(1.dp, TanriseColors.SalesBlueBorder, RoundedCornerShape(14.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Billed Realized (${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)})",
                                            color = TanriseColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalRealized),
                                            color = TanriseColors.SalesBlueDark,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(
                                            color = TanriseColors.SalesBlueBorder,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = "Remaining Billed",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding),
                                            color = if (debtor.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(TanriseColors.CashInGreenBg)
                                            .border(1.dp, TanriseColors.CashInGreenBorder, RoundedCornerShape(14.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Cash In (${IfcaDashboardAggregator.formatPercent(debtor.cashCollectionRate)})",
                                            color = TanriseColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalCashRealized),
                                            color = TanriseColors.CashInGreenDark,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(
                                            color = TanriseColors.CashInGreenBorder,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = "Outstanding",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalCashOutstanding),
                                            color = if (debtor.totalCashOutstanding > 0.0) TanriseColors.Amber else TanriseColors.CashInGreenDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { (debtor.collectionRate / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = statusType.color,
                                    trackColor = Color(0xFFE6EFED),
                                    strokeCap = StrokeCap.Round
                                )

                                if (!debtor.clusterName.isNullOrBlank() || !debtor.startDate.isNullOrBlank() || !debtor.endDate.isNullOrBlank()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(TanriseColors.Background)
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (!debtor.clusterName.isNullOrBlank()) {
                                            DialogDetailRow(label = "Cluster", value = debtor.clusterName.trim())
                                        }
                                        if (!debtor.startDate.isNullOrBlank() || !debtor.endDate.isNullOrBlank()) {
                                            DialogDetailRow(
                                                label = "Contract Period",
                                                value = "${IfcaDashboardAggregator.formatDateSlash(debtor.startDate)} — ${IfcaDashboardAggregator.formatDateSlash(debtor.endDate)}"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section Title
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, start = 2.dp, end = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "INSTALLMENT TERMS BREAKDOWN",
                                    color = TanriseColors.TealDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                )
                                Text(
                                    text = "Tap a term card to view allocation & mortgage details.",
                                    color = TanriseColors.TextSecondary,
                                    fontSize = 10.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(TanriseColors.TealTint)
                                    .border(1.dp, Color(0xFFB5DFDA), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${debtor.schedules.size} Terms",
                                    color = TanriseColors.TealPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (debtor.schedules.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .border(1.dp, TanriseColors.Border, RoundedCornerShape(16.dp))
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "No installment schedule details loaded on this page.",
                                    color = TanriseColors.TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = debtor.schedules,
                            key = { idx, it -> "$idx-${it.seqNo}-${it.descs}-${it.dueDate}" }
                        ) { idx, sched ->
                            ScheduleDetailCard(
                                schedule = sched,
                                displayIndex = idx + 1,
                                defaultExpanded = idx == firstRealizationIdx
                            )
                        }
                    }
                }

                // Elevated Sticky Footer cleanly separated from scrollable cards
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 10.dp
                ) {
                    Column {
                        HorizontalDivider(color = Color(0xFFD5E3E0))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${debtor.schedules.size} Terms • Lot ${debtor.lotNo}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Close",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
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
private fun ScheduleDetailCard(
    schedule: SalesScheduleDto,
    displayIndex: Int,
    defaultExpanded: Boolean = false
) {
    val schedStatus = PaymentStatusType.fromRaw(schedule.status)
    val allocations = schedule.realizations?.allocations.orEmpty()
    val kprTranches = schedule.realizations?.kprTranches.orEmpty()
    val hasRealizationDetail = allocations.isNotEmpty() || kprTranches.isNotEmpty()
    var expanded by remember(schedule.seqNo, schedule.descs, defaultExpanded) {
        mutableStateOf(defaultExpanded)
    }
    val cashPct = if (schedule.totalAmt > 0.0) {
        (schedule.cashRealizedAmt / schedule.totalAmt) * 100.0
    } else {
        0.0
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (hasRealizationDetail) {
                    Modifier.clickable { expanded = !expanded }
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFD5E3E0))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Subtle top status accent bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(schedStatus.color.copy(alpha = 0.85f))
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FlowRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val terminNumber = schedule.termNo?.takeIf { it > 0 } ?: displayIndex
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TanriseColors.TealDark)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = if (schedule.seqNo > 0 && schedule.seqNo != terminNumber) {
                                    "#$terminNumber (IFCA #${schedule.seqNo})"
                                } else {
                                    "#$terminNumber"
                                },
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(TanriseColors.TealTint)
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = schedule.category?.takeIf { it.isNotBlank() } ?: "Other",
                                color = TanriseColors.TealPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        val resolvedScheduleBank = schedule.financierCd?.trim()?.takeIf { it.isNotBlank() }
                            ?: schedule.bankCd?.trim()?.takeIf { it.isNotBlank() }
                            ?: kprTranches.firstOrNull { !it.effectiveBankLabel.isNullOrBlank() }?.effectiveBankLabel
                        if (!resolvedScheduleBank.isNullOrBlank()) {
                            val bankBadgeLabel = resolvedScheduleBank.let { bank ->
                                if (bank.startsWith("bank", ignoreCase = true)) bank else "Bank $bank"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(TanriseColors.InfoBlueBg)
                                    .border(1.dp, TanriseColors.InfoBlue.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = bankBadgeLabel,
                                    color = TanriseColors.InfoBlue,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(schedStatus.bgColor)
                            .border(1.dp, schedStatus.color.copy(alpha = 0.25f), RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = schedStatus.label,
                            color = schedStatus.color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = schedule.descs?.trim().orEmpty().ifBlank { "-" },
                    color = TanriseColors.TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )

                // Labeled schedule dates & evidence numbers
                val dueMonthYear = IfcaDashboardAggregator.formatMonthYear(schedule.dueDate)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF8FAFA))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = TanriseColors.TextMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = buildString {
                                append("Due Date: ${IfcaDashboardAggregator.formatDateSlash(schedule.dueDate)}")
                                if (dueMonthYear.isNotBlank()) {
                                    append(" ($dueMonthYear)")
                                }
                            },
                            color = TanriseColors.TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!schedule.realizationDate.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = TanriseColors.CashInGreenDark,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Realization Date: ${IfcaDashboardAggregator.formatDateSlash(schedule.realizationDate)}",
                                color = TanriseColors.CashInGreenDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (!schedule.creditDoc.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = TanriseColors.TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Doc No.: ${schedule.creditDoc}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                    if (!schedule.orNo.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = TanriseColors.TextMuted,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Receipt No. (OR): ${schedule.orNo}",
                                color = TanriseColors.TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Explicit labeled nominals box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF3F8F7))
                        .border(1.dp, Color(0xFFD6E6E3), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    DialogDetailRow(
                        label = "Scheduled Amount",
                        value = IfcaDashboardAggregator.formatRupiah(schedule.totalAmt),
                        valueColor = TanriseColors.SalesBlueDark
                    )
                    DialogDetailRow(
                        label = "Receivables Realized",
                        value = if (schedule.allocationAmt <= 0.0 && schedule.totalAmt > 0.0) {
                            "Unpaid (Rp 0)"
                        } else {
                            IfcaDashboardAggregator.formatRupiah(schedule.allocationAmt)
                        },
                        valueColor = if (schedule.allocationAmt <= 0.0 && schedule.totalAmt > 0.0) {
                            TanriseColors.TextMuted
                        } else {
                            TanriseColors.Positive
                        }
                    )
                    DialogDetailRow(
                        label = "Remaining Receivables",
                        value = IfcaDashboardAggregator.formatRupiah(schedule.balAmt),
                        valueColor = if (schedule.balAmt > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
                    )
                    HorizontalDivider(color = Color(0xFFDCEAE7), modifier = Modifier.padding(vertical = 2.dp))
                    if (schedule.cashRealizedAmt <= 0.0 && schedule.totalAmt > 0.0) {
                        DialogDetailRow(
                            label = "Cash In Realized",
                            value = "Not Collected (Rp 0)",
                            valueColor = TanriseColors.Danger
                        )
                    } else {
                        DialogDetailRow(
                            label = "Cash In Realized (${IfcaDashboardAggregator.formatPercent(cashPct)})",
                            value = IfcaDashboardAggregator.formatRupiah(schedule.cashRealizedAmt),
                            valueColor = TanriseColors.CashInGreenDark
                        )
                    }
                    if (schedule.cashBalAmt > 0.0 || schedule.cashBalAmt != schedule.balAmt) {
                        DialogDetailRow(
                            label = "Outstanding",
                            value = IfcaDashboardAggregator.formatRupiah(schedule.cashBalAmt),
                            valueColor = if (schedule.cashBalAmt > 0.0) TanriseColors.Amber else TanriseColors.CashInGreenDark
                        )
                    }
                }

                if (hasRealizationDetail) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(TanriseColors.TealTint)
                            .border(1.dp, Color(0xFFB5DFDA), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val countParts = buildList {
                            if (allocations.isNotEmpty()) add("${allocations.size} Payment Allocations")
                            if (kprTranches.isNotEmpty()) {
                                val hasScheduleStageMeta = kprTranches.any {
                                    it.scheduledAmt != null || it.isDisbursed != null
                                }
                                if (hasScheduleStageMeta) {
                                    val disbursedCount = kprTranches.count { it.effectiveIsDisbursed }
                                    add("$disbursedCount/${kprTranches.size} Mortgage Stages Disbursed")
                                } else {
                                    add("${kprTranches.size} Mortgage Stages")
                                }
                            }
                        }.joinToString(" • ")
                        Text(
                            text = if (expanded) "Hide details ($countParts)" else "View details ($countParts)",
                            color = TanriseColors.TealDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = TanriseColors.TealDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    if (expanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF3F7F6))
                                .border(1.dp, Color(0xFFD2E1DF), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (allocations.isNotEmpty()) {
                                val totalAllocAmt = allocations.sumOf { it.allocAmt }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "CREDIT ALLOCATION DETAILS",
                                            color = TanriseColors.TealDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(totalAllocAmt),
                                            color = TanriseColors.CashInGreenDark,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = "Debit Invoice: ${schedule.descs?.trim().orEmpty().ifBlank { "-" }}",
                                        color = TanriseColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }

                                allocations.forEach { alloc ->
                                    val creditDocLabel = buildString {
                                        append(alloc.creditDoc?.takeIf { it.isNotBlank() } ?: alloc.allocNo ?: "-")
                                        if (!alloc.creditTrx.isNullOrBlank()) {
                                            append(" (${alloc.creditTrx.trim()})")
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFD8E4E2), RoundedCornerShape(10.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = alloc.type?.takeIf { it.isNotBlank() } ?: "Allocation",
                                                color = TanriseColors.TealPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = IfcaDashboardAggregator.formatRupiah(alloc.allocAmt),
                                                color = TanriseColors.CashInGreenDark,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        HorizontalDivider(color = Color(0xFFEDF2F1))
                                        DialogDetailRow(label = "Allocation Type", value = alloc.type?.takeIf { it.isNotBlank() } ?: "Allocation")
                                        DialogDetailRow(label = "Credit Doc No.", value = creditDocLabel)
                                        DialogDetailRow(label = "Receipt No. (OR)", value = alloc.orNo?.takeIf { it.isNotBlank() } ?: "-")
                                        DialogDetailRow(
                                            label = "Allocation Date",
                                            value = IfcaDashboardAggregator.formatDateReadable(alloc.creditDate ?: alloc.allocDate)
                                        )
                                        DialogDetailRow(
                                            label = "Description / Item",
                                            value = alloc.descs?.trim()?.takeIf { it.isNotBlank() } ?: "-"
                                        )
                                        DialogDetailRow(
                                            label = "Allocation Amount",
                                            value = IfcaDashboardAggregator.formatRupiah(alloc.allocAmt),
                                            valueColor = TanriseColors.CashInGreenDark
                                        )
                                    }
                                }
                            }

                            if (kprTranches.isNotEmpty()) {
                                val totalDisbursedKpr = kprTranches.sumOf { it.allocAmt }
                                val totalScheduledKpr = kprTranches.sumOf { it.effectiveScheduledAmt }
                                val totalPendingKpr = kprTranches.sumOf { it.effectiveBalAmt }
                                val disbursedStageCount = kprTranches.count { it.effectiveIsDisbursed }
                                val hasStageScheduleMeta = kprTranches.any {
                                    it.scheduledAmt != null || it.isDisbursed != null
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AccountBalance,
                                                contentDescription = null,
                                                tint = TanriseColors.InfoBlue,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "BANK MORTGAGE STAGES (KPR)",
                                                color = TanriseColors.InfoBlue,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(totalDisbursedKpr),
                                            color = if (totalDisbursedKpr > 0.0) TanriseColors.CashInGreenDark else TanriseColors.Danger,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = if (hasStageScheduleMeta && (totalScheduledKpr > 0.0 || totalPendingKpr > 0.0)) {
                                            "Disbursed $disbursedStageCount/${kprTranches.size} stages (${IfcaDashboardAggregator.formatRupiah(totalDisbursedKpr)} / ${IfcaDashboardAggregator.formatRupiah(totalScheduledKpr)}) • Pending: ${IfcaDashboardAggregator.formatRupiah(totalPendingKpr)}"
                                        } else {
                                            "Total Mortgage Disbursed: ${IfcaDashboardAggregator.formatRupiah(totalDisbursedKpr)}"
                                        },
                                        color = TanriseColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }

                                val fallbackBankLabel = schedule.financierCd?.trim()?.takeIf { it.isNotBlank() }
                                    ?: schedule.bankCd?.trim()?.takeIf { it.isNotBlank() }
                                kprTranches.forEach { tranche ->
                                    val bankLabel = tranche.effectiveBankLabel
                                        ?: fallbackBankLabel
                                        ?: "Bank"
                                    val isStageDisbursed = tranche.effectiveIsDisbursed
                                    val stageScheduled = tranche.effectiveScheduledAmt
                                    val stageRemaining = tranche.effectiveBalAmt
                                    val isStagePartial = isStageDisbursed && stageRemaining > 0.0
                                    val stageStatusLabel = when {
                                        isStageDisbursed && stageRemaining <= 0.0 -> "Disbursed"
                                        isStagePartial -> "Partial"
                                        else -> "Pending"
                                    }
                                    val stageStatusColor = when {
                                        isStageDisbursed && stageRemaining <= 0.0 -> TanriseColors.CashInGreenDark
                                        isStagePartial -> TanriseColors.Amber
                                        else -> TanriseColors.Danger
                                    }
                                    val stageStatusBg = when {
                                        isStageDisbursed && stageRemaining <= 0.0 -> TanriseColors.CashInGreenBg
                                        isStagePartial -> TanriseColors.AmberBg
                                        else -> TanriseColors.DangerBg
                                    }
                                    val pctLabel = tranche.percen?.takeIf { it > 0.0 }?.let { pct ->
                                        " (${IfcaDashboardAggregator.formatPercent(pct)})"
                                    }.orEmpty()

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                            .border(
                                                width = 1.dp,
                                                color = if (isStageDisbursed) Color(0xFFD5E2EE) else TanriseColors.Danger.copy(alpha = 0.28f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Stage ${tranche.seq}$pctLabel • $bankLabel",
                                                color = TanriseColors.InfoBlue,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(stageStatusBg)
                                                    .border(1.dp, stageStatusColor.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = stageStatusLabel,
                                                    color = stageStatusColor,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = Color(0xFFEBF1F7))
                                        DialogDetailRow(label = "Stage", value = "Stage ${tranche.seq}$pctLabel")
                                        DialogDetailRow(label = "Bank", value = bankLabel)
                                        if (tranche.scheduledAmt != null) {
                                            DialogDetailRow(
                                                label = "Scheduled Amount",
                                                value = IfcaDashboardAggregator.formatRupiah(stageScheduled),
                                                valueColor = TanriseColors.SalesBlueDark
                                            )
                                        }
                                        if (!tranche.dueDate.isNullOrBlank()) {
                                            DialogDetailRow(
                                                label = "Estimate / Due Date",
                                                value = IfcaDashboardAggregator.formatDateReadable(tranche.dueDate)
                                            )
                                        }
                                        if (!tranche.billNo.isNullOrBlank() || !tranche.billDate.isNullOrBlank()) {
                                            val billText = listOfNotNull(
                                                tranche.billNo?.takeIf { it.isNotBlank() },
                                                tranche.billDate?.takeIf { it.isNotBlank() }?.let {
                                                    IfcaDashboardAggregator.formatDateReadable(it)
                                                }
                                            ).joinToString(" • ")
                                            DialogDetailRow(label = "Bank Bill", value = billText)
                                        }
                                        DialogDetailRow(
                                            label = "Disbursed Amount",
                                            value = if (isStageDisbursed) {
                                                IfcaDashboardAggregator.formatRupiah(tranche.allocAmt)
                                            } else {
                                                "Not Disbursed (Rp 0)"
                                            },
                                            valueColor = if (isStageDisbursed) TanriseColors.CashInGreenDark else TanriseColors.Danger
                                        )
                                        if (tranche.balAmt != null || stageRemaining > 0.0) {
                                            DialogDetailRow(
                                                label = "Remaining Stage Balance",
                                                value = IfcaDashboardAggregator.formatRupiah(stageRemaining),
                                                valueColor = if (stageRemaining > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
                                            )
                                        }
                                        if (isStageDisbursed || !tranche.allocNo.isNullOrBlank()) {
                                            DialogDetailRow(
                                                label = "Allocation / Doc No.",
                                                value = tranche.allocNo?.takeIf { it.isNotBlank() } ?: "-"
                                            )
                                        }
                                        if (isStageDisbursed || !(tranche.creditDate ?: tranche.allocDate).isNullOrBlank()) {
                                            DialogDetailRow(
                                                label = "Disbursement Date",
                                                value = IfcaDashboardAggregator.formatDateReadable(tranche.creditDate ?: tranche.allocDate)
                                            )
                                        }
                                        DialogDetailRow(
                                            label = "Description",
                                            value = tranche.descs?.trim()?.takeIf { it.isNotBlank() } ?: "-"
                                        )
                                        if (tranche.loanBalAmt != null) {
                                            DialogDetailRow(
                                                label = "Remaining Bank Loan",
                                                value = IfcaDashboardAggregator.formatRupiah(tranche.loanBalAmt),
                                                valueColor = if (tranche.loanBalAmt > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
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
}

// =====================================================================
// EXECUTIVE CARD-BASED FILTER PICKERS (Tahun, Bulan, Status, Skema, Proyek)
// =====================================================================

@Composable
fun IfcaYearPickerDialog(
    years: List<Int>,
    selectedYear: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    ExecutiveFilterCardDialog(
        eyebrow = "PERIOD FILTER",
        title = "Select Due Year",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExecutiveAllHeroFilterCard(
                title = "All Years",
                subtitle = "Show full transaction history",
                icon = Icons.Default.AllInclusive,
                isSelected = selectedYear == null,
                onClick = {
                    onSelect(null)
                    onDismiss()
                }
            )

            years.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { yr ->
                        ExecutiveGridOptionCard(
                            title = yr.toString(),
                            subtitle = "Year $yr",
                            badgeText = if (yr == 2026) "Current" else null,
                            icon = Icons.Default.CalendarToday,
                            accentColor = TanriseColors.TealPrimary,
                            isSelected = selectedYear == yr,
                            onClick = {
                                onSelect(yr)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun IfcaMonthPickerDialog(
    selectedMonth: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    ExecutiveFilterCardDialog(
        eyebrow = "PERIOD FILTER",
        title = "Select Due Month",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExecutiveAllHeroFilterCard(
                title = "All Months (Jan – Dec)",
                subtitle = "Combine all 12 months in the year",
                icon = Icons.Default.DateRange,
                isSelected = selectedMonth == null,
                onClick = {
                    onSelect(null)
                    onDismiss()
                }
            )

            (1..12).chunked(3).forEach { rowMonths ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowMonths.forEach { m ->
                        val isSelected = selectedMonth == m
                        val quarter = "Q${((m - 1) / 3) + 1}"
                        val monthNum = m.toString().padStart(2, '0')
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onSelect(m)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent,
                            shadowElevation = if (isSelected) 6.dp else 2.dp,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) TanriseColors.GoldSoft else TanriseColors.SoftMintBorder
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) {
                                            Brush.linearGradient(
                                                listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                                            )
                                        } else {
                                            Brush.linearGradient(
                                                listOf(Color.White, Color(0xFFF6FAF9))
                                            )
                                        }
                                    )
                                    .padding(horizontal = 10.dp, vertical = 11.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    if (isSelected) Color(0x33FDE68A) else TanriseColors.SoftMintPanel
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = monthNum,
                                                color = if (isSelected) TanriseColors.GoldSoft else TanriseColors.TealPrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Text(
                                            text = quarter,
                                            color = if (isSelected) Color(0xFFA7F3D0) else TanriseColors.TextMuted,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = monthLabelFull(m),
                                        color = if (isSelected) Color.White else TanriseColors.TextPrimary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

@Composable
fun IfcaStatusPickerDialog(
    statuses: List<StatusOptionDto>,
    selectedStatus: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    ExecutiveFilterCardDialog(
        eyebrow = "STATUS FILTER",
        title = "Select Payment Status",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExecutiveAllHeroFilterCard(
                title = "All Statuses",
                subtitle = "Combine Paid, Installment & Unpaid units",
                icon = Icons.Default.AllInclusive,
                isSelected = selectedStatus == null,
                onClick = {
                    onSelect(null)
                    onDismiss()
                }
            )

            statuses.forEach { statusOpt ->
                val pType = PaymentStatusType.fromRaw(statusOpt.value)
                val isSelected = selectedStatus == statusOpt.value
                val (icon, desc) = when (pType) {
                    PaymentStatusType.LUNAS -> Icons.Default.CheckCircle to "All invoices are fully paid"
                    PaymentStatusType.SEBAGIAN -> Icons.Default.Schedule to "Partial or installment payments recorded"
                    PaymentStatusType.BELUM_BAYAR -> Icons.Default.PendingActions to "No payment realization recorded yet"
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            onSelect(statusOpt.value)
                            onDismiss()
                        },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    shadowElevation = if (isSelected) 7.dp else 2.dp,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) TanriseColors.GoldSoft else pType.color.copy(alpha = 0.28f)
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isSelected) {
                                    Brush.linearGradient(
                                        listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(Color.White, pType.bgColor.copy(alpha = 0.65f))
                                    )
                                }
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) Color(0x28FFFFFF) else pType.bgColor)
                                    .border(
                                        1.dp,
                                        if (isSelected) TanriseColors.GoldSoft.copy(alpha = 0.7f) else pType.color.copy(alpha = 0.35f),
                                        RoundedCornerShape(12.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) TanriseColors.GoldSoft else pType.color,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = statusOpt.label,
                                    color = if (isSelected) Color.White else TanriseColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = desc,
                                    color = if (isSelected) Color(0xFFCCFBF1) else TanriseColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }

                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(TanriseColors.GoldSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = TanriseColors.TealDeepest,
                                        modifier = Modifier.size(15.dp)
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

@Composable
fun IfcaCategoryPickerDialog(
    categories: List<String>,
    selectedCategory: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    ExecutiveFilterCardDialog(
        eyebrow = "SCHEME FILTER",
        title = "Select Payment Scheme / Category",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ExecutiveAllHeroFilterCard(
                title = "All Payment Schemes",
                subtitle = "Mortgage, Installment, DP, Cash & others",
                icon = Icons.Default.AllInclusive,
                isSelected = selectedCategory == null,
                onClick = {
                    onSelect(null)
                    onDismiss()
                }
            )

            categories.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { cat ->
                        val lower = cat.lowercase()
                        val (icon, accent) = when {
                            "kpr" in lower || "bank" in lower -> Icons.Default.AccountBalance to TanriseColors.InfoBlue
                            "install" in lower || "cicil" in lower -> Icons.Default.CreditCard to TanriseColors.TealPrimary
                            "dp" in lower || "uang muka" in lower -> Icons.Default.Payments to TanriseColors.Amber
                            "cash" in lower || "tunai" in lower -> Icons.Default.Payments to TanriseColors.Positive
                            else -> Icons.Default.Layers to TanriseColors.TealDark
                        }
                        ExecutiveGridOptionCard(
                            title = cat,
                            subtitle = "$cat Scheme",
                            badgeText = null,
                            icon = icon,
                            accentColor = accent,
                            isSelected = selectedCategory == cat,
                            onClick = {
                                onSelect(cat)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutiveFilterCardDialog(
    eyebrow: String,
    title: String,
    onDismiss: () -> Unit,
    bodyContent: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 580.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFFF3F8F6),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = eyebrow,
                                color = TanriseColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0x24FFFFFF))
                                .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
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

                Box(modifier = Modifier.weight(1f, fill = false)) {
                    bodyContent()
                }
            }
        }
    }
}

@Composable
private fun ExecutiveAllHeroFilterCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        shadowElevation = if (isSelected) 8.dp else 3.dp,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) TanriseColors.GoldSoft else TanriseColors.SoftMintBorder
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) {
                        Brush.linearGradient(
                            listOf(Color(0xFF042F2A), TanriseColors.TealDark, Color(0xFF149B8E))
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFFEAF7F4))
                        )
                    }
                )
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) Color(0x28FFFFFF) else TanriseColors.TealTint)
                        .border(
                            1.dp,
                            if (isSelected) TanriseColors.GoldSoft.copy(alpha = 0.7f) else TanriseColors.SoftMintBorder,
                            RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isSelected) TanriseColors.GoldSoft else TanriseColors.TealDark,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else TanriseColors.TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = subtitle,
                        color = if (isSelected) Color(0xFFCCFBF1) else TanriseColors.TextSecondary,
                        fontSize = 11.sp
                    )
                }

                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(TanriseColors.GoldSoft)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Active",
                            color = TanriseColors.TealDeepest,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExecutiveGridOptionCard(
    title: String,
    subtitle: String,
    badgeText: String?,
    icon: ImageVector,
    accentColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        shadowElevation = if (isSelected) 7.dp else 2.dp,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) TanriseColors.GoldSoft else TanriseColors.SoftMintBorder
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) {
                        Brush.linearGradient(
                            listOf(TanriseColors.TealDeepest, TanriseColors.TealDark)
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(Color.White, Color(0xFFF6FAF9))
                        )
                    }
                )
                .padding(13.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Color(0x28FFFFFF) else accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) TanriseColors.GoldSoft else accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(TanriseColors.GoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = TanriseColors.TealDeepest,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    } else if (!badgeText.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(TanriseColors.SoftMintPanel)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = badgeText,
                                color = TanriseColors.TealDark,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.White else TanriseColors.TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        color = if (isSelected) Color(0xFFCCFBF1) else TanriseColors.TextMuted,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

// =====================================================================
// FULL-PAGE PHOTO CARD DECK FOR PROYEK PICKER
// =====================================================================

private data class ProjectCardPalette(
    val startColor: Color,
    val endColor: Color,
    val accentColor: Color
)

private val projectCardPalettes = listOf(
    ProjectCardPalette(Color(0xFF053B33), Color(0xFF0E7469), Color(0xFF5EEAD4)),
    ProjectCardPalette(Color(0xFF0F3556), Color(0xFF0369A1), Color(0xFF7DD3FC)),
    ProjectCardPalette(Color(0xFF283618), Color(0xFF4F772D), Color(0xFFBEF264)),
    ProjectCardPalette(Color(0xFF422C12), Color(0xFFB45309), Color(0xFFFDE68A)),
    ProjectCardPalette(Color(0xFF312E5B), Color(0xFF4F46E5), Color(0xFFA5B4FC))
)

@Composable
fun IfcaProjectPickerDialog(
    projects: List<ProjectOptionDto>,
    selectedProjectNo: String?,
    onSelect: (projectNo: String?, projectLabel: String?) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFF3F8F6)
        ) {
            ProjectPickerFullPageContent(
                projects = projects,
                selectedProjectNo = selectedProjectNo,
                onSelect = onSelect,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun ProjectPickerFullPageContent(
    projects: List<ProjectOptionDto>,
    selectedProjectNo: String?,
    onSelect: (projectNo: String?, projectLabel: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val displayableProjects = remember(projects) {
        projects.filter { IfcaDashboardAggregator.isDisplayableProject(it.projectName) }
    }
    val filtered = remember(displayableProjects, query) {
        if (query.isBlank()) {
            displayableProjects
        } else {
            val q = query.trim().lowercase()
            displayableProjects.filter {
                it.projectName.lowercase().contains(q) ||
                    it.projectNo.lowercase().contains(q) ||
                    it.entityCd.lowercase().contains(q)
            }
        }
    }

    GlassAmbientBackground(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White.copy(alpha = 0.88f),
                shadowElevation = 6.dp,
                border = BorderStroke(0.8.dp, Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROJECT FILTER",
                                color = TanriseColors.TealPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp
                            )
                            Text(
                                text = "Select Project (${displayableProjects.size})",
                                color = TanriseColors.TextPrimary,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.dp, TanriseColors.Border, CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = TanriseColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Search project name, code, or BU...",
                                color = TanriseColors.TextMuted,
                                fontSize = 12.sp
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TanriseColors.TealPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = TanriseColors.TextMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TanriseColors.TealPrimary,
                            unfocusedBorderColor = TanriseColors.SoftMintBorder,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color(0xFFF8FCFB),
                            focusedTextColor = TanriseColors.TextPrimary,
                            unfocusedTextColor = TanriseColors.TextPrimary
                        ),
                        singleLine = true
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (query.isBlank()) {
                    item(key = "all-projects-hero") {
                        AllProjectsHeroCard(
                            projectCount = displayableProjects.size,
                            isSelected = selectedProjectNo == null,
                            onClick = {
                                onSelect(null, null)
                                onDismiss()
                            }
                        )
                    }
                }

                itemsIndexed(
                    items = filtered,
                    key = { idx, it -> "$idx-${it.entityCd}-${it.projectNo}" }
                ) { idx, proj ->
                    val cleanName = proj.projectName.trim()
                    val palette = projectCardPalettes[idx % projectCardPalettes.size]
                    ProjectPhotoCard(
                        project = proj,
                        cleanName = cleanName,
                        palette = palette,
                        isSelected = selectedProjectNo == proj.projectNo,
                        onClick = {
                            onSelect(proj.projectNo, cleanName)
                            onDismiss()
                        }
                    )
                }

                if (filtered.isEmpty()) {
                    item(key = "empty-projects") {
                        GlassSurfaceCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "No projects found",
                                    color = TanriseColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Try a different project name or code keyword.",
                                    color = TanriseColors.TextMuted,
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
private fun AllProjectsHeroCard(
    projectCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = if (isSelected) 12.dp else 6.dp,
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.2.dp,
            color = if (isSelected) TanriseColors.GoldSoft else Color(0x66D4AF37)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF042F2A),
                            TanriseColors.TealDark,
                            Color(0xFF149B8E)
                        )
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0x2CD4AF37),
                    radius = size.height * 0.72f,
                    center = Offset(size.width * 0.90f, size.height * 0.20f)
                )
                drawCircle(
                    color = Color(0x16FFFFFF),
                    radius = size.height * 0.50f,
                    center = Offset(size.width * 0.70f, size.height * 0.95f)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x66042F2A))
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Apartment,
                        contentDescription = null,
                        tint = TanriseColors.GoldSoft,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "$projectCount Active Projects",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(TanriseColors.GoldSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TanriseColors.TealDeepest,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Active",
                            color = TanriseColors.TealDeepest,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = "All Projects",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Show all projects in the active BU",
                    color = Color(0xFFCCFBF1),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ProjectPhotoCard(
    project: ProjectOptionDto,
    cleanName: String,
    palette: ProjectCardPalette,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val photoRes = remember(project.projectNo, cleanName, project.entityCd) {
        resolveProjectPhotoRes(project.projectNo, cleanName, project.entityCd)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(164.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        shadowElevation = if (isSelected) 12.dp else 5.dp,
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.dp,
            color = if (isSelected) TanriseColors.GoldSoft else Color.White.copy(alpha = 0.85f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(palette.startColor, palette.endColor)
                    )
                )
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = cleanName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Sunlit architectural halo
                    drawCircle(
                        color = palette.accentColor.copy(alpha = 0.22f),
                        radius = size.height * 0.68f,
                        center = Offset(size.width * 0.86f, size.height * 0.22f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.07f),
                        radius = size.height * 0.42f,
                        center = Offset(size.width * 0.14f, size.height * 0.90f)
                    )
                    // Modern property towers silhouette
                    val baseY = size.height * 0.82f
                    val towerSpecs = listOf(
                        0.60f to 0.28f,
                        0.68f to 0.56f,
                        0.76f to 0.44f,
                        0.84f to 0.64f,
                        0.91f to 0.36f
                    )
                    val towerW = 20.dp.toPx()
                    towerSpecs.forEach { (xFrac, hFrac) ->
                        val h = size.height * hFrac
                        val left = size.width * xFrac - towerW / 2f
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.14f),
                            topLeft = Offset(left, baseY - h),
                            size = Size(towerW, h),
                            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                        )
                    }
                    // Subtle diagonal blueprint grid
                    val step = 28.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.05f),
                            start = Offset(x, 0f),
                            end = Offset(x + size.height * 0.35f, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                        x += step
                    }
                }

                Icon(
                    imageVector = Icons.Default.Apartment,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.18f),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 22.dp)
                        .size(78.dp)
                )
            }

            // Bottom gradient scrim so overlaid title stays bold and legible
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x14000000),
                                Color(0x28000000),
                                Color(0xD4042F2A)
                            )
                        )
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x99042F2A))
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "PROJECT ${project.projectNo.trim()} • BU ${project.entityCd.trim()}",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp
                )
            }

            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(TanriseColors.GoldSoft)
                        .border(1.dp, Color.White, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = TanriseColors.TealDeepest,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "Active",
                            color = TanriseColors.TealDeepest,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BuLogoBadge(
                    entityCd = project.entityCd,
                    displayName = cleanName,
                    sizeDp = 38
                )
                Text(
                    text = cleanName,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun IfcaRekapDialog(
    state: IfcaDashboardUiState,
    onDismiss: () -> Unit
) {
    val summary = state.summary
    val filter = state.filterState

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.93f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(28.dp),
            color = TanriseColors.Background,
            shadowElevation = 24.dp,
            border = BorderStroke(1.dp, TanriseColors.ModalBorder)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // VIP Gradient Header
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
                        .padding(horizontal = 20.dp, vertical = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_tanrise_logo),
                                    contentDescription = "Tanrise Property Logo",
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "EXECUTIVE SUMMARY",
                                    color = TanriseColors.GoldSoft,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                )
                                Text(
                                    text = "Report Summary",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0x24FFFFFF))
                                .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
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
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Card 1: Data Source & Filter
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, TanriseColors.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PARAMETERS & SYNC",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            val sourceLabel = when {
                                state.isFirestoreFallback -> "Cached / Fallback Data (IFCA Disconnected)"
                                state.errorMessage != null || state.isOfflineData -> "Offline / Disconnected (No Data)"
                                else -> "Live IFCA Server"
                            }
                            val sourceColor = when {
                                state.isFirestoreFallback -> TanriseColors.Amber
                                state.errorMessage != null || state.isOfflineData -> TanriseColors.Danger
                                else -> TanriseColors.CashInGreenDark
                            }
                            DialogDetailRow(
                                "Data Source",
                                sourceLabel,
                                valueColor = sourceColor
                            )
                            if (!state.lastSyncedLocalLabel.isNullOrBlank()) {
                                DialogDetailRow(
                                    "Last Fetched",
                                    state.lastSyncedLocalLabel
                                )
                            }
                            DialogDetailRow(
                                "Period",
                                "${monthLabelFull(filter.month)} ${filter.year?.toString() ?: "All Years"}"
                            )
                            DialogDetailRow("Project", filter.projectLabel ?: "All Projects")
                            DialogDetailRow(
                                "Status",
                                filter.status ?: "All Statuses"
                            )
                            DialogDetailRow("Total Customers / Debtors", "${summary.totalCustomers} debtors")
                            DialogDetailRow("Total Units / Schedules", "${summary.totalUnits} units • ${summary.totalSchedules} schedule rows")
                            if (!summary.lastSyncedLabel.isNullOrBlank()) {
                                DialogDetailRow("Server Sync", summary.lastSyncedLabel)
                            }
                        }
                    }

                    // Card 2: Financial Summary
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, TanriseColors.Border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "FINANCIAL SUMMARY",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TanriseColors.SalesBlueBg)
                                    .border(1.dp, TanriseColors.SalesBlueBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Total Scheduled Sales",
                                        color = TanriseColors.TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(summary.totalScheduled),
                                        color = TanriseColors.SalesBlueDark,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            DialogDetailRow(
                                "Receivables Realized (${IfcaDashboardAggregator.formatPercent(summary.collectionRate)})",
                                IfcaDashboardAggregator.formatRupiah(summary.totalRealized),
                                valueColor = TanriseColors.Positive
                            )
                            DialogDetailRow(
                                "Cash In (${IfcaDashboardAggregator.formatPercent(summary.cashCollectionRate)})",
                                IfcaDashboardAggregator.formatRupiah(summary.totalCashRealized),
                                valueColor = TanriseColors.CashInGreenDark
                            )
                            HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                            DialogDetailRow(
                                "Remaining Receivables",
                                IfcaDashboardAggregator.formatRupiah(summary.totalOutstanding),
                                valueColor = if (summary.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.CashInGreenDark
                            )
                            DialogDetailRow(
                                "Outstanding",
                                IfcaDashboardAggregator.formatRupiah(summary.totalCashOutstanding),
                                valueColor = if (summary.totalCashOutstanding > 0.0) TanriseColors.Amber else TanriseColors.CashInGreenDark
                            )

                            if (state.statusMetrics.isNotEmpty()) {
                                HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                                val statusSummaryLine = state.statusMetrics.joinToString(" • ") {
                                    "${it.type.label}: ${it.unitCount}"
                                }
                                DialogDetailRow("Unit Status Breakdown", statusSummaryLine)
                            }
                        }
                    }
                }

                // Elevated Sticky Footer
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 10.dp
                ) {
                    Column {
                        HorizontalDivider(color = TanriseColors.Border)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${summary.totalUnits} Units • ${summary.totalSchedules} Terms",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Close", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogDetailRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    valueColor: Color? = null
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
            color = valueColor ?: if (highlight) TanriseColors.TealPrimary else TanriseColors.TextPrimary,
            fontWeight = if (highlight || valueColor != null) FontWeight.Bold else FontWeight.Medium,
            fontSize = 11.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun PreviewProjectPickerCards() {
    Reporting_salesTheme {
        ProjectPickerFullPageContent(
            projects = listOf(
                ProjectOptionDto("0033010", "The Taman Dayu", "0033"),
                ProjectOptionDto("0033011", "Elevare Boulevard", "0033"),
                ProjectOptionDto("0027001", "27. GRAND SUNRISE", "0027")
            ),
            selectedProjectNo = "0027001",
            onSelect = { _, _ -> },
            onDismiss = {}
        )
    }
}
