package com.example.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.R
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CustomWidget
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.SavedPalettePreset
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.service.VnutryankaNotificationListener
import com.example.system.ActiveMediaState
import com.example.system.MediaSessionBridge
import com.example.system.SystemIntegrationHelper
import com.example.ui.common.ShareApkDialog
import com.example.ui.studio.MetroButtonTooltipBox
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class DesktopSystemItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

@Composable
fun WinDesktopWorkspace(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean = false,
    gridColumns: Int,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    iconScale: Float,
    installedApps: List<InstalledApp>,
    rootFolders: List<LauncherFolder>,
    allFolders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    folderStackIds: MutableList<String>,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (LauncherFolder) -> Unit,
    onPeekFolder: (LauncherFolder) -> Unit = {},
    onCreateFolder: () -> Unit,
    onCreateNestedFolder: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onOpenSystemApp: (SystemAppTab) -> Unit = {},
    onAddQuickWidget: () -> Unit = {},
    onEditWidget: (CustomWidget) -> Unit = {},
    onApplySavedPalette: (SavedPalettePreset) -> Unit = {},
    onSavePalettePreset: () -> Unit = {},
    onSwitchToGoogleSignIn: () -> Unit = {},
    onOpenVoice: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenQuickSearch: () -> Unit = {},
    onOpenLockOverlay: () -> Unit = { onNavigate(StudioDestination.LOCK_SCREENS) },
    onRemoveBoundAppWidget: (Int) -> Unit = {},
    onToggleFolderVault: (String, Boolean) -> Unit = { _, _ -> },
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val mediaState by MediaSessionBridge.mediaState.collectAsStateWithLifecycle()
    val commEvents by VnutryankaNotificationListener.commEvents.collectAsStateWithLifecycle()
    val listenerConnected by VnutryankaNotificationListener.isConnected.collectAsStateWithLifecycle()
    var showStartMenu by remember { mutableStateOf(false) }
    var showCalendarFlyout by remember { mutableStateOf(false) }
    var showNotificationCenter by remember { mutableStateOf(false) }
    var showShareApkDialog by remember { mutableStateOf(false) }
    var showWeatherDetails by remember { mutableStateOf(false) }
    var startQuery by remember { mutableStateOf("") }

    BackHandler(enabled = showStartMenu || showCalendarFlyout || showNotificationCenter || showShareApkDialog) {
        when {
            showShareApkDialog -> showShareApkDialog = false
            showNotificationCenter -> showNotificationCenter = false
            showCalendarFlyout -> showCalendarFlyout = false
            showStartMenu -> showStartMenu = false
        }
    }

    val motionEnabled = metro.motionEffectEnabled && !profile.gpuSaverMode
    val taskbarColor = remember(metro.taskbarColorHex, atelier.surface) {
        if (metro.taskbarColorHex.isNotBlank()) parseHexColor(metro.taskbarColorHex, atelier.surface)
        else atelier.surface.copy(alpha = 0.94f)
    }
    val taskbarInk = if (taskbarColor.luminance() < 0.45f) Color.White else atelier.ink

    Box(modifier = modifier.fillMaxSize().testTag("win_desktop_workspace")) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Desktop Canvas
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val systemShortcuts = remember(atelier.primary, atelier.accent, atelier.secondaryAccent, customWidgets.size) {
                    listOf(
                        DesktopSystemItem("dialer", "Звонки", Icons.Default.Call, atelier.primary) {
                            onOpenSystemApp(SystemAppTab.DIALER)
                        },
                        DesktopSystemItem("messages", "Сообщения", Icons.AutoMirrored.Filled.Message, atelier.accent) {
                            onOpenSystemApp(SystemAppTab.MESSAGES)
                        },
                        DesktopSystemItem("explorer", "Проводник", Icons.Default.Folder, Color(0xFFD97706)) {
                            onOpenSystemApp(SystemAppTab.EXPLORER)
                        },
                        DesktopSystemItem("gallery", "Галерея", Icons.Default.PhotoLibrary, Color(0xFF0F766E)) {
                            onOpenSystemApp(SystemAppTab.GALLERY)
                        },
                        DesktopSystemItem("settings", "Параметры", Icons.Default.Settings, Color(0xFF5D6B7E)) {
                            onNavigate(StudioDestination.WIN_SETTINGS)
                        },
                        DesktopSystemItem("theme_colors", "Цвета", Icons.Default.ColorLens, atelier.primary) {
                            onNavigate(StudioDestination.THEME_EDITOR)
                        },
                        DesktopSystemItem("icon_pack", "Иконки", Icons.Default.Star, Color(0xFF2563EB)) {
                            onNavigate(StudioDestination.ICON_EDITOR)
                        },
                        DesktopSystemItem("wallpapers", "Обои", Icons.Default.Wallpaper, Color(0xFF2B6CB0)) {
                            onNavigate(StudioDestination.PHOTO_EDITOR)
                        },
                        DesktopSystemItem("widgets", "Виджеты", Icons.Default.Extension, Color(0xFF0F766E)) {
                            onNavigate(StudioDestination.WIDGETS_EXTENSIONS)
                        },
                        DesktopSystemItem("pc", "Облако", Icons.Default.Computer, Color(0xFF2D89EF)) {
                            onNavigate(StudioDestination.CLOUD_CHAT)
                        },
                        DesktopSystemItem("share_apk", "Другу APK", Icons.Default.Share, atelier.secondaryAccent) {
                            showShareApkDialog = true
                        },
                        DesktopSystemItem("new_folder", "+ Папка", Icons.Default.CreateNewFolder, Color(0xFFEAB308)) {
                            onCreateFolder()
                        }
                    )
                }

                val cols = gridColumns.coerceIn(3, 5)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Weather / Studio Hero Card (Liquid Glass Elevated)
                    if (!profile.minimalMode) {
                        item {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.ELEVATED,
                                shape = RoundedCornerShape(20.dp),
                                isDark = true,
                                accentColor = atelier.accent,
                                highlighted = showWeatherDetails,
                                onClick = { showWeatherDetails = !showWeatherDetails },
                                modifier = Modifier.fillMaxWidth().testTag("win_weather_card")
                            ) {
                                Box(modifier = Modifier.fillMaxWidth().height(114.dp)) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_vnutryanka_spotlight),
                                        contentDescription = null,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        alpha = 0.34f
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(16.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(
                                                text = if (showWeatherDetails) "Мастерская · +18°C Ясно" else "Нажмите для погоды и статуса",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (showWeatherDetails) {
                                                    "GPU-эко: ${if (profile.gpuSaverMode) "вкл" else "выкл"} · Сетка ${cols}× · Тема ${ThemeCatalog.byId(profile.activeThemeId).name}"
                                                } else {
                                                    "Рабочий стол V.nutryanka.oS · WinPhone Desktop"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.78f),
                                                maxLines = 2
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.WbSunny,
                                            contentDescription = null,
                                            tint = Color(0xFFF6C453),
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            WorkshopWidgetSyncBar(
                                isLocalPreview = isLocalPreview,
                                widgetCount = customWidgets.size,
                                cornerDp = 16,
                                onAddQuickWidget = onAddQuickWidget,
                                onOpenWidgetsStudio = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) },
                                onSwitchToGoogleSignIn = onSwitchToGoogleSignIn
                            )
                        }

                        item {
                            PaletteOfTheDayCard(
                                presets = metro.savedPalettePresets,
                                cornerDp = 16,
                                monetBadgeText = if (metro.monetTintEnabled) "Monet" else null,
                                onApplyPreset = onApplySavedPalette,
                                onSaveCurrentAsPreset = onSavePalettePreset,
                                onOpenThemeEditor = { onNavigate(StudioDestination.THEME_EDITOR) }
                            )
                        }

                        if (customWidgets.isNotEmpty()) {
                            item {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(customWidgets, key = { it.id }) { widget ->
                                        val wAccent = parseHexColor(widget.accentHex, atelier.accent)
                                        LiquidGlassSurface(
                                            tier = LiquidGlassTier.CARD,
                                            shape = RoundedCornerShape(16.dp),
                                            accentColor = wAccent,
                                            highlighted = true,
                                            onClick = { onEditWidget(widget) },
                                            modifier = Modifier.width(210.dp),
                                            contentPadding = PaddingValues(12.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(widget.title, style = MaterialTheme.typography.titleSmall, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Text(widgetTypeShortRu(widget.widgetType), style = MaterialTheme.typography.labelSmall, color = wAccent)
                                                }
                                                Text(widget.bodyText, style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (metro.boundAppWidgetIds.isNotEmpty()) {
                            items(metro.boundAppWidgetIds.size) { wIdx ->
                                val widgetId = metro.boundAppWidgetIds[wIdx]
                                EmbeddedSystemAppWidgetCard(
                                    appWidgetId = widgetId,
                                    cornerDp = 14,
                                    widgetHeight = 140.dp,
                                    onRemove = { onRemoveBoundAppWidget(widgetId) }
                                )
                            }
                        }
                    }

                    // Desktop Folders Row / Grid (looks like real desktop folders!)
                    if (rootFolders.isNotEmpty()) {
                        val folderRows = rootFolders.chunked(cols)
                        items(folderRows.size) { rowIndex ->
                            val rowFolders = folderRows[rowIndex]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowFolders.forEach { folder ->
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        WinDesktopFolderIcon(
                                            folder = folder,
                                            installedApps = installedApps,
                                            minimalMode = profile.minimalMode,
                                            isVaultLocked = folder.id in metro.lockedFolderIds,
                                            onClick = { onOpenFolder(folder) },
                                            onLongClick = { onPeekFolder(folder) }
                                        )
                                    }
                                }
                                repeat(cols - rowFolders.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // System Desktop Shortcuts
                    val sysRows = systemShortcuts.chunked(cols)
                    items(sysRows.size) { rowIndex ->
                        val rowItems = sysRows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { item ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    WinDesktopSystemShortcut(
                                        item = item,
                                        iconShape = iconShape,
                                        iconScale = iconScale,
                                        minimalMode = profile.minimalMode
                                    )
                                }
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // Search Pill (Liquid Glass Elevated)
                    if (!profile.minimalMode) {
                        item {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.ELEVATED,
                                shape = CircleShape,
                                accentColor = atelier.accent,
                                onClick = onOpenQuickSearch,
                                modifier = Modifier.fillMaxWidth().testTag("win_desktop_search_pill"),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(atelier.accent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("V", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }
                                        Text(
                                            "Поиск приложений, папок и команд...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = atelier.ink.copy(alpha = 0.72f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Search, contentDescription = "Поиск", tint = atelier.ink, modifier = Modifier.size(20.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable { onOpenVoice() },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Default.Mic,
                                                contentDescription = "Голосовое управление",
                                                tint = atelier.accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Installed Desktop Apps Grid
                    val appRows = installedApps.take(cols * 3).chunked(cols)
                    items(appRows.size) { rowIdx ->
                        val rowApps = appRows[rowIdx]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowApps.forEach { app ->
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    LauncherAppTile(
                                        app = app,
                                        iconShape = iconShape,
                                        iconTintMode = iconTintMode,
                                        iconScale = iconScale,
                                        minimalMode = profile.minimalMode,
                                        backingStyle = IconBackingStyle.fromRaw(metro.iconBackingStyle),
                                        borderDp = metro.iconBorderDp,
                                        borderHex = metro.iconBorderHex,
                                        paddingDp = metro.iconPaddingDp,
                                        shadowEnabled = metro.iconShadowEnabled,
                                        override = metro.iconOverrides[app.packageName],
                                        onClick = { onLaunchApp(app.packageName) }
                                    )
                                }
                            }
                            repeat(cols - rowApps.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }

                    // CTA Banner for sharing APK with a friend
                    item {
                        Surface(
                            onClick = { showShareApkDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.dp, atelier.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(lumiaGradientBrush(atelier.accent))
                                .testTag("win_share_friend_cta")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            "Понравилось приложение? Посоветуй другу! 😀",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Отправить актуальный APK на e-mail или в мессенджер",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                            }
                        }
                    }

                    item { Spacer(Modifier.height(10.dp)) }
                }

                // Dim backdrop when Start Menu, Calendar or Notification Center Flyout is open
                if (showStartMenu || showCalendarFlyout || showNotificationCenter) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable {
                                showStartMenu = false
                                showCalendarFlyout = false
                                showNotificationCenter = false
                            }
                    )
                }

                // Start Menu Overlay (matching Screenshot 4)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showStartMenu,
                    enter = if (motionEnabled) slideInVertically { it / 3 } + fadeIn(tween(180)) else fadeIn(tween(1)),
                    exit = if (motionEnabled) slideOutVertically { it / 3 } + fadeOut(tween(150)) else fadeOut(tween(1)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, end = 10.dp, bottom = 8.dp)
                ) {
                    WinStartMenuOverlay(
                        profile = profile,
                        installedApps = installedApps,
                        recentAppPackages = metro.recentAppPackages,
                        iconShape = iconShape,
                        iconTintMode = iconTintMode,
                        iconOverrides = metro.iconOverrides,
                        backingStyle = IconBackingStyle.fromRaw(metro.iconBackingStyle),
                        borderDp = metro.iconBorderDp,
                        borderHex = metro.iconBorderHex,
                        paddingDp = metro.iconPaddingDp,
                        shadowEnabled = metro.iconShadowEnabled,
                        query = startQuery,
                        onQueryChange = { startQuery = it },
                        onLaunchApp = { pkg ->
                            showStartMenu = false
                            onLaunchApp(pkg)
                        },
                        onOpenVoice = {
                            showStartMenu = false
                            onOpenVoice()
                        },
                        onOpenSettings = {
                            showStartMenu = false
                            onNavigate(StudioDestination.WIN_SETTINGS)
                        },
                        onOpenHub = {
                            showStartMenu = false
                            onNavigate(StudioDestination.HUB)
                        },
                        onOpenLockScreen = {
                            showStartMenu = false
                            onOpenLockOverlay()
                        },
                        onOpenShareApk = {
                            showStartMenu = false
                            showShareApkDialog = true
                        }
                    )
                }

                // Floating Calendar Flyout (matching Screenshot 2)
                androidx.compose.animation.AnimatedVisibility(
                    visible = showCalendarFlyout,
                    enter = if (motionEnabled) slideInVertically { it / 3 } + fadeIn(tween(180)) else fadeIn(tween(1)),
                    exit = if (motionEnabled) slideOutVertically { it / 3 } + fadeOut(tween(150)) else fadeOut(tween(1)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 8.dp)
                ) {
                    WinCalendarFlyout(
                        onDismiss = { showCalendarFlyout = false }
                    )
                }

                // Win 12 Glass Notification Center Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = showNotificationCenter,
                    enter = if (motionEnabled) slideInVertically { it / 3 } + fadeIn(tween(180)) else fadeIn(tween(1)),
                    exit = if (motionEnabled) slideOutVertically { it / 3 } + fadeOut(tween(150)) else fadeOut(tween(1)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    WinNotificationCenterFlyout(
                        events = commEvents,
                        mediaState = mediaState,
                        listenerConnected = listenerConnected,
                        onClearAll = { VnutryankaNotificationListener.clearCommEvents() },
                        onOpenListenerSettings = { SystemIntegrationHelper.openNotificationListenerSettings(context) },
                        onOpenDialer = { onOpenSystemApp(SystemAppTab.DIALER) },
                        onOpenMessages = { onOpenSystemApp(SystemAppTab.MESSAGES) },
                        onOpenSystemSettings = { onNavigate(StudioDestination.WIN_SETTINGS) },
                        onDismiss = { showNotificationCenter = false }
                    )
                }
            }

            // Bottom Taskbar (matching Screenshots 2, 3, 4, 5)
            WinTaskbarBar(
                taskbarColor = taskbarColor,
                taskbarInk = taskbarInk,
                accentColor = atelier.accent,
                hideTaskbarIcons = metro.hideTaskbarIcons,
                enableStartMenu = metro.enableStartMenu,
                startOpen = showStartMenu,
                calendarOpen = showCalendarFlyout,
                notificationsOpen = showNotificationCenter,
                unreadCount = commEvents.size,
                installedApps = installedApps,
                mediaState = mediaState,
                onStartClick = {
                    showCalendarFlyout = false
                    showNotificationCenter = false
                    if (metro.enableStartMenu) {
                        showStartMenu = !showStartMenu
                    } else {
                        onNavigate(StudioDestination.WIN_SETTINGS)
                    }
                },
                onOpenQuickSearch = onOpenQuickSearch,
                onLaunchApp = onLaunchApp,
                onOpenSettings = { onNavigate(StudioDestination.WIN_SETTINGS) },
                onOpenHub = { onNavigate(StudioDestination.HUB) },
                onOpenShare = { showShareApkDialog = true },
                onOpenNotificationSettings = {
                    SystemIntegrationHelper.openNotificationListenerSettings(context)
                },
                onToggleCalendar = {
                    showStartMenu = false
                    showNotificationCenter = false
                    showCalendarFlyout = !showCalendarFlyout
                },
                onToggleNotifications = {
                    showStartMenu = false
                    showCalendarFlyout = false
                    showNotificationCenter = !showNotificationCenter
                },
                onOpenQuickPanel = onOpenQuickSettings
            )
        }
    }

    // Translucent Floating Folder Window (matching Screenshot 3)
    val activeFolder = folderStackIds.lastOrNull()?.let { id -> allFolders.firstOrNull { it.id == id } }
    if (activeFolder != null) {
        val childFolders = allFolders.filter { it.id in activeFolder.childFolderIds() }
        val folderApps = installedApps.filter { it.packageName in activeFolder.appPackageNames() }
        val isVaultLocked = activeFolder.id in metro.lockedFolderIds
        WinFloatingFolderWindow(
            folder = activeFolder,
            canGoUp = folderStackIds.size > 1,
            isVaultLocked = isVaultLocked,
            childFolders = childFolders,
            folderApps = folderApps,
            iconShape = iconShape,
            iconTintMode = iconTintMode,
            onGoUp = { if (folderStackIds.size > 1) folderStackIds.removeAt(folderStackIds.lastIndex) },
            onToggleVault = { lock -> onToggleFolderVault(activeFolder.id, lock) },
            onOpenChildFolder = { child -> folderStackIds.add(child.id) },
            onCreateNestedFolder = { onCreateNestedFolder(activeFolder.id) },
            onDeleteFolder = {
                onDeleteFolder(activeFolder.id)
                folderStackIds.remove(activeFolder.id)
            },
            onLaunchApp = { pkg ->
                folderStackIds.clear()
                onLaunchApp(pkg)
            },
            onDismiss = { folderStackIds.clear() }
        )
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false },
            onStatusMessage = onStatusMessage
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WinDesktopFolderIcon(
    folder: LauncherFolder,
    installedApps: List<InstalledApp>,
    minimalMode: Boolean,
    isVaultLocked: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val folderColor = parseHexColor(folder.colorHex, Color(0xFFEAB308))
    val previewApps = remember(folder.packageNames, installedApps) {
        installedApps.filter { it.packageName in folder.appPackageNames() }.take(4)
    }

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp)
            .testTag("win_folder_icon_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(56.dp)) {
            // Classic folder top tab
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 2.dp, top = 4.dp)
                    .size(width = 24.dp, height = 10.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 5.dp))
                    .background(folderColor.copy(alpha = 0.85f))
            )
            // Main folder body with 2x2 mini app badge preview
            Surface(
                shape = RoundedCornerShape(topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 8.dp, topStart = 3.dp),
                color = folderColor,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(6.dp), contentAlignment = Alignment.Center) {
                    if (previewApps.isEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = folder.name,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            previewApps.take(3).forEach { app ->
                                val bmp = remember(app.packageName) {
                                    runCatching { app.icon?.toBitmap(48, 48)?.asImageBitmap() }.getOrNull()
                                }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp).clip(RoundedCornerShape(3.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.8f))
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (isVaultLocked) {
                Surface(
                    shape = CircleShape,
                    color = atelier.primary,
                    modifier = Modifier.align(Alignment.TopEnd).size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lock, contentDescription = "Сейф", tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                }
            }
        }
        if (!minimalMode) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WinDesktopSystemShortcut(
    item: DesktopSystemItem,
    iconShape: IconShapeOption,
    iconScale: Float,
    minimalMode: Boolean
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = item.onClick)
            .padding(4.dp)
            .testTag("win_sys_${item.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = shape,
            color = item.tint.copy(alpha = 0.16f),
            border = BorderStroke(1.2.dp, item.tint.copy(alpha = 0.72f)),
            modifier = Modifier.size((52f * iconScale).coerceIn(42f, 64f).dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = item.tint,
                    modifier = Modifier.size((26f * iconScale).coerceIn(20f, 32f).dp)
                )
            }
        }
        if (!minimalMode) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.label,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WinFloatingFolderWindow(
    folder: LauncherFolder,
    canGoUp: Boolean,
    isVaultLocked: Boolean,
    childFolders: List<LauncherFolder>,
    folderApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    onGoUp: () -> Unit,
    onToggleVault: (Boolean) -> Unit,
    onOpenChildFolder: (LauncherFolder) -> Unit,
    onCreateNestedFolder: () -> Unit,
    onDeleteFolder: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val folderColor = parseHexColor(folder.colorHex, Color(0xFFEAB308))
    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(22.dp),
            isDark = true,
            accentColor = folderColor,
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .testTag("win_floating_folder_dialog"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Header matching Screenshot 3 ("Folder Icon + Folder Name + Actions + Close X")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (canGoUp) {
                            IconButton(onClick = onGoUp, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Icon(
                            imageVector = if (isVaultLocked) Icons.Default.Lock else Icons.Default.Folder,
                            contentDescription = null,
                            tint = folderColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = folder.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onToggleVault(!isVaultLocked) },
                            modifier = Modifier.size(34.dp).testTag("win_folder_vault_toggle")
                        ) {
                            Icon(
                                imageVector = if (isVaultLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = if (isVaultLocked) "Снять защиту сейфа" else "Защитить папку",
                                tint = if (isVaultLocked) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onCreateNestedFolder, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "Подпапка", tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDeleteFolder, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(34.dp).testTag("win_folder_close_button")) {
                            Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.12f))

                if (childFolders.isEmpty() && folderApps.isEmpty()) {
                    Text(
                        text = "Папка пуста. Нажмите иконку папки сверху, чтобы создать вложенную папку.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.height(270.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(childFolders, key = { "sub_${it.id}" }) { child ->
                            val cColor = parseHexColor(child.colorHex, Color(0xFFEAB308))
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenChildFolder(child) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = child.name, tint = cColor, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = child.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        items(folderApps, key = { "app_${it.packageName}" }) { app ->
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
                            }
                            val shape = resolveComposeIconShape(iconShape)
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onLaunchApp(app.packageName) }
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(shape)
                                        .background(Color.White.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = app.label,
                                            colorFilter = resolveBitmapColorFilter(iconTintMode, folderColor),
                                            modifier = Modifier.size(36.dp).clip(shape)
                                        )
                                    } else {
                                        Text(app.label.take(2).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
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
private fun WinTaskbarBar(
    taskbarColor: Color,
    taskbarInk: Color,
    accentColor: Color,
    hideTaskbarIcons: Boolean,
    enableStartMenu: Boolean,
    startOpen: Boolean,
    calendarOpen: Boolean,
    notificationsOpen: Boolean,
    unreadCount: Int,
    installedApps: List<InstalledApp>,
    mediaState: ActiveMediaState,
    onStartClick: () -> Unit,
    onOpenQuickSearch: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenShare: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onToggleCalendar: () -> Unit,
    onToggleNotifications: () -> Unit,
    onOpenQuickPanel: () -> Unit
) {
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeStr = remember(nowMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis)) }
    val dateStr = remember(nowMillis) { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(nowMillis)) }

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        isDark = taskbarColor.luminance() < 0.45f,
        accentColor = accentColor,
        modifier = Modifier.fillMaxWidth().height(58.dp).testTag("win_taskbar"),
        contentPadding = PaddingValues(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Start Button + Pinned Taskbar Icons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                MetroButtonTooltipBox(
                    tooltipTitle = if (enableStartMenu) "Меню «Пуск»" else "Параметры",
                    tooltipText = "Открывает список приложений, поиск, профиль, блокировку и настройки."
                ) {
                    Surface(
                        onClick = onStartClick,
                        shape = RoundedCornerShape(6.dp),
                        color = if (startOpen) accentColor.copy(alpha = 0.22f) else Color.Transparent,
                        modifier = Modifier.size(44.dp).testTag("win_start_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.GridView,
                                contentDescription = "Пуск",
                                tint = accentColor,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                if (!hideTaskbarIcons) {
                    Surface(
                        onClick = onOpenQuickSearch,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier.size(38.dp).testTag("win_taskbar_search")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Search, contentDescription = "Win+S", tint = taskbarInk, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = onOpenHub,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier.size(38.dp).testTag("win_taskbar_hub")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = "Хаб", tint = taskbarInk, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(6.dp),
                        color = Color.Transparent,
                        modifier = Modifier.size(38.dp).testTag("win_taskbar_settings")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Settings, contentDescription = "Параметры", tint = taskbarInk, modifier = Modifier.size(20.dp))
                        }
                    }
                    installedApps.take(1).forEach { app ->
                        val bmp = remember(app.packageName) {
                            runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                        }
                        Surface(
                            onClick = { onLaunchApp(app.packageName) },
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Transparent,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (bmp != null) {
                                    Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp)))
                                } else {
                                    Icon(Icons.Default.Apps, contentDescription = app.label, tint = taskbarInk, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Right Tray: Media Pill, Share APK, Chevron, Live Clock & Date (Calendar toggle), Notifications
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                WinTaskbarMediaPill(
                    media = mediaState,
                    textColor = taskbarInk,
                    onOpenSettingsIfNeeded = onOpenNotificationSettings
                )
                MetroButtonTooltipBox(
                    tooltipTitle = "Посоветуй другу! 😀",
                    tooltipText = "Понравилось приложение? Посоветуй другу! 😀"
                ) {
                    IconButton(onClick = onOpenShare, modifier = Modifier.size(34.dp).testTag("win_taskbar_share")) {
                        Icon(Icons.Default.Share, contentDescription = "Поделиться APK", tint = accentColor, modifier = Modifier.size(18.dp))
                    }
                }

                IconButton(onClick = onOpenQuickPanel, modifier = Modifier.size(32.dp).testTag("win_taskbar_tray_up")) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Быстрая панель", tint = taskbarInk, modifier = Modifier.size(20.dp))
                }

                Surface(
                    onClick = onToggleCalendar,
                    shape = RoundedCornerShape(6.dp),
                    color = if (calendarOpen) accentColor.copy(alpha = 0.2f) else Color.Transparent,
                    modifier = Modifier.testTag("win_taskbar_clock")
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(timeStr, style = MaterialTheme.typography.labelMedium, color = taskbarInk, fontWeight = FontWeight.SemiBold)
                        Text(dateStr, style = MaterialTheme.typography.labelSmall, color = taskbarInk.copy(alpha = 0.78f), fontSize = 10.sp)
                    }
                }

                IconButton(
                    onClick = onToggleNotifications,
                    modifier = Modifier.size(34.dp).testTag("win_taskbar_notifications")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Центр уведомлений",
                            tint = if (notificationsOpen) accentColor else taskbarInk,
                            modifier = Modifier.size(18.dp)
                        )
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WinStartMenuOverlay(
    profile: LauncherProfile,
    installedApps: List<InstalledApp>,
    recentAppPackages: List<String> = emptyList(),
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    iconOverrides: Map<String, com.example.data.model.AppIconOverride> = emptyMap(),
    backingStyle: IconBackingStyle = IconBackingStyle.SOLID_SURFACE,
    borderDp: Float = 1.2f,
    borderHex: String = "",
    paddingDp: Int = 7,
    shadowEnabled: Boolean = false,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenShareApk: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var showAllApps by remember { mutableStateOf(true) }
    val recentApps = remember(recentAppPackages, installedApps) {
        recentAppPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }.take(4)
    }
    val filteredApps = remember(installedApps, query, showAllApps) {
        val base = if (showAllApps) installedApps else installedApps.take(12)
        if (query.isBlank()) base else base.filter { it.label.contains(query, ignoreCase = true) }
    }

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(22.dp),
        accentColor = atelier.accent,
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp)
            .height(470.dp)
            .testTag("win_start_menu"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Поиск") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = onOpenVoice) {
                        Icon(Icons.Default.Mic, contentDescription = "Голосовой ввод", tint = atelier.accent)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().testTag("start_menu_search")
            )

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { showAllApps = false },
                    shape = RoundedCornerShape(10.dp),
                    color = if (!showAllApps) atelier.accent.copy(alpha = 0.16f) else Color.Transparent,
                    border = if (!showAllApps) BorderStroke(1.dp, atelier.accent) else null
                ) {
                    Text(
                        "Закреплённые",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!showAllApps) atelier.accent else atelier.ink.copy(alpha = 0.65f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onOpenHub,
                        shape = RoundedCornerShape(10.dp),
                        color = atelier.background,
                        border = BorderStroke(1.dp, atelier.hairline)
                    ) {
                        Text("Плитки", style = MaterialTheme.typography.labelMedium, color = atelier.ink, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                    Surface(
                        onClick = { showAllApps = true },
                        shape = RoundedCornerShape(10.dp),
                        color = if (showAllApps) atelier.accent.copy(alpha = 0.16f) else atelier.background,
                        border = BorderStroke(1.dp, if (showAllApps) atelier.accent else atelier.hairline)
                    ) {
                        Text("Все приложения", style = MaterialTheme.typography.labelMedium, color = atelier.ink, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (query.isBlank() && recentApps.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    items(recentApps, key = { "sm_rec_${it.packageName}" }) { rec ->
                        Surface(
                            onClick = { onLaunchApp(rec.packageName) },
                            shape = RoundedCornerShape(8.dp),
                            color = atelier.primary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("start_recent_${rec.packageName}")
                        ) {
                            Text(
                                text = "↺ ${rec.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    LauncherAppTile(
                        app = app,
                        iconShape = iconShape,
                        iconTintMode = iconTintMode,
                        iconScale = 0.9f,
                        minimalMode = false,
                        backingStyle = backingStyle,
                        borderDp = borderDp,
                        borderHex = borderHex,
                        paddingDp = paddingDp,
                        shadowEnabled = shadowEnabled,
                        override = iconOverrides[app.packageName],
                        onClick = { onLaunchApp(app.packageName) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Surface(
                onClick = onOpenShareApk,
                shape = RoundedCornerShape(10.dp),
                color = atelier.accent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth().testTag("start_menu_share_apk_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Понравилось приложение? Посоветуй другу! 😀",
                        style = MaterialTheme.typography.labelMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = atelier.hairline)
            Spacer(Modifier.height(8.dp))

            // Start Menu Footer: User + Settings + Lock (matching Screenshot 4)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(shape = CircleShape, color = atelier.accent, modifier = Modifier.size(34.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = atelier.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("start_menu_settings_button")) {
                        Icon(Icons.Default.Settings, contentDescription = "Параметры", tint = atelier.ink)
                    }
                    IconButton(onClick = onOpenLockScreen, modifier = Modifier.testTag("start_menu_lock_button")) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = "Блокировка", tint = atelier.secondaryAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun WinCalendarFlyout(
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    var monthOffset by remember { mutableIntStateOf(0) }
    val timeWithSeconds = remember(nowMillis) { SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(nowMillis)) }
    val fullDateLabel = remember(nowMillis) { SimpleDateFormat("EEEE, MMMM d, yyyy", Locale("ru")).format(Date(nowMillis)) }

    val todayCal = remember(nowMillis) { Calendar.getInstance().apply { timeInMillis = nowMillis } }
    val displayCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val monthTitle = remember(monthOffset) { SimpleDateFormat("LLLL yyyy", Locale("ru")).format(displayCal.time) }
    val daysInMonth = displayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDow = ((displayCal.get(Calendar.DAY_OF_WEEK) + 5) % 7) // Monday = 0 .. Sunday = 6
    val cells = remember(monthOffset) {
        buildList<Int?> {
            repeat(firstDow) { add(null) }
            for (d in 1..daysInMonth) add(d)
            while (size % 7 != 0) add(null)
        }
    }
    val isCurrentMonth = displayCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
        displayCal.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(22.dp),
        accentColor = atelier.accent,
        modifier = Modifier
            .widthIn(max = 330.dp)
            .fillMaxWidth()
            .testTag("win_calendar_flyout"),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(timeWithSeconds, style = MaterialTheme.typography.headlineLarge, color = atelier.ink)
                    Text(fullDateLabel, style = MaterialTheme.typography.labelMedium, color = atelier.accent)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = atelier.ink)
                }
            }

            HorizontalDivider(color = atelier.hairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { monthOffset -= 1 }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Предыдущий месяц", tint = atelier.ink)
                }
                Text(monthTitle, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                IconButton(onClick = { monthOffset += 1 }, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Следующий месяц", tint = atelier.ink)
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("пн", "вт", "ср", "чт", "пт", "сб", "вс").forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { day ->
                        val isToday = isCurrentMonth && day == todayDay
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (day != null) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(if (isToday) atelier.accent else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isToday) Color.White else atelier.ink,
                                        fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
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
