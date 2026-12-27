package com.example.ui.studio

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.RestartAlt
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
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.AcrylicTuningConfig
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.StudioStyleId
import com.example.ui.theme.Windows11AcrylicBloomBackdrop
import com.example.ui.theme.rememberSystemReducedMotion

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
    onResetStudioDesign2: () -> Unit = {},
    acrylicTuning: AcrylicTuningConfig = metro.toAcrylicTuningConfig(),
    onPreviewAcrylicTuning: (AcrylicTuningConfig) -> Unit = {},
    onCommitAcrylicTuning: (AcrylicTuningConfig) -> Unit = {},
    onResetAcrylicTuning: () -> Unit = {},
    particleConfig: com.example.ui.wallpaper.ParticleWallpaperConfig = metro.toParticleWallpaperConfig(),
    hasCustomPhotoWallpaper: Boolean = false,
    onSelectParticlePreset: (com.example.ui.wallpaper.ParticleWallpaperPreset) -> Unit = {},
    onPreviewParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onCommitParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onResetParticleConfig: () -> Unit = {},
    onClearCustomPhotoWallpaper: () -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showQrImporter by remember { mutableStateOf(false) }
    var showStudio2Picker by remember { mutableStateOf(false) }
    val currentBuiltIn = ThemeCatalog.byId(profile.activeThemeId)
    val cornerDp = metro.tileCornerDp

    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassIconBadge(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    onClick = onBack,
                    size = 48.dp,
                    isDark = atelier.isDark,
                    accentColor = activeAccent,
                    modifier = Modifier.testTag("themes_back_button")
                )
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
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.ELEVATED,
                        shape = CircleShape,
                        isDark = atelier.isDark,
                        accentColor = activeAccent,
                        highlighted = true,
                        onClick = onUndoCustomization,
                        modifier = Modifier.padding(end = 6.dp).height(48.dp).testTag("themes_undo_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Отмена", tint = activeAccent, modifier = Modifier.size(16.dp))
                            Text("($undoCount)", style = MaterialTheme.typography.labelMedium, color = atelier.ink)
                        }
                    }
                }
                LiquidGlassIconBadge(
                    icon = Icons.Default.QrCodeScanner,
                    contentDescription = "Сканер QR темы",
                    onClick = { showQrImporter = true },
                    size = 48.dp,
                    isDark = atelier.isDark,
                    accentColor = activeAccent,
                    modifier = Modifier.testTag("themes_open_qr_scanner")
                )
            }

            // Liquid Glass Pivot Header
            LiquidGlassSurface(
                tier = LiquidGlassTier.SUBTLE,
                shape = CircleShape,
                isDark = atelier.isDark,
                accentColor = activeAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        Triple(0, "30 тем", "tab_30_themes"),
                        Triple(1, "редактор", "tab_theme_editor"),
                        Triple(2, "экспорт ос", "tab_cross_platform")
                    ).forEach { (idx, label, tag) ->
                        val active = selectedTab == idx
                        LiquidGlassSurface(
                            tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                            shape = CircleShape,
                            isDark = atelier.isDark,
                            accentColor = activeAccent,
                            highlighted = active,
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(tag),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) (if (atelier.isDark) Color.White else Color(0xFF0F172A)) else atelier.ink.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.align(Alignment.Center)
                            )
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
                    onSelectStudioStyle = onSelectStudioStyle,
                    onResetStudioDesign2 = onResetStudioDesign2,
                    acrylicTuning = acrylicTuning,
                    onPreviewAcrylicTuning = onPreviewAcrylicTuning,
                    onCommitAcrylicTuning = onCommitAcrylicTuning,
                    onResetAcrylicTuning = onResetAcrylicTuning
                )
                1 -> ThemeAndWallpaperEditorTab(
                    profile = profile,
                    cornerDp = cornerDp,
                    customThemesState = customThemesState,
                    onSaveCustomTheme = onSaveCustomTheme,
                    onApplyCustomTheme = onApplyCustomTheme,
                    onSetWallpaperStyle = onSetWallpaperStyle,
                    onAddSticker = onAddSticker,
                    particleConfig = particleConfig,
                    hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                    onSelectParticlePreset = onSelectParticlePreset,
                    onPreviewParticleConfig = onPreviewParticleConfig,
                    onCommitParticleConfig = onCommitParticleConfig,
                    onResetParticleConfig = onResetParticleConfig,
                    onClearCustomPhotoWallpaper = onClearCustomPhotoWallpaper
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
    onSelectStudioStyle: (StudioStyleId) -> Unit = {},
    onResetStudioDesign2: () -> Unit = {},
    acrylicTuning: AcrylicTuningConfig = metro.toAcrylicTuningConfig(),
    onPreviewAcrylicTuning: (AcrylicTuningConfig) -> Unit = {},
    onCommitAcrylicTuning: (AcrylicTuningConfig) -> Unit = {},
    onResetAcrylicTuning: () -> Unit = {}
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
            val isWin11Active = StudioStyleId.fromRawOrNull(metro.studioStyleId) == StudioStyleId.WINDOWS_11_ACRYLIC
            val winAccent = if (profile.darkMode) LiquidGlassDefaults.Win11Cyan else LiquidGlassDefaults.Win11Blue
            val reducedMotion = rememberSystemReducedMotion()
            val haptic = LocalHapticFeedback.current
            var showAcrylicControls by remember(isWin11Active) { mutableStateOf(isWin11Active) }
            val animatePreview = !reducedMotion && acrylicTuning.lightSweepEnabled
            val previewPhase = if (!animatePreview) {
                0.15f
            } else {
                val transition = rememberInfiniteTransition(label = "win11_card_preview")
                val animated by transition.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 12000, easing = LinearEasing),
                        repeatMode = RepeatMode.Restart
                    ),
                    label = "win11_card_preview_phase"
                )
                animated
            }
            val isDefaultTuning =
                abs(acrylicTuning.blurRadiusDp - AcrylicTuningConfig.DEFAULT_BLUR_RADIUS_DP) < 0.5f &&
                    abs(acrylicTuning.ambientLightIntensity - AcrylicTuningConfig.DEFAULT_LIGHT_INTENSITY) < 0.02f &&
                    acrylicTuning.depthEffectsEnabled &&
                    acrylicTuning.lightSweepEnabled &&
                    acrylicTuning.noiseEnabled

            LiquidGlassSurface(
                tier = if (isWin11Active) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                shape = RoundedCornerShape(16.dp),
                isDark = profile.darkMode,
                accentColor = winAccent,
                highlighted = isWin11Active,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("win11_acrylic_theme_card"),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (!isWin11Active) onSelectStudioStyle(StudioStyleId.WINDOWS_11_ACRYLIC)
                                else showAcrylicControls = !showAcrylicControls
                            },
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Live miniature dynamic frosted Bloom + Acrylic depth pane preview
                        Box(
                            modifier = Modifier
                                .size(width = 78.dp, height = 58.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (profile.darkMode) Color.White.copy(alpha = 0.24f) else Color.Black.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Windows11AcrylicBloomBackdrop(
                                isDark = profile.darkMode,
                                phase = previewPhase,
                                blurRadiusDp = acrylicTuning.blurRadiusDp,
                                ambientLightIntensity = acrylicTuning.ambientLightIntensity,
                                enableNoise = acrylicTuning.noiseEnabled,
                                enableLightSweep = animatePreview,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .size(width = 48.dp, height = 34.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            if (profile.darkMode) listOf(
                                                Color(0xFF2B384C).copy(alpha = 0.68f),
                                                Color(0xFF1A2230).copy(alpha = 0.56f)
                                            ) else listOf(
                                                Color.White.copy(alpha = 0.78f),
                                                Color(0xFFEAF1FA).copy(alpha = 0.58f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = if (acrylicTuning.depthEffectsEnabled) 1.dp else 0.7.dp,
                                        color = if (profile.darkMode) Color.White.copy(alpha = if (acrylicTuning.depthEffectsEnabled) 0.48f else 0.24f)
                                        else Color.White.copy(alpha = if (acrylicTuning.depthEffectsEnabled) 0.96f else 0.65f),
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                // Crisp 4-pane Fluent logo mark
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Box(Modifier.size(6.dp).clip(RoundedCornerShape(1.dp)).background(winAccent))
                                        Box(Modifier.size(6.dp).clip(RoundedCornerShape(1.dp)).background(winAccent.copy(alpha = 0.85f)))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Box(Modifier.size(6.dp).clip(RoundedCornerShape(1.dp)).background(winAccent.copy(alpha = 0.85f)))
                                        Box(Modifier.size(6.dp).clip(RoundedCornerShape(1.dp)).background(winAccent.copy(alpha = 0.65f)))
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Windows 11 Acrylic",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = atelier.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(winAccent.copy(alpha = if (profile.darkMode) 0.22f else 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = if (isWin11Active) "АКТИВНА" else "ACRYLIC",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = winAccent
                                    )
                                }
                            }
                            Text(
                                text = "Динамический свет, микрозерно, Reveal-подсветка и живая глубина панелей",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink.copy(alpha = 0.72f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LiquidGlassPillButton(
                            text = if (isWin11Active) "Windows 11 Acrylic активна" else "Применить Windows 11 Acrylic",
                            onClick = {
                                if (!isWin11Active) onSelectStudioStyle(StudioStyleId.WINDOWS_11_ACRYLIC)
                                showAcrylicControls = true
                            },
                            primary = true,
                            icon = if (isWin11Active) Icons.Default.Check else Icons.Default.Tune,
                            height = 48.dp,
                            accentColor = winAccent,
                            isDark = profile.darkMode,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("apply_win11_acrylic_button")
                        )
                        LiquidGlassIconBadge(
                            icon = Icons.Default.Tune,
                            contentDescription = if (showAcrylicControls) "Скрыть настройки акрила" else "Настроить акрил",
                            onClick = { showAcrylicControls = !showAcrylicControls },
                            highlighted = showAcrylicControls,
                            size = 48.dp,
                            isDark = profile.darkMode,
                            accentColor = winAccent,
                            modifier = Modifier.testTag("acrylic_controls_toggle")
                        )
                        if (isWin11Active) {
                            LiquidGlassIconBadge(
                                icon = if (profile.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (profile.darkMode) "Светлый акрил" else "Тёмный акрил",
                                onClick = onToggleDarkMode,
                                size = 48.dp,
                                isDark = profile.darkMode,
                                accentColor = winAccent,
                                modifier = Modifier.testTag("toggle_win11_acrylic_mode")
                            )
                        }
                    }

                    AnimatedVisibility(visible = showAcrylicControls) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (profile.darkMode) Color.White.copy(alpha = 0.045f)
                                    else Color(0xFF0F172A).copy(alpha = 0.035f)
                                )
                                .border(
                                    width = 0.85.dp,
                                    color = if (profile.darkMode) Color.White.copy(alpha = 0.12f)
                                    else Color(0xFF0F172A).copy(alpha = 0.10f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Живая настройка стекла",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = atelier.ink
                                )
                                if (!isDefaultTuning) {
                                    TextButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onResetAcrylicTuning()
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("acrylic_reset_button")
                                    ) {
                                        Icon(
                                            Icons.Default.RestartAlt,
                                            contentDescription = null,
                                            tint = winAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("Сбросить", style = MaterialTheme.typography.labelSmall, color = winAccent)
                                    }
                                }
                            }

                            // Quick presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple("Тихий", AcrylicTuningConfig.Subtle, "acrylic_preset_subtle"),
                                    Triple("Баланс", AcrylicTuningConfig.Balanced, "acrylic_preset_balanced"),
                                    Triple("Яркий", AcrylicTuningConfig.Vivid, "acrylic_preset_vivid")
                                ).forEach { (label, preset, tag) ->
                                    val matches =
                                        abs(acrylicTuning.blurRadiusDp - preset.blurRadiusDp) < 1f &&
                                            abs(acrylicTuning.ambientLightIntensity - preset.ambientLightIntensity) < 0.05f &&
                                            acrylicTuning.depthEffectsEnabled == preset.depthEffectsEnabled &&
                                            acrylicTuning.lightSweepEnabled == preset.lightSweepEnabled &&
                                            acrylicTuning.noiseEnabled == preset.noiseEnabled
                                    LiquidGlassChip(
                                        label = label,
                                        selected = matches,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onCommitAcrylicTuning(preset)
                                        },
                                        isDark = profile.darkMode,
                                        accentColor = winAccent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag(tag)
                                    )
                                }
                            }

                            // Blur radius slider
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Радиус размытия",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = atelier.ink
                                    )
                                    Text(
                                        text = "${acrylicTuning.blurRadiusDp.roundToInt()} dp",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = winAccent
                                    )
                                }
                                Slider(
                                    value = acrylicTuning.blurRadiusDp,
                                    onValueChange = { next ->
                                        onPreviewAcrylicTuning(acrylicTuning.copy(blurRadiusDp = next))
                                    },
                                    onValueChangeFinished = {
                                        onCommitAcrylicTuning(acrylicTuning)
                                    },
                                    valueRange = AcrylicTuningConfig.MIN_BLUR_RADIUS_DP..AcrylicTuningConfig.MAX_BLUR_RADIUS_DP,
                                    colors = SliderDefaults.colors(
                                        thumbColor = winAccent,
                                        activeTrackColor = winAccent,
                                        inactiveTrackColor = winAccent.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .semantics { contentDescription = "Радиус размытия акрилового фона" }
                                        .testTag("acrylic_blur_slider")
                                )
                                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                    Text(
                                        text = "На Android ниже 12 используется мягкий градиентный фолбэк",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.ink.copy(alpha = 0.58f)
                                    )
                                }
                            }

                            // Ambient lighting intensity slider
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Интенсивность света",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = atelier.ink
                                    )
                                    Text(
                                        text = "${(acrylicTuning.ambientLightIntensity * 100f).roundToInt()}%",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = winAccent
                                    )
                                }
                                Slider(
                                    value = acrylicTuning.ambientLightIntensity,
                                    onValueChange = { next ->
                                        onPreviewAcrylicTuning(acrylicTuning.copy(ambientLightIntensity = next))
                                    },
                                    onValueChangeFinished = {
                                        onCommitAcrylicTuning(acrylicTuning)
                                    },
                                    valueRange = AcrylicTuningConfig.MIN_LIGHT_INTENSITY..AcrylicTuningConfig.MAX_LIGHT_INTENSITY,
                                    colors = SliderDefaults.colors(
                                        thumbColor = winAccent,
                                        activeTrackColor = winAccent,
                                        inactiveTrackColor = winAccent.copy(alpha = 0.22f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .semantics { contentDescription = "Интенсивность окружающего освещения стекла" }
                                        .testTag("acrylic_light_slider")
                                )
                            }

                            // Depth & optical toggles
                            AcrylicCompactToggleRow(
                                title = "Глубина и тени панелей",
                                subtitle = "Подъём на hover/focus и утапливание при нажатии",
                                checked = acrylicTuning.depthEffectsEnabled,
                                accentColor = winAccent,
                                inkColor = atelier.ink,
                                switchTag = "acrylic_depth_switch",
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCommitAcrylicTuning(acrylicTuning.copy(depthEffectsEnabled = enabled))
                                }
                            )
                            AcrylicCompactToggleRow(
                                title = "Световой блик и Reveal",
                                subtitle = "Плавный дрейф каустики и подсветка рамки под пальцем",
                                checked = acrylicTuning.lightSweepEnabled,
                                accentColor = winAccent,
                                inkColor = atelier.ink,
                                switchTag = "acrylic_sweep_switch",
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCommitAcrylicTuning(acrylicTuning.copy(lightSweepEnabled = enabled))
                                }
                            )
                            AcrylicCompactToggleRow(
                                title = "Микрозерно матового стекла",
                                subtitle = "Тонкий шум 64×64 против полос на градиентах",
                                checked = acrylicTuning.noiseEnabled,
                                accentColor = winAccent,
                                inkColor = atelier.ink,
                                switchTag = "acrylic_noise_switch",
                                onCheckedChange = { enabled ->
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onCommitAcrylicTuning(acrylicTuning.copy(noiseEnabled = enabled))
                                }
                            )
                        }
                    }
                }
            }
        }
        item {
            val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
            LiquidGlassSurface(
                tier = LiquidGlassTier.CARD,
                shape = RoundedCornerShape(metro.tileCornerDp.coerceAtLeast(18).dp),
                isDark = atelier.isDark,
                accentColor = activeAccent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (profile.darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                                contentDescription = null,
                                tint = activeAccent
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
                    LiquidGlassPillButton(
                        text = "Глобальный редактор цветов",
                        onClick = onOpenThemeEditor,
                        primary = true,
                        icon = Icons.Default.Tune,
                        height = 50.dp,
                        accentColor = activeAccent,
                        isDark = atelier.isDark,
                        modifier = Modifier.fillMaxWidth().testTag("themes_open_color_editor")
                    )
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

    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent

    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(metro.tileCornerDp.coerceAtLeast(16).dp),
        isDark = atelier.isDark,
        accentColor = activeAccent,
        highlighted = true,
        modifier = Modifier.fillMaxWidth().testTag("inline_theme_customizer_${theme.number}"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
    onAddSticker: (String) -> Unit,
    particleConfig: com.example.ui.wallpaper.ParticleWallpaperConfig = com.example.ui.wallpaper.ParticleWallpaperConfig.Default,
    hasCustomPhotoWallpaper: Boolean = false,
    onSelectParticlePreset: (com.example.ui.wallpaper.ParticleWallpaperPreset) -> Unit = {},
    onPreviewParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onCommitParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onResetParticleConfig: () -> Unit = {},
    onClearCustomPhotoWallpaper: () -> Unit = {}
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
                    gpuSaverMode = profile.gpuSaverMode,
                    particleConfig = particleConfig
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
            com.example.ui.wallpaper.ParticleWallpaperSettingsCard(
                config = particleConfig,
                gpuSaverMode = profile.gpuSaverMode,
                hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                onSelectPreset = onSelectParticlePreset,
                onPreviewConfig = onPreviewParticleConfig,
                onCommitConfig = onCommitParticleConfig,
                onResetConfig = onResetParticleConfig,
                onClearCustomPhoto = onClearCustomPhotoWallpaper
            )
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
            val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
            LiquidGlassSurface(
                tier = LiquidGlassTier.CARD,
                shape = RoundedCornerShape(cornerDp.coerceAtLeast(18).dp),
                isDark = atelier.isDark,
                accentColor = activeAccent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    LiquidGlassPillButton(
                        text = "Сохранить тему в облаке",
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
                        primary = true,
                        height = 50.dp,
                        accentColor = activeAccent,
                        isDark = atelier.isDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_custom_theme_button")
                    )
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
            val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    LiquidGlassPillButton(
                        text = "Копировать",
                        onClick = { onCopyJson(json) },
                        primary = true,
                        icon = Icons.Default.ContentCopy,
                        height = 48.dp,
                        accentColor = activeAccent,
                        isDark = atelier.isDark,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassPillButton(
                        text = "Отправить",
                        onClick = { onShareJson(json) },
                        primary = false,
                        icon = Icons.Default.Share,
                        height = 48.dp,
                        accentColor = activeAccent,
                        isDark = atelier.isDark,
                        modifier = Modifier.weight(1f)
                    )
                }
                LiquidGlassPillButton(
                    text = "Импортировать QR-тему",
                    onClick = onOpenQrScanner,
                    primary = true,
                    icon = Icons.Default.QrCodeScanner,
                    height = 50.dp,
                    accentColor = activeAccent,
                    isDark = atelier.isDark,
                    modifier = Modifier.fillMaxWidth().testTag("cross_platform_scan_qr_button")
                )
            }
        }
        item {
            val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(cornerDp.coerceAtLeast(18).dp),
                isDark = atelier.isDark,
                accentColor = activeAccent,
                modifier = Modifier.fillMaxWidth().testTag("theme_qr_preset_card"),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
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
            val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
            LiquidGlassSurface(
                tier = LiquidGlassTier.SUBTLE,
                shape = RoundedCornerShape(cornerDp.coerceAtLeast(16).dp),
                isDark = atelier.isDark,
                accentColor = activeAccent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Text(
                    text = json,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink
                )
            }
        }
    }
}

@Composable
private fun AcrylicCompactToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    inkColor: Color,
    switchTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = inkColor
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = inkColor.copy(alpha = 0.65f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accentColor
            ),
            modifier = Modifier.testTag(switchTag)
        )
    }
}

