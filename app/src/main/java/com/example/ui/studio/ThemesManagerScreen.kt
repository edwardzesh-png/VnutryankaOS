package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.BuiltInTheme
import com.example.data.model.CustomTheme
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.GridCatalog
import com.example.data.model.IconShapeOption
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileStyle
import com.example.data.model.ParsedCrossPlatformTheme
import com.example.data.model.ResolvedPalette
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.colorToHex
import com.example.data.model.parseHexColor
import com.example.ui.common.QrCodeMatrixCanvas
import com.example.ui.launcher.LiveWallpaperCanvas
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.VisualIconShapeRow
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveComposeIconShape
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.StudioStyleId

@Composable
fun ThemesManagerScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    customThemesState: UiState<List<CustomTheme>>,
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onApplyParsedQrTheme: (ParsedCrossPlatformTheme) -> Unit = {},
    onBack: () -> Unit,
    onApplyBuiltInTheme: (BuiltInTheme) -> Unit,
    onApplyCustomTheme: (CustomTheme) -> Unit,
    onSaveCustomTheme: (CustomTheme) -> Unit,
    onToggleDarkMode: () -> Unit,
    onSetAccentHex: (String) -> Unit,
    onSetCustomColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?, primaryHex: String?) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetFontStyle: (String) -> Unit,
    onSetWallpaperStyle: (String) -> Unit,
    onAddSticker: (String) -> Unit,
    onOpenThemeEditor: () -> Unit,
    onNotify: (String) -> Unit,
    onSelectStudioStyle: (StudioStyleId) -> Unit = {},
    onSelectChromePalette: (String) -> Unit = {},
    onResetStudioDesign2: () -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showQrImporter by remember { mutableStateOf(false) }
    var showStudio2Picker by remember { mutableStateOf(false) }
    val currentBuiltIn = ThemeCatalog.byId(profile.activeThemeId)
    val cornerDp = metro.tileCornerDp

    Scaffold(
        containerColor = atelier.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 8.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.ink),
                    modifier = Modifier.size(42.dp).testTag("themes_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("темы и стили", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                    Text(
                        "Каждая тема меняет сразу весь стол: плитки, фон, углы, сетку и шрифт",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f),
                        maxLines = 2
                    )
                }
                if (undoCount > 0) {
                    Surface(
                        onClick = onUndoCustomization,
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.accent),
                        modifier = Modifier.padding(end = 6.dp).height(40.dp).testTag("themes_undo_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Отмена", tint = atelier.accent, modifier = Modifier.size(16.dp))
                            Text("($undoCount)", style = MaterialTheme.typography.labelMedium, color = atelier.ink)
                        }
                    }
                }
                Surface(
                    onClick = { showQrImporter = true },
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.primary),
                    modifier = Modifier.size(40.dp).testTag("themes_open_qr_scanner")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Сканер QR темы", tint = atelier.primary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Windows Phone Metro Pivot Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                listOf(
                    Triple(0, "30 тем", "tab_30_themes"),
                    Triple(1, "редактор", "tab_theme_editor"),
                    Triple(2, "экспорт ос", "tab_cross_platform")
                ).forEach { (idx, label, tag) ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .clickable { selectedTab = idx }
                            .testTag(tag)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.35f)
                        )
                        if (active) {
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.width(44.dp).height(3.dp).background(atelier.accent))
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> ThirtyThemesTab(
                    profile = profile,
                    metro = metro,
                    onApplyTheme = onApplyBuiltInTheme,
                    onToggleDarkMode = onToggleDarkMode,
                    onSetAccentHex = onSetAccentHex,
                    onSetCustomColors = onSetCustomColors,
                    onSaveCustomTheme = onSaveCustomTheme,
                    onSetIconShape = onSetIconShape,
                    onSetFontStyle = onSetFontStyle,
                    onOpenThemeEditor = onOpenThemeEditor,
                    onOpenStudio2Picker = { showStudio2Picker = true },
                    onResetStudioDesign2 = onResetStudioDesign2
                )
                1 -> ThemeAndWallpaperEditorTab(
                    profile = profile,
                    cornerDp = cornerDp,
                    customThemesState = customThemesState,
                    onSaveCustomTheme = onSaveCustomTheme,
                    onApplyCustomTheme = onApplyCustomTheme,
                    onSetWallpaperStyle = onSetWallpaperStyle,
                    onAddSticker = onAddSticker
                )
                else -> CrossPlatformThemeTab(
                    profile = profile,
                    cornerDp = cornerDp,
                    currentTheme = currentBuiltIn,
                    onCopyJson = { json ->
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Vnutryanka Theme", json))
                        onNotify("Формат темы скопирован для переноса на компьютер, веб и iOS")
                    },
                    onShareJson = { json ->
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "V.nutryanka.oS Theme")
                            putExtra(Intent.EXTRA_TEXT, json)
                        }
                        context.startActivity(Intent.createChooser(intent, "Экспорт темы"))
                    },
                    onOpenQrScanner = { showQrImporter = true }
                )
            }
        }
    }

    if (showQrImporter) {
        QrThemeImportDialog(
            onApplyParsedTheme = onApplyParsedQrTheme,
            onNotify = onNotify,
            onDismiss = { showQrImporter = false }
        )
    }

    if (showStudio2Picker) {
        StudioThemePickerDialog(
            metro = metro,
            darkMode = profile.darkMode,
            onSelectStyle = onSelectStudioStyle,
            onSelectChromePalette = onSelectChromePalette,
            onToggleDarkMode = onToggleDarkMode,
            onResetToClassic = onResetStudioDesign2,
            onDismiss = { showStudio2Picker = false }
        )
    }
}

@Composable
private fun ThirtyThemesTab(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onApplyTheme: (BuiltInTheme) -> Unit,
    onToggleDarkMode: () -> Unit,
    onSetAccentHex: (String) -> Unit,
    onSetCustomColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?, primaryHex: String?) -> Unit,
    onSaveCustomTheme: (CustomTheme) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetFontStyle: (String) -> Unit,
    onOpenThemeEditor: () -> Unit,
    onOpenStudio2Picker: () -> Unit = {},
    onResetStudioDesign2: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    var search by remember { mutableStateOf("") }
    var expandedCustomizeThemeId by remember { mutableStateOf<String?>(profile.activeThemeId) }

    val filtered = remember(search) {
        if (search.isBlank()) ThemeCatalog.themes
        else ThemeCatalog.themes.filter {
            it.name.contains(search, ignoreCase = true) ||
                it.category.contains(search, ignoreCase = true) ||
                it.themeSpirit.contains(search, ignoreCase = true)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StudioDesign2EntryBanner(
                metro = metro,
                darkMode = profile.darkMode,
                onOpenPicker = onOpenStudio2Picker,
                onResetDesign2 = onResetStudioDesign2
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(metro.tileCornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (profile.darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = atelier.accent
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(if (profile.darkMode) "Тёмное оформление" else "Светлое оформление", color = atelier.ink)
                                Text(
                                    "Переключает светлую бумагу или ночную сцену для любой из 30 тем",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.68f)
                                )
                            }
                        }
                        Switch(checked = profile.darkMode, onCheckedChange = { onToggleDarkMode() })
                    }

                    Text("Быстрый выбор акцента плиток", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemeCatalog.accentSwatches) { hex ->
                            val selected = profile.accentHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                                    .background(lumiaGradientBrush(parseHexColor(hex)))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = atelier.ink,
                                        shape = RoundedCornerShape(metro.tileCornerDp.dp)
                                    )
                                    .clickable { onSetAccentHex(hex) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    Text("Форма иконок (визуальный образец)", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    VisualIconShapeRow(
                        selectedShape = IconShapeOption.fromRaw(profile.iconShape),
                        tileCornerDp = metro.tileCornerDp,
                        onSelectShape = onSetIconShape
                    )

                    Text("Шрифт интерфейса", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemeCatalog.availableFonts) { fontKey ->
                            MetroOptionTileChip(
                                selected = profile.fontStyle == fontKey,
                                label = fontKey,
                                cornerDp = metro.tileCornerDp,
                                onClick = { onSetFontStyle(fontKey) }
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenThemeEditor,
                        shape = RoundedCornerShape(metro.tileCornerDp.dp),
                        color = atelier.primary,
                        modifier = Modifier.fillMaxWidth().testTag("themes_open_color_editor")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Открыть глобальный редактор цветов (Primary & Accent)",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Поиск среди 30 тем по названию или стилю...") },
                singleLine = true,
                shape = RoundedCornerShape(metro.tileCornerDp.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        items(filtered, key = { it.id }) { theme ->
            val active = profile.activeThemeId == theme.id
            val isExpanded = expandedCustomizeThemeId == theme.id
            val preview = theme.resolvePalette(
                isDark = if (active) profile.darkMode else theme.darkByDefault,
                customPrimaryHex = if (active) metro.customPrimaryHex else null,
                customAccentHex = if (active) metro.customAccentHex.ifBlank { profile.accentHex } else null,
                customBackgroundHex = if (active) metro.customBackgroundHex else null,
                customSurfaceHex = if (active) metro.customSurfaceHex else null,
                customInkHex = if (active) metro.customInkHex else null
            )
            val wpTitle = ThemeCatalog.availableWallpapers.firstOrNull { it.first == theme.defaultWallpaper }?.second ?: theme.defaultWallpaper
            val gridTitle = GridCatalog.byIndex(theme.defaultGridIndex).title

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    onClick = {
                        onApplyTheme(theme)
                        expandedCustomizeThemeId = if (isExpanded && active) null else theme.id
                    },
                    shape = RoundedCornerShape(metro.tileCornerDp.dp),
                    color = preview.surface,
                    border = BorderStroke(
                        if (active) 2.5.dp else 1.dp,
                        if (active) preview.accent else preview.ink.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("theme_item_${theme.number}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mini Workspace Live Tile Preview
                        ThemeWorkspaceMiniPreview(
                            theme = theme,
                            palette = preview
                        )

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "#${theme.number} · ${theme.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = preview.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (active) {
                                    Text(
                                        text = "АКТИВНА",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = preview.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = theme.themeSpirit,
                                style = MaterialTheme.typography.labelSmall,
                                color = preview.ink.copy(alpha = 0.82f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${theme.defaultDesktopLayout.label} · ${theme.defaultTileStyle.label} · $gridTitle · Обои: $wpTitle",
                                style = MaterialTheme.typography.labelSmall,
                                color = preview.accent,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                if (!active) onApplyTheme(theme)
                                expandedCustomizeThemeId = if (isExpanded) null else theme.id
                            },
                            modifier = Modifier.size(34.dp).testTag("theme_customize_toggle_${theme.number}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Настроить под себя",
                                tint = if (isExpanded) preview.accent else preview.ink.copy(alpha = 0.72f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isExpanded && active) {
                    InlineThemeCustomizerPanel(
                        theme = theme,
                        profile = profile,
                        metro = metro,
                        preview = preview,
                        onSetCustomColors = onSetCustomColors,
                        onToggleDarkMode = onToggleDarkMode,
                        onSaveAsPreset = { custom -> onSaveCustomTheme(custom) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeWorkspaceMiniPreview(
    theme: BuiltInTheme,
    palette: ResolvedPalette
) {
    val tileShape = RoundedCornerShape(theme.defaultTileCornerDp.coerceAtMost(8).dp)
    val iconShape = resolveComposeIconShape(theme.defaultIconShape)
    val isGlass = theme.defaultTileStyle == MetroTileStyle.FROSTED_GLASS
    val isInk = theme.defaultTileStyle == MetroTileStyle.MONOCHROME_INK
    val isMaterial = theme.defaultDesktopLayout == DesktopLayoutMode.MATERIAL_SCREEN

    Box(
        modifier = Modifier
            .size(width = 68.dp, height = 74.dp)
            .clip(RoundedCornerShape(theme.defaultTileCornerDp.coerceAtMost(8).dp))
            .background(palette.background)
            .border(1.dp, palette.ink.copy(alpha = 0.25f), RoundedCornerShape(theme.defaultTileCornerDp.coerceAtMost(8).dp))
            .padding(5.dp)
    ) {
        if (isMaterial) {
            // 2x2 Material mini icons grid
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                repeat(2) { rowIdx ->
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        repeat(2) { colIdx ->
                            val tint = if ((rowIdx + colIdx) % 2 == 0) palette.accent else palette.secondaryAccent
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize()
                                    .clip(iconShape)
                                    .background(tint.copy(alpha = if (isGlass) 0.42f else 0.9f))
                                    .border(0.8.dp, palette.ink.copy(alpha = 0.25f), iconShape)
                            )
                        }
                    }
                }
            }
        } else {
            // Lumia mini tile mosaic preview
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                // Wide top tile
                val topBrush = when {
                    isGlass -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), palette.accent.copy(alpha = 0.35f)))
                    isInk -> Brush.linearGradient(listOf(palette.ink, palette.ink.copy(alpha = 0.85f)))
                    else -> lumiaGradientBrush(palette.accent)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(tileShape)
                        .background(topBrush)
                        .border(0.8.dp, if (isGlass) Color.White.copy(alpha = 0.75f) else Color.Transparent, tileShape)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 5.dp)
                            .size(12.dp)
                            .clip(iconShape)
                            .background(if (isInk) palette.background else Color.White.copy(alpha = 0.85f))
                    )
                }
                // Two bottom tiles
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val leftBrush = when {
                        isGlass -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), palette.surface.copy(alpha = 0.45f)))
                        isInk -> Brush.linearGradient(listOf(palette.background, palette.surface))
                        else -> lumiaGradientBrush(palette.secondaryAccent)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(tileShape)
                            .background(leftBrush)
                            .border(0.8.dp, if (isInk) palette.ink else Color.White.copy(alpha = 0.5f), tileShape)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clip(tileShape)
                            .background(lumiaGradientBrush(palette.accent.copy(alpha = 0.82f)))
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineThemeCustomizerPanel(
    theme: BuiltInTheme,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    preview: ResolvedPalette,
    onSetCustomColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?, primaryHex: String?) -> Unit,
    onToggleDarkMode: () -> Unit,
    onSaveAsPreset: (CustomTheme) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var selectedSlot by remember { mutableStateOf("PRIMARY") } // PRIMARY, ACCENT, BG, SURFACE, INK
    val slotColor = when (selectedSlot) {
        "PRIMARY" -> preview.primary
        "BG" -> preview.background
        "SURFACE" -> preview.surface
        "INK" -> preview.ink
        else -> preview.accent
    }
    var red by remember(selectedSlot, slotColor) { mutableFloatStateOf(slotColor.red) }
    var green by remember(selectedSlot, slotColor) { mutableFloatStateOf(slotColor.green) }
    var blue by remember(selectedSlot, slotColor) { mutableFloatStateOf(slotColor.blue) }
    val mixedColor = Color(red, green, blue, 1f)
    val mixedHex = colorToHex(mixedColor)
    val bgSwatches = if (profile.darkMode) ThemeCatalog.backgroundSwatchesDark else ThemeCatalog.backgroundSwatchesLight

    Surface(
        shape = RoundedCornerShape(metro.tileCornerDp.coerceAtLeast(2).dp),
        color = atelier.background,
        border = BorderStroke(1.2.dp, atelier.accent),
        modifier = Modifier.fillMaxWidth().testTag("inline_theme_customizer_${theme.number}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Настроить «${theme.name}» под себя",
                    style = MaterialTheme.typography.titleSmall,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onSetCustomColors(theme.accentHex, "", "", "", "") }) {
                    Text("Сбросить", style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                "Выберите элемент (Основной, Акцент, Фон, Карточки или Текст) и подберите оттенок ползунками",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.68f)
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val roles = listOf(
                    "PRIMARY" to "Основной",
                    "ACCENT" to "Акцент",
                    "BG" to "Фон",
                    "SURFACE" to "Карточки",
                    "INK" to "Чернила"
                )
                items(roles) { (key, title) ->
                    MetroOptionTileChip(
                        selected = selectedSlot == key,
                        label = title,
                        cornerDp = metro.tileCornerDp,
                        onClick = { selectedSlot = key }
                    )
                }
            }

            if (selectedSlot == "PRIMARY") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCatalog.primarySwatches) { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                                .background(lumiaGradientBrush(parseHexColor(hex)))
                                .border(
                                    width = if (metro.customPrimaryHex.equals(hex, true)) 2.5.dp else 1.dp,
                                    color = atelier.ink,
                                    shape = RoundedCornerShape(metro.tileCornerDp.dp)
                                )
                                .clickable { onSetCustomColors(null, null, null, null, hex) }
                        )
                    }
                }
            } else if (selectedSlot == "ACCENT") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCatalog.accentSwatches) { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                                .background(lumiaGradientBrush(parseHexColor(hex)))
                                .border(
                                    width = if (profile.accentHex.equals(hex, true)) 2.5.dp else 1.dp,
                                    color = atelier.ink,
                                    shape = RoundedCornerShape(metro.tileCornerDp.dp)
                                )
                                .clickable { onSetCustomColors(hex, null, null, null, null) }
                        )
                    }
                }
            } else if (selectedSlot == "BG") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bgSwatches) { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (metro.customBackgroundHex.equals(hex, true)) 2.5.dp else 1.dp,
                                    color = atelier.ink,
                                    shape = RoundedCornerShape(metro.tileCornerDp.dp)
                                )
                                .clickable { onSetCustomColors(null, hex, null, null, null) }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(mixedColor)
                        .border(1.5.dp, atelier.ink, CircleShape)
                )
                Text("Свой тон: $mixedHex", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onToggleDarkMode) {
                    Text(if (profile.darkMode) "Светлее" else "Темнее", style = MaterialTheme.typography.labelSmall)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("R", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = red, onValueChange = { red = it }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("G", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = green, onValueChange = { green = it }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("B", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = blue, onValueChange = { blue = it }, modifier = Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        when (selectedSlot) {
                            "PRIMARY" -> onSetCustomColors(null, null, null, null, mixedHex)
                            "BG" -> onSetCustomColors(null, mixedHex, null, null, null)
                            "SURFACE" -> onSetCustomColors(null, null, mixedHex, null, null)
                            "INK" -> onSetCustomColors(null, null, null, mixedHex, null)
                            else -> onSetCustomColors(mixedHex, null, null, null, null)
                        }
                    },
                    shape = RoundedCornerShape(metro.tileCornerDp.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                        .background(lumiaGradientBrush(atelier.accent))
                        .testTag("apply_inline_custom_color")
                ) {
                    Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                        Text("Применить цвет", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
                OutlinedButton(
                    onClick = {
                        onSaveAsPreset(
                            CustomTheme(
                                name = "${theme.name} (своя)",
                                darkMode = profile.darkMode,
                                backgroundHex = colorToHex(preview.background),
                                surfaceHex = colorToHex(preview.surface),
                                inkHex = colorToHex(preview.ink),
                                accentHex = profile.accentHex,
                                iconShape = profile.iconShape,
                                fontKey = profile.fontStyle,
                                wallpaperPattern = profile.wallpaperStyle
                            )
                        )
                    },
                    shape = RoundedCornerShape(metro.tileCornerDp.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("В пресеты")
                }
            }
        }
    }
}

@Composable
private fun ThemeAndWallpaperEditorTab(
    profile: LauncherProfile,
    cornerDp: Int,
    customThemesState: UiState<List<CustomTheme>>,
    onSaveCustomTheme: (CustomTheme) -> Unit,
    onApplyCustomTheme: (CustomTheme) -> Unit,
    onSetWallpaperStyle: (String) -> Unit,
    onAddSticker: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var themeName by remember { mutableStateOf("Авторский оттиск") }
    var bgHex by remember { mutableStateOf("#F5F2EB") }
    var surfaceHex by remember { mutableStateOf("#EAE5DB") }
    var inkHex by remember { mutableStateOf("#141518") }
    var accentHex by remember { mutableStateOf(profile.accentHex) }
    val selectedShape = IconShapeOption.fromRaw(profile.iconShape)
    val selectedFont = profile.fontStyle
    var selectedWallpaper by remember { mutableStateOf(profile.wallpaperStyle) }
    var stickerText by remember { mutableStateOf("МАСТЕРСКАЯ") }
    var darkMode by remember { mutableStateOf(profile.darkMode) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Живые обои рабочего стола", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
            Text(
                "Нажмите на любую текстуру ниже — она сразу заменит фон главного рабочего стола",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.68f)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(cornerDp.dp))
                    .border(1.5.dp, atelier.ink, RoundedCornerShape(cornerDp.dp))
            ) {
                LiveWallpaperCanvas(
                    wallpaperStyle = selectedWallpaper,
                    customWallpaperPath = null,
                    gpuSaverMode = profile.gpuSaverMode
                )
                Surface(
                    color = atelier.surface.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(cornerDp.dp),
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp)
                ) {
                    Text(
                        text = if (profile.gpuSaverMode) "Режим энерго-эко (статичный фон)" else "Живая анимация фона активна",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ThemeCatalog.availableWallpapers) { (key, title) ->
                    MetroOptionTileChip(
                        selected = selectedWallpaper == key,
                        label = title,
                        cornerDp = cornerDp,
                        onClick = {
                            selectedWallpaper = key
                            onSetWallpaperStyle(key)
                        }
                    )
                }
            }
        }

        item {
            Text("Стикеры на живую плитку", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Text(
                "Короткие надписи, которые появляются при перелистывании верхней плитки часов",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.68f)
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = stickerText,
                    onValueChange = { stickerText = it },
                    label = { Text("Текст стикера") },
                    singleLine = true,
                    shape = RoundedCornerShape(cornerDp.dp),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = { onAddSticker(stickerText) },
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .height(54.dp)
                        .clip(RoundedCornerShape(cornerDp.dp))
                        .background(lumiaGradientBrush(atelier.accent))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(4.dp))
                        Text("На стол", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(cornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Конструктор своей темы", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                    Text(
                        "Задайте цвета вручную, чтобы сохранить собственный набор как отдельную тему в облаке",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                    OutlinedTextField(
                        value = themeName,
                        onValueChange = { themeName = it },
                        label = { Text("Название темы") },
                        singleLine = true,
                        shape = RoundedCornerShape(cornerDp.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = bgHex, onValueChange = { bgHex = it }, label = { Text("Фон") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = accentHex, onValueChange = { accentHex = it }, label = { Text("Акцент") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = surfaceHex, onValueChange = { surfaceHex = it }, label = { Text("Карточки") }, modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = inkHex, onValueChange = { inkHex = it }, label = { Text("Чернила") }, modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Тёмный вариант по умолчанию", color = atelier.ink)
                        Switch(checked = darkMode, onCheckedChange = { darkMode = it })
                    }
                    Surface(
                        onClick = {
                            val newTheme = CustomTheme(
                                name = themeName,
                                darkMode = darkMode,
                                backgroundHex = bgHex,
                                surfaceHex = surfaceHex,
                                inkHex = inkHex,
                                accentHex = accentHex,
                                iconShape = selectedShape.name,
                                fontKey = selectedFont,
                                wallpaperPattern = selectedWallpaper,
                                stickerLabels = listOf(stickerText.ifBlank { "ВНУТРЯНКА" }, "EST. 2026"),
                                crossPlatformTarget = "Android / Web / Desktop / iOS"
                            )
                            onSaveCustomTheme(newTheme)
                        },
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(cornerDp.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                            .testTag("save_custom_theme_button")
                    ) {
                        Box(modifier = Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
                            Text("Сохранить тему в облаке", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        if (customThemesState is UiState.Success && customThemesState.data.isNotEmpty()) {
            item {
                Text("Сохранённые авторские темы", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            }
            items(customThemesState.data, key = { it.id }) { custom ->
                Surface(
                    onClick = { onApplyCustomTheme(custom) },
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, parseHexColor(custom.accentHex)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(custom.name, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                            Text("${custom.fontKey} · ${custom.wallpaperPattern}", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.7f))
                        }
                        Text("Применить", style = MaterialTheme.typography.labelLarge, color = atelier.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CrossPlatformThemeTab(
    profile: LauncherProfile,
    cornerDp: Int,
    currentTheme: BuiltInTheme,
    onCopyJson: (String) -> Unit,
    onShareJson: (String) -> Unit,
    onOpenQrScanner: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val json = remember(profile, currentTheme) {
        ThemeCatalog.exportThemeAsCrossPlatformJson(
            theme = currentTheme,
            darkMode = profile.darkMode,
            accentHex = profile.accentHex,
            iconShape = profile.iconShape,
            fontKey = profile.fontStyle,
            wallpaperStyle = profile.wallpaperStyle
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Кроссплатформенный перенос тем", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "Это готовое описание вашей текущей темы в текстовом виде: его можно перенести на компьютер, в браузерную версию или на iOS.",
                style = MaterialTheme.typography.bodyMedium,
                color = atelier.ink.copy(alpha = 0.72f)
            )
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = { onCopyJson(json) },
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(cornerDp.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Копировать код", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    OutlinedButton(
                        onClick = { onShareJson(json) },
                        shape = RoundedCornerShape(cornerDp.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Отправить")
                    }
                }
                Button(
                    onClick = onOpenQrScanner,
                    shape = RoundedCornerShape(cornerDp.dp),
                    modifier = Modifier.fillMaxWidth().testTag("cross_platform_scan_qr_button")
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Импортировать QR-тему (Камера / Фото / Код)")
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(cornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth().testTag("theme_qr_preset_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Живой QR-пресет темы",
                        style = MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Отсканируйте камерой другого устройства для переноса параметров темы",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.72f)
                    )
                    QrCodeMatrixCanvas(
                        payload = json,
                        darkColor = atelier.ink,
                        lightColor = Color.White,
                        size = 184.dp
                    )
                }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(cornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = json,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
