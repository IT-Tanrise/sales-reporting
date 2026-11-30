package com.example.reporting_sales.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.reporting_sales.ui.theme.TanriseColors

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
                                            text = "${statusType.label} • ${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)} Piutang",
                                            color = statusType.color,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0x28FDE68A))
                                        .border(1.dp, Color(0x66FDE68A), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${IfcaDashboardAggregator.formatPercent(debtor.cashCollectionRate)} Cair",
                                        color = Color(0xFFFDE68A),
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
                                    contentDescription = "Tutup",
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
                                    text = "Debitur: ${debtor.debtorAcct}",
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
                                            text = "TOTAL TANGGUNGAN KONTRAK",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.7.sp
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalScheduled),
                                            color = TanriseColors.TealDark,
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

                                // Two-column Realisasi Piutang vs Realisasi Kas Cair cards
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
                                            .background(Color(0xFFF3FAF8))
                                            .border(1.dp, Color(0xFFCDE7E2), RoundedCornerShape(14.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Piutang Realisasi (${IfcaDashboardAggregator.formatPercent(debtor.collectionRate)})",
                                            color = TanriseColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalRealized),
                                            color = TanriseColors.Positive,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(
                                            color = Color(0xFFD5EBE7),
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = "Sisa Piutang",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalOutstanding),
                                            color = if (debtor.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFFF4F8FC))
                                            .border(1.dp, Color(0xFFD3E3F0), RoundedCornerShape(14.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "Realisasi Cair (${IfcaDashboardAggregator.formatPercent(debtor.cashCollectionRate)})",
                                            color = TanriseColors.TextSecondary,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalCashRealized),
                                            color = TanriseColors.TealPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        HorizontalDivider(
                                            color = Color(0xFFD8E6F2),
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        )
                                        Text(
                                            text = "Sisa Belum Cair",
                                            color = TanriseColors.TextMuted,
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(debtor.totalCashOutstanding),
                                            color = if (debtor.totalCashOutstanding > 0.0) TanriseColors.Amber else TanriseColors.Positive,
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
                                                label = "Periode Kontrak",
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
                                    text = "RINCIAN SELURUH TERMIN",
                                    color = TanriseColors.TealDark,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                )
                                Text(
                                    text = "Ketuk kartu termin untuk melihat rincian alokasi & KPR.",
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
                                    text = "${debtor.schedules.size} Termin",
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
                                    text = "Tidak ada rincian termin yang dimuat pada halaman ini.",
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
                                text = "${debtor.schedules.size} Termin • Lot ${debtor.lotNo}",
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
                                    text = "Tutup",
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
                                text = schedule.category?.takeIf { it.isNotBlank() } ?: "Lainnya",
                                color = TanriseColors.TealPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!schedule.financierCd.isNullOrBlank()) {
                            val bankBadgeLabel = schedule.financierCd.trim().let { bank ->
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
                                append("Jatuh Tempo: ${IfcaDashboardAggregator.formatDateSlash(schedule.dueDate)}")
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
                                tint = TanriseColors.Positive,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Tgl Realisasi: ${IfcaDashboardAggregator.formatDateSlash(schedule.realizationDate)}",
                                color = TanriseColors.Positive,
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
                                text = "No. Bukti (Doc): ${schedule.creditDoc}",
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
                                text = "No. Kwitansi (OR): ${schedule.orNo}",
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
                        label = "Nominal Jadwal",
                        value = IfcaDashboardAggregator.formatRupiah(schedule.totalAmt),
                        highlight = true
                    )
                    DialogDetailRow(
                        label = "Realisasi Piutang",
                        value = if (schedule.allocationAmt <= 0.0 && schedule.totalAmt > 0.0) {
                            "Belum Bayar (Rp 0)"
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
                        label = "Sisa Piutang",
                        value = IfcaDashboardAggregator.formatRupiah(schedule.balAmt),
                        valueColor = if (schedule.balAmt > 0.0) TanriseColors.Danger else TanriseColors.Positive
                    )
                    HorizontalDivider(color = Color(0xFFDCEAE7), modifier = Modifier.padding(vertical = 2.dp))
                    if (schedule.cashRealizedAmt <= 0.0 && schedule.totalAmt > 0.0) {
                        DialogDetailRow(
                            label = "Realisasi Cair",
                            value = "Belum Cair (Rp 0)",
                            valueColor = TanriseColors.Danger
                        )
                    } else {
                        DialogDetailRow(
                            label = "Realisasi Cair (${IfcaDashboardAggregator.formatPercent(cashPct)})",
                            value = IfcaDashboardAggregator.formatRupiah(schedule.cashRealizedAmt),
                            valueColor = TanriseColors.TealPrimary
                        )
                    }
                    if (schedule.cashBalAmt > 0.0 || schedule.cashBalAmt != schedule.balAmt) {
                        DialogDetailRow(
                            label = "Sisa Belum Cair",
                            value = IfcaDashboardAggregator.formatRupiah(schedule.cashBalAmt),
                            valueColor = if (schedule.cashBalAmt > 0.0) TanriseColors.Amber else TanriseColors.Positive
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
                            if (allocations.isNotEmpty()) add("${allocations.size} Alokasi Pembayaran")
                            if (kprTranches.isNotEmpty()) add("${kprTranches.size} Tahap Pencairan KPR")
                        }.joinToString(" • ")
                        Text(
                            text = if (expanded) "Sembunyikan rincian ($countParts)" else "Lihat rincian ($countParts)",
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
                                            text = "RINCIAN ALOKASI CREDIT",
                                            color = TanriseColors.TealDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.6.sp
                                        )
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(totalAllocAmt),
                                            color = TanriseColors.Positive,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = "Invoice Debit: ${schedule.descs?.trim().orEmpty().ifBlank { "-" }}",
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
                                                text = alloc.type?.takeIf { it.isNotBlank() } ?: "Alokasi",
                                                color = TanriseColors.TealPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = IfcaDashboardAggregator.formatRupiah(alloc.allocAmt),
                                                color = TanriseColors.Positive,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        HorizontalDivider(color = Color(0xFFEDF2F1))
                                        DialogDetailRow(label = "Tipe Alokasi", value = alloc.type?.takeIf { it.isNotBlank() } ?: "Alokasi")
                                        DialogDetailRow(label = "No. Dokumen Kredit", value = creditDocLabel)
                                        DialogDetailRow(label = "No. Kwitansi (OR)", value = alloc.orNo?.takeIf { it.isNotBlank() } ?: "-")
                                        DialogDetailRow(
                                            label = "Tgl Alokasi",
                                            value = IfcaDashboardAggregator.formatDateReadable(alloc.creditDate ?: alloc.allocDate)
                                        )
                                        DialogDetailRow(
                                            label = "Keterangan / Pos",
                                            value = alloc.descs?.trim()?.takeIf { it.isNotBlank() } ?: "-"
                                        )
                                        DialogDetailRow(
                                            label = "Nominal Alokasi",
                                            value = IfcaDashboardAggregator.formatRupiah(alloc.allocAmt),
                                            valueColor = TanriseColors.Positive
                                        )
                                    }
                                }
                            }

                            if (kprTranches.isNotEmpty()) {
                                val totalKprAmt = kprTranches.sumOf { it.allocAmt }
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
                                                text = "PENCAIRAN BANK KPR (TRANCHES)",
                                                color = TanriseColors.InfoBlue,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                        Text(
                                            text = IfcaDashboardAggregator.formatRupiah(totalKprAmt),
                                            color = TanriseColors.InfoBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = "Total Cair KPR: ${IfcaDashboardAggregator.formatRupiah(totalKprAmt)}",
                                        color = TanriseColors.TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }

                                kprTranches.forEach { tranche ->
                                    val bankLabel = tranche.bankCd?.takeIf { it.isNotBlank() }
                                        ?: schedule.financierCd?.takeIf { it.isNotBlank() }
                                        ?: "Bank"
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White)
                                            .border(1.dp, Color(0xFFD5E2EE), RoundedCornerShape(10.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Tahap ${tranche.seq} • $bankLabel",
                                                color = TanriseColors.InfoBlue,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = IfcaDashboardAggregator.formatRupiah(tranche.allocAmt),
                                                color = TanriseColors.InfoBlue,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        HorizontalDivider(color = Color(0xFFEBF1F7))
                                        DialogDetailRow(label = "Tahap", value = "Tahap ${tranche.seq}")
                                        DialogDetailRow(label = "Bank", value = bankLabel)
                                        DialogDetailRow(
                                            label = "No. Alokasi / Bukti",
                                            value = tranche.allocNo?.takeIf { it.isNotBlank() } ?: "-"
                                        )
                                        DialogDetailRow(
                                            label = "Tgl Pencairan",
                                            value = IfcaDashboardAggregator.formatDateReadable(tranche.creditDate ?: tranche.allocDate)
                                        )
                                        DialogDetailRow(
                                            label = "Keterangan",
                                            value = tranche.descs?.trim()?.takeIf { it.isNotBlank() } ?: "-"
                                        )
                                        DialogDetailRow(
                                            label = "Nominal Pencairan",
                                            value = IfcaDashboardAggregator.formatRupiah(tranche.allocAmt),
                                            valueColor = TanriseColors.InfoBlue
                                        )
                                        if (tranche.loanBalAmt != null) {
                                            DialogDetailRow(
                                                label = "Sisa Pinjaman Bank",
                                                value = IfcaDashboardAggregator.formatRupiah(tranche.loanBalAmt),
                                                valueColor = if (tranche.loanBalAmt > 0.0) TanriseColors.Danger else TanriseColors.Positive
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

@Composable
fun IfcaYearPickerDialog(
    years: List<Int>,
    selectedYear: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    SimpleOptionPickerDialog(
        title = "Pilih Tahun Jatuh Tempo",
        options = listOf<Pair<Int?, String>>(null to "Semua Tahun") + years.map { it to it.toString() },
        selectedKey = selectedYear,
        onSelect = {
            onSelect(it)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

@Composable
fun IfcaMonthPickerDialog(
    selectedMonth: Int?,
    onSelect: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    val months = listOf<Pair<Int?, String>>(null to "Semua Bulan") + (1..12).map { m ->
        m to monthLabelFull(m)
    }
    SimpleOptionPickerDialog(
        title = "Pilih Bulan",
        options = months,
        selectedKey = selectedMonth,
        onSelect = {
            onSelect(it)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

@Composable
fun IfcaStatusPickerDialog(
    statuses: List<StatusOptionDto>,
    selectedStatus: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf<Pair<String?, String>>(null to "Semua Status") + statuses.map {
        it.value to it.label
    }
    SimpleOptionPickerDialog(
        title = "Pilih Status Pembayaran",
        options = options,
        selectedKey = selectedStatus,
        onSelect = {
            onSelect(it)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

@Composable
fun IfcaCategoryPickerDialog(
    categories: List<String>,
    selectedCategory: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    val options = listOf<Pair<String?, String>>(null to "Semua Kategori Termin") + categories.map {
        it to it
    }
    SimpleOptionPickerDialog(
        title = "Pilih Kategori Termin",
        options = options,
        selectedKey = selectedCategory,
        onSelect = {
            onSelect(it)
            onDismiss()
        },
        onDismiss = onDismiss
    )
}

@Composable
fun IfcaProjectPickerDialog(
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(26.dp),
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
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FILTER PROYEK",
                                color = TanriseColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Pilih Proyek (${displayableProjects.size})",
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
                                .clickable(onClick = onDismiss),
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
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(
                                "Cari nama atau kode proyek...",
                                fontSize = 12.sp,
                                color = TanriseColors.TextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = TanriseColors.TealPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Hapus",
                                        tint = TanriseColors.TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TanriseColors.TealPrimary,
                            unfocusedBorderColor = TanriseColors.Border,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedTextColor = TanriseColors.TextPrimary,
                            unfocusedTextColor = TanriseColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        item {
                            OptionRow(
                                label = "Semua Proyek",
                                subLabel = "Tampilkan seluruh proyek aktif",
                                isSelected = selectedProjectNo == null,
                                onClick = {
                                    onSelect(null, null)
                                    onDismiss()
                                }
                            )
                        }
                        itemsIndexed(
                            items = filtered,
                            key = { idx, it -> "$idx-${it.entityCd}-${it.projectNo}" }
                        ) { _, proj ->
                            val cleanName = proj.projectName.trim()
                            OptionRow(
                                label = cleanName,
                                subLabel = "Kode: ${proj.projectNo} • Entitas ${proj.entityCd}",
                                isSelected = selectedProjectNo == proj.projectNo,
                                onClick = {
                                    onSelect(proj.projectNo, cleanName)
                                    onDismiss()
                                }
                            )
                        }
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
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T> SimpleOptionPickerDialog(
    title: String,
    options: List<Pair<T, String>>,
    selectedKey: T,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .heightIn(max = 520.dp),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FILTER LAPORAN",
                                color = TanriseColors.GoldSoft,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0x24FFFFFF))
                                .border(1.dp, Color(0x44FFFFFF), CircleShape)
                                .clickable(onClick = onDismiss),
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
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { (key, label) ->
                        OptionRow(
                            label = label,
                            subLabel = null,
                            isSelected = key == selectedKey,
                            onClick = { onSelect(key) }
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
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionRow(
    label: String,
    subLabel: String?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) TanriseColors.SoftMintPanel else Color.White)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) TanriseColors.TealPrimary else TanriseColors.Border,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = if (isSelected) TanriseColors.TealDark else TanriseColors.TextPrimary,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subLabel.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = subLabel,
                    color = TanriseColors.TextMuted,
                    fontSize = 10.sp
                )
            }
        }
        if (isSelected) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(TanriseColors.TealPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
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
                                    text = "RINGKASAN EKSEKUTIF",
                                    color = TanriseColors.GoldSoft,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.9.sp
                                )
                                Text(
                                    text = "Rekapitulasi Laporan",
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
                                contentDescription = "Tutup",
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
                    // Card 1: Sumber Data & Filter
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
                                text = "PARAMETER & SINKRONISASI",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            val sourceLabel = when {
                                state.isFirestoreFallback -> "Data Lama / Cadangan (Koneksi IFCA Terputus)"
                                state.errorMessage != null || state.isOfflineData -> "Offline / Tidak Terhubung (Data 0)"
                                else -> "Live Server IFCA"
                            }
                            val sourceColor = when {
                                state.isFirestoreFallback -> TanriseColors.Amber
                                state.errorMessage != null || state.isOfflineData -> TanriseColors.Danger
                                else -> TanriseColors.Positive
                            }
                            DialogDetailRow(
                                "Sumber Data",
                                sourceLabel,
                                valueColor = sourceColor
                            )
                            if (!state.lastSyncedLocalLabel.isNullOrBlank()) {
                                DialogDetailRow(
                                    "Terakhir Ditarik",
                                    state.lastSyncedLocalLabel
                                )
                            }
                            DialogDetailRow(
                                "Periode",
                                "${monthLabelFull(filter.month)} ${filter.year?.toString() ?: "Semua Tahun"}"
                            )
                            DialogDetailRow("Proyek", filter.projectLabel ?: "Semua Proyek")
                            DialogDetailRow(
                                "Status / Termin",
                                "${filter.status ?: "Semua Status"} • ${filter.category ?: "Semua Termin"}"
                            )
                            DialogDetailRow("Total Customer / Debitur", "${summary.totalCustomers} debitur")
                            DialogDetailRow("Total Unit / Jadwal", "${summary.totalUnits} unit • ${summary.totalSchedules} baris jadwal")
                            if (!summary.lastSyncedLabel.isNullOrBlank()) {
                                DialogDetailRow("Sync Server", summary.lastSyncedLabel)
                            }
                        }
                    }

                    // Card 2: Finansial & Sebaran Status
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
                                text = "RINGKASAN FINANSIAL",
                                color = TanriseColors.TealDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(TanriseColors.SoftMintPanel)
                                    .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "Total Pendapatan Terjadwal",
                                        color = TanriseColors.TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = IfcaDashboardAggregator.formatRupiah(summary.totalScheduled),
                                        color = TanriseColors.TealDark,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            DialogDetailRow(
                                "Realisasi Piutang (${IfcaDashboardAggregator.formatPercent(summary.collectionRate)})",
                                IfcaDashboardAggregator.formatRupiah(summary.totalRealized),
                                valueColor = TanriseColors.Positive
                            )
                            DialogDetailRow(
                                "Realisasi Kas Cair (${IfcaDashboardAggregator.formatPercent(summary.cashCollectionRate)})",
                                IfcaDashboardAggregator.formatRupiah(summary.totalCashRealized),
                                valueColor = TanriseColors.TealPrimary
                            )
                            HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                            DialogDetailRow(
                                "Sisa Piutang",
                                IfcaDashboardAggregator.formatRupiah(summary.totalOutstanding),
                                valueColor = if (summary.totalOutstanding > 0.0) TanriseColors.Danger else TanriseColors.Positive
                            )
                            DialogDetailRow(
                                "Sisa Belum Cair",
                                IfcaDashboardAggregator.formatRupiah(summary.totalCashOutstanding),
                                valueColor = if (summary.totalCashOutstanding > 0.0) TanriseColors.Amber else TanriseColors.Positive
                            )

                            if (state.statusMetrics.isNotEmpty()) {
                                HorizontalDivider(color = TanriseColors.Border, modifier = Modifier.padding(vertical = 2.dp))
                                val statusSummaryLine = state.statusMetrics.joinToString(" • ") {
                                    "${it.type.label}: ${it.unitCount}"
                                }
                                DialogDetailRow("Sebaran Status Unit", statusSummaryLine)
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
                                text = "${summary.totalUnits} Unit • ${summary.totalSchedules} Jadwal",
                                color = TanriseColors.TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = TanriseColors.TealDark),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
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
