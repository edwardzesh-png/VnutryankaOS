package com.example.ui.studio

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CustomTheme
import com.example.data.model.IconShapeOption
import com.example.data.model.LauncherProfile
import com.example.data.model.SavedPalettePreset
import com.example.data.model.ThemeCatalog
import com.example.data.model.colorToHex
import com.example.data.model.parseHexColor
import com.example.ui.common.QrCodeMatrixCanvas
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.PaletteOfTheDayCard
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveComposeIconShape
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.StudioStyleId

private enum class ThemeColorSlot(val label: String, val hint: String) {
    PRIMARY("Основной (Primary)", "Кнопки Material, выделение вкладок, верхние плашки и иконки действий"),
    ACCENT("Акцент (Accent)", "Живые плитки Lumia, панель задач Win и активные рамки"),
    BACKGROUND("Фон стола", "Базовый цвет полотна рабочего стола и экранов студии"),
    SURFACE("Карточки", "Поверхность панелей, настроек, папок и диалогов"),
    INK("Чернила (текст)", "Цвет заголовков, текста и тонких рамок")
}

@Composable
fun ThemeEditorScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onSaveQuickPreset: (
        name: String,
        primaryHex: String,
        accentHex: String,
        bgHex: String,
        surfaceHex: String,
        inkHex: String,
        darkMode: Boolean
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onApplyQuickPreset: (SavedPalettePreset) -> Unit = {},
    onBack: () -> Unit,
    onSaveGlobalPalette: (
        primaryHex: String,
        accentHex: String,
        backgroundHex: String?,
        surfaceHex: String?,
        inkHex: String?,
        darkMode: Boolean?
    ) -> Unit,
    onSaveAsCloudPreset: (CustomTheme) -> Unit,
    onSelectStudioStyle: (StudioStyleId) -> Unit = {},
    onSelectChromePalette: (String) -> Unit = {},
    onToggleDarkMode: () -> Unit = {},
    onResetStudioDesign2: () -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val baseTheme = ThemeCatalog.byId(profile.activeThemeId)
    val cornerDp = metro.tileCornerDp.coerceAtLeast(2)
    var showStudio2Picker by remember { mutableStateOf(false) }

    var darkMode by remember(profile.darkMode) { mutableStateOf(profile.darkMode) }
    val resolvedCurrent = remember(baseTheme, darkMode, profile.accentHex, metro) {
        baseTheme.resolvePalette(
            isDark = darkMode,
            customPrimaryHex = metro.customPrimaryHex,
            customAccentHex = metro.customAccentHex.ifBlank { profile.accentHex },
            customBackgroundHex = metro.customBackgroundHex,
            customSurfaceHex = metro.customSurfaceHex,
            customInkHex = metro.customInkHex
        )
    }

    var primaryHex by remember(resolvedCurrent.primary) { mutableStateOf(colorToHex(resolvedCurrent.primary)) }
    var accentHex by remember(resolvedCurrent.accent) { mutableStateOf(colorToHex(resolvedCurrent.accent)) }
    var backgroundHex by remember(resolvedCurrent.background) { mutableStateOf(colorToHex(resolvedCurrent.background)) }
    var surfaceHex by remember(resolvedCurrent.surface) { mutableStateOf(colorToHex(resolvedCurrent.surface)) }
    var inkHex by remember(resolvedCurrent.ink) { mutableStateOf(colorToHex(resolvedCurrent.ink)) }
    var presetName by remember { mutableStateOf("${baseTheme.name} · Своя") }
    var activeSlot by remember { mutableStateOf(ThemeColorSlot.PRIMARY) }

    val draftPrimary = parseHexColor(primaryHex, atelier.primary)
    val draftAccent = parseHexColor(accentHex, atelier.accent)
    val draftBackground = parseHexColor(backgroundHex, atelier.background)
    val draftSurface = parseHexColor(surfaceHex, atelier.surface)
    val draftInk = parseHexColor(inkHex, atelier.ink)

    val activeSlotColor = when (activeSlot) {
        ThemeColorSlot.PRIMARY -> draftPrimary
        ThemeColorSlot.ACCENT -> draftAccent
        ThemeColorSlot.BACKGROUND -> draftBackground
        ThemeColorSlot.SURFACE -> draftSurface
        ThemeColorSlot.INK -> draftInk
    }

    var red by remember(activeSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.red) }
    var green by remember(activeSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.green) }
    var blue by remember(activeSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.blue) }

    fun commitMixedColor(r: Float, g: Float, b: Float) {
        val hex = colorToHex(Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f))
        when (activeSlot) {
            ThemeColorSlot.PRIMARY -> primaryHex = hex
            ThemeColorSlot.ACCENT -> accentHex = hex
            ThemeColorSlot.BACKGROUND -> backgroundHex = hex
            ThemeColorSlot.SURFACE -> surfaceHex = hex
            ThemeColorSlot.INK -> inkHex = hex
        }
    }

    fun selectHexForActiveSlot(hex: String) {
        val c = parseHexColor(hex, activeSlotColor)
        red = c.red
        green = c.green
        blue = c.blue
        when (activeSlot) {
            ThemeColorSlot.PRIMARY -> primaryHex = hex
            ThemeColorSlot.ACCENT -> accentHex = hex
            ThemeColorSlot.BACKGROUND -> backgroundHex = hex
            ThemeColorSlot.SURFACE -> surfaceHex = hex
            ThemeColorSlot.INK -> inkHex = hex
        }
    }

    val swatches = when (activeSlot) {
        ThemeColorSlot.PRIMARY -> ThemeCatalog.primarySwatches
        ThemeColorSlot.ACCENT -> ThemeCatalog.accentSwatches
        ThemeColorSlot.BACKGROUND -> if (darkMode) ThemeCatalog.backgroundSwatchesDark else ThemeCatalog.backgroundSwatchesLight
        ThemeColorSlot.SURFACE -> if (darkMode) listOf("#1C212A", "#151922", "#221F1C", "#182420") else listOf("#EAE5DB", "#FFFFFF", "#F0ECE1", "#E2E8F0")
        ThemeColorSlot.INK -> if (darkMode) listOf("#F5F2EB", "#E2E8F0", "#FDE68A", "#FFFFFF") else listOf("#141518", "#1E293B", "#261B10", "#0F172A")
    }

    Scaffold(
        containerColor = atelier.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("theme_editor_screen")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.ink),
                    modifier = Modifier.size(48.dp).testTag("theme_editor_back")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("редактор темы (DataStore)", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                    Text(
                        "Primary и Accent цвета сохраняются локально и применяются ко всему лаунчеру",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.72f),
                        maxLines = 2
                    )
                }
                if (undoCount > 0) {
                    Surface(
                        onClick = onUndoCustomization,
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.accent),
                        modifier = Modifier.height(42.dp).testTag("theme_editor_undo_button")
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
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    StudioDesign2EntryBanner(
                        metro = metro,
                        darkMode = profile.darkMode,
                        onOpenPicker = { showStudio2Picker = true },
                        onResetDesign2 = onResetStudioDesign2
                    )
                }
                // Live Multi-Mode Launcher Preview Card
                item {
                    val onPrimary = if (draftPrimary.luminance() > 0.56f) Color(0xFF141518) else Color.White
                    val onAccent = if (draftAccent.luminance() > 0.56f) Color(0xFF141518) else Color.White
                    Surface(
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = draftBackground,
                        border = BorderStroke(1.5.dp, draftInk.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().testTag("theme_editor_live_preview")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Живой макет лаунчера",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = draftInk,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "$primaryHex · $accentHex",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = draftPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Lumia Tile preview (Accent)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(cornerDp.dp))
                                        .background(lumiaGradientBrush(draftAccent))
                                        .padding(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = onAccent,
                                        modifier = Modifier.size(20.dp).align(Alignment.TopStart)
                                    )
                                    Text(
                                        text = "Акцент (Lumia)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onAccent,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }

                                // Primary button / header tile preview (Primary)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(cornerDp.dp))
                                        .background(lumiaGradientBrush(draftPrimary))
                                        .padding(10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Palette,
                                        contentDescription = null,
                                        tint = onPrimary,
                                        modifier = Modifier.size(20.dp).align(Alignment.TopStart)
                                    )
                                    Text(
                                        text = "Основной (Primary)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                            }

                            // Surface & Icon preview bar
                            Surface(
                                shape = RoundedCornerShape(cornerDp.dp),
                                color = draftSurface,
                                border = BorderStroke(1.dp, draftInk.copy(alpha = 0.25f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(resolveComposeIconShape(IconShapeOption.fromRaw(profile.iconShape)))
                                                .background(draftPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("V", color = onPrimary, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text("Карточка и меню Пуск", style = MaterialTheme.typography.labelMedium, color = draftInk, fontWeight = FontWeight.SemiBold)
                                            Text("Текст чернилами + кнопки", style = MaterialTheme.typography.labelSmall, color = draftInk.copy(alpha = 0.68f))
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(cornerDp.dp))
                                            .background(draftAccent)
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("OK", style = MaterialTheme.typography.labelSmall, color = onAccent, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Dark/Light Mode + Slot Picker
                item {
                    Surface(
                        shape = RoundedCornerShape(cornerDp.dp),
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
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                        contentDescription = null,
                                        tint = atelier.primary
                                    )
                                    Column {
                                        Text(if (darkMode) "Тёмная тема" else "Светлая тема", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        Text("Синхронизируется с выбранными цветами", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.68f))
                                    }
                                }
                                Switch(
                                    checked = darkMode,
                                    onCheckedChange = { darkMode = it },
                                    modifier = Modifier.testTag("theme_editor_dark_switch")
                                )
                            }

                            Text("Что настраиваем сейчас:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(ThemeColorSlot.entries) { slot ->
                                    MetroOptionTileChip(
                                        selected = activeSlot == slot,
                                        label = slot.label,
                                        cornerDp = cornerDp,
                                        onClick = { activeSlot = slot },
                                        modifier = Modifier.testTag("theme_slot_${slot.name}")
                                    )
                                }
                            }
                            Text(
                                text = activeSlot.hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                // Swatches + RGB Sliders for Active Slot
                item {
                    Surface(
                        shape = RoundedCornerShape(cornerDp.dp),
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
                                Text("Палитра: ${activeSlot.label}", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(activeSlotColor)
                                            .border(1.5.dp, atelier.ink, CircleShape)
                                    )
                                    Text(colorToHex(activeSlotColor), style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(swatches) { hex ->
                                    val c = parseHexColor(hex)
                                    val selected = colorToHex(activeSlotColor).equals(hex, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(cornerDp.dp))
                                            .background(c)
                                            .border(if (selected) 2.5.dp else 1.dp, atelier.ink, RoundedCornerShape(cornerDp.dp))
                                            .clickable { selectHexForActiveSlot(hex) }
                                            .testTag("theme_swatch_${hex.removePrefix("#")}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = null,
                                                tint = if (c.luminance() > 0.56f) Color.Black else Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("R", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(18.dp))
                                Slider(
                                    value = red,
                                    onValueChange = {
                                        red = it
                                        commitMixedColor(it, green, blue)
                                    },
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFFDC2626), activeTrackColor = Color(0xFFDC2626)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("G", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(18.dp))
                                Slider(
                                    value = green,
                                    onValueChange = {
                                        green = it
                                        commitMixedColor(red, it, blue)
                                    },
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFF16A34A), activeTrackColor = Color(0xFF16A34A)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("B", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(18.dp))
                                Slider(
                                    value = blue,
                                    onValueChange = {
                                        blue = it
                                        commitMixedColor(red, green, it)
                                    },
                                    colors = SliderDefaults.colors(thumbColor = Color(0xFF2563EB), activeTrackColor = Color(0xFF2563EB)),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Apply Globally (DataStore) & Optional Cloud Preset Save
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                onSaveGlobalPalette(
                                    primaryHex,
                                    accentHex,
                                    backgroundHex,
                                    surfaceHex,
                                    inkHex,
                                    darkMode
                                )
                            },
                            shape = RoundedCornerShape(cornerDp.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = draftPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("theme_editor_apply_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Применить и сохранить в DataStore",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onSaveGlobalPalette("", "", "", "", "", baseTheme.darkByDefault)
                                },
                                shape = RoundedCornerShape(cornerDp.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("theme_editor_reset_button")
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Сбросить")
                            }
                            OutlinedButton(
                                onClick = {
                                    onSaveGlobalPalette(primaryHex, accentHex, backgroundHex, surfaceHex, inkHex, darkMode)
                                    onSaveAsCloudPreset(
                                        CustomTheme(
                                            name = presetName.ifBlank { "Авторский оттиск" },
                                            darkMode = darkMode,
                                            backgroundHex = backgroundHex,
                                            surfaceHex = surfaceHex,
                                            inkHex = inkHex,
                                            accentHex = accentHex,
                                            iconShape = profile.iconShape,
                                            fontKey = profile.fontStyle,
                                            wallpaperPattern = profile.wallpaperStyle
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(cornerDp.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("В облако")
                            }
                        }

                        OutlinedTextField(
                            value = presetName,
                            onValueChange = { presetName = it },
                            label = { Text("Название пресета для облака / Палитры дня") },
                            singleLine = true,
                            shape = RoundedCornerShape(cornerDp.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = onApplyMonetFromWallpaper,
                            shape = RoundedCornerShape(cornerDp.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("theme_editor_monet_button")
                        ) {
                            Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Подобрать цвета из обоев (Monet Ателье)")
                        }
                    }
                }

                item {
                    PaletteOfTheDayCard(
                        presets = metro.savedPalettePresets,
                        cornerDp = cornerDp,
                        onApplyPreset = onApplyQuickPreset,
                        onSaveCurrentAsPreset = {
                            onSaveQuickPreset(
                                presetName.ifBlank { "Ателье" },
                                primaryHex,
                                accentHex,
                                backgroundHex,
                                surfaceHex,
                                inkHex,
                                darkMode
                            )
                        },
                        onOpenThemeEditor = {}
                    )
                }

                item {
                    val qrPayload = remember(primaryHex, accentHex, backgroundHex, surfaceHex, inkHex, darkMode, baseTheme.id) {
                        "vnutryanka://theme?base=${baseTheme.id}&dark=$darkMode&p=$primaryHex&a=$accentHex&bg=$backgroundHex&s=$surfaceHex&ink=$inkHex"
                    }
                    Surface(
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.hairline),
                        modifier = Modifier.fillMaxWidth().testTag("theme_editor_qr_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            QrCodeMatrixCanvas(
                                payload = qrPayload,
                                darkColor = atelier.ink,
                                lightColor = Color.White,
                                size = 112.dp
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("QR-код вашей палитры", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                Text(
                                    "Содержит Primary $primaryHex, Accent $accentHex и цвета поверхности для быстрого обмена с другом.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.72f)
                                )
                            }
                        }
                    }
                }
            }
        }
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
