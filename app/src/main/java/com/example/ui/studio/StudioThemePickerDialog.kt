package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.LocalCachedSettings
import com.example.data.model.parseHexColor
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalStudioTokens
import com.example.ui.theme.StudioChromePalette
import com.example.ui.theme.StudioDesignCatalog
import com.example.ui.theme.StudioStyleId

@Composable
fun StudioDesign2EntryBanner(
    metro: LocalCachedSettings,
    darkMode: Boolean,
    onOpenPicker: () -> Unit,
    onResetDesign2: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalStudioTokens.current
    val atelier = LocalAtelierColors.current
    val isDark = darkMode || atelier.isDark
    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
    val activeStyle = StudioStyleId.fromRawOrNull(metro.studioStyleId)
    val activePalette = StudioDesignCatalog.paletteById(metro.studioChromePaletteId)
    val cardShape = RoundedCornerShape(tokens.cardRadiusDp.coerceAtLeast(18).dp)

    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = cardShape,
        isDark = isDark,
        accentColor = activeAccent,
        highlighted = tokens.isActive,
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_design2_banner"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(activeAccent.copy(alpha = if (isDark) 0.22f else 0.14f))
                            .border(BorderStroke(0.85.dp, activeAccent.copy(alpha = 0.45f)), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF93C5FD) else activeAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Studio Design System 2.0",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                            fontWeight = FontWeight.Bold
                        )
                        val subtitle = when {
                            activeStyle != null && activePalette != null ->
                                "${activeStyle.title} · ${activePalette.title} · ${if (darkMode) "Ночь" else "День"}"
                            activeStyle != null ->
                                "${activeStyle.title} · Базовая палитра · ${if (darkMode) "Ночь" else "День"}"
                            else -> "5 стилевых профилей + 17 Chrome-палитр (добавочно к 30 темам)"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (tokens.isActive) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.SUBTLE,
                        shape = CircleShape,
                        isDark = isDark,
                        accentColor = activeAccent,
                        highlighted = true
                    ) {
                        Text(
                            text = "2.0 ON",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDark) Color.White else activeAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassPillButton(
                    text = "Выбрать стиль 2.0 и палитру",
                    onClick = onOpenPicker,
                    primary = true,
                    icon = Icons.Default.Palette,
                    height = 48.dp,
                    accentColor = activeAccent,
                    isDark = isDark,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_studio_design2_picker")
                )

                if (tokens.isActive) {
                    LiquidGlassIconBadge(
                        icon = Icons.Default.RestartAlt,
                        contentDescription = "Сбросить стиль 2.0",
                        onClick = onResetDesign2,
                        size = 48.dp,
                        isDark = isDark,
                        accentColor = activeAccent,
                        modifier = Modifier.testTag("reset_studio_design2_button")
                    )
                }
            }
        }
    }
}

@Composable
fun StudioThemePickerDialog(
    metro: LocalCachedSettings,
    darkMode: Boolean,
    onSelectStyle: (StudioStyleId) -> Unit,
    onSelectChromePalette: (String) -> Unit,
    onToggleDarkMode: () -> Unit,
    onResetToClassic: () -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalStudioTokens.current
    val activeStyle = StudioStyleId.fromRawOrNull(metro.studioStyleId)
    val activePaletteId = metro.studioChromePaletteId
    val previewStyle = activeStyle ?: StudioStyleId.OBSIDIAN_NEON
    val previewTokens = StudioDesignCatalog.resolveTokens(
        styleIdRaw = previewStyle.name,
        paletteIdRaw = activePaletteId,
        isDark = darkMode
    )

    val activeAccent = if (LocalAtelierColors.current.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else LocalAtelierColors.current.accent

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(previewStyle.cardRadiusDp.coerceAtLeast(22).dp),
            isDark = darkMode,
            accentColor = activeAccent,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 680.dp)
                .testTag("studio_theme_picker_dialog")
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Studio Design System 2.0",
                            style = MaterialTheme.typography.titleLarge,
                            color = if (darkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                        )
                        Text(
                            text = "5 стилей · 17 Chrome-палитр · без чистого #000000",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (darkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                        )
                    }
                    LiquidGlassIconBadge(
                        icon = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        onClick = onDismiss,
                        size = 48.dp,
                        isDark = darkMode,
                        accentColor = activeAccent,
                        modifier = Modifier.testTag("close_studio_picker")
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    // Day / Night + Reset strip
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(previewStyle.chipRadiusDp.coerceAtLeast(14).dp),
                                isDark = darkMode,
                                accentColor = activeAccent,
                                onClick = onToggleDarkMode,
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("studio_picker_toggle_dark"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = activeAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (darkMode) "Ночной (Soft-Dark)" else "Дневной (Light)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (darkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                                    )
                                }
                            }

                            if (tokens.isActive) {
                                LiquidGlassPillButton(
                                    text = "Классика",
                                    onClick = onResetToClassic,
                                    primary = false,
                                    height = 48.dp,
                                    accentColor = activeAccent,
                                    isDark = darkMode
                                )
                            }
                        }
                    }

                    // Live preview Bento card
                    item {
                        Surface(
                            shape = RoundedCornerShape(previewStyle.cardRadiusDp.dp),
                            color = previewTokens.background,
                            border = BorderStroke(previewStyle.borderWidthDp.dp, previewTokens.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ПРЕВЬЮ · ${previewStyle.title}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = previewTokens.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "R:${previewStyle.cardRadiusDp}dp · B:${previewStyle.borderWidthDp}dp · E:${previewStyle.elevationDp}dp",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = previewTokens.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(previewStyle.cardRadiusDp.dp),
                                        color = previewTokens.primaryContainer,
                                        modifier = Modifier.weight(1.2f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "Hero Focus",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = previewTokens.onPrimaryContainer
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "Рабочий стол",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = previewTokens.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(previewStyle.cardRadiusDp.dp),
                                        color = previewTokens.surface,
                                        border = BorderStroke(1.dp, previewTokens.outline.copy(alpha = 0.5f)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "Rail >= 600dp",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = previewTokens.secondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "48dp Touch",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = previewTokens.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5 Style Variants
                    item {
                        Text(
                            text = "5 стилевых профилей (геометрия + схема)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    items(StudioStyleId.entries, key = { it.name }) { style ->
                        val selected = activeStyle == style
                        val scheme = StudioDesignCatalog.resolveHexScheme(style, null, darkMode)
                        LiquidGlassSurface(
                            tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(style.cardRadiusDp.coerceAtLeast(16).dp),
                            isDark = darkMode,
                            accentColor = activeAccent,
                            highlighted = selected,
                            onClick = { onSelectStyle(style) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("studio_style_${style.name}"),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = style.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (darkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (selected) "АКТИВЕН" else style.tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) activeAccent else if (darkMode) Color(0xFF94A3B8) else Color(0xFF475569),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                                Text(
                                    text = style.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (darkMode) Color(0xFFCBD5E1) else Color(0xFF334155)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        scheme.primary,
                                        scheme.secondary,
                                        scheme.tertiary,
                                        scheme.background,
                                        scheme.surface,
                                        scheme.outline
                                    ).forEach { hex ->
                                        Box(
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(hex))
                                                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
                                        )
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "R:${style.cardRadiusDp}dp · B:${style.borderWidthDp}dp · E:${style.elevationDp}dp",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (darkMode) Color(0xFF94A3B8) else Color(0xFF475569)
                                    )
                                }
                            }
                        }
                    }

                    // 17 Chrome Split-Palettes
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "17 палитр Chrome-кружков",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (darkMode) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                            )
                            TextButton(
                                onClick = { onSelectChromePalette("") },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("База стиля", color = activeAccent)
                            }
                        }
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(StudioDesignCatalog.chromePalettes, key = { it.id }) { palette ->
                                ChromePaletteCircleOption(
                                    palette = palette,
                                    selected = activePaletteId == palette.id,
                                    onClick = { onSelectChromePalette(palette.id) }
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    LiquidGlassPillButton(
                        text = "Готово",
                        onClick = onDismiss,
                        primary = true,
                        height = 48.dp,
                        accentColor = activeAccent,
                        isDark = darkMode,
                        modifier = Modifier.testTag("studio_picker_done")
                    )
                }
            }
        }
    }
}

@Composable
private fun ChromePaletteCircleOption(
    palette: StudioChromePalette,
    selected: Boolean,
    onClick: () -> Unit
) {
    val topColor = parseHexColor(palette.topHex)
    val blColor = parseHexColor(palette.bottomLeftHex)
    val brColor = parseHexColor(palette.bottomRightHex)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("chrome_palette_${palette.id}")
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val diameter = size.minDimension
                drawArc(
                    color = topColor,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = true,
                    size = Size(diameter, diameter)
                )
                drawArc(
                    color = blColor,
                    startAngle = 90f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = Size(diameter, diameter)
                )
                drawArc(
                    color = brColor,
                    startAngle = 0f,
                    sweepAngle = 90f,
                    useCenter = true,
                    size = Size(diameter, diameter)
                )
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = palette.title,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = palette.title,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
