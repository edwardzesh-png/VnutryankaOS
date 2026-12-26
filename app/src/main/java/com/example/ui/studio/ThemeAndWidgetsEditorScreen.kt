package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SmartButton
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileStyle
import com.example.data.model.SavedPalettePreset
import com.example.data.model.ThemeCatalog
import com.example.data.model.colorToHex
import com.example.data.model.parseHexColor
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveComposeIconShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.heightIn
import com.example.ui.theme.DesignDirection
import com.example.ui.theme.GoogleFontFamilies
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalStudioTokens
import com.example.ui.theme.StudioStyleId
import kotlin.math.max
import kotlin.math.min

/**
 * Visual color slot categories for the interactive theme editor.
 */
private enum class ThemeWidgetColorSlot(val label: String, val hint: String) {
    PRIMARY("Основной (Primary)", "Кнопки Material, заголовки и главные акценты интерфейса"),
    ACCENT("Акцент Lumia", "Живые плитки, активные контуры и панели задач"),
    BACKGROUND("Фон стола", "Полотно рабочего стола и подложки экранов"),
    SURFACE("Карточки", "Поверхности виджетов, папок, диалогов и карточек"),
    INK("Чернила (текст)", "Цвет надписей, шрифтов и монохромных иконок")
}

/**
 * Curated typography specimens for the 6 locally bundled Google Fonts.
 */
data class FontCatalogItem(
    val key: String,
    val title: String,
    val category: String,
    val description: String,
    val specimen: String
)

private val AVAILABLE_FONTS: List<FontCatalogItem> = listOf(
    FontCatalogItem(
        key = "Space Grotesk",
        title = "Space Grotesk",
        category = "Техно-гротеск",
        description = "Геометричный футуристичный шрифт студии Obsidian",
        specimen = "Внутрянка · Студия 2026 — Аа Бб 123"
    ),
    FontCatalogItem(
        key = "Plus Jakarta Sans",
        title = "Plus Jakarta Sans",
        category = "Нео-гротеск",
        description = "Современный швейцарский гротеск с идеальной читаемостью",
        specimen = "Чистый минимализм и порядок — Aa Bb 456"
    ),
    FontCatalogItem(
        key = "JetBrains Mono",
        title = "JetBrains Mono",
        category = "Моноширинный",
        description = "Чёткий инженерный шрифт для терминала и системных виджетов",
        specimen = "sys.monitor.ready == true // 0x2A"
    ),
    FontCatalogItem(
        key = "Playfair Display",
        title = "Playfair Display",
        category = "Антиква",
        description = "Элегантная контрастная антиква премиального салона",
        specimen = "Мастерская искусств · Салон 2026"
    ),
    FontCatalogItem(
        key = "Cormorant Garamond",
        title = "Cormorant Garamond",
        category = "Книжная антиква",
        description = "Благородная классическая типографика арт-галереи",
        specimen = "Гравюра, холст и типографская тушь"
    ),
    FontCatalogItem(
        key = "Bebas Neue",
        title = "Bebas Neue",
        category = "Плакатный",
        description = "Узкий плотный заголовочный гротеск для брутализма",
        specimen = "БРУТАЛЬНЫЙ СТИЛЬ · МЕТРО"
    )
)

/**
 * Comprehensive Theme and Widgets Editor UI.
 * Allows users to live-modify colors, typography, icon packs, and widgets,
 * saving their configurations into the local DataStore for immediate application to the launcher.
 */
@Composable
fun ThemeAndWidgetsEditorScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onSaveThemeAndWidgetsConfig: (
        primaryHex: String,
        accentHex: String,
        backgroundHex: String?,
        surfaceHex: String?,
        inkHex: String?,
        darkMode: Boolean?,
        fontFamilyKey: String?,
        fontScale: Float?,
        iconShape: IconShapeOption?,
        iconTintMode: IconTintMode?,
        iconBackingStyle: IconBackingStyle?,
        iconScale: Float?,
        iconBorderDp: Float?,
        iconBorderHex: String?,
        iconPaddingDp: Int?,
        iconShadowEnabled: Boolean?,
        widgetCornerDp: Int?,
        widgetElevationDp: Int?,
        widgetAccentHex: String?,
        widgetTransparentBg: Boolean?,
        tileCornerDp: Int?,
        tileStyle: String?,
        liveTileFlipEnabled: Boolean?,
        parallaxEnabled: Boolean?
    ) -> Unit,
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
    onSelectStudioStyle: (StudioStyleId) -> Unit = {},
    onSelectChromePalette: (String) -> Unit = {},
    onToggleDarkMode: () -> Unit = {},
    onResetStudioDesign2: () -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val studioTokens = LocalStudioTokens.current
    val baseTheme = ThemeCatalog.byId(profile.activeThemeId)

    // Current State Drafts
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

    // Color Drafts
    var primaryHex by remember(resolvedCurrent.primary) { mutableStateOf(colorToHex(resolvedCurrent.primary)) }
    var accentHex by remember(resolvedCurrent.accent) { mutableStateOf(colorToHex(resolvedCurrent.accent)) }
    var backgroundHex by remember(resolvedCurrent.background) { mutableStateOf(colorToHex(resolvedCurrent.background)) }
    var surfaceHex by remember(resolvedCurrent.surface) { mutableStateOf(colorToHex(resolvedCurrent.surface)) }
    var inkHex by remember(resolvedCurrent.ink) { mutableStateOf(colorToHex(resolvedCurrent.ink)) }
    var activeColorSlot by remember { mutableStateOf(ThemeWidgetColorSlot.PRIMARY) }

    // Typography Drafts
    var selectedFontKey by remember(metro.fontFamilyKey, profile.fontStyle) {
        mutableStateOf(metro.fontFamilyKey.ifBlank { profile.fontStyle.ifBlank { "Space Grotesk" } })
    }
    var fontScale by remember(metro.fontScale) { mutableFloatStateOf(metro.fontScale.coerceIn(0.85f, 1.30f)) }

    // Icon Pack Drafts
    var selectedIconShape by remember(metro.iconShape, profile.iconShape) {
        val raw = metro.iconShape.ifBlank { profile.iconShape }
        mutableStateOf(IconShapeOption.fromRaw(raw))
    }
    var selectedBackingStyle by remember(metro.iconBackingStyle) {
        mutableStateOf(IconBackingStyle.fromRaw(metro.iconBackingStyle))
    }
    var selectedTintMode by remember(metro.iconTintMode) {
        mutableStateOf(IconTintMode.fromRaw(metro.iconTintMode))
    }
    var iconScale by remember(metro.iconScale) { mutableFloatStateOf(metro.iconScale.coerceIn(0.75f, 1.35f)) }
    var iconBorderDp by remember(metro.iconBorderDp) { mutableFloatStateOf(metro.iconBorderDp.coerceIn(0f, 4f)) }
    var iconBorderHex by remember(metro.iconBorderHex) { mutableStateOf(metro.iconBorderHex) }
    var iconPaddingDp by remember(metro.iconPaddingDp) { mutableIntStateOf(metro.iconPaddingDp.coerceIn(2, 14)) }
    var iconShadowEnabled by remember(metro.iconShadowEnabled) { mutableStateOf(metro.iconShadowEnabled) }

    // Widget Drafts
    var widgetCornerDp by remember(metro.widgetCornerDp) { mutableIntStateOf(metro.widgetCornerDp.coerceIn(0, 24)) }
    var widgetElevationDp by remember(metro.widgetElevationDp) { mutableIntStateOf(metro.widgetElevationDp.coerceIn(0, 8)) }
    var widgetAccentHex by remember(metro.widgetAccentHex) { mutableStateOf(metro.widgetAccentHex) }
    var widgetTransparentBg by remember(metro.widgetTransparentBg) { mutableStateOf(metro.widgetTransparentBg) }
    var tileCornerDp by remember(metro.tileCornerDp) { mutableIntStateOf(metro.tileCornerDp.coerceIn(0, 24)) }
    var tileStyle by remember(metro.tileStyle) { mutableStateOf(metro.tileStyle) }
    var liveTileFlipEnabled by remember(metro.liveTileFlipEnabled) { mutableStateOf(metro.liveTileFlipEnabled) }
    var parallaxEnabled by remember(metro.parallaxEnabled) { mutableStateOf(metro.parallaxEnabled) }

    // Navigation Tabs: 0: Цвета, 1: Типографика, 2: Иконки, 3: Виджеты
    var activeTab by remember { mutableIntStateOf(0) }

    // Live Derived Colors
    val draftPrimary = parseHexColor(primaryHex, atelier.primary)
    val draftAccent = parseHexColor(accentHex, atelier.accent)
    val draftBackground = parseHexColor(backgroundHex, atelier.background)
    val draftSurface = parseHexColor(surfaceHex, atelier.surface)
    val draftInk = parseHexColor(inkHex, atelier.ink)

    val activeSlotColor = when (activeColorSlot) {
        ThemeWidgetColorSlot.PRIMARY -> draftPrimary
        ThemeWidgetColorSlot.ACCENT -> draftAccent
        ThemeWidgetColorSlot.BACKGROUND -> draftBackground
        ThemeWidgetColorSlot.SURFACE -> draftSurface
        ThemeWidgetColorSlot.INK -> draftInk
    }

    var redSlider by remember(activeColorSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.red) }
    var greenSlider by remember(activeColorSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.green) }
    var blueSlider by remember(activeColorSlot, activeSlotColor) { mutableFloatStateOf(activeSlotColor.blue) }

    fun commitMixedColor(r: Float, g: Float, b: Float) {
        val hex = colorToHex(Color(r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), 1f))
        when (activeColorSlot) {
            ThemeWidgetColorSlot.PRIMARY -> primaryHex = hex
            ThemeWidgetColorSlot.ACCENT -> accentHex = hex
            ThemeWidgetColorSlot.BACKGROUND -> backgroundHex = hex
            ThemeWidgetColorSlot.SURFACE -> surfaceHex = hex
            ThemeWidgetColorSlot.INK -> inkHex = hex
        }
    }

    fun selectHexForActiveSlot(hex: String) {
        val c = parseHexColor(hex, activeSlotColor)
        redSlider = c.red
        greenSlider = c.green
        blueSlider = c.blue
        when (activeColorSlot) {
            ThemeWidgetColorSlot.PRIMARY -> primaryHex = hex
            ThemeWidgetColorSlot.ACCENT -> accentHex = hex
            ThemeWidgetColorSlot.BACKGROUND -> backgroundHex = hex
            ThemeWidgetColorSlot.SURFACE -> surfaceHex = hex
            ThemeWidgetColorSlot.INK -> inkHex = hex
        }
    }

    // Save and apply handler
    fun triggerSaveToDataStore() {
        onSaveThemeAndWidgetsConfig(
            primaryHex,
            accentHex,
            backgroundHex,
            surfaceHex,
            inkHex,
            darkMode,
            selectedFontKey,
            fontScale,
            selectedIconShape,
            selectedTintMode,
            selectedBackingStyle,
            iconScale,
            iconBorderDp,
            iconBorderHex,
            iconPaddingDp,
            iconShadowEnabled,
            widgetCornerDp,
            widgetElevationDp,
            widgetAccentHex,
            widgetTransparentBg,
            tileCornerDp,
            tileStyle,
            liveTileFlipEnabled,
            parallaxEnabled
        )
    }

    Scaffold(
        containerColor = draftBackground.copy(alpha = 0.22f),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = Modifier.fillMaxSize().testTag("theme_widgets_editor_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Header Bar
            EditorHeaderBar(
                title = "Редактор темы и виджетов",
                subtitle = "Живая настройка цветов, типографики, иконок и виджетов",
                inkColor = draftInk,
                surfaceColor = draftSurface,
                accentColor = draftAccent,
                undoCount = undoCount,
                onBack = onBack,
                onUndo = onUndoCustomization,
                onSave = { triggerSaveToDataStore() }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Interactive Live Preview Canvas
                item {
                    LivePreviewLauncherDesk(
                        primaryColor = draftPrimary,
                        accentColor = draftAccent,
                        backgroundColor = draftBackground,
                        surfaceColor = draftSurface,
                        inkColor = draftInk,
                        fontKey = selectedFontKey,
                        fontScale = fontScale,
                        iconShape = selectedIconShape,
                        backingStyle = selectedBackingStyle,
                        tintMode = selectedTintMode,
                        iconScale = iconScale,
                        iconBorderDp = iconBorderDp,
                        iconPaddingDp = iconPaddingDp,
                        iconShadowEnabled = iconShadowEnabled,
                        widgetCornerDp = widgetCornerDp,
                        widgetElevationDp = widgetElevationDp,
                        widgetTransparentBg = widgetTransparentBg,
                        darkMode = darkMode,
                        onToggleDark = {
                            darkMode = !darkMode
                            val flipped = baseTheme.resolvePalette(isDark = darkMode)
                            backgroundHex = colorToHex(flipped.background)
                            surfaceHex = colorToHex(flipped.surface)
                            inkHex = colorToHex(flipped.ink)
                        }
                    )
                }

                // 2. Pivot Tabs
                item {
                    EditorTabsSelector(
                        selectedTab = activeTab,
                        onSelectTab = { activeTab = it },
                        inkColor = draftInk,
                        accentColor = draftAccent,
                        surfaceColor = draftSurface
                    )
                }

                // 3. Tab Contents
                when (activeTab) {
                    0 -> {
                        // TAB: COLORS & PALETTE
                        item {
                            ColorsEditorSection(
                                activeSlot = activeColorSlot,
                                onSelectSlot = {
                                    activeColorSlot = it
                                    val c = when (it) {
                                        ThemeWidgetColorSlot.PRIMARY -> draftPrimary
                                        ThemeWidgetColorSlot.ACCENT -> draftAccent
                                        ThemeWidgetColorSlot.BACKGROUND -> draftBackground
                                        ThemeWidgetColorSlot.SURFACE -> draftSurface
                                        ThemeWidgetColorSlot.INK -> draftInk
                                    }
                                    redSlider = c.red
                                    greenSlider = c.green
                                    blueSlider = c.blue
                                },
                                primaryHex = primaryHex,
                                accentHex = accentHex,
                                bgHex = backgroundHex,
                                surfaceHex = surfaceHex,
                                inkHex = inkHex,
                                red = redSlider,
                                green = greenSlider,
                                blue = blueSlider,
                                onRedChange = { redSlider = it; commitMixedColor(redSlider, greenSlider, blueSlider) },
                                onGreenChange = { greenSlider = it; commitMixedColor(redSlider, greenSlider, blueSlider) },
                                onBlueChange = { blueSlider = it; commitMixedColor(redSlider, greenSlider, blueSlider) },
                                onSelectHex = { selectHexForActiveSlot(it) },
                                onApplyMonet = onApplyMonetFromWallpaper,
                                onSelectStudioPreset = { dir ->
                                    val scheme = DesignDirection.fromStudioStyleId(dir)
                                    val palette = scheme.toStudioStyleId()
                                    onSelectStudioStyle(palette)
                                    val def = when (scheme) {
                                        DesignDirection.OBSIDIAN_NEON -> Triple("#34D399", "#38BDF8", "#0F1218")
                                        DesignDirection.MINIMALIST -> Triple("#0F172A", "#64748B", "#F8FAFC")
                                        DesignDirection.BRUTALIST -> Triple("#DC2626", "#F59E0B", "#18181B")
                                        DesignDirection.PASTEL -> Triple("#10B981", "#F97316", "#F0FDF4")
                                        DesignDirection.WINDOWS_11_ACRYLIC -> if (darkMode) {
                                            Triple("#60CDFF", "#4CC2FF", "#161B24")
                                        } else {
                                            Triple("#0067C0", "#0078D4", "#EEF3FA")
                                        }
                                    }
                                    primaryHex = def.first
                                    accentHex = def.second
                                    backgroundHex = def.third
                                    surfaceHex = if (darkMode) "#1E242B" else "#FFFFFF"
                                    inkHex = if (darkMode) "#F3F4F6" else "#111827"
                                },
                                darkMode = darkMode,
                                onToggleDarkMode = {
                                    darkMode = !darkMode
                                    val p = baseTheme.resolvePalette(isDark = darkMode)
                                    backgroundHex = colorToHex(p.background)
                                    surfaceHex = colorToHex(p.surface)
                                    inkHex = colorToHex(p.ink)
                                },
                                inkColor = draftInk,
                                surfaceColor = draftSurface
                            )
                        }
                    }

                    1 -> {
                        // TAB: TYPOGRAPHY
                        item {
                            TypographyEditorSection(
                                selectedFontKey = selectedFontKey,
                                onSelectFontKey = { selectedFontKey = it },
                                fontScale = fontScale,
                                onFontScaleChange = { fontScale = it },
                                inkColor = draftInk,
                                surfaceColor = draftSurface,
                                accentColor = draftAccent
                            )
                        }
                    }

                    2 -> {
                        // TAB: ICON PACKS & SHAPE
                        item {
                            IconPacksEditorSection(
                                selectedShape = selectedIconShape,
                                onSelectShape = { selectedIconShape = it },
                                selectedBacking = selectedBackingStyle,
                                onSelectBacking = { selectedBackingStyle = it },
                                selectedTint = selectedTintMode,
                                onSelectTint = { selectedTintMode = it },
                                iconScale = iconScale,
                                onScaleChange = { iconScale = it },
                                iconBorderDp = iconBorderDp,
                                onBorderChange = { iconBorderDp = it },
                                iconPaddingDp = iconPaddingDp,
                                onPaddingChange = { iconPaddingDp = it },
                                iconShadowEnabled = iconShadowEnabled,
                                onShadowChange = { iconShadowEnabled = it },
                                inkColor = draftInk,
                                surfaceColor = draftSurface,
                                accentColor = draftAccent
                            )
                        }
                    }

                    3 -> {
                        // TAB: WIDGETS & LIVE TILES
                        item {
                            WidgetsEditorSection(
                                widgetCornerDp = widgetCornerDp,
                                onWidgetCornerChange = { widgetCornerDp = it },
                                widgetElevationDp = widgetElevationDp,
                                onWidgetElevationChange = { widgetElevationDp = it },
                                widgetTransparentBg = widgetTransparentBg,
                                onWidgetTransparentBgChange = { widgetTransparentBg = it },
                                widgetAccentHex = widgetAccentHex,
                                onWidgetAccentHexChange = { widgetAccentHex = it },
                                tileCornerDp = tileCornerDp,
                                onTileCornerChange = { tileCornerDp = it },
                                tileStyle = tileStyle,
                                onTileStyleChange = { tileStyle = it },
                                liveTileFlipEnabled = liveTileFlipEnabled,
                                onLiveTileFlipChange = { liveTileFlipEnabled = it },
                                parallaxEnabled = parallaxEnabled,
                                onParallaxChange = { parallaxEnabled = it },
                                inkColor = draftInk,
                                surfaceColor = draftSurface,
                                accentColor = draftAccent,
                                primaryColor = draftPrimary
                            )
                        }
                    }
                }

                // 4. Action Banner with prominent Save to DataStore
                item {
                    SaveAndApplyCard(
                        onSaveToDataStore = { triggerSaveToDataStore() },
                        onReset = {
                            val resetPalette = baseTheme.resolvePalette(isDark = false)
                            primaryHex = colorToHex(resetPalette.primary)
                            accentHex = colorToHex(resetPalette.accent)
                            backgroundHex = colorToHex(resetPalette.background)
                            surfaceHex = colorToHex(resetPalette.surface)
                            inkHex = colorToHex(resetPalette.ink)
                            selectedFontKey = "Space Grotesk"
                            fontScale = 1.0f
                            selectedIconShape = IconShapeOption.STAMP
                            selectedBackingStyle = IconBackingStyle.SOLID_SURFACE
                            selectedTintMode = IconTintMode.ORIGINAL
                            iconScale = 1.0f
                            iconBorderDp = 1.2f
                            iconPaddingDp = 7
                            iconShadowEnabled = false
                            widgetCornerDp = 12
                            widgetElevationDp = 2
                            widgetTransparentBg = false
                            tileCornerDp = 2
                            tileStyle = MetroTileStyle.LUMIA_ACCENT.name
                            liveTileFlipEnabled = true
                            parallaxEnabled = true
                            triggerSaveToDataStore()
                        },
                        inkColor = draftInk,
                        surfaceColor = draftSurface,
                        accentColor = draftAccent
                    )
                }
            }
        }
    }
}

/**
 * Top bar with back, undo, and immediate Save to DataStore button.
 */
@Composable
private fun EditorHeaderBar(
    title: String,
    subtitle: String,
    inkColor: Color,
    surfaceColor: Color,
    accentColor: Color,
    undoCount: Int,
    onBack: () -> Unit,
    onUndo: () -> Unit,
    onSave: () -> Unit
) {
    val isDark = surfaceColor.luminance() < 0.45f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiquidGlassIconBadge(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Назад",
            onClick = onBack,
            size = 48.dp,
            isDark = isDark,
            accentColor = accentColor,
            modifier = Modifier.testTag("theme_widgets_editor_back")
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = inkColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = inkColor.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (undoCount > 0) {
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = CircleShape,
                isDark = isDark,
                accentColor = accentColor,
                highlighted = true,
                onClick = onUndo,
                modifier = Modifier.height(48.dp).testTag("theme_widgets_undo_button"),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Отмена", tint = accentColor, modifier = Modifier.size(16.dp))
                    Text("($undoCount)", style = MaterialTheme.typography.labelMedium, color = inkColor)
                }
            }
        }

        LiquidGlassPillButton(
            text = "DataStore",
            onClick = onSave,
            primary = true,
            icon = Icons.Default.Save,
            height = 48.dp,
            accentColor = accentColor,
            isDark = isDark,
            modifier = Modifier.width(128.dp).testTag("theme_widgets_save_datastore_button")
        )
    }
}

/**
 * Interactive Live Preview Desktop showing simulated launcher widgets, typography, and icon packs.
 */
@Composable
private fun LivePreviewLauncherDesk(
    primaryColor: Color,
    accentColor: Color,
    backgroundColor: Color,
    surfaceColor: Color,
    inkColor: Color,
    fontKey: String,
    fontScale: Float,
    iconShape: IconShapeOption,
    backingStyle: IconBackingStyle,
    tintMode: IconTintMode,
    iconScale: Float,
    iconBorderDp: Float,
    iconPaddingDp: Int,
    iconShadowEnabled: Boolean,
    widgetCornerDp: Int,
    widgetElevationDp: Int,
    widgetTransparentBg: Boolean,
    darkMode: Boolean,
    onToggleDark: () -> Unit
) {
    val fontFamily = GoogleFontFamilies.byKey(fontKey)
    val composeShape: Shape = resolveComposeIconShape(iconShape)

    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(20.dp),
        isDark = darkMode,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth().testTag("theme_widgets_live_preview_card"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Desk Status Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(primaryColor))
                    Text(
                        text = "ЖИВОЙ ПРЕДПРОСМОТР",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = fontFamily,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = inkColor.copy(alpha = 0.65f)
                    )
                }

                Surface(
                    onClick = onToggleDark,
                    shape = RoundedCornerShape(16.dp),
                    color = primaryColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                    modifier = Modifier.height(28.dp).testTag("preview_toggle_dark_mode")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Тема",
                            tint = primaryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (darkMode) "Ночь" else "День",
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Simulated Clock & Weather Widget
            val widgetBg = if (widgetTransparentBg) {
                surfaceColor.copy(alpha = 0.45f)
            } else {
                surfaceColor
            }
            Surface(
                shape = RoundedCornerShape(widgetCornerDp.dp),
                color = widgetBg,
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                shadowElevation = widgetElevationDp.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "14:28",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = fontFamily,
                                fontSize = (24 * fontScale).sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = inkColor
                        )
                        Text(
                            text = "Суббота, 6 декабря · +16°C Осадки 0%",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                fontSize = (11 * fontScale).sp
                            ),
                            color = inkColor.copy(alpha = 0.7f)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accentColor,
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "В РАБОТЕ",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Sample App Icons Row in Chosen Icon Pack
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf(
                    Triple("Звонки", Icons.Default.Call, Color(0xFF22C55E)),
                    Triple("Чат", Icons.Default.Message, Color(0xFF0EA5E9)),
                    Triple("Браузер", Icons.Default.Language, Color(0xFF8B5CF6)),
                    Triple("Галерея", Icons.Default.Image, Color(0xFFF59E0B))
                ).forEach { (label, icon, colorHint) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.width(64.dp)
                    ) {
                        PreviewAppIconBadge(
                            icon = icon,
                            label = label,
                            colorHint = colorHint,
                            composeShape = composeShape,
                            backingStyle = backingStyle,
                            tintMode = tintMode,
                            accentColor = accentColor,
                            primaryColor = primaryColor,
                            surfaceColor = surfaceColor,
                            inkColor = inkColor,
                            iconScale = iconScale,
                            borderDp = iconBorderDp,
                            paddingDp = iconPaddingDp,
                            shadowEnabled = iconShadowEnabled
                        )

                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = fontFamily,
                                fontSize = (11 * fontScale).sp
                            ),
                            color = inkColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Live Color Palette Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Палитра:",
                    style = MaterialTheme.typography.labelSmall,
                    color = inkColor.copy(alpha = 0.6f)
                )
                listOf(
                    "Primary" to primaryColor,
                    "Accent" to accentColor,
                    "Bg" to backgroundColor,
                    "Surface" to surfaceColor,
                    "Ink" to inkColor
                ).forEach { (name, col) ->
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(col)
                            .border(1.dp, inkColor.copy(alpha = 0.25f), CircleShape)
                    )
                }

                Spacer(Modifier.weight(1f))

                // Contrast Indicator
                val lumDiff = (max(surfaceColor.luminance(), inkColor.luminance()) + 0.05f) /
                    (min(surfaceColor.luminance(), inkColor.luminance()) + 0.05f)
                val isContrastGood = lumDiff >= 4.5f
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = if (isContrastGood) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, if (isContrastGood) Color(0xFF10B981) else Color(0xFFEF4444))
                ) {
                    Text(
                        text = if (isContrastGood) "WCAG AA ${String.format("%.1f", lumDiff)}:1" else "Контраст: ${String.format("%.1f", lumDiff)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isContrastGood) Color(0xFF047857) else Color(0xFFB91C1C),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Preview app icon rendered with live backing, tint, border, and shape.
 */
@Composable
private fun PreviewAppIconBadge(
    icon: ImageVector,
    label: String,
    colorHint: Color,
    composeShape: Shape,
    backingStyle: IconBackingStyle,
    tintMode: IconTintMode,
    accentColor: Color,
    primaryColor: Color,
    surfaceColor: Color,
    inkColor: Color,
    iconScale: Float,
    borderDp: Float,
    paddingDp: Int,
    shadowEnabled: Boolean
) {
    val bgBrush: Brush = when (backingStyle) {
        IconBackingStyle.NONE -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
        IconBackingStyle.SOLID_SURFACE -> Brush.linearGradient(listOf(surfaceColor, surfaceColor))
        IconBackingStyle.ACCENT_GRADIENT -> lumiaGradientBrush(accentColor)
        IconBackingStyle.FROSTED_GLASS -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), accentColor.copy(alpha = 0.25f)))
        IconBackingStyle.INK_STAMP -> Brush.linearGradient(listOf(inkColor, inkColor.copy(alpha = 0.85f)))
    }

    val iconTint: Color = when (tintMode) {
        IconTintMode.ORIGINAL -> colorHint
        IconTintMode.METRO_WHITE -> Color.White
        IconTintMode.MONOCHROME_INK -> inkColor
        IconTintMode.ACCENT_DUOTONE -> accentColor
    }

    val modifierWithShadow = if (shadowEnabled) {
        Modifier.shadow(elevation = 3.dp, shape = composeShape)
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifierWithShadow
            .size(48.dp)
            .clip(composeShape)
            .background(bgBrush)
            .then(
                if (borderDp > 0f && backingStyle != IconBackingStyle.NONE) {
                    Modifier.border(borderDp.dp, inkColor.copy(alpha = 0.35f), composeShape)
                } else Modifier
            )
            .padding(paddingDp.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size((26 * iconScale).dp)
        )
    }
}

/**
 * Tab Row for switching between Colors, Typography, Icon Pack, and Widgets.
 */
@Composable
private fun EditorTabsSelector(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    inkColor: Color,
    accentColor: Color,
    surfaceColor: Color
) {
    val tabs = listOf(
        Triple(0, "Палитра", Icons.Default.Palette),
        Triple(1, "Шрифты", Icons.Default.FormatSize),
        Triple(2, "Иконки", Icons.Default.SmartButton),
        Triple(3, "Виджеты", Icons.Default.Widgets)
    )

    val isDark = surfaceColor.luminance() < 0.45f
    LiquidGlassSurface(
        tier = LiquidGlassTier.SUBTLE,
        shape = CircleShape,
        isDark = isDark,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { (idx, title, icon) ->
                val active = selectedTab == idx
                LiquidGlassSurface(
                    tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                    shape = CircleShape,
                    isDark = isDark,
                    accentColor = accentColor,
                    highlighted = active,
                    onClick = { onSelectTab(idx) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("editor_tab_$idx"),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = if (active) accentColor else inkColor.copy(alpha = 0.72f),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = inkColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 0: Colors & Palette Editor
 */
@Composable
private fun ColorsEditorSection(
    activeSlot: ThemeWidgetColorSlot,
    onSelectSlot: (ThemeWidgetColorSlot) -> Unit,
    primaryHex: String,
    accentHex: String,
    bgHex: String,
    surfaceHex: String,
    inkHex: String,
    red: Float,
    green: Float,
    blue: Float,
    onRedChange: (Float) -> Unit,
    onGreenChange: (Float) -> Unit,
    onBlueChange: (Float) -> Unit,
    onSelectHex: (String) -> Unit,
    onApplyMonet: () -> Unit,
    onSelectStudioPreset: (StudioStyleId) -> Unit,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    inkColor: Color,
    surfaceColor: Color
) {
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = darkMode,
        accentColor = parseHexColor(accentHex, LiquidGlassDefaults.SignatureCobalt),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "1. Выбор слота цвета",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )

            // Slot selection chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    ThemeWidgetColorSlot.PRIMARY to primaryHex,
                    ThemeWidgetColorSlot.ACCENT to accentHex,
                    ThemeWidgetColorSlot.BACKGROUND to bgHex,
                    ThemeWidgetColorSlot.SURFACE to surfaceHex,
                    ThemeWidgetColorSlot.INK to inkHex
                ).forEach { (slot, hex) ->
                    val selected = activeSlot == slot
                    val slotCol = parseHexColor(hex, inkColor)
                    Surface(
                        onClick = { onSelectSlot(slot) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) inkColor.copy(alpha = 0.12f) else Color.Transparent,
                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) inkColor else inkColor.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("slot_${slot.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(slotCol)
                                    .border(0.5.dp, inkColor.copy(alpha = 0.4f), CircleShape)
                            )
                            Text(
                                text = slot.name.take(3),
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = inkColor
                            )
                        }
                    }
                }
            }

            Text(
                text = "${activeSlot.label}: ${activeSlot.hint}",
                style = MaterialTheme.typography.labelSmall,
                color = inkColor.copy(alpha = 0.72f)
            )

            // RGB Sliders for currently active slot
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Красный (R): ${(red * 255).toInt()}", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Box(Modifier.size(12.dp).background(Color(red, 0f, 0f)))
                }
                Slider(
                    value = red,
                    onValueChange = onRedChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red),
                    modifier = Modifier.fillMaxWidth().testTag("slider_red")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Зелёный (G): ${(green * 255).toInt()}", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Box(Modifier.size(12.dp).background(Color(0f, green, 0f)))
                }
                Slider(
                    value = green,
                    onValueChange = onGreenChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green),
                    modifier = Modifier.fillMaxWidth().testTag("slider_green")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Синий (B): ${(blue * 255).toInt()}", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Box(Modifier.size(12.dp).background(Color(0f, 0f, blue)))
                }
                Slider(
                    value = blue,
                    onValueChange = onBlueChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = Color.Blue, activeTrackColor = Color.Blue),
                    modifier = Modifier.fillMaxWidth().testTag("slider_blue")
                )
            }

            // Quick Swatches
            Text("Быстрые оттенки студии:", style = MaterialTheme.typography.labelSmall, color = inkColor, fontWeight = FontWeight.Bold)
            val swatches = when (activeSlot) {
                ThemeWidgetColorSlot.PRIMARY -> listOf("#2B3440", "#047857", "#1E3A5F", "#8B4757", "#0F172A", "#D97706")
                ThemeWidgetColorSlot.ACCENT -> listOf("#A6262E", "#34D399", "#38BDF8", "#F59E0B", "#8B5CF6", "#10B981")
                ThemeWidgetColorSlot.BACKGROUND -> if (darkMode) listOf("#0F1218", "#111827", "#18181B", "#0D1117") else listOf("#F5F2EB", "#F8FAFC", "#F0FDF4", "#FFFFFF")
                ThemeWidgetColorSlot.SURFACE -> if (darkMode) listOf("#161A22", "#1F2937", "#27272A", "#1C212A") else listOf("#EAE5DB", "#FFFFFF", "#F1F5F9", "#E2E8F0")
                ThemeWidgetColorSlot.INK -> if (darkMode) listOf("#F1F5F9", "#E2E8F0", "#FDE68A", "#FFFFFF") else listOf("#141518", "#0F172A", "#1E293B", "#261B10")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(swatches) { hex ->
                    val color = parseHexColor(hex, inkColor)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(1.dp, inkColor.copy(alpha = 0.35f), CircleShape)
                            .clickable { onSelectHex(hex) }
                    )
                }
            }

            // Quick Studio Presets
            Text("Готовые дизайн-направления 2.0:", style = MaterialTheme.typography.labelSmall, color = inkColor, fontWeight = FontWeight.Bold)
            val studioPresets = listOf(
                "Obsidian" to StudioStyleId.OBSIDIAN_NEON,
                "Minimal" to StudioStyleId.MINIMALIST,
                "Brutalist" to StudioStyleId.BRUTALIST,
                "Pastel" to StudioStyleId.PASTEL,
                "Win 11 Acrylic" to StudioStyleId.WINDOWS_11_ACRYLIC
            )
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(studioPresets) { (label, dir) ->
                    OutlinedButton(
                        onClick = { onSelectStudioPreset(dir) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("preset_studio_${dir.name}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }

            // Monet Button
            OutlinedButton(
                onClick = onApplyMonet,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().height(40.dp).testTag("btn_monet_wallpaper")
            ) {
                Icon(Icons.Default.Wallpaper, contentDescription = "Обои", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Извлечь цвета Monet из текущих обоев", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

/**
 * Tab 1: Typography Editor
 */
@Composable
private fun TypographyEditorSection(
    selectedFontKey: String,
    onSelectFontKey: (String) -> Unit,
    fontScale: Float,
    onFontScaleChange: (Float) -> Unit,
    inkColor: Color,
    surfaceColor: Color,
    accentColor: Color
) {
    val isDark = surfaceColor.luminance() < 0.45f
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "1. Каталог шрифтов Google Fonts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )
            Text(
                text = "Шрифты локально установлены в проект под управлением дизайн-системы и применяются ко всем элементам лаунчера.",
                style = MaterialTheme.typography.labelSmall,
                color = inkColor.copy(alpha = 0.72f)
            )

            AVAILABLE_FONTS.forEach { item ->
                val active = selectedFontKey == item.key
                val itemFontFamily = GoogleFontFamilies.byKey(item.key)

                Surface(
                    onClick = { onSelectFontKey(item.key) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) accentColor.copy(alpha = 0.12f) else surfaceColor,
                    border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accentColor else inkColor.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth().testTag("font_card_${item.key.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = itemFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = inkColor
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = inkColor.copy(alpha = 0.08f)
                                ) {
                                    Text(
                                        text = item.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = inkColor.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.specimen,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = itemFontFamily),
                                color = inkColor.copy(alpha = 0.85f)
                            )
                        }

                        if (active) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Выбран",
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Масштаб шрифта: ${String.format("%.2f", fontScale)}x", style = MaterialTheme.typography.labelSmall, color = inkColor, fontWeight = FontWeight.Bold)
                Text("0.85x — 1.30x", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
            }
            Slider(
                value = fontScale,
                onValueChange = onFontScaleChange,
                valueRange = 0.85f..1.30f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.fillMaxWidth().testTag("slider_font_scale")
            )
        }
    }
}

/**
 * Tab 2: Icon Packs & Shape Editor
 */
@Composable
private fun IconPacksEditorSection(
    selectedShape: IconShapeOption,
    onSelectShape: (IconShapeOption) -> Unit,
    selectedBacking: IconBackingStyle,
    onSelectBacking: (IconBackingStyle) -> Unit,
    selectedTint: IconTintMode,
    onSelectTint: (IconTintMode) -> Unit,
    iconScale: Float,
    onScaleChange: (Float) -> Unit,
    iconBorderDp: Float,
    onBorderChange: (Float) -> Unit,
    iconPaddingDp: Int,
    onPaddingChange: (Int) -> Unit,
    iconShadowEnabled: Boolean,
    onShadowChange: (Boolean) -> Unit,
    inkColor: Color,
    surfaceColor: Color,
    accentColor: Color
) {
    val isDark = surfaceColor.luminance() < 0.45f
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "1. Форма значков (Icon Shape)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )

            // Shapes Selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconShapeOption.entries.forEach { shape ->
                    val active = selectedShape == shape
                    val compShape = resolveComposeIconShape(shape)
                    Surface(
                        onClick = { onSelectShape(shape) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) accentColor.copy(alpha = 0.15f) else Color.Transparent,
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) accentColor else inkColor.copy(alpha = 0.25f)),
                        modifier = Modifier.weight(1f).height(62.dp).testTag("shape_${shape.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(compShape)
                                    .background(accentColor)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = shape.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                maxLines = 1,
                                color = inkColor
                            )
                        }
                    }
                }
            }

            Text(
                text = "2. Подложка значков (Backing Style)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconBackingStyle.entries) { backing ->
                    val active = selectedBacking == backing
                    FilterChip(
                        selected = active,
                        onClick = { onSelectBacking(backing) },
                        label = { Text(backing.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text(
                text = "3. Цветовой тинт значков",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconTintMode.entries) { tint ->
                    val active = selectedTint == tint
                    FilterChip(
                        selected = active,
                        onClick = { onSelectTint(tint) },
                        label = { Text(tint.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Sliders: Scale, Border, Padding
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Размер значков: ${String.format("%.2f", iconScale)}x", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Text("0.75x — 1.35x", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
                }
                Slider(
                    value = iconScale,
                    onValueChange = onScaleChange,
                    valueRange = 0.75f..1.35f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Толщина рамки: ${String.format("%.1f", iconBorderDp)} dp", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Text("0 — 4 dp", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
                }
                Slider(
                    value = iconBorderDp,
                    onValueChange = onBorderChange,
                    valueRange = 0f..4f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Внутренний отступ: $iconPaddingDp dp", style = MaterialTheme.typography.labelSmall, color = inkColor)
                    Text("2 — 14 dp", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
                }
                Slider(
                    value = iconPaddingDp.toFloat(),
                    onValueChange = { onPaddingChange(it.toInt()) },
                    valueRange = 2f..14f,
                    steps = 11,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                    modifier = Modifier.fillMaxWidth()
                )

                // Shadow Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Объёмная тень под иконками", style = MaterialTheme.typography.labelMedium, color = inkColor)
                    Switch(
                        checked = iconShadowEnabled,
                        onCheckedChange = onShadowChange,
                        colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                    )
                }
            }
        }
    }
}

/**
 * Tab 3: Widgets & Live Tiles Editor
 */
@Composable
private fun WidgetsEditorSection(
    widgetCornerDp: Int,
    onWidgetCornerChange: (Int) -> Unit,
    widgetElevationDp: Int,
    onWidgetElevationChange: (Int) -> Unit,
    widgetTransparentBg: Boolean,
    onWidgetTransparentBgChange: (Boolean) -> Unit,
    widgetAccentHex: String,
    onWidgetAccentHexChange: (String) -> Unit,
    tileCornerDp: Int,
    onTileCornerChange: (Int) -> Unit,
    tileStyle: String,
    onTileStyleChange: (String) -> Unit,
    liveTileFlipEnabled: Boolean,
    onLiveTileFlipChange: (Boolean) -> Unit,
    parallaxEnabled: Boolean,
    onParallaxChange: (Boolean) -> Unit,
    inkColor: Color,
    surfaceColor: Color,
    accentColor: Color,
    primaryColor: Color
) {
    val isDark = surfaceColor.luminance() < 0.45f
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "1. Геометрия и стиль виджетов",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Скругление углов виджетов: $widgetCornerDp dp", style = MaterialTheme.typography.labelSmall, color = inkColor)
                Text("0 — 24 dp", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
            }
            Slider(
                value = widgetCornerDp.toFloat(),
                onValueChange = { onWidgetCornerChange(it.toInt()) },
                valueRange = 0f..24f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Тень / Возвышение виджетов: $widgetElevationDp dp", style = MaterialTheme.typography.labelSmall, color = inkColor)
                Text("0 — 8 dp", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
            }
            Slider(
                value = widgetElevationDp.toFloat(),
                onValueChange = { onWidgetElevationChange(it.toInt()) },
                valueRange = 0f..8f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Полупрозрачный стеклянный фон", style = MaterialTheme.typography.labelMedium, color = inkColor)
                    Text("Виджеты становятся матово-прозрачными над обоями", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.65f))
                }
                Switch(
                    checked = widgetTransparentBg,
                    onCheckedChange = onWidgetTransparentBgChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                )
            }

            Text(
                text = "2. Плитки Lumia и живая анимация",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = inkColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Скругление плиток Lumia: $tileCornerDp dp", style = MaterialTheme.typography.labelSmall, color = inkColor)
                Text("0 — 24 dp", style = MaterialTheme.typography.labelSmall, color = inkColor.copy(alpha = 0.6f))
            }
            Slider(
                value = tileCornerDp.toFloat(),
                onValueChange = { onTileCornerChange(it.toInt()) },
                valueRange = 0f..24f,
                colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Живой переворот плиток Lumia (Flip)", style = MaterialTheme.typography.labelMedium, color = inkColor)
                Switch(
                    checked = liveTileFlipEnabled,
                    onCheckedChange = onLiveTileFlipChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("3D-параллакс при наклоне устройства", style = MaterialTheme.typography.labelMedium, color = inkColor)
                Switch(
                    checked = parallaxEnabled,
                    onCheckedChange = onParallaxChange,
                    colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                )
            }
        }
    }
}

/**
 * Sticky save banner with primary Save to DataStore button and Reset option.
 */
@Composable
private fun SaveAndApplyCard(
    onSaveToDataStore: () -> Unit,
    onReset: () -> Unit,
    inkColor: Color,
    surfaceColor: Color,
    accentColor: Color
) {
    val isDark = surfaceColor.luminance() < 0.45f
    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        highlighted = true,
        modifier = Modifier.fillMaxWidth().testTag("theme_widgets_save_banner"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(BorderStroke(0.85.dp, accentColor.copy(alpha = 0.45f)), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Save, contentDescription = "DataStore", tint = accentColor, modifier = Modifier.size(20.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Сохранение конфигурации",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = inkColor
                    )
                    Text(
                        text = "Все изменения цветов, типографики, иконок и виджетов записываются в локальный DataStore и применяются немедленно ко всему лаунчеру.",
                        style = MaterialTheme.typography.labelSmall,
                        color = inkColor.copy(alpha = 0.72f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassPillButton(
                    text = "Сброс",
                    onClick = onReset,
                    primary = false,
                    icon = Icons.Default.RestartAlt,
                    height = 48.dp,
                    accentColor = accentColor,
                    isDark = isDark,
                    modifier = Modifier.weight(1f).testTag("theme_widgets_reset_button")
                )

                LiquidGlassPillButton(
                    text = "Применить в лаунчере",
                    onClick = onSaveToDataStore,
                    primary = true,
                    icon = Icons.Default.Check,
                    height = 48.dp,
                    accentColor = accentColor,
                    isDark = isDark,
                    modifier = Modifier.weight(1.7f).testTag("theme_widgets_save_datastore_main")
                )
            }
        }
    }
}
