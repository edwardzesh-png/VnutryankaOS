package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.GridCatalog
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileStyle
import com.example.data.model.StudioDestination
import com.example.data.model.ThemeCatalog
import com.example.data.model.colorToHex
import com.example.data.model.parseHexColor
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import com.example.ui.launcher.LiveTileAndIconPreviewCard
import com.example.ui.launcher.LiveWallpaperCanvas
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.VisualIconFilterRow
import com.example.ui.launcher.VisualIconScaleRow
import com.example.ui.launcher.VisualIconShapeRow
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors

enum class HubSheetTopic {
    ICON_SHAPE,
    ICON_FILTER_SCALE,
    TILE_STYLE_CORNERS,
    WALLPAPER,
    GRID,
    ACCENT_MIXER,
    GESTURES
}

private data class HubGestureTargetSpec(
    val key: String,
    val label: String,
    val description: String
)

@Composable
fun HubTilePickerSheetContent(
    topic: HubSheetTopic,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSetTileCornerDp: (Int) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSetWallpaperStyle: (String) -> Unit,
    onSelectGrid: (Int) -> Unit,
    onSetAccentHex: (String) -> Unit,
    onSetCustomPaletteColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?) -> Unit,
    onUpdateGesture: (String, String) -> Unit,
    onNavigateToPhotoStudio: () -> Unit,
    onDismiss: () -> Unit,
    particleConfig: com.example.ui.wallpaper.ParticleWallpaperConfig = metro.toParticleWallpaperConfig(),
    hasCustomPhotoWallpaper: Boolean = false,
    onSelectParticlePreset: (com.example.ui.wallpaper.ParticleWallpaperPreset) -> Unit = {},
    onPreviewParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onCommitParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onResetParticleConfig: () -> Unit = {},
    onClearCustomPhotoWallpaper: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
    val corner = metro.tileCornerDp.dp
    val activeShape = IconShapeOption.fromRaw(profile.iconShape)
    val activeStyle = MetroTileStyle.fromRaw(metro.tileStyle)
    val activeTint = IconTintMode.fromRaw(metro.iconTintMode)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .testTag("hub_sheet_${topic.name}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (topic) {
            HubSheetTopic.ICON_SHAPE -> {
                Text("форма значков приложений", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Каждая кнопка повторяет реальный силуэт подложки значка. Изменения сразу видны на карточке ниже.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                LiveTileAndIconPreviewCard(
                    tileTitle = "пример плитки",
                    tileStyle = activeStyle,
                    tileCornerDp = metro.tileCornerDp,
                    iconShape = activeShape,
                    iconTintMode = activeTint,
                    iconScale = metro.iconScale
                )
                VisualIconShapeRow(
                    selectedShape = activeShape,
                    tileCornerDp = metro.tileCornerDp,
                    onSelectShape = onSetIconShape
                )
            }

            HubSheetTopic.ICON_FILTER_SCALE -> {
                Text("фильтр и размер иконок", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Выберите перекраску значков в тон вашей темы и удобный масштаб иконки внутри плитки.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                LiveTileAndIconPreviewCard(
                    tileTitle = "пример фильтра",
                    tileStyle = activeStyle,
                    tileCornerDp = metro.tileCornerDp,
                    iconShape = activeShape,
                    iconTintMode = activeTint,
                    iconScale = metro.iconScale
                )
                VisualIconFilterRow(
                    selectedMode = activeTint,
                    iconShape = activeShape,
                    tileCornerDp = metro.tileCornerDp,
                    onSelectMode = onSetIconTintMode
                )
                VisualIconScaleRow(
                    selectedScale = metro.iconScale,
                    iconShape = activeShape,
                    tileCornerDp = metro.tileCornerDp,
                    onSelectScale = onSetIconScale
                )
            }

            HubSheetTopic.TILE_STYLE_CORNERS -> {
                Text("покрытие, макет и углы плиток", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Переключайте тип поверхности плиток (градиент Lumia, матовое стекло, печать) и чёткость углов.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                LiveTileAndIconPreviewCard(
                    tileTitle = activeStyle.label,
                    tileStyle = activeStyle,
                    tileCornerDp = metro.tileCornerDp,
                    iconShape = activeShape,
                    iconTintMode = activeTint,
                    iconScale = metro.iconScale
                )
                Text("Макет рабочего стола", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DesktopLayoutMode.entries) { mode ->
                        MetroOptionTileChip(
                            selected = metro.desktopLayout == mode.name,
                            label = mode.label,
                            cornerDp = metro.tileCornerDp,
                            onClick = { onSetDesktopLayout(mode) }
                        )
                    }
                }
                Text("Покрытие плиток", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MetroTileStyle.entries) { style ->
                        MetroOptionTileChip(
                            selected = metro.tileStyle == style.name,
                            label = style.label,
                            cornerDp = metro.tileCornerDp,
                            onClick = { onSetMetroTileStyle(style) }
                        )
                    }
                }
                Text("Скругление углов", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val corners = listOf(0 to "0dp Острые", 2 to "2dp Metro", 8 to "8dp Мягкие", 16 to "16dp Круглые")
                    items(corners) { (dpVal, label) ->
                        MetroOptionTileChip(
                            selected = metro.tileCornerDp == dpVal,
                            label = label,
                            cornerDp = metro.tileCornerDp,
                            onClick = { onSetTileCornerDp(dpVal) }
                        )
                    }
                }
            }

            HubSheetTopic.WALLPAPER -> {
                Text("обои и подложки стола", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Нажмите на любую плитку текстуры, чтобы мгновенно заменить фон под вашими плитками.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCatalog.availableWallpapers) { (key, title) ->
                        val selected = profile.wallpaperStyle == key
                        Surface(
                            onClick = { onSetWallpaperStyle(key) },
                            shape = RoundedCornerShape(corner),
                            color = atelier.background,
                            border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) atelier.accent else atelier.hairline),
                            modifier = Modifier.size(width = 116.dp, height = 94.dp).testTag("sheet_wp_$key")
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                LiveWallpaperCanvas(
                                    wallpaperStyle = key,
                                    customWallpaperPath = null,
                                    gpuSaverMode = true
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomStart)
                                        .background(atelier.background.copy(alpha = 0.86f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) atelier.accent else atelier.ink,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                com.example.ui.wallpaper.ParticleWallpaperSettingsCard(
                    config = particleConfig,
                    gpuSaverMode = profile.gpuSaverMode,
                    hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                    onSelectPreset = onSelectParticlePreset,
                    onPreviewConfig = onPreviewParticleConfig,
                    onCommitConfig = onCommitParticleConfig,
                    onResetConfig = onResetParticleConfig,
                    onClearCustomPhoto = onClearCustomPhotoWallpaper,
                    compact = true
                )
                MetroButtonTooltipBox(
                    tooltipTitle = "Свои фотообои",
                    tooltipText = "Открывает Фотостудию для загрузки снимка из галереи и наложения фильтров"
                ) {
                    LiquidGlassPillButton(
                        text = "Поставить своё фото через Фотостудию",
                        onClick = onNavigateToPhotoStudio,
                        primary = true,
                        icon = Icons.Default.PhotoFilter,
                        height = 50.dp,
                        accentColor = activeAccent,
                        isDark = atelier.isDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sheet_open_photo_wallpaper")
                    )
                }
            }

            HubSheetTopic.GRID -> {
                Text("5 сеток рабочего стола и папок", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Наглядно показывает число колонок и строк для экрана Material и вложенных папок.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                GridCatalog.grids.forEach { grid ->
                    val selected = profile.gridIndex == grid.index
                    LiquidGlassSurface(
                        tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                        shape = RoundedCornerShape(corner.coerceAtLeast(14.dp)),
                        isDark = atelier.isDark,
                        accentColor = activeAccent,
                        highlighted = selected,
                        onClick = { onSelectGrid(grid.index) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).testTag("sheet_grid_${grid.index}"),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Visual grid matrix thumbnail
                            GridMiniMatrixPreview(
                                columns = grid.columns,
                                rows = grid.rows,
                                tint = if (selected) activeAccent else atelier.ink
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(grid.title, style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                Text(grid.description, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.72f))
                            }
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = "Выбрано", tint = activeAccent)
                            }
                        }
                    }
                }
            }

            HubSheetTopic.ACCENT_MIXER -> {
                Text("акцент и своя палитра", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                Text(
                    "Выберите готовый оттенок плиток или смешайте собственный цвет для акцента и фона.",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCatalog.accentSwatches) { hex ->
                        val selected = profile.accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(corner))
                                .background(lumiaGradientBrush(parseHexColor(hex)))
                                .border(if (selected) 2.5.dp else 1.dp, atelier.ink, RoundedCornerShape(corner))
                                .clickable { onSetAccentHex(hex) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
                HubRgbMixerContent(
                    profile = profile,
                    metro = metro,
                    corner = corner,
                    onApplyColors = onSetCustomPaletteColors
                )
            }

            HubSheetTopic.GESTURES -> {
                HubGesturesSheetContent(
                    profile = profile,
                    corner = corner,
                    onUpdateGesture = onUpdateGesture
                )
            }
        }

        LiquidGlassPillButton(
            text = "Готово",
            onClick = onDismiss,
            primary = true,
            height = 50.dp,
            accentColor = activeAccent,
            isDark = atelier.isDark,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun GridMiniMatrixPreview(
    columns: Int,
    rows: Int,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .size(width = 48.dp, height = 54.dp)
            .border(1.dp, tint.copy(alpha = 0.4f), RoundedCornerShape(2.dp))
            .padding(4.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        repeat(rows.coerceIn(3, 6)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(columns.coerceIn(3, 5)) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(tint.copy(alpha = 0.85f), RoundedCornerShape(1.dp))
                    )
                }
            }
        }
    }
}

@Composable
private fun HubRgbMixerContent(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    corner: Dp,
    onApplyColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var targetSlot by remember { mutableStateOf("ACCENT") }
    val initialColor = if (targetSlot == "ACCENT") atelier.accent else atelier.background
    var r by remember(targetSlot, initialColor) { mutableFloatStateOf(initialColor.red) }
    var g by remember(targetSlot, initialColor) { mutableFloatStateOf(initialColor.green) }
    var b by remember(targetSlot, initialColor) { mutableFloatStateOf(initialColor.blue) }
    val previewColor = Color(r, g, b, 1f)
    val previewHex = colorToHex(previewColor)
    val bgSwatches = if (profile.darkMode) ThemeCatalog.backgroundSwatchesDark else ThemeCatalog.backgroundSwatchesLight

    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent

    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(corner.coerceAtLeast(16.dp)),
        isDark = atelier.isDark,
        accentColor = activeAccent,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Быстрые оттенки фона", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bgSwatches) { hex ->
                    val selected = metro.customBackgroundHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(hex))
                            .border(if (selected) 2.dp else 1.dp, atelier.ink, CircleShape)
                            .clickable { onApplyColors(null, hex, null, null) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                MetroOptionTileChip(selected = targetSlot == "ACCENT", label = "Акцент", cornerDp = metro.tileCornerDp, onClick = { targetSlot = "ACCENT" })
                MetroOptionTileChip(selected = targetSlot == "BG", label = "Фон", cornerDp = metro.tileCornerDp, onClick = { targetSlot = "BG" })
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(previewColor)
                        .border(1.dp, atelier.ink, CircleShape)
                )
                Text(previewHex, style = MaterialTheme.typography.labelSmall, color = atelier.ink)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("R", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = r, onValueChange = { r = it }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("G", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = g, onValueChange = { g = it }, modifier = Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("B", style = MaterialTheme.typography.labelSmall, color = atelier.ink, modifier = Modifier.width(16.dp))
                Slider(value = b, onValueChange = { b = it }, modifier = Modifier.weight(1f))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onApplyColors(null, "", "", "") }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text("Сбросить фон", style = MaterialTheme.typography.labelSmall)
                }
                LiquidGlassPillButton(
                    text = "Применить цвет",
                    onClick = {
                        if (targetSlot == "ACCENT") onApplyColors(previewHex, null, null, null)
                        else onApplyColors(null, previewHex, null, null)
                    },
                    primary = true,
                    height = 48.dp,
                    accentColor = activeAccent,
                    isDark = atelier.isDark,
                    modifier = Modifier.width(168.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HubGesturesSheetContent(
    profile: LauncherProfile,
    corner: Dp,
    onUpdateGesture: (String, String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val inspectedActionBySlot = remember { mutableStateMapOf<String, String>() }
    var confirmedSlot by remember { mutableStateOf<Pair<String, String>?>(null) }

    val gestureTargets = remember {
        listOf(
            HubGestureTargetSpec("DRAWER", "Список", "Открывает полный список всех установленных приложений и создание папок."),
            HubGestureTargetSpec("QUICK_SETTINGS", "Панель", "Выдвигает быструю панель переключателей: макет, тёмная тема, энерго-эко и сетки."),
            HubGestureTargetSpec("LOCK_SCREEN", "Блок", "Переводит на студию 5 экранов блокировки с уведомлениями и штампом Внутрянки."),
            HubGestureTargetSpec("CUSTOMIZATION_HUB", "Хаб", "Открывает Хаб студии: 30 тем, конструктор, иконки, виджеты и жесты."),
            HubGestureTargetSpec("VOICE_COMMAND", "Голос", "Запускает голосовое управление для открытия разделов, тем и приложений голосом."),
            HubGestureTargetSpec("PHOTO_EDITOR", "Фото", "Открывает встроенный фоторедактор со слоями, масками и установкой обоев."),
            HubGestureTargetSpec("MINIMAL_MODE", "Минимал", "Скрывает или возвращает системные панели, подписи и рамки для чистого минимализма.")
        )
    }
    val gestureSlots = listOf(
        "swipeUp" to "Свайп вверх",
        "swipeDown" to "Свайп вниз",
        "doubleTap" to "Двойной тап",
        "pinchIn" to "Щипок внутрь",
        "edgeSwipe" to "Свайп от края"
    )

    Text("жесты управления", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
    Text(
        "Нажмите или зажмите действие для подсказки; двойной тап по кнопке утверждает действие для жеста.",
        style = MaterialTheme.typography.labelSmall,
        color = atelier.ink.copy(alpha = 0.72f)
    )

    gestureSlots.forEach { (key, title) ->
        val current = profile.gestures[key] ?: "QUICK_SETTINGS"
        val inspectedKey = inspectedActionBySlot[key]
        val inspectedSpec = gestureTargets.firstOrNull { it.key == inspectedKey }
        val activeSpec = gestureTargets.firstOrNull { it.key == current }
        val justConfirmed = confirmedSlot?.first == key

        val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent
        LiquidGlassSurface(
            tier = if (justConfirmed) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
            shape = RoundedCornerShape(corner.coerceAtLeast(14.dp)),
            isDark = atelier.isDark,
            accentColor = activeAccent,
            highlighted = justConfirmed,
            modifier = Modifier.fillMaxWidth().testTag("gesture_card_$key"),
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title.lowercase(), style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                    Text("сейчас: ${activeSpec?.label ?: current}", style = MaterialTheme.typography.labelSmall, color = atelier.accent)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(gestureTargets, key = { "${key}_${it.key}" }) { spec ->
                        val isAssigned = current == spec.key
                        val isInspected = inspectedKey == spec.key
                        val chipBrush = when {
                            isAssigned -> lumiaGradientBrush(atelier.accent)
                            isInspected -> Brush.linearGradient(listOf(atelier.accent.copy(alpha = 0.2f), atelier.accent.copy(alpha = 0.1f)))
                            else -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                        }
                        Surface(
                            shape = RoundedCornerShape(corner),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, if (isAssigned || isInspected) atelier.accent else atelier.hairline),
                            modifier = Modifier
                                .clip(RoundedCornerShape(corner))
                                .background(chipBrush)
                                .combinedClickable(
                                    onClick = {
                                        inspectedActionBySlot[key] =
                                            if (inspectedActionBySlot[key] == spec.key) "" else spec.key
                                        confirmedSlot = null
                                    },
                                    onLongClick = {
                                        inspectedActionBySlot[key] = spec.key
                                        confirmedSlot = null
                                    },
                                    onDoubleClick = {
                                        onUpdateGesture(key, spec.key)
                                        inspectedActionBySlot[key] = spec.key
                                        confirmedSlot = key to spec.label
                                    }
                                )
                                .testTag("gesture_${key}_${spec.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isAssigned) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                }
                                Text(
                                    text = spec.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isAssigned) Color.White else atelier.ink
                                )
                            }
                        }
                    }
                }

                if (inspectedSpec != null) {
                    Surface(
                        shape = RoundedCornerShape(corner),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth().testTag("gesture_tooltip_$key")
                    ) {
                        Row(modifier = Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (confirmedSlot?.first == key && confirmedSlot?.second == inspectedSpec.label) {
                                        "✓ Утверждено: «${inspectedSpec.label}» для «$title»"
                                    } else {
                                        "${inspectedSpec.label}: ${inspectedSpec.description}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink
                                )
                                if (current != inspectedSpec.key) {
                                    Text(
                                        text = "Двойной тап по «${inspectedSpec.label}» — утвердить выбор",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.accent,
                                        fontWeight = FontWeight.Bold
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
