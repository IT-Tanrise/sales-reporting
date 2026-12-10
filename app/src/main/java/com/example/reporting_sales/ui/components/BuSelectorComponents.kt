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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Domain
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.reporting_sales.R
import com.example.reporting_sales.data.remote.EntityOptionDto
import com.example.reporting_sales.data.remote.ProjectOptionDto
import com.example.reporting_sales.ui.theme.Reporting_salesTheme
import com.example.reporting_sales.ui.theme.TanriseColors
import kotlin.math.abs

/**
 * Pemetaan foto/banner untuk setiap Business Unit (BU / PT).
 * Cara menambahkan foto BU:
 * 1. Taruh file gambar (jpg / png / webp) ke folder: app/src/main/res/drawable/
 * 2. Hubungkan kode `entityCd` ke `R.drawable.nama_file` pada `when` di bawah ini.
 */
@DrawableRes
fun resolveBuPhotoRes(entityCd: String, displayName: String = "", photoHint: String = ""): Int? {
    val code = entityCd.trim().uppercase()
    val name = "$displayName $photoHint".trim().lowercase()
    return when {
        name.contains("grand sunrise") || name.contains("grandsunrise") ->
            R.drawable.proj_grand_sunrise
        name.contains("taman dayu") || name.contains("tamandayu") || code == "0033" ->
            R.drawable.bu_taman_dayu
        code.isEmpty() && name.isEmpty() -> null
        else -> null
    }
}

/**
 * Pemetaan logo resmi untuk setiap Business Unit (BU / PT).
 * Cara menambahkan logo BU:
 * 1. Taruh file logo (png / webp / xml vector) ke folder: app/src/main/res/drawable/
 * 2. Hubungkan kode `entityCd` ke `R.drawable.nama_file` pada `when` di bawah ini.
 */
@DrawableRes
fun resolveBuLogoRes(entityCd: String, displayName: String = ""): Int? {
    val code = entityCd.trim().uppercase()
    val name = displayName.trim().lowercase()
    return when {
        name.contains("grand sunrise") || name.contains("grandsunrise") ->
            R.drawable.logo_grand_sunrise
        name.contains("taman dayu") || name.contains("tamandayu") || code == "0033" ->
            R.drawable.logo_taman_dayu
        else -> null
    }
}

private fun resolveBuMonogram(displayName: String, entityCd: String?): String {
    val clean = displayName
        .replace(Regex("(?i)\\b(PT|CV|TBK|PERSERO|GROUP|GRUP)\\b"), " ")
        .replace(Regex("[^A-Za-z0-9 ]"), " ")
        .trim()
    val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
        words.size == 1 && words[0].length >= 2 -> words[0].take(2).uppercase()
        words.size == 1 -> words[0].uppercase()
        !entityCd.isNullOrBlank() -> entityCd.trim().takeLast(2).uppercase()
        else -> "BU"
    }
}

private fun resolveBuCrestPalette(entityCd: String?): BuCardPalette {
    if (entityCd.isNullOrBlank()) {
        return BuCardPalette(Color(0xFF042F2A), Color(0xFF0F766E), TanriseColors.GoldSoft)
    }
    val idx = abs(entityCd.trim().uppercase().hashCode()) % buCardPalettes.size
    return buCardPalettes[idx]
}

@Composable
fun BuLogoBadge(
    entityCd: String?,
    displayName: String,
    sizeDp: Int = 36,
    modifier: Modifier = Modifier,
    logoHint: String = ""
) {
    val logoRes = remember(entityCd, displayName, logoHint) {
        resolveBuLogoRes(
            entityCd = entityCd.orEmpty(),
            displayName = "$displayName $logoHint"
        )
    }
    val cornerRadius = (sizeDp * 0.30f).dp
    val isAllBu = entityCd.isNullOrBlank()
    val isDarkLogo = logoRes == R.drawable.logo_grand_sunrise
    val crestPalette = remember(entityCd) { resolveBuCrestPalette(entityCd) }
    val monogram = remember(displayName, entityCd) { resolveBuMonogram(displayName, entityCd) }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                when {
                    isDarkLogo -> Brush.linearGradient(listOf(Color(0xFF2B354B), Color(0xFF2B354B)))
                    isAllBu || logoRes != null -> Brush.linearGradient(listOf(Color.White, Color(0xFFF3FAF8)))
                    else -> Brush.linearGradient(listOf(crestPalette.startColor, crestPalette.endColor))
                }
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        TanriseColors.GoldSoft.copy(alpha = 0.90f),
                        Color.White.copy(alpha = 0.85f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            logoRes != null -> {
                Image(
                    painter = painterResource(id = logoRes),
                    contentDescription = displayName,
                    contentScale = if (isDarkLogo) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (isDarkLogo) 0.dp else (sizeDp * 0.08f).dp)
                )
            }

            isAllBu -> {
                Image(
                    painter = painterResource(id = R.drawable.ic_tanrise_logo),
                    contentDescription = displayName,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding((sizeDp * 0.17f).dp)
                )
            }

            else -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = crestPalette.accentColor.copy(alpha = 0.24f),
                        radius = size.minDimension * 0.44f,
                        center = Offset(size.width * 0.85f, size.height * 0.18f)
                    )
                }
                Text(
                    text = monogram,
                    color = Color.White,
                    fontSize = (sizeDp * 0.36f).sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.4.sp,
                    maxLines = 1
                )
            }
        }
    }
}

// =====================================================================
// CLEAN APP NAME HEADER
// =====================================================================

@Composable
fun AppTopNameHeader(
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color.White, TanriseColors.SoftMintPanel)
                    )
                )
                .border(1.dp, TanriseColors.SoftMintBorder, RoundedCornerShape(12.dp))
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_tanrise_logo),
                contentDescription = stringResource(id = R.string.app_name),
                modifier = Modifier.fillMaxSize()
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.app_name),
                color = TanriseColors.TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Property Reporting System",
                color = TanriseColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Light,
                letterSpacing = 0.2.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (!subtitle.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = TanriseColors.TealTint,
                border = BorderStroke(1.dp, TanriseColors.SoftMintBorder)
            ) {
                Text(
                    text = subtitle,
                    color = TanriseColors.TealDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

// =====================================================================
// CENTERED 3-TAB FLOATING GLASS DOCK (Report | List | Account)
// =====================================================================

@Composable
fun ExecutiveBottomGlassDock(
    selectedTab: ExecutiveTab,
    onSelectTab: (ExecutiveTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .height(60.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.White.copy(alpha = 0.90f),
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White,
                        TanriseColors.SoftMintBorder
                    )
                )
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExecutiveTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(RoundedCornerShape(19.dp))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(
                                        listOf(
                                            TanriseColors.TealTint,
                                            Color(0xFFD2EFEA)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Transparent)
                                    )
                                }
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        1.dp,
                                        TanriseColors.SoftMintBorder,
                                        RoundedCornerShape(19.dp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (isSelected) TanriseColors.TealDark else TanriseColors.TextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = tab.label,
                                color = if (isSelected) TanriseColors.TealDark else TanriseColors.TextMuted,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
// FULL-PAGE POP-UP CHOOSE BU (FULL-BLEED PHOTO + BU LOGO BADGE + OVERLAY TITLE)
// =====================================================================

@Composable
fun EntityPickerFullPageDialog(
    entities: List<EntityOptionDto>,
    allProjects: List<ProjectOptionDto>,
    selectedEntityCd: String?,
    onSelectEntity: (entityCd: String?, entityLabel: String?) -> Unit,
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
            EntityPickerFullPageContent(
                entities = entities,
                allProjects = allProjects,
                selectedEntityCd = selectedEntityCd,
                onSelectEntity = onSelectEntity,
                onDismiss = onDismiss
            )
        }
    }
}

@Composable
private fun EntityPickerFullPageContent(
    entities: List<EntityOptionDto>,
    allProjects: List<ProjectOptionDto>,
    selectedEntityCd: String?,
    onSelectEntity: (entityCd: String?, entityLabel: String?) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    val filtered = remember(entities, allProjects, query) {
        if (query.isBlank()) {
            entities
        } else {
            val q = query.trim().lowercase()
            entities.filter { entity ->
                val name = resolveEntityDisplayName(entity).lowercase()
                val code = entity.entityCd.lowercase()
                val matchesProject = allProjects.any { proj ->
                    proj.entityCd.trim().equals(entity.entityCd.trim(), ignoreCase = true) &&
                        proj.projectName.lowercase().contains(q)
                }
                name.contains(q) || code.contains(q) || matchesProject
            }
        }
    }

    GlassAmbientBackground(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pinned Frosted Glass Header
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
                                text = "SELECT BUSINESS UNIT",
                                color = TanriseColors.TealPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.9.sp
                            )
                            Text(
                                text = "Business Units (${entities.size})",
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
                                text = "Search company, project, or BU code...",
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
                            unfocusedContainerColor = Color(0xFFF8FCFB)
                        ),
                        singleLine = true
                    )
                }
            }

            // Full-Page Scrollable Card Deck (BU Logo + Full Image + Overlaid Title)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (query.isBlank()) {
                    item(key = "all-bu-hero") {
                        AllBuConsolidationCard(
                            entityCount = entities.size,
                            projectCount = allProjects.size,
                            isSelected = selectedEntityCd.isNullOrBlank(),
                            onClick = {
                                onSelectEntity(null, null)
                                onDismiss()
                            }
                        )
                    }
                }

                itemsIndexed(
                    items = filtered,
                    key = { idx, e -> "full-bu-$idx-${e.entityCd}" }
                ) { idx, entity ->
                    val isSelected = selectedEntityCd?.trim()
                        .equals(entity.entityCd.trim(), ignoreCase = true)
                    val entityProjects = allProjects.filter {
                        it.entityCd.trim().equals(entity.entityCd.trim(), ignoreCase = true)
                    }
                    val palette = buCardPalettes[idx % buCardPalettes.size]

                    BuPhotoCard(
                        entity = entity,
                        projects = entityProjects,
                        palette = palette,
                        isSelected = isSelected,
                        onClick = {
                            onSelectEntity(entity.entityCd, resolveEntityDisplayName(entity))
                            onDismiss()
                        }
                    )
                }

                if (filtered.isEmpty()) {
                    item(key = "empty-bu") {
                        GlassSurfaceCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Business unit not found",
                                    color = TanriseColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Try another company or project keyword.",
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
private fun AllBuConsolidationCard(
    entityCount: Int,
    projectCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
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
                    center = Offset(size.width * 0.90f, size.height * 0.18f)
                )
                drawCircle(
                    color = Color(0x18FFFFFF),
                    radius = size.height * 0.52f,
                    center = Offset(size.width * 0.68f, size.height * 0.96f)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x70042F2A))
                    .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Domain,
                        contentDescription = null,
                        tint = TanriseColors.GoldSoft,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "$entityCount BUs • $projectCount Projects",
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

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BuLogoBadge(
                    entityCd = null,
                    displayName = "Tanrise Property",
                    sizeDp = 44
                )
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Text(
                        text = "All BUs / Entities",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Show consolidation across all entities",
                        color = Color(0xFFCCFBF1),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private data class BuCardPalette(
    val startColor: Color,
    val endColor: Color,
    val accentColor: Color
)

private val buCardPalettes = listOf(
    BuCardPalette(Color(0xFF064E3B), Color(0xFF0F766E), Color(0xFF5EEAD4)),
    BuCardPalette(Color(0xFF0F3D5E), Color(0xFF0284C7), Color(0xFF7DD3FC)),
    BuCardPalette(Color(0xFF14532D), Color(0xFF15803D), Color(0xFF86EFAC)),
    BuCardPalette(Color(0xFF3F3B20), Color(0xFFB45309), Color(0xFFFCD34D))
)

@Composable
private fun BuPhotoCard(
    entity: EntityOptionDto,
    projects: List<ProjectOptionDto>,
    palette: BuCardPalette,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val displayName = remember(entity) { resolveEntityDisplayName(entity) }
    val projectHint = remember(projects) { projects.joinToString(" ") { it.projectName } }
    val photoRes = remember(entity.entityCd, displayName, projectHint) {
        resolveBuPhotoRes(
            entityCd = entity.entityCd,
            displayName = displayName,
            photoHint = projectHint
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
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
        // Full-bleed image card with prominent BU Logo + overlaid title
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
                    contentDescription = displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = palette.accentColor.copy(alpha = 0.20f),
                        radius = size.height * 0.72f,
                        center = Offset(size.width * 0.88f, size.height * 0.25f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = size.height * 0.45f,
                        center = Offset(size.width * 0.14f, size.height * 0.92f)
                    )
                    // Subtle architectural skyline blocks on the right
                    val baseY = size.height * 0.76f
                    val barW = 16.dp.toPx()
                    val heights = listOf(0.28f, 0.48f, 0.36f, 0.56f, 0.32f)
                    heights.forEachIndexed { i, hRatio ->
                        val h = size.height * hRatio
                        val left = size.width - (heights.size - i) * (barW + 6.dp.toPx()) - 14.dp.toPx()
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.11f),
                            topLeft = Offset(left, baseY - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                        )
                    }
                    val step = 28.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.06f),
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
                        .padding(end = 24.dp)
                        .size(80.dp)
                )
            }

            // Bottom gradient scrim so overlaid white title & logo stay crisp on bright photos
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
                val projWord = if (projects.size == 1) "Project" else "Projects"
                Text(
                    text = if (projects.isNotEmpty()) "BU ${entity.entityCd.trim()} • ${projects.size} $projWord"
                    else "BU ${entity.entityCd.trim()}",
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BuLogoBadge(
                    entityCd = entity.entityCd,
                    displayName = displayName,
                    sizeDp = 44,
                    logoHint = projects.firstOrNull()?.projectName.orEmpty()
                )
                Text(
                    text = displayName,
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

@Preview(showBackground = true, widthDp = 412, heightDp = 892)
@Composable
private fun PreviewBuFullPageCards() {
    Reporting_salesTheme {
        EntityPickerFullPageContent(
            entities = listOf(
                EntityOptionDto("0033", "PT Taman Dayu"),
                EntityOptionDto("0027", "Grand Sunrise")
            ),
            allProjects = listOf(
                ProjectOptionDto("0033010", "The Taman Dayu", "0033"),
                ProjectOptionDto("0033011", "Elevare Boulevard", "0033"),
                ProjectOptionDto("0027001", "Grand Sunrise", "0027")
            ),
            selectedEntityCd = "0033",
            onSelectEntity = { _, _ -> },
            onDismiss = {}
        )
    }
}
