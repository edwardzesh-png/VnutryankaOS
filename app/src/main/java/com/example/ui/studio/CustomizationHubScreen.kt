package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LocalCachedSettings
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.GridCatalog
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.LauncherProfile
import com.example.data.model.LockScreenCatalog
import com.example.data.model.MetroTileStyle
import com.example.data.model.StudioDestination
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.common.ShareApkDialog
import com.example.ui.launcher.LiveWallpaperCanvas
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveComposeIconShape
import androidx.compose.foundation.layout.WindowInsets
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.StudioStyleId
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationHubScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onSetLetterpressEnabled: (Boolean) -> Unit = {},
    onSetAdaptiveRailEnabled: (Boolean) -> Unit = {},
    onSetMonetTintEnabled: (Boolean) -> Unit = {},
    onSetStampsOverlayEnabled: (Boolean) -> Unit = {},
    onBackToDesktop: () -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onUpdateGesture: (String, String) -> Unit,
    onSelectGrid: (Int) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetAccentHex: (String) -> Unit,
    onSetCustomPaletteColors: (accentHex: String?, backgroundHex: String?, surfaceHex: String?, inkHex: String?) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSetTileCornerDp: (Int) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetWallpaperStyle: (String) -> Unit,
    onToggleDarkMode: () -> Unit = {},
    onSelectStudioStyle: (StudioStyleId) -> Unit = {},
    onSelectChromePalette: (String) -> Unit = {},
    onResetStudioDesign2: () -> Unit = {},
    particleConfig: com.example.ui.wallpaper.ParticleWallpaperConfig = metro.toParticleWallpaperConfig(),
    hasCustomPhotoWallpaper: Boolean = false,
    onSelectParticlePreset: (com.example.ui.wallpaper.ParticleWallpaperPreset) -> Unit = {},
    onPreviewParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onCommitParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onResetParticleConfig: () -> Unit = {},
    onClearCustomPhotoWallpaper: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val corner = metro.tileCornerDp.dp
    val activeTheme = ThemeCatalog.byId(profile.activeThemeId)
    val activeIconShape = IconShapeOption.fromRaw(profile.iconShape)
    val activeIconTint = IconTintMode.fromRaw(metro.iconTintMode)
    val activeTileStyle = MetroTileStyle.fromRaw(metro.tileStyle)
    val activeLockStyle = LockScreenCatalog.styles.getOrElse(profile.lockScreenIndex) { LockScreenCatalog.styles.first() }
    val activeLayout = DesktopLayoutMode.fromRaw(metro.desktopLayout)
    val activeGrid = GridCatalog.byIndex(profile.gridIndex)
    val activeWallpaperTitle = ThemeCatalog.availableWallpapers.firstOrNull { it.first == profile.wallpaperStyle }?.second ?: profile.wallpaperStyle

    var activeSheetTopic by remember { mutableStateOf<HubSheetTopic?>(null) }
    var showTooltipPins by remember { mutableStateOf(false) }
    var tooltipBanner by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showShareApkDialog by remember { mutableStateOf(false) }
    var showStudioDesignPicker by remember { mutableStateOf(false) }

    BackHandler {
        if (activeSheetTopic != null) activeSheetTopic = null
        else onBackToDesktop()
    }

    var liveTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(profile.gpuSaverMode) {
        if (!profile.gpuSaverMode) {
            while (true) {
                delay(4200L)
                liveTick = (liveTick + 1) % 4
            }
        }
    }

    val activeAccent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWide = maxWidth >= 600.dp
            val columns = if (isWide) 4 else 2
            val tileUnitHeight = if (isWide) 136.dp else 132.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Compact Liquid Glass Header with Tooltip-wrapped Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetroButtonTooltipBox(
                        tooltipTitle = "На рабочий стол",
                        tooltipText = "Вернуться на главный экран лаунчера с применёнными настройками"
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "На рабочий стол",
                            onClick = onBackToDesktop,
                            size = 48.dp,
                            isDark = atelier.isDark,
                            accentColor = activeAccent,
                            modifier = Modifier.testTag("hub_back_button")
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "хаб студии",
                            style = MaterialTheme.typography.headlineMedium,
                            color = atelier.ink
                        )
                        Text(
                            text = if (showTooltipPins) "Режим подсказок: нажмите ? на любой плитке" else "Зажмите любую плитку для подсказки",
                            style = MaterialTheme.typography.labelSmall,
                            color = activeAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (undoCount > 0) {
                        MetroButtonTooltipBox(
                            tooltipTitle = "Отменить ($undoCount)",
                            tooltipText = "Откатить последнее изменение оформления или макета стола"
                        ) {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.ELEVATED,
                                shape = CircleShape,
                                isDark = atelier.isDark,
                                accentColor = activeAccent,
                                highlighted = true,
                                onClick = onUndoCustomization,
                                modifier = Modifier.height(48.dp).testTag("hub_undo_button"),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxHeight(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Отмена", tint = activeAccent, modifier = Modifier.size(18.dp))
                                    Text("$undoCount", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                }
                            }
                        }
                    }

                    MetroButtonTooltipBox(
                        tooltipTitle = "Подсказки для плиток",
                        tooltipText = "Показывает кнопку ? на каждой плитке. Можно также просто зажать любую плитку."
                    ) {
                        LiquidGlassIconBadge(
                            icon = Icons.Default.HelpOutline,
                            contentDescription = "Режим подсказок",
                            onClick = {
                                showTooltipPins = !showTooltipPins
                                if (showTooltipPins) {
                                    tooltipBanner = "Подсказки включены" to "Нажмите значок ? на любой плитке или зажмите её, чтобы увидеть, за что она отвечает."
                                } else {
                                    tooltipBanner = null
                                }
                            },
                            highlighted = showTooltipPins,
                            size = 48.dp,
                            isDark = atelier.isDark,
                            accentColor = activeAccent,
                            modifier = Modifier.testTag("hub_tooltip_mode_button")
                        )
                    }

                    MetroButtonTooltipBox(
                        tooltipTitle = "Интерактивный гид",
                        tooltipText = "Открывает пошаговое обучение с тренажёром жестов, папок и плиток"
                    ) {
                        LiquidGlassPillButton(
                            text = "Гид",
                            onClick = { onNavigate(StudioDestination.GUIDE) },
                            primary = true,
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            height = 48.dp,
                            accentColor = activeAccent,
                            isDark = atelier.isDark,
                            modifier = Modifier.width(104.dp).testTag("hub_guide_button")
                        )
                    }
                }

                AnimatedVisibility(visible = tooltipBanner != null) {
                    tooltipBanner?.let { (bTitle, bText) ->
                        HubActiveTooltipBanner(
                            title = bTitle,
                            text = bText,
                            corner = corner,
                            onDismiss = { tooltipBanner = null },
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                    }
                }

                // Pure Adaptive Lumia Live Tile Mosaic Grid
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("hub_lumia_mosaic_grid"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // 1. HERO LIVE TILE: Live Workspace Preview (spans 2 columns)
                    item(span = { GridItemSpan(2) }) {
                        HubVisualLiveTile(
                            title = "живой макет стола",
                            tooltipText = "Показывает текущий вид рабочего стола в реальном времени. Нажмите, чтобы перейти на главный экран.",
                            tileStyle = activeTileStyle,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_live_preview_tile",
                            onClick = onBackToDesktop,
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight * 1.25f)
                        ) { fg ->
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Mini Live Wallpaper + Mini Tiles Preview
                                Box(
                                    modifier = Modifier
                                        .width(110.dp)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(corner))
                                        .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(corner))
                                ) {
                                    LiveWallpaperCanvas(
                                        wallpaperStyle = profile.wallpaperStyle,
                                        customWallpaperPath = null,
                                        gpuSaverMode = true
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(metro.tileCornerDp.coerceAtMost(8).dp))
                                                .background(lumiaGradientBrush(atelier.accent))
                                                .padding(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size((18f * metro.iconScale).coerceIn(14f, 24f).dp)
                                                    .clip(resolveComposeIconShape(activeIconShape))
                                                    .background(Color.White.copy(alpha = 0.85f))
                                                    .align(Alignment.CenterStart)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth().weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(metro.tileCornerDp.coerceAtMost(8).dp))
                                                    .background(atelier.secondaryAccent)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clip(RoundedCornerShape(metro.tileCornerDp.coerceAtMost(8).dp))
                                                    .background(atelier.ink.copy(alpha = 0.78f))
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Image(
                                            painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
                                            contentDescription = "Внутрянка",
                                            colorFilter = ColorFilter.tint(fg),
                                            modifier = Modifier.size(28.dp),
                                            contentScale = ContentScale.Fit
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "ваш стол сейчас",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = fg,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    AnimatedContent(
                                        targetState = if (profile.gpuSaverMode) 0 else liveTick % 2,
                                        transitionSpec = {
                                            (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
                                        },
                                        label = "hub_preview_flip"
                                    ) { page ->
                                        if (page == 0) {
                                            Text(
                                                text = "Тема: ${activeTheme.name}\nМакет: ${activeLayout.label} · ${activeTileStyle.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = fg.copy(alpha = 0.86f),
                                                maxLines = 2
                                            )
                                        } else {
                                            Text(
                                                text = "Значки: ${activeIconShape.label} (${(metro.iconScale * 100).toInt()}%)\nОбои: $activeWallpaperTitle · Нажмите открыть →",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = atelier.accent,
                                                maxLines = 2
                                            )
                                        }
                                    }
                                    Text(
                                        text = "нажмите, чтобы перейти на рабочий стол",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        }
                    }

                    // 1.5 ADDITIVE STUDIO DESIGN SYSTEM 2.0 BANNER
                    item(span = { GridItemSpan(2) }) {
                        StudioDesign2EntryBanner(
                            metro = metro,
                            darkMode = profile.darkMode,
                            onOpenPicker = { showStudioDesignPicker = true },
                            onResetDesign2 = onResetStudioDesign2
                        )
                    }

                    // 2. INTERACTIVE LAUNCHER GUIDE LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "интерактивный гид",
                            tooltipText = "Живой учебник по лаунчеру 2.0: 5 стилей, 3 макета, редактор темы и виджетов, авто-папки, тренажёр жестов и облачный дашборд.",
                            tileStyle = MetroTileStyle.LUMIA_ACCENT,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_guide_tile",
                            onClick = { onNavigate(StudioDestination.GUIDE) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
                                    Text("7 ГЛАВ", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
                                }
                                Column {
                                    Text("гид по лаунчеру", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (!profile.gpuSaverMode && liveTick % 2 == 1) "Тренажёр жестов и папок" else "Интерактивное обучение",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg.copy(alpha = 0.84f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 3. 30 THEMES LIVE TILE (visualizes 3 theme swatches)
                    item {
                        HubVisualLiveTile(
                            title = "30 тем и стилей",
                            tooltipText = "Каталог из 30 готовых тем: меняет цвета, обои, сетку, углы и стиль плиток сразу.",
                            tileStyle = activeTileStyle,
                            accent = atelier.secondaryAccent,
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_themes_card",
                            onClick = { onNavigate(StudioDestination.THEMES) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Palette, contentDescription = null, tint = fg, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(atelier.background).border(1.dp, fg, CircleShape))
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(atelier.accent).border(1.dp, fg, CircleShape))
                                    Box(Modifier.size(14.dp).clip(CircleShape).background(atelier.ink).border(1.dp, fg, CircleShape))
                                }
                                Column {
                                    Text("30 тем", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(activeTheme.name, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.84f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 4. ICON SHAPE LIVE TILE (renders the real active icon shape!)
                    item {
                        HubVisualLiveTile(
                            title = "форма иконок",
                            tooltipText = "Визуальный выбор формы подложки значков: Штамп, Круг, Сквиркл, Квадрат или Капля.",
                            tileStyle = activeTileStyle,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_icon_shape_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.ICON_SHAPE },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(resolveComposeIconShape(activeIconShape))
                                            .background(atelier.accent)
                                            .border(1.2.dp, fg.copy(alpha = 0.5f), resolveComposeIconShape(activeIconShape)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Star, contentDescription = activeIconShape.label, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        IconShapeOption.entries.filter { it != activeIconShape }.take(3).forEach { other ->
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(resolveComposeIconShape(other))
                                                    .background(fg.copy(alpha = 0.25f))
                                            )
                                        }
                                    }
                                }
                                Column {
                                    Text("форма иконок", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Сейчас: ${activeIconShape.label}", style = MaterialTheme.typography.labelSmall, color = atelier.accent)
                                }
                            }
                        }
                    }

                    // 5. ICON FILTER & SCALE LIVE TILE (visualizes real icon scale + color filter!)
                    item {
                        HubVisualLiveTile(
                            title = "фильтр и размер",
                            tooltipText = "Меняет перекраску значков под стиль темы (Монохром, Дуотон, Светлые) и масштаб (85–125%).",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF3E4A59),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_icon_filter_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.ICON_FILTER_SCALE },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size((34f * metro.iconScale).coerceIn(26f, 44f).dp)
                                            .clip(resolveComposeIconShape(activeIconShape))
                                            .background(
                                                when (activeIconTint) {
                                                    IconTintMode.ORIGINAL -> atelier.secondaryAccent
                                                    IconTintMode.METRO_WHITE -> Color.White
                                                    IconTintMode.MONOCHROME_INK -> Color(0xFF141518)
                                                    IconTintMode.ACCENT_DUOTONE -> atelier.accent
                                                }
                                            )
                                            .border(1.dp, fg.copy(alpha = 0.5f), resolveComposeIconShape(activeIconShape)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoFilter,
                                            contentDescription = activeIconTint.label,
                                            tint = if (activeIconTint == IconTintMode.METRO_WHITE) Color(0xFF141518) else Color.White,
                                            modifier = Modifier.size((18f * metro.iconScale).coerceIn(13f, 24f).dp)
                                        )
                                    }
                                    Text(
                                        text = "${(metro.iconScale * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = fg,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column {
                                    Text("фильтр и размер", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(activeIconTint.label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.84f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 6. WALLPAPERS LIVE TILE (renders actual LiveWallpaperCanvas preview!)
                    item {
                        HubVisualLiveTile(
                            title = "обои и подложки",
                            tooltipText = "8 встроенных живых текстур фона + быстрый переход в Фотостудию для своих обоев.",
                            tileStyle = activeTileStyle,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_wallpaper_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.WALLPAPER },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .clip(RoundedCornerShape(corner))
                                        .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(corner))
                                ) {
                                    LiveWallpaperCanvas(
                                        wallpaperStyle = profile.wallpaperStyle,
                                        customWallpaperPath = null,
                                        gpuSaverMode = true,
                                        particleConfig = particleConfig
                                    )
                                }
                                Column {
                                    Text("обои стола", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    val subtitle = if (particleConfig.preset.isLive) {
                                        "✦ ${particleConfig.preset.title} · $activeWallpaperTitle"
                                    } else activeWallpaperTitle
                                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = atelier.accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 7. TILE SURFACE STYLE & CORNERS LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "стиль и углы плиток",
                            tooltipText = "Переключает макет (Lumia / Material), покрытие (градиент, матовое стекло, чернила) и скругление углов.",
                            tileStyle = activeTileStyle,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_tile_style_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.TILE_STYLE_CORNERS },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    // Mini glass / gradient / ink preview
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(metro.tileCornerDp.coerceAtMost(12).dp))
                                            .background(fg.copy(alpha = 0.25f))
                                            .border(1.5.dp, fg, RoundedCornerShape(metro.tileCornerDp.coerceAtMost(12).dp))
                                    )
                                    Column {
                                        Text("${metro.tileCornerDp}dp", style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                                        Text(activeLayout.label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.8f), maxLines = 1)
                                    }
                                }
                                Column {
                                    Text("стиль плиток", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(activeTileStyle.label, style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 8. 5 GRIDS LIVE TILE (draws real columns x rows dot matrix!)
                    item {
                        HubVisualLiveTile(
                            title = "5 сеток",
                            tooltipText = "Выбирает число колонок и строк иконок на экране Material и внутри папок.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF465362),
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_grids_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.GRID },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                GridMiniMatrixPreview(
                                    columns = activeGrid.columns,
                                    rows = activeGrid.rows,
                                    tint = fg
                                )
                                Column {
                                    Text("сетка экрана", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(activeGrid.title, style = MaterialTheme.typography.labelSmall, color = atelier.accent, maxLines = 1)
                                }
                            }
                        }
                    }

                    // 9. ACCENT & COLOR MIXER LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "акцент и палитра",
                            tooltipText = "Открывает подбор акцента плиток, фоновых оттенков и тонкий RGB-микшер цветов.",
                            tileStyle = activeTileStyle,
                            accent = parseHexColor(profile.accentHex, atelier.accent),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_colors_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.ACCENT_MIXER },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    ThemeCatalog.accentSwatches.take(4).forEach { hex ->
                                        Box(
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(parseHexColor(hex))
                                                .border(1.dp, fg.copy(alpha = 0.65f), RoundedCornerShape(2.dp))
                                        )
                                    }
                                }
                                Column {
                                    Text("свой цвет", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Тон: ${profile.accentHex}", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }

                    // 10. GESTURES LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "жесты управления",
                            tooltipText = "Настройка свайпов, двойного тапа и щипка. Внутри: зажмите для подсказки, дважды тапните для утверждения.",
                            tileStyle = activeTileStyle,
                            accent = atelier.accent,
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_gestures_tile",
                            onClick = { activeSheetTopic = HubSheetTopic.GESTURES },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.Gesture, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(30.dp))
                                Column {
                                    Text("жесты", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = if (liveTick % 2 == 0) "Свайп · Двойной тап · Край" else "5 настраиваемых жестов",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = fg.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 11. PHOTO STUDIO LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "фотостудия",
                            tooltipText = "Редактор фото со слоями, штампом, масками, 7 фильтрами и установкой обоев.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF3E4A59),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_photo_card",
                            onClick = { onNavigate(StudioDestination.PHOTO_EDITOR) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    listOf("#EAE5DB", "#1E2024", "#A6262E", "#B86B2B", "#2B3440").forEach { hex ->
                                        Box(Modifier.size(width = 12.dp, height = 24.dp).background(parseHexColor(hex)))
                                    }
                                }
                                Column {
                                    Text("фотостудия", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("7 фильтров · Слои · Обои", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.84f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 12. LOCK SCREENS LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "экраны блокировки",
                            tooltipText = "5 стилей экрана блокировки: Печать Внутрянки, Нуар, Строка, Плеер и Сетка.",
                            tileStyle = activeTileStyle,
                            accent = atelier.secondaryAccent,
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_lock_card",
                            onClick = { onNavigate(StudioDestination.LOCK_SCREENS) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = atelier.secondaryAccent, modifier = Modifier.size(24.dp))
                                    Text("12:00", style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Light)
                                }
                                Column {
                                    Text("блокировка", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text(activeLockStyle.title, style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }

                    // 13. WIDGETS & MODULES LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "виджеты и модули",
                            tooltipText = "Конструктор живых карточек на стол, привязка системных виджетов Android и плагины.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF465362),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_widgets_card",
                            onClick = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.Extension, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("виджеты и модули", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Карточки · Система", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.84f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 14. CLOUD & CHAT LIVE TILE
                    item {
                        HubVisualLiveTile(
                            title = "облако и чат",
                            tooltipText = "Резервные копии настроек в облаке и комнаты чата по ссылке-приглашению.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF3D5A52),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_cloud_card",
                            onClick = { onNavigate(StudioDestination.CLOUD_CHAT) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.CloudSync, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("облако и чат", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Копии и комнаты", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.84f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 15. WIN COMPACT TWO-PANE SETTINGS TILE
                    item {
                        HubVisualLiveTile(
                            title = "параметры Win",
                            tooltipText = "Компактные двухпанельные настройки: панель задач, меню Пуск, ПИН-код и биометрия.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF2D89EF),
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_win_settings_tile",
                            onClick = { onNavigate(StudioDestination.WIN_SETTINGS) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = null, tint = Color(0xFF2D89EF), modifier = Modifier.size(28.dp))
                                Column {
                                    Text("параметры Win", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Две панели · ПИН · Пуск", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.78f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 16. GLOBAL THEME EDITOR (Primary & Accent DataStore) TILE
                    item {
                        HubVisualLiveTile(
                            title = "редактор цветов",
                            tooltipText = "Глобальный редактор Primary и Accent цветов лаунчера с сохранением в DataStore.",
                            tileStyle = activeTileStyle,
                            accent = atelier.primary,
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_theme_editor_tile",
                            onClick = { onNavigate(StudioDestination.THEME_EDITOR) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ColorLens, contentDescription = null, tint = fg, modifier = Modifier.size(24.dp))
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(atelier.primary).border(1.dp, fg, CircleShape))
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(atelier.accent).border(1.dp, fg, CircleShape))
                                }
                                Column {
                                    Text("редактор темы и виджетов", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Цвета · Шрифты · Иконки · Виджеты", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 17. ADVANCED ICON EDITOR TILE
                    item {
                        HubVisualLiveTile(
                            title = "редактор иконок",
                            tooltipText = "Продвинутый редактор иконок: подложки, рамки, тени, бейджи и свои картинки для каждого приложения.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF0F766E),
                            corner = corner,
                            isPrimaryAccent = false,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_icon_editor_tile",
                            onClick = { onNavigate(StudioDestination.ICON_EDITOR) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(resolveComposeIconShape(activeIconShape))
                                        .background(atelier.primary.copy(alpha = 0.22f))
                                        .border(1.5.dp, atelier.primary, resolveComposeIconShape(activeIconShape)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = atelier.primary, modifier = Modifier.size(18.dp))
                                }
                                Column {
                                    Text("редактор иконок", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Подложки · Рамки · Бейджи", style = MaterialTheme.typography.labelSmall, color = atelier.accent, maxLines = 1)
                                }
                            }
                        }
                    }

                    // 18. THEMED SYSTEM APPS SUITE TILE
                    item {
                        HubVisualLiveTile(
                            title = "системные приложения",
                            tooltipText = "Звонки, Сообщения, Проводник и Галерея, оформленные в стиле вашего лаунчера + права главного экрана.",
                            tileStyle = activeTileStyle,
                            accent = Color(0xFF1D4ED8),
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_system_apps_tile",
                            onClick = { onNavigate(StudioDestination.SYSTEM_APPS) },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("звонки и файлы", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("В стиле темы · Роль Дом", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 19. SHARE APK WITH A FRIEND CTA TILE
                    item {
                        HubVisualLiveTile(
                            title = "посоветуй другу!",
                            tooltipText = "Понравилось приложение? Посоветуй другу! 😀 Отправляет актуальный APK по e-mail или в мессенджер.",
                            tileStyle = MetroTileStyle.LUMIA_ACCENT,
                            accent = atelier.secondaryAccent,
                            corner = corner,
                            isPrimaryAccent = true,
                            showTooltipPins = showTooltipPins,
                            tag = "hub_share_apk_tile",
                            onClick = { showShareApkDialog = true },
                            onShowTooltipBanner = { t, m -> tooltipBanner = t to m },
                            modifier = Modifier.height(tileUnitHeight)
                        ) { fg ->
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = fg, modifier = Modifier.size(28.dp))
                                Column {
                                    Text("понравилось?", style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold)
                                    Text("Посоветуй другу! 😀", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.88f), maxLines = 1)
                                }
                            }
                        }
                    }

                    // 20. HARMONIC ATELIER EFFECTS QUICK TOGGLES
                    item(span = { GridItemSpan(2) }) {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(corner.coerceAtLeast(18.dp)),
                            isDark = atelier.isDark,
                            accentColor = activeAccent,
                            modifier = Modifier.fillMaxWidth().testTag("hub_harmonic_effects_tile"),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "гармоничные эффекты ателье",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = atelier.ink,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    LiquidGlassChip(
                                        label = "Тиснение",
                                        selected = metro.letterpressEnabled,
                                        onClick = { onSetLetterpressEnabled(!metro.letterpressEnabled) },
                                        isDark = atelier.isDark,
                                        accentColor = activeAccent,
                                        modifier = Modifier.weight(1f).testTag("hub_chip_letterpress")
                                    )
                                    LiquidGlassChip(
                                        label = "Боковой рельс",
                                        selected = metro.adaptiveRailEnabled,
                                        onClick = { onSetAdaptiveRailEnabled(!metro.adaptiveRailEnabled) },
                                        isDark = atelier.isDark,
                                        accentColor = activeAccent,
                                        modifier = Modifier.weight(1f).testTag("hub_chip_rail")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    LiquidGlassChip(
                                        label = "Оттенок Monet",
                                        selected = metro.monetTintEnabled,
                                        onClick = { onSetMonetTintEnabled(!metro.monetTintEnabled) },
                                        isDark = atelier.isDark,
                                        accentColor = activeAccent,
                                        modifier = Modifier.weight(1f).testTag("hub_chip_monet")
                                    )
                                    LiquidGlassChip(
                                        label = "Штампы стола",
                                        selected = metro.stampsOverlayEnabled,
                                        onClick = { onSetStampsOverlayEnabled(!metro.stampsOverlayEnabled) },
                                        isDark = atelier.isDark,
                                        accentColor = activeAccent,
                                        modifier = Modifier.weight(1f).testTag("hub_chip_stamps")
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false },
            onStatusMessage = { msg -> tooltipBanner = "Отправка APK" to msg }
        )
    }

    if (showStudioDesignPicker) {
        StudioThemePickerDialog(
            metro = metro,
            darkMode = profile.darkMode,
            onSelectStyle = onSelectStudioStyle,
            onSelectChromePalette = onSelectChromePalette,
            onToggleDarkMode = onToggleDarkMode,
            onResetToClassic = onResetStudioDesign2,
            onDismiss = { showStudioDesignPicker = false }
        )
    }

    // Active Visual Live Tile Picker Modal
    activeSheetTopic?.let { topic ->
        ModalBottomSheet(
            onDismissRequest = { activeSheetTopic = null },
            containerColor = if (atelier.isDark) Color(0xFF131924).copy(alpha = 0.95f) else Color(0xFFF3F6FA).copy(alpha = 0.97f)
        ) {
            HubTilePickerSheetContent(
                topic = topic,
                profile = profile,
                metro = metro,
                onSetIconShape = onSetIconShape,
                onSetIconTintMode = onSetIconTintMode,
                onSetIconScale = onSetIconScale,
                onSetMetroTileStyle = onSetMetroTileStyle,
                onSetTileCornerDp = onSetTileCornerDp,
                onSetDesktopLayout = onSetDesktopLayout,
                onSetWallpaperStyle = onSetWallpaperStyle,
                onSelectGrid = onSelectGrid,
                onSetAccentHex = onSetAccentHex,
                onSetCustomPaletteColors = onSetCustomPaletteColors,
                onUpdateGesture = onUpdateGesture,
                onNavigateToPhotoStudio = {
                    activeSheetTopic = null
                    onNavigate(StudioDestination.PHOTO_EDITOR)
                },
                onDismiss = { activeSheetTopic = null },
                particleConfig = particleConfig,
                hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                onSelectParticlePreset = onSelectParticlePreset,
                onPreviewParticleConfig = onPreviewParticleConfig,
                onCommitParticleConfig = onCommitParticleConfig,
                onResetParticleConfig = onResetParticleConfig,
                onClearCustomPhotoWallpaper = onClearCustomPhotoWallpaper
            )
        }
    }
}
