package com.example.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CustomWidget
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.data.model.StudioDestination
import com.example.data.model.TaskbarAlignment
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.rememberSystemReducedMotion
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface Win11TileItem {
    val key: String
    val defaultSize: MetroTileSize

    data object ClockStatus : Win11TileItem {
        override val key: String = "win11_clock"
        override val defaultSize: MetroTileSize = MetroTileSize.WIDE
    }

    data object StudioHub : Win11TileItem {
        override val key: String = "win11_hub"
        override val defaultSize: MetroTileSize = MetroTileSize.MEDIUM
    }

    data object ThemesGallery : Win11TileItem {
        override val key: String = "win11_themes"
        override val defaultSize: MetroTileSize = MetroTileSize.MEDIUM
    }

    data class FolderTile(val folder: LauncherFolder) : Win11TileItem {
        override val key: String = "folder:${folder.id}"
        override val defaultSize: MetroTileSize = MetroTileSize.MEDIUM
    }

    data class WidgetTile(val widget: CustomWidget) : Win11TileItem {
        override val key: String = "widget:${widget.id}"
        override val defaultSize: MetroTileSize = if (widget.spanCols >= 3) MetroTileSize.WIDE else MetroTileSize.MEDIUM
    }

    data class AppTile(val app: InstalledApp, val index: Int) : Win11TileItem {
        override val key: String = "app:${app.packageName}"
        override val defaultSize: MetroTileSize = when {
            index < 2 -> MetroTileSize.MEDIUM
            index == 2 -> MetroTileSize.WIDE_STRIP
            else -> MetroTileSize.SMALL
        }
    }
}

/**
 * Deterministically reorders tile keys when shifting [key] by [delta] (-1 earlier, +1 later).
 */
internal fun reorderWin11TileKeys(
    currentKeys: List<String>,
    key: String,
    delta: Int
): List<String> {
    if (delta == 0) return currentKeys
    val index = currentKeys.indexOf(key)
    if (index < 0) return currentKeys
    val target = (index + delta).coerceIn(0, currentKeys.lastIndex)
    if (target == index) return currentKeys
    return currentKeys.toMutableList().apply {
        val moved = removeAt(index)
        add(target, moved)
    }
}

/**
 * Alternative Windows 11 / WinPhone desktop launcher mode:
 * - 4-column resizable live-tile Start mosaic with optical acrylic glass (zero per-item RenderEffect blur).
 * - Folder tiles always render explicit folder names + mini real app icon grids.
 * - Edit mode or long-press exposes 48dp corner resize handles + selected-tile reorder toolbar.
 * - Anchored acrylic taskbar with Start menu overlay and live Taskbar Customizer sheet.
 */
@Composable
fun Win11PhoneWorkspace(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    installedApps: List<InstalledApp>,
    folders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (LauncherFolder) -> Unit,
    onCreateFolder: () -> Unit,
    onEditWidget: (CustomWidget) -> Unit,
    onSetTileSize: (String, MetroTileSize) -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onOpenQuickSearch: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenLockOverlay: () -> Unit,
    onSetTaskbarColorHex: (String) -> Unit,
    onSetHideTaskbarIcons: (Boolean) -> Unit,
    onSetEnableStartMenu: (Boolean) -> Unit,
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit,
    onSetTaskbarAcrylicEnabled: (Boolean) -> Unit,
    onSetTaskbarOpacity: (Float) -> Unit,
    onSetTaskbarCompact: (Boolean) -> Unit,
    onSetTaskbarShowLabels: (Boolean) -> Unit,
    onSaveWin11TileOrder: (List<String>) -> Unit = {},
    onResetWin11TileOrder: () -> Unit = {},
    onTogglePinnedRailApp: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val haptic = LocalHapticFeedback.current
    val reducedMotion = rememberSystemReducedMotion()
    val accentColor = remember(atelier.accent) {
        if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.Win11Blue else atelier.accent
    }

    var editMode by remember { mutableStateOf(false) }
    var selectedTileKey by remember { mutableStateOf<String?>(null) }
    var startMenuOpen by remember { mutableStateOf(false) }
    var showTaskbarSheet by remember { mutableStateOf(false) }
    var liveTick by remember { mutableIntStateOf(0) }

    val flipActive = metro.liveTileFlipEnabled && !profile.gpuSaverMode && !reducedMotion
    LaunchedEffect(flipActive) {
        if (!flipActive) return@LaunchedEffect
        while (true) {
            delay(5_500L)
            liveTick++
        }
    }

    BackHandler(enabled = startMenuOpen || editMode) {
        when {
            startMenuOpen -> startMenuOpen = false
            editMode -> {
                editMode = false
                selectedTileKey = null
            }
        }
    }

    val tileItems = remember(folders, customWidgets, installedApps, metro.win11TileOrder) {
        val base = buildList {
            add(Win11TileItem.ClockStatus)
            add(Win11TileItem.StudioHub)
            add(Win11TileItem.ThemesGallery)
            folders.forEach { add(Win11TileItem.FolderTile(it)) }
            customWidgets.forEach { add(Win11TileItem.WidgetTile(it)) }
            installedApps.take(18).forEachIndexed { idx, app -> add(Win11TileItem.AppTile(app, idx)) }
        }
        if (metro.win11TileOrder.isEmpty()) base
        else {
            val byKey = base.associateBy { it.key }
            val ordered = metro.win11TileOrder.mapNotNull { byKey[it] }
            val remaining = base.filterNot { it.key in metro.win11TileOrder }
            ordered + remaining
        }
    }

    val pinnedApps = remember(metro.pinnedRailPackages, metro.recentAppPackages, installedApps) {
        val preferred = (metro.pinnedRailPackages + metro.recentAppPackages).distinct()
        val mapped = preferred.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
        (mapped + installedApps).distinctBy { it.packageName }.take(4)
    }

    val tileCornerDp = metro.tileCornerDp.coerceIn(8, 22)
    val tileShape = remember(tileCornerDp) { RoundedCornerShape(tileCornerDp.dp) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Compact Mode Header: Edit Live Tiles + Folder + Taskbar Quick Tune
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editMode) "Правка живых плиток" else "Win11 · Live Tiles",
                        style = MaterialTheme.typography.titleSmall,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (editMode) "Нажмите ⤢ для смены размера плитки" else "${tileItems.size} плиток · долгое нажатие — размер",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassChip(
                        label = if (editMode) "Готово" else "Правка",
                        selected = editMode,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            editMode = !editMode
                            if (!editMode) selectedTileKey = null
                            else if (selectedTileKey == null) selectedTileKey = tileItems.firstOrNull()?.key
                        },
                        isDark = atelier.isDark,
                        accentColor = accentColor,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("win11_tile_edit_toggle")
                    )
                    Surface(
                        onClick = { showTaskbarSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = atelier.surface.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, atelier.hairline),
                        modifier = Modifier.size(48.dp).testTag("win11_open_taskbar_customizer")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Tune, contentDescription = "Настроить панель задач", tint = accentColor, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            if (editMode) {
                val allKeys = tileItems.map { it.key }
                val activeKey = selectedTileKey?.takeIf { it in allKeys } ?: allKeys.firstOrNull()
                val activeSize = activeKey?.let { key ->
                    val item = tileItems.firstOrNull { it.key == key }
                    metro.tileSizes[key] ?: item?.defaultSize ?: MetroTileSize.MEDIUM
                }
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        LiquidGlassChip(
                            label = "+ Папка",
                            selected = false,
                            onClick = onCreateFolder,
                            isDark = atelier.isDark,
                            accentColor = accentColor,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("win11_add_folder_chip")
                        )
                    }
                    if (activeKey != null && activeSize != null) {
                        item {
                            LiquidGlassChip(
                                label = "◀ Раньше",
                                selected = false,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = reorderWin11TileKeys(allKeys, activeKey, -1)
                                    if (next != allKeys) onSaveWin11TileOrder(next)
                                },
                                isDark = atelier.isDark,
                                accentColor = accentColor,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("win11_move_tile_prev")
                            )
                        }
                        item {
                            LiquidGlassChip(
                                label = "Позже ▶",
                                selected = false,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val next = reorderWin11TileKeys(allKeys, activeKey, +1)
                                    if (next != allKeys) onSaveWin11TileOrder(next)
                                },
                                isDark = atelier.isDark,
                                accentColor = accentColor,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("win11_move_tile_next")
                            )
                        }
                        item {
                            LiquidGlassChip(
                                label = "⤢ ${activeSize.cols}×${activeSize.rows}",
                                selected = true,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSetTileSize(activeKey, activeSize.nextSize())
                                },
                                isDark = atelier.isDark,
                                accentColor = accentColor,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("win11_selected_resize")
                            )
                        }
                    }
                    if (metro.win11TileOrder.isNotEmpty()) {
                        item {
                            LiquidGlassChip(
                                label = "Сброс",
                                selected = false,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onResetWin11TileOrder()
                                },
                                isDark = atelier.isDark,
                                accentColor = accentColor,
                                modifier = Modifier.heightIn(min = 48.dp).testTag("win11_reset_order_chip")
                            )
                        }
                    }
                }
            }

            // 4-Column Resizable Live Tile Mosaic
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("win11_live_tile_grid"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = tileItems,
                    key = { it.key },
                    span = { item ->
                        val size = metro.tileSizes[item.key] ?: item.defaultSize
                        GridItemSpan(size.cols.coerceIn(1, 4))
                    }
                ) { item ->
                    val tileSize = metro.tileSizes[item.key] ?: item.defaultSize
                    val tileHeight: Dp = when (tileSize) {
                        MetroTileSize.SMALL -> 86.dp
                        MetroTileSize.WIDE_STRIP -> 86.dp
                        MetroTileSize.MEDIUM -> 148.dp
                        MetroTileSize.WIDE -> 142.dp
                        MetroTileSize.LARGE -> 236.dp
                    }
                    val phaseAlt = flipActive && ((liveTick + item.key.hashCode()) % 2 == 0)

                    Win11ResizableTileShell(
                        tileKey = item.key,
                        tileSize = tileSize,
                        tileHeight = tileHeight,
                        shape = tileShape,
                        editMode = editMode,
                        selected = editMode && selectedTileKey == item.key,
                        accentColor = accentColor,
                        highlighted = item is Win11TileItem.ClockStatus || item is Win11TileItem.StudioHub,
                        onPrimaryClick = {
                            if (editMode) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (selectedTileKey == item.key) {
                                    onSetTileSize(item.key, tileSize.nextSize())
                                } else {
                                    selectedTileKey = item.key
                                }
                            } else {
                                when (item) {
                                    Win11TileItem.ClockStatus -> onOpenQuickSettings()
                                    Win11TileItem.StudioHub -> onNavigate(StudioDestination.HUB)
                                    Win11TileItem.ThemesGallery -> onNavigate(StudioDestination.THEMES)
                                    is Win11TileItem.FolderTile -> onOpenFolder(item.folder)
                                    is Win11TileItem.WidgetTile -> onEditWidget(item.widget)
                                    is Win11TileItem.AppTile -> onLaunchApp(item.app.packageName)
                                }
                            }
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (!editMode) {
                                editMode = true
                                selectedTileKey = item.key
                            } else {
                                selectedTileKey = item.key
                                onSetTileSize(item.key, tileSize.nextSize())
                            }
                        },
                        onCycleSize = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTileKey = item.key
                            onSetTileSize(item.key, tileSize.nextSize())
                        }
                    ) {
                        when (item) {
                            Win11TileItem.ClockStatus -> ClockStatusTileBody(
                                tileSize = tileSize,
                                themeName = ThemeCatalog.byId(profile.activeThemeId).name,
                                appCount = installedApps.size,
                                folderCount = folders.size,
                                showAlt = phaseAlt,
                                accentColor = accentColor
                            )
                            Win11TileItem.StudioHub -> ActionLiveTileBody(
                                icon = Icons.Default.AutoAwesome,
                                title = "Студия",
                                subtitle = if (phaseAlt) "Темы, сетки, жесты" else "Хаб настройки",
                                tileSize = tileSize,
                                accentColor = accentColor
                            )
                            Win11TileItem.ThemesGallery -> ActionLiveTileBody(
                                icon = Icons.Default.Palette,
                                title = "Темы",
                                subtitle = if (phaseAlt) "Win11 Acrylic" else "${ThemeCatalog.themes.size} палитр",
                                tileSize = tileSize,
                                accentColor = LiquidGlassDefaults.Win11Cyan
                            )
                            is Win11TileItem.FolderTile -> FolderLiveTileBody(
                                folder = item.folder,
                                allApps = installedApps,
                                tileSize = tileSize,
                                isLocked = item.folder.id in metro.lockedFolderIds,
                                fallbackAccent = accentColor
                            )
                            is Win11TileItem.WidgetTile -> WidgetLiveTileBody(
                                widget = item.widget,
                                tileSize = tileSize,
                                fallbackAccent = accentColor
                            )
                            is Win11TileItem.AppTile -> AppLiveTileBody(
                                app = item.app,
                                tileSize = tileSize,
                                launchCount = metro.appLaunchCounts[item.app.packageName] ?: 0,
                                showAlt = phaseAlt && tileSize != MetroTileSize.SMALL,
                                accentColor = accentColor
                            )
                        }
                    }
                }
            }

            // Bottom Windows 11 Acrylic Taskbar
            Win11AcrylicTaskbar(
                metro = metro,
                pinnedApps = pinnedApps,
                startMenuOpen = startMenuOpen,
                accentColor = accentColor,
                onStartClick = {
                    if (metro.enableStartMenu) startMenuOpen = !startMenuOpen
                    else onNavigate(StudioDestination.WIN_SETTINGS)
                },
                onOpenSearch = onOpenQuickSearch,
                onOpenHub = { onNavigate(StudioDestination.HUB) },
                onOpenSettings = { onNavigate(StudioDestination.WIN_SETTINGS) },
                onLaunchApp = onLaunchApp,
                onOpenQuickSettings = onOpenQuickSettings,
                onOpenCustomizer = { showTaskbarSheet = true }
            )
        }

        // Start Menu Acrylic Overlay above Taskbar
        AnimatedVisibility(
            visible = startMenuOpen,
            enter = if (metro.motionEffectEnabled && !reducedMotion) {
                fadeIn(tween(180)) + slideInVertically(tween(220)) { it / 5 }
            } else fadeIn(tween(1)),
            exit = if (metro.motionEffectEnabled && !reducedMotion) {
                fadeOut(tween(140)) + slideOutVertically(tween(160)) { it / 6 }
            } else fadeOut(tween(1)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (metro.taskbarCompact) 72.dp else 82.dp)
        ) {
            Win11StartMenuOverlay(
                profile = profile,
                installedApps = installedApps,
                recentPackages = metro.recentAppPackages,
                accentColor = accentColor,
                onDismiss = { startMenuOpen = false },
                onLaunchApp = onLaunchApp,
                onOpenVoice = onOpenVoice,
                onOpenSettings = { onNavigate(StudioDestination.WIN_SETTINGS) },
                onOpenTaskbarCustomizer = { showTaskbarSheet = true },
                onOpenLockScreen = onOpenLockOverlay
            )
        }
    }

    if (showTaskbarSheet) {
        Win11TaskbarCustomizerSheet(
            metro = metro,
            installedApps = installedApps,
            accentColor = accentColor,
            onDismiss = { showTaskbarSheet = false },
            onSetTaskbarColorHex = onSetTaskbarColorHex,
            onSetHideTaskbarIcons = onSetHideTaskbarIcons,
            onSetEnableStartMenu = onSetEnableStartMenu,
            onSetTaskbarAlignment = onSetTaskbarAlignment,
            onSetTaskbarAcrylicEnabled = onSetTaskbarAcrylicEnabled,
            onSetTaskbarOpacity = onSetTaskbarOpacity,
            onSetTaskbarCompact = onSetTaskbarCompact,
            onSetTaskbarShowLabels = onSetTaskbarShowLabels,
            onTogglePinnedRailApp = onTogglePinnedRailApp
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Win11ResizableTileShell(
    tileKey: String,
    tileSize: MetroTileSize,
    tileHeight: Dp,
    shape: RoundedCornerShape,
    editMode: Boolean,
    selected: Boolean,
    accentColor: Color,
    highlighted: Boolean,
    onPrimaryClick: () -> Unit,
    onLongPress: () -> Unit,
    onCycleSize: () -> Unit,
    content: @Composable () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(tileHeight)
            .testTag("win11_tile_$tileKey")
    ) {
        LiquidGlassSurface(
            tier = if (highlighted || selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
            shape = shape,
            isDark = atelier.isDark,
            accentColor = accentColor,
            highlighted = highlighted || selected || editMode,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .combinedClickable(
                    onClick = onPrimaryClick,
                    onLongClick = onLongPress
                ),
            contentPadding = PaddingValues(if (tileSize == MetroTileSize.SMALL) 8.dp else 12.dp)
        ) {
            content()
        }

        if (editMode) {
            Surface(
                onClick = onCycleSize,
                shape = RoundedCornerShape(14.dp),
                color = accentColor,
                contentColor = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(48.dp)
                    .padding(4.dp)
                    .testTag("win11_resize_$tileKey")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Изменить размер (${tileSize.label})",
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "${tileSize.cols}×${tileSize.rows}",
                            fontSize = 8.sp,
                            lineHeight = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Win11LiveFlipFace(
    showBack: Boolean,
    frontContent: @Composable () -> Unit,
    backContent: @Composable () -> Unit
) {
    val reducedMotion = rememberSystemReducedMotion()
    val rotation by animateFloatAsState(
        targetValue = if (showBack) 180f else 0f,
        animationSpec = if (reducedMotion) tween(1) else tween(durationMillis = 480),
        label = "win11LiveTileFlip"
    )
    val showingBack = rotation >= 90f
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationX = if (showingBack) rotation - 180f else rotation
                cameraDistance = 12f * density
            }
    ) {
        if (showingBack) backContent() else frontContent()
    }
}

@Composable
private fun ClockStatusTileBody(
    tileSize: MetroTileSize,
    themeName: String,
    appCount: Int,
    folderCount: Int,
    showAlt: Boolean,
    accentColor: Color
) {
    val atelier = LocalAtelierColors.current
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeText = remember(nowMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis)) }
    val dateText = remember(nowMillis) { SimpleDateFormat("EEEE, d MMM", Locale.forLanguageTag("ru")).format(Date(nowMillis)) }

    Win11LiveFlipFace(
        showBack = showAlt && tileSize != MetroTileSize.SMALL,
        backContent = {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    Text("Сводка стола", style = MaterialTheme.typography.labelLarge, color = atelier.ink, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Text(
                    text = if (tileSize == MetroTileSize.WIDE_STRIP) "$appCount прил. · $folderCount пап."
                    else "$appCount приложений\n$folderCount папок\n$themeName",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.84f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        frontContent = {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = timeText,
                    style = if (tileSize == MetroTileSize.SMALL) MaterialTheme.typography.titleMedium else MaterialTheme.typography.headlineLarge,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                if (tileSize != MetroTileSize.SMALL) {
                    Column {
                        Text(
                            text = dateText,
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = themeName,
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun ActionLiveTileBody(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tileSize: MetroTileSize,
    accentColor: Color
) {
    val atelier = LocalAtelierColors.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = if (tileSize == MetroTileSize.SMALL) Arrangement.Center else Arrangement.SpaceBetween,
        horizontalAlignment = if (tileSize == MetroTileSize.SMALL) Alignment.CenterHorizontally else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .size(if (tileSize == MetroTileSize.SMALL) 32.dp else 40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(if (tileSize == MetroTileSize.SMALL) 18.dp else 22.dp))
        }
        Column(horizontalAlignment = if (tileSize == MetroTileSize.SMALL) Alignment.CenterHorizontally else Alignment.Start) {
            Text(
                text = title,
                style = if (tileSize == MetroTileSize.SMALL) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleSmall,
                color = atelier.ink,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (tileSize != MetroTileSize.SMALL) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.70f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Folder tile explicitly shows the folder name + count badge + mini grid of real app icons.
 */
@Composable
private fun FolderLiveTileBody(
    folder: LauncherFolder,
    allApps: List<InstalledApp>,
    tileSize: MetroTileSize,
    isLocked: Boolean,
    fallbackAccent: Color
) {
    val atelier = LocalAtelierColors.current
    val folderColor = remember(folder.colorHex, fallbackAccent) { parseHexColor(folder.colorHex, fallbackAccent) }
    val appsInside = remember(folder, allApps) {
        val pkgs = folder.appPackageNames()
        pkgs.mapNotNull { pkg -> allApps.firstOrNull { it.packageName == pkg } }
    }
    val previewCount = when (tileSize) {
        MetroTileSize.SMALL -> 1
        MetroTileSize.WIDE_STRIP -> 3
        MetroTileSize.MEDIUM -> 4
        MetroTileSize.WIDE -> 6
        MetroTileSize.LARGE -> 9
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.Folder,
                    contentDescription = null,
                    tint = folderColor,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = folder.name,
                    style = if (tileSize == MetroTileSize.SMALL) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (tileSize != MetroTileSize.SMALL) {
                Surface(shape = CircleShape, color = folderColor.copy(alpha = 0.20f)) {
                    Text(
                        text = "${folder.packageNames.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = folderColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        val shown = appsInside.take(previewCount)
        if (shown.isEmpty()) {
            Text(
                text = "Пустая папка",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.58f),
                maxLines = 1
            )
        } else {
            val perRow = when (tileSize) {
                MetroTileSize.SMALL -> 1
                MetroTileSize.WIDE_STRIP -> 3
                MetroTileSize.MEDIUM -> 2
                MetroTileSize.WIDE -> 3
                MetroTileSize.LARGE -> 3
            }
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                shown.chunked(perRow).forEach { rowApps ->
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        rowApps.forEach { app ->
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                            }
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(if (tileSize == MetroTileSize.WIDE_STRIP) 24.dp else if (tileSize == MetroTileSize.LARGE) 34.dp else 28.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(folderColor.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = app.label.take(1).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.ink,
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

@Composable
private fun WidgetLiveTileBody(
    widget: CustomWidget,
    tileSize: MetroTileSize,
    fallbackAccent: Color
) {
    val atelier = LocalAtelierColors.current
    val wAccent = remember(widget.accentHex, fallbackAccent) { parseHexColor(widget.accentHex, fallbackAccent) }
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Default.Widgets, contentDescription = null, tint = wAccent, modifier = Modifier.size(16.dp))
            Text(
                text = widget.title,
                style = MaterialTheme.typography.titleSmall,
                color = atelier.ink,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (tileSize != MetroTileSize.SMALL) {
            Text(
                text = widget.bodyText,
                style = MaterialTheme.typography.bodySmall,
                color = atelier.ink.copy(alpha = 0.78f),
                maxLines = if (tileSize == MetroTileSize.LARGE) 5 else 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AppLiveTileBody(
    app: InstalledApp,
    tileSize: MetroTileSize,
    launchCount: Int,
    showAlt: Boolean,
    accentColor: Color
) {
    val atelier = LocalAtelierColors.current
    val bmp = remember(app.packageName) {
        runCatching { app.icon?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
    }

    Win11LiveFlipFace(
        showBack = showAlt && launchCount > 0,
        backContent = {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "$launchCount×",
                    style = MaterialTheme.typography.headlineSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = atelier.ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        frontContent = {
            when (tileSize) {
                MetroTileSize.WIDE_STRIP -> Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (bmp != null) {
                        Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                    } else {
                        Icon(Icons.Default.Apps, contentDescription = app.label, tint = accentColor, modifier = Modifier.size(30.dp))
                    }
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.titleSmall,
                        color = atelier.ink,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                MetroTileSize.SMALL -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (bmp != null) {
                        Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                    } else {
                        Icon(Icons.Default.Apps, contentDescription = app.label, tint = accentColor, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
                else -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = app.label,
                            modifier = Modifier.size(if (tileSize == MetroTileSize.LARGE) 54.dp else 42.dp).clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Icon(Icons.Default.Apps, contentDescription = app.label, tint = accentColor, modifier = Modifier.size(38.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = atelier.ink,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (launchCount > 0) {
                            Text(
                                text = "$launchCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    )
}
