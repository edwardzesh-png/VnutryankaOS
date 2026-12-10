package com.example.ui.launcher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import androidx.credentials.CredentialManager
import android.graphics.BitmapFactory
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.LockOpen
import com.example.data.local.LocalCachedSettings
import com.example.data.model.AppCategory
import com.example.data.model.AppIconOverride
import com.example.data.model.CustomWidget
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.DesktopTransitionStyle
import com.example.data.model.FocusProfileMode
import com.example.data.model.GridCatalog
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.NESTED_FOLDER_PREFIX
import com.example.data.model.SavedPalettePreset
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.data.model.ThemeCatalog
import com.example.data.model.WorkshopStampItem
import com.example.data.model.parseHexColor
import com.example.system.SmartProfileEvaluator
import com.example.ui.auth.signOut
import com.example.ui.common.ShareApkDialog
import com.example.ui.common.VaultUnlockDialog
import com.example.ui.common.rememberAtelierFeedback
import com.example.ui.common.rememberDeviceParallaxOffset
import com.example.ui.studio.MetroButtonTooltipBox
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.util.WallpaperMonetExtractor
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LauncherDesktopScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    installedApps: List<InstalledApp>,
    folders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    activeStickers: List<String>,
    customWallpaperPath: String?,
    statusBanner: String?,
    onDismissBanner: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onToggleMinimalMode: () -> Unit,
    onToggleGpuSaver: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onSelectGrid: (Int) -> Unit,
    onSelectTransition: (DesktopTransitionStyle) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSetTileCornerDp: (Int) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetIconScale: (Float) -> Unit,
    onSetTileSize: (String, MetroTileSize) -> Unit,
    onCreateOrUpdateFolder: (name: String, colorHex: String, packages: List<String>, existingId: String, parentFolderId: String?, vaultLocked: Boolean) -> Unit,
    onDeleteFolder: (String) -> Unit,
    onToggleFolderVault: (String, Boolean) -> Unit = { _, _ -> },
    onSetFocusProfileMode: (FocusProfileMode) -> Unit = {},
    onRemoveBoundAppWidget: (Int) -> Unit = {},
    onAddCustomWidget: (title: String, type: String, developer: String, accentHex: String, body: String, cols: Int, rows: Int) -> Unit = { _, _, _, _, _, _, _ -> },
    onUpdateCustomWidget: (CustomWidget) -> Unit = {},
    onDeleteCustomWidget: (String) -> Unit = {},
    onOpenSystemApp: (SystemAppTab) -> Unit = {},
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onSetAdaptiveRailEnabled: (Boolean) -> Unit = {},
    onSetLetterpressEnabled: (Boolean) -> Unit = {},
    onSetMonetTintEnabled: (Boolean) -> Unit = {},
    onSetReachabilityEnabled: (Boolean) -> Unit = {},
    onSetStampsOverlayEnabled: (Boolean) -> Unit = {},
    onAddOrUpdateWorkshopStamp: (WorkshopStampItem) -> Unit = {},
    onRemoveWorkshopStamp: (String) -> Unit = {},
    onApplySavedPalette: (SavedPalettePreset) -> Unit = {},
    onSavePalettePreset: () -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onVoiceCommand: (String) -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onNotify: (String) -> Unit = {},
    onAutoGroupCategoryFolders: () -> Unit = {},
    onReassignAppCategory: (InstalledApp, AppCategory) -> Unit = { _, _ -> },
    onTogglePinnedRailApp: (String) -> Unit = {},
    onMovePinnedRailApp: (String, Int) -> Unit = { _, _ -> },
    onSetPinnedRailPackages: (List<String>) -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val gridSpec = GridCatalog.byIndex(profile.gridIndex)
    val transitionStyle = DesktopTransitionStyle.fromRaw(profile.transitionStyle)
    val iconShape = IconShapeOption.fromRaw(profile.iconShape)
    val layoutMode = DesktopLayoutMode.fromRaw(metro.desktopLayout)
    val iconTintMode = IconTintMode.fromRaw(metro.iconTintMode)

    val parallaxOffset by rememberDeviceParallaxOffset(metro.parallaxEnabled && !profile.gpuSaverMode)
    val feedback = rememberAtelierFeedback(metro.hapticProfile, metro.uiSoundEnabled)

    var showDrawer by remember { mutableStateOf(false) }
    var showQuickSettings by remember { mutableStateOf(false) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    var showQuickCommand by remember { mutableStateOf(false) }
    var showLockOverlay by remember { mutableStateOf(false) }
    val folderStackIds = remember { mutableStateListOf<String>() }
    val unlockedVaultIds = remember { mutableStateListOf<String>() }
    var pendingVaultFolder by remember { mutableStateOf<LauncherFolder?>(null) }
    var showFolderEditor by remember { mutableStateOf(false) }
    var createInsideParentFolderId by remember { mutableStateOf<String?>(null) }
    var customizerTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    var peekFolderTarget by remember { mutableStateOf<LauncherFolder?>(null) }
    var showStampEditor by remember { mutableStateOf(false) }
    var showShareApkDialog by remember { mutableStateOf(false) }
    var showWidgetQuickDialog by remember { mutableStateOf(false) }
    var editingWidget by remember { mutableStateOf<CustomWidget?>(null) }
    var showRailEditor by remember { mutableStateOf(false) }

    val monetResult = remember(customWallpaperPath, profile.wallpaperStyle) {
        val file = customWallpaperPath?.let { File(it) }
        if (file != null && file.exists()) {
            val bmp = runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
            if (bmp != null) WallpaperMonetExtractor.extractFromBitmap(bmp)
            else WallpaperMonetExtractor.extractFromWallpaperStyle(profile.wallpaperStyle)
        } else {
            WallpaperMonetExtractor.extractFromWallpaperStyle(profile.wallpaperStyle)
        }
    }
    val reachShiftDp by animateDpAsState(
        targetValue = if (metro.reachabilityEnabled) 170.dp else 0.dp,
        label = "reachability_shift"
    )
    val railApps = remember(installedApps, metro.pinnedRailPackages, metro.recentAppPackages, metro.appLaunchCounts) {
        resolveQuickRailApps(
            installedApps = installedApps,
            pinnedPackages = metro.pinnedRailPackages,
            recentPackages = metro.recentAppPackages,
            launchCounts = metro.appLaunchCounts,
            maxItems = 8
        )
    }

    fun openFolderWithVaultCheck(folder: LauncherFolder) {
        feedback.tap()
        if (folder.id in metro.lockedFolderIds && folder.id !in unlockedVaultIds) {
            pendingVaultFolder = folder
        } else {
            folderStackIds.clear()
            folderStackIds.add(folder.id)
        }
    }

    fun lockWorkspaceOverlay() {
        feedback.confirm()
        unlockedVaultIds.clear()
        folderStackIds.clear()
        showQuickSettings = false
        showDrawer = false
        showVoiceSheet = false
        showQuickCommand = false
        showLockOverlay = true
    }

    BackHandler(
        enabled = !showLockOverlay && (
            showRailEditor ||
                pendingVaultFolder != null ||
                peekFolderTarget != null ||
                showStampEditor ||
                showQuickCommand ||
                customizerTarget != null ||
                showVoiceSheet ||
                showQuickSettings ||
                showDrawer ||
                showFolderEditor ||
                folderStackIds.isNotEmpty()
            )
    ) {
        when {
            showRailEditor -> showRailEditor = false
            pendingVaultFolder != null -> pendingVaultFolder = null
            peekFolderTarget != null -> peekFolderTarget = null
            showStampEditor -> showStampEditor = false
            showQuickCommand -> showQuickCommand = false
            customizerTarget != null -> customizerTarget = null
            showFolderEditor -> {
                showFolderEditor = false
                createInsideParentFolderId = null
            }
            folderStackIds.isNotEmpty() -> folderStackIds.removeAt(folderStackIds.lastIndex)
            showVoiceSheet -> showVoiceSheet = false
            showQuickSettings -> showQuickSettings = false
            showDrawer -> showDrawer = false
        }
    }

    val nestedFolderIds = remember(folders) {
        folders.flatMap { it.childFolderIds() }.toSet()
    }
    val rootFolders = remember(folders, nestedFolderIds) {
        folders.filter { it.pageIndex == 0 && it.id !in nestedFolderIds }
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })

    fun executeMappedGesture(gestureKey: String) {
        when (profile.gestures[gestureKey]) {
            "DRAWER" -> showDrawer = true
            "QUICK_SETTINGS" -> showQuickSettings = true
            "LOCK_SCREEN" -> lockWorkspaceOverlay()
            "CUSTOMIZATION_HUB" -> onNavigate(StudioDestination.HUB)
            "VOICE_COMMAND" -> showVoiceSheet = true
            "PHOTO_EDITOR" -> onNavigate(StudioDestination.PHOTO_EDITOR)
            "MINIMAL_MODE" -> onToggleMinimalMode()
            else -> showQuickSettings = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(profile.gestures) {
                detectTapGestures(
                    onDoubleTap = {
                        val action = profile.gestures["doubleTap"] ?: "LOCK_SCREEN"
                        if (action == "LOCK_SCREEN") lockWorkspaceOverlay()
                        else executeMappedGesture("doubleTap")
                    }
                )
            }
            .pointerInput(profile.gestures) {
                var dragSum = 0f
                detectVerticalDragGestures(
                    onDragStart = { dragSum = 0f },
                    onDragEnd = {
                        if (dragSum < -90f) {
                            showDrawer = true
                        } else if (dragSum > 90f) {
                            showQuickSettings = true
                        }
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragSum += dragAmount
                    }
                )
            }
            .pointerInput(profile.gestures) {
                detectTransformGestures { _, _, zoom, _ ->
                    if (zoom < 0.86f) {
                        onNavigate(StudioDestination.HUB)
                    }
                }
            }
    ) {
        LiveWallpaperCanvas(
            wallpaperStyle = profile.wallpaperStyle,
            customWallpaperPath = customWallpaperPath,
            gpuSaverMode = profile.gpuSaverMode,
            showCornerStamp = true,
            parallaxOffset = parallaxOffset
        )

        if (metro.monetTintEnabled && !profile.gpuSaverMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(parseHexColor(monetResult.tintHex, atelier.accent).copy(alpha = if (atelier.isDark) 0.14f else 0.08f))
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val showRail = maxWidth >= 540.dp || metro.adaptiveRailEnabled

            if (metro.reachabilityEnabled) {
                ReachabilityHandleBar(
                    onReturnNormal = { onSetReachabilityEnabled(false) },
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = reachShiftDp)
            ) {
                if (showRail) {
                    AdaptivePinnedRail(
                        railApps = railApps,
                        iconShape = iconShape,
                        reachabilityEnabled = metro.reachabilityEnabled,
                        pinnedPackages = metro.pinnedRailPackages.toSet(),
                        appLaunchCounts = metro.appLaunchCounts,
                        onLaunchApp = { pkg ->
                            feedback.tap()
                            onLaunchApp(pkg)
                        },
                        onOpenQuickSearch = {
                            feedback.tap()
                            showQuickCommand = true
                        },
                        onOpenRailEditor = {
                            feedback.tap()
                            showRailEditor = true
                        },
                        onToggleReachability = {
                            feedback.tap()
                            onSetReachabilityEnabled(!metro.reachabilityEnabled)
                        },
                        onOpenSettings = { onNavigate(StudioDestination.WIN_SETTINGS) }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Top Minimal / Status Header
                    if (!profile.minimalMode) {
                        LauncherTopBar(
                            themeName = ThemeCatalog.byId(profile.activeThemeId).name,
                            layoutMode = layoutMode,
                            tileCornerDp = metro.tileCornerDp,
                            gpuSaverMode = profile.gpuSaverMode,
                            undoCount = undoCount,
                            reachabilityEnabled = metro.reachabilityEnabled,
                            onToggleLayout = {
                                feedback.tap()
                                val next = when (layoutMode) {
                                    DesktopLayoutMode.LUMIA_TILES -> DesktopLayoutMode.MATERIAL_SCREEN
                                    DesktopLayoutMode.MATERIAL_SCREEN -> DesktopLayoutMode.WIN_DESKTOP
                                    DesktopLayoutMode.WIN_DESKTOP -> DesktopLayoutMode.LUMIA_TILES
                                }
                                onSetDesktopLayout(next)
                            },
                            onUndoClick = {
                                feedback.confirm()
                                onUndoCustomization()
                            },
                            onToggleReachability = {
                                feedback.tap()
                                onSetReachabilityEnabled(!metro.reachabilityEnabled)
                            },
                            onQuickSearchClick = {
                                feedback.tap()
                                showQuickCommand = true
                            },
                            onLockClick = { lockWorkspaceOverlay() },
                            onQuickSettings = {
                                feedback.tap()
                                showQuickSettings = true
                            },
                            onVoiceClick = {
                                feedback.tap()
                                showVoiceSheet = true
                            },
                            onHubClick = {
                                feedback.tap()
                                onNavigate(StudioDestination.HUB)
                            }
                        )
                    } else {
                        // In Minimal Mode: vertical accent typographic clock + optional Undo + exit trigger
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MinimalEdgeTypographicClock(
                                themeName = ThemeCatalog.byId(profile.activeThemeId).name
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (undoCount > 0) {
                                    Surface(
                                        onClick = onUndoCustomization,
                                        shape = CircleShape,
                                        color = atelier.accent.copy(alpha = 0.22f),
                                        modifier = Modifier.testTag("minimal_undo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Undo,
                                            contentDescription = "Отменить шаг",
                                            tint = atelier.accent,
                                            modifier = Modifier.padding(8.dp).size(16.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = onToggleMinimalMode,
                                    shape = CircleShape,
                                    color = atelier.surface.copy(alpha = 0.5f),
                                    modifier = Modifier.testTag("exit_minimal_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VisibilityOff,
                                        contentDescription = "Выйти из режима минимализма",
                                        tint = atelier.ink.copy(alpha = 0.6f),
                                        modifier = Modifier.padding(8.dp).size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (statusBanner != null) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clickable { onDismissBanner() },
                            shape = RoundedCornerShape(12.dp),
                            color = atelier.ink,
                            contentColor = atelier.background
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = statusBanner,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.Close, contentDescription = "Закрыть", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    if (layoutMode == DesktopLayoutMode.WIN_DESKTOP) {
                        WinDesktopWorkspace(
                            profile = profile,
                            metro = metro,
                            isLocalPreview = isLocalPreview,
                            gridColumns = gridSpec.columns,
                            iconShape = iconShape,
                            iconTintMode = iconTintMode,
                            iconScale = metro.iconScale,
                            installedApps = installedApps,
                            rootFolders = rootFolders,
                            allFolders = folders,
                            customWidgets = customWidgets,
                            folderStackIds = folderStackIds,
                            onLaunchApp = { pkg ->
                                feedback.tap()
                                onLaunchApp(pkg)
                            },
                            onOpenFolder = { folder -> openFolderWithVaultCheck(folder) },
                            onPeekFolder = { folder ->
                                feedback.tap()
                                peekFolderTarget = folder
                            },
                            onCreateFolder = {
                                createInsideParentFolderId = null
                                showFolderEditor = true
                            },
                            onCreateNestedFolder = { parentId ->
                                createInsideParentFolderId = parentId
                                showFolderEditor = true
                            },
                            onDeleteFolder = onDeleteFolder,
                            onNavigate = onNavigate,
                            onOpenSystemApp = onOpenSystemApp,
                            onAddQuickWidget = {
                                editingWidget = null
                                showWidgetQuickDialog = true
                            },
                            onEditWidget = { widget ->
                                editingWidget = widget
                                showWidgetQuickDialog = true
                            },
                            onApplySavedPalette = onApplySavedPalette,
                            onSavePalettePreset = onSavePalettePreset,
                            onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                            onOpenVoice = { showVoiceSheet = true },
                            onOpenQuickSettings = { showQuickSettings = true },
                            onOpenQuickSearch = {
                                feedback.tap()
                                showQuickCommand = true
                            },
                            onOpenLockOverlay = { lockWorkspaceOverlay() },
                            onRemoveBoundAppWidget = onRemoveBoundAppWidget,
                            onToggleFolderVault = onToggleFolderVault,
                            onStatusMessage = onNotify,
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                    } else {
                        // Desktop Horizontal Pager with smooth configurable transitions
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("desktop_pager")
                        ) { page ->
                            val pageModifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (!profile.gpuSaverMode) {
                                        val offset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                        val absOffset = abs(offset).coerceIn(0f, 1f)
                                        when (transitionStyle) {
                                            DesktopTransitionStyle.DEPTH -> {
                                                scaleX = 1f - absOffset * 0.14f
                                                scaleY = 1f - absOffset * 0.14f
                                                alpha = 1f - absOffset * 0.35f
                                            }
                                            DesktopTransitionStyle.STACK -> {
                                                translationX = if (offset > 0) -offset * size.width * 0.35f else 0f
                                                alpha = 1f - absOffset * 0.25f
                                            }
                                            DesktopTransitionStyle.FADE -> {
                                                alpha = 1f - absOffset * 0.75f
                                            }
                                            DesktopTransitionStyle.PARALLAX -> {
                                                translationX = -offset * size.width * 0.22f
                                            }
                                            DesktopTransitionStyle.SLIDE -> Unit
                                        }
                                    }
                                }

                            when {
                                // Page 0: Primary Start Screen — Nokia Lumia Live Tiles (default) or Material Screen if chosen
                                page == 0 && layoutMode == DesktopLayoutMode.LUMIA_TILES -> LumiaStartMosaicPage(
                                    profile = profile,
                                    metro = metro,
                                    isLocalPreview = isLocalPreview,
                                    iconShape = iconShape,
                                    installedApps = installedApps,
                                    folders = folders.filter { it.pageIndex == 0 },
                                    customWidgets = customWidgets,
                                    stickers = activeStickers,
                                    monetTintHex = monetResult.tintHex,
                                    onLaunchApp = { pkg ->
                                        feedback.tap()
                                        onLaunchApp(pkg)
                                    },
                                    onOpenFolder = { folder -> openFolderWithVaultCheck(folder) },
                                    onPeekFolder = { folder ->
                                        feedback.tap()
                                        peekFolderTarget = folder
                                    },
                                    onCreateFolder = {
                                        createInsideParentFolderId = null
                                        showFolderEditor = true
                                    },
                                    onOpenHub = { onNavigate(StudioDestination.HUB) },
                                    onOpenThemes = { onNavigate(StudioDestination.THEMES) },
                                    onOpenThemeEditor = { onNavigate(StudioDestination.THEME_EDITOR) },
                                    onOpenPhotoEditor = { onNavigate(StudioDestination.PHOTO_EDITOR) },
                                    onOpenLockScreens = { onNavigate(StudioDestination.LOCK_SCREENS) },
                                    onOpenCloud = { onNavigate(StudioDestination.CLOUD_CHAT) },
                                    onOpenWidgetsStudio = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) },
                                    onAddQuickWidget = {
                                        editingWidget = null
                                        showWidgetQuickDialog = true
                                    },
                                    onEditWidget = { widget ->
                                        editingWidget = widget
                                        showWidgetQuickDialog = true
                                    },
                                    onRemoveBoundAppWidget = onRemoveBoundAppWidget,
                                    onApplySavedPalette = onApplySavedPalette,
                                    onSavePalettePreset = onSavePalettePreset,
                                    onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                                    onNotify = onNotify,
                                    onFeedbackTap = { feedback.tap() },
                                    parallaxOffset = parallaxOffset,
                                    onOpenTileCustomizer = { key, title ->
                                        feedback.confirm()
                                        customizerTarget = key to title
                                    },
                                    modifier = pageModifier
                                )
                                // Page 1: Classic Windows Phone vertical alphabetical App List
                                page == 1 -> LumiaAppListPage(
                                    installedApps = installedApps,
                                    iconShape = iconShape,
                                    iconTintMode = iconTintMode,
                                    tileCornerDp = metro.tileCornerDp,
                                    iconOverrides = metro.iconOverrides,
                                    onLaunchApp = { pkg ->
                                        feedback.tap()
                                        onLaunchApp(pkg)
                                    },
                                    onCreateFolder = {
                                        createInsideParentFolderId = null
                                        showFolderEditor = true
                                    },
                                    onAutoGroupCategoryFolders = onAutoGroupCategoryFolders,
                                    onReassignAppCategory = onReassignAppCategory,
                                    modifier = pageModifier
                                )
                                // Page 0 (when Material selected) OR Page 2: The dedicated ONE Material Screen variant
                                else -> DesktopPageContent(
                                    pageIndex = 0,
                                    profile = profile,
                                    metro = metro,
                                    isLocalPreview = isLocalPreview,
                                    gridColumns = gridSpec.columns,
                                    gridRows = gridSpec.rows,
                                    iconShape = iconShape,
                                    iconTintMode = iconTintMode,
                                    iconScale = metro.iconScale,
                                    installedApps = installedApps,
                                    folders = rootFolders,
                                    customWidgets = customWidgets,
                                    stickers = activeStickers,
                                    onLaunchApp = { pkg ->
                                        feedback.tap()
                                        onLaunchApp(pkg)
                                    },
                                    onOpenFolder = { folder -> openFolderWithVaultCheck(folder) },
                                    onPeekFolder = { folder ->
                                        feedback.tap()
                                        peekFolderTarget = folder
                                    },
                                    onCreateFolder = {
                                        createInsideParentFolderId = null
                                        showFolderEditor = true
                                    },
                                    onOpenHub = { onNavigate(StudioDestination.HUB) },
                                    onOpenPhotoEditor = { onNavigate(StudioDestination.PHOTO_EDITOR) },
                                    onOpenLockScreens = { onNavigate(StudioDestination.LOCK_SCREENS) },
                                    onOpenWidgetsStudio = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) },
                                    onAddQuickWidget = {
                                        editingWidget = null
                                        showWidgetQuickDialog = true
                                    },
                                    onEditWidget = { widget ->
                                        editingWidget = widget
                                        showWidgetQuickDialog = true
                                    },
                                    onRemoveBoundAppWidget = onRemoveBoundAppWidget,
                                    onApplySavedPalette = onApplySavedPalette,
                                    onSavePalettePreset = onSavePalettePreset,
                                    onOpenThemeEditor = { onNavigate(StudioDestination.THEME_EDITOR) },
                                    onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                                    modifier = pageModifier
                                )
                            }
                        }

                        // Page indicators (hidden in Minimal Mode)
                        if (!profile.minimalMode) {
                            val pageNames = if (layoutMode == DesktopLayoutMode.LUMIA_TILES) {
                                listOf("плитки", "список", "material")
                            } else {
                                listOf("material", "список", "сетка")
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                pageNames.forEachIndexed { idx, label ->
                                    val active = pagerState.currentPage == idx
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) atelier.accent else atelier.ink.copy(alpha = 0.45f),
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    )
                                }
                            }
                        }

                        // Bottom Command Bar: Metro AppBar for Lumia pages, M3 Dock only on the Material Screen variant
                        val isMaterialActive = layoutMode == DesktopLayoutMode.MATERIAL_SCREEN || pagerState.currentPage == 2
                        if (isMaterialActive) {
                            LauncherDock(
                                minimalMode = profile.minimalMode,
                                iconShape = iconShape,
                                onOpenDrawer = { showDrawer = true },
                                onOpenHub = { onNavigate(StudioDestination.HUB) },
                                onOpenPhotoEditor = { onNavigate(StudioDestination.PHOTO_EDITOR) },
                                onOpenThemes = { onNavigate(StudioDestination.THEMES) },
                                onOpenChat = { onNavigate(StudioDestination.CLOUD_CHAT) }
                            )
                        } else {
                            LumiaMetroAppBar(
                                minimalMode = profile.minimalMode,
                                onOpenDrawer = { showDrawer = true },
                                onOpenThemes = { onNavigate(StudioDestination.THEMES) },
                                onOpenHub = { onNavigate(StudioDestination.HUB) },
                                onOpenPhotoEditor = { onNavigate(StudioDestination.PHOTO_EDITOR) },
                                onOpenChat = { onNavigate(StudioDestination.CLOUD_CHAT) }
                            )
                        }
                    }
                }
            }

            // Draggable Atelier Workshop Stamp Marks Overlay
            if (metro.stampsOverlayEnabled && metro.workshopStamps.isNotEmpty() && !profile.minimalMode) {
                AtelierStampOverlayLayer(
                    stamps = metro.workshopStamps,
                    onMoveStamp = { id, newX, newY ->
                        val existing = metro.workshopStamps.firstOrNull { it.id == id }
                        if (existing != null) {
                            onAddOrUpdateWorkshopStamp(existing.copy(xFraction = newX, yFraction = newY))
                        }
                    },
                    onOpenStampEditor = { showStampEditor = true }
                )
            }
        }
    }

    // Folder Modal Dialog for Lumia & Material modes (WinDesktop uses its own WinFloatingFolderWindow)
    val currentFolder = if (layoutMode != DesktopLayoutMode.WIN_DESKTOP) {
        folderStackIds.lastOrNull()?.let { id -> folders.firstOrNull { it.id == id } }
    } else null
    currentFolder?.let { folder ->
        val childFolders = folders.filter { it.id in folder.childFolderIds() }
        val folderApps = installedApps.filter { it.packageName in folder.appPackageNames() }
        AlertDialog(
            onDismissRequest = { folderStackIds.clear() },
            containerColor = atelier.surface.copy(alpha = 0.94f),
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        if (folderStackIds.size > 1) {
                            IconButton(
                                onClick = { folderStackIds.removeAt(folderStackIds.lastIndex) },
                                modifier = Modifier.size(34.dp).testTag("folder_up_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "В родительскую папку", tint = atelier.ink)
                            }
                            Spacer(Modifier.width(4.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(folder.colorHex, atelier.accent))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = folder.name,
                            color = atelier.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val isVaultLocked = folder.id in metro.lockedFolderIds
                        IconButton(
                            onClick = { onToggleFolderVault(folder.id, !isVaultLocked) },
                            modifier = Modifier.testTag("folder_vault_toggle")
                        ) {
                            Icon(
                                imageVector = if (isVaultLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = if (isVaultLocked) "Снять защиту сейфа" else "Защитить папку",
                                tint = if (isVaultLocked) atelier.primary else atelier.ink.copy(alpha = 0.65f)
                            )
                        }
                        IconButton(
                            onClick = {
                                createInsideParentFolderId = folder.id
                                showFolderEditor = true
                            },
                            modifier = Modifier.testTag("create_nested_folder_button")
                        ) {
                            Icon(Icons.Default.CreateNewFolder, contentDescription = "Папка внутри", tint = atelier.accent)
                        }
                        IconButton(onClick = {
                            onDeleteFolder(folder.id)
                            folderStackIds.remove(folder.id)
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить папку", tint = atelier.secondaryAccent)
                        }
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (childFolders.isEmpty() && folderApps.isEmpty()) {
                        Text(
                            "Папка пуста. Нажмите иконку папки сверху, чтобы создать вложенную папку.",
                            color = atelier.ink.copy(alpha = 0.72f)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.height(250.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(childFolders, key = { "sub_${it.id}" }) { child ->
                                val childAccent = parseHexColor(child.colorHex, atelier.accent)
                                Surface(
                                    onClick = { folderStackIds.add(child.id) },
                                    shape = resolveComposeIconShape(iconShape),
                                    color = childAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.2.dp, childAccent),
                                    modifier = Modifier.testTag("nested_folder_${child.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = child.name,
                                            tint = childAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = child.name,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = atelier.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            items(folderApps, key = { "app_${it.packageName}" }) { app ->
                                LauncherAppTile(
                                    app = app,
                                    iconShape = iconShape,
                                    minimalMode = false,
                                    onClick = {
                                        folderStackIds.clear()
                                        onLaunchApp(app.packageName)
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            createInsideParentFolderId = folder.id
                            showFolderEditor = true
                        },
                        modifier = Modifier.testTag("dialog_add_nested_folder")
                    ) {
                        Text("+ Папка внутри")
                    }
                    TextButton(onClick = { folderStackIds.clear() }) {
                        Text("Закрыть")
                    }
                }
            }
        )
    }

    // Create Folder Dialog (supports creating root or nested folder inside parent + Vault lock)
    if (showFolderEditor) {
        val lockedParent = createInsideParentFolderId?.let { id -> folders.firstOrNull { it.id == id } }
        FolderCreatorDialog(
            installedApps = installedApps,
            existingFolders = folders,
            lockedParentFolder = lockedParent,
            onDismiss = {
                showFolderEditor = false
                createInsideParentFolderId = null
            },
            onSave = { name, colorHex, selectedEntries, targetParentId, vaultLocked ->
                onCreateOrUpdateFolder(name, colorHex, selectedEntries, "", targetParentId, vaultLocked)
                showFolderEditor = false
                createInsideParentFolderId = null
            }
        )
    }

    // App Drawer ModalBottomSheet
    if (showDrawer) {
        ModalBottomSheet(
            onDismissRequest = { showDrawer = false },
            containerColor = atelier.surface.copy(alpha = 0.93f)
        ) {
            AppDrawerContent(
                installedApps = installedApps,
                iconShape = iconShape,
                onLaunchApp = { pkg ->
                    showDrawer = false
                    onLaunchApp(pkg)
                },
                onCreateFolder = {
                    showDrawer = false
                    showFolderEditor = true
                },
                onAutoGroupCategoryFolders = {
                    onAutoGroupCategoryFolders()
                    showDrawer = false
                },
                onReassignAppCategory = onReassignAppCategory
            )
        }
    }

    // Quick Settings Panel
    if (showQuickSettings) {
        ModalBottomSheet(
            onDismissRequest = { showQuickSettings = false },
            containerColor = atelier.surface.copy(alpha = 0.93f)
        ) {
            QuickSettingsPanel(
                profile = profile,
                metro = metro,
                isLocalPreview = isLocalPreview,
                undoCount = undoCount,
                onUndoCustomization = onUndoCustomization,
                onToggleDarkMode = onToggleDarkMode,
                onToggleMinimalMode = onToggleMinimalMode,
                onToggleGpuSaver = onToggleGpuSaver,
                onSetAdaptiveRailEnabled = onSetAdaptiveRailEnabled,
                onSetLetterpressEnabled = onSetLetterpressEnabled,
                onSetMonetTintEnabled = onSetMonetTintEnabled,
                onSetReachabilityEnabled = onSetReachabilityEnabled,
                onSetStampsOverlayEnabled = onSetStampsOverlayEnabled,
                onOpenStampEditor = {
                    showQuickSettings = false
                    showStampEditor = true
                },
                onApplyMonetFromWallpaper = onApplyMonetFromWallpaper,
                onSelectGrid = onSelectGrid,
                onSelectTransition = onSelectTransition,
                onSetDesktopLayout = onSetDesktopLayout,
                onSetMetroTileStyle = onSetMetroTileStyle,
                onSetIconShape = onSetIconShape,
                onSetIconTintMode = onSetIconTintMode,
                onSetFocusProfileMode = onSetFocusProfileMode,
                onLockWorkspace = { lockWorkspaceOverlay() },
                onOpenLockScreens = {
                    showQuickSettings = false
                    onNavigate(StudioDestination.LOCK_SCREENS)
                },
                onOpenHub = {
                    showQuickSettings = false
                    onNavigate(StudioDestination.HUB)
                },
                onOpenGuide = {
                    showQuickSettings = false
                    onNavigate(StudioDestination.GUIDE)
                },
                onOpenWinSettings = {
                    showQuickSettings = false
                    onNavigate(StudioDestination.WIN_SETTINGS)
                },
                onAutoGroupCategoryFolders = {
                    showQuickSettings = false
                    onAutoGroupCategoryFolders()
                },
                onOpenShareApk = {
                    showQuickSettings = false
                    showShareApkDialog = true
                },
                onSwitchToGoogleSignIn = {
                    showQuickSettings = false
                    onSwitchToGoogleSignIn()
                },
                onSignOut = {
                    showQuickSettings = false
                    signOut(credentialManager, scope)
                }
            )
        }
    }

    // Tile & Icon Customizer Modal (long-press on any Lumia tile)
    customizerTarget?.let { (tileKey, tileTitle) ->
        ModalBottomSheet(
            onDismissRequest = { customizerTarget = null },
            containerColor = atelier.surface.copy(alpha = 0.93f)
        ) {
            TileAndIconCustomizerSheet(
                tileKey = tileKey,
                tileTitle = tileTitle,
                profile = profile,
                metro = metro,
                onSetTileSize = onSetTileSize,
                onSetTileStyle = onSetMetroTileStyle,
                onSetTileCornerDp = onSetTileCornerDp,
                onSetIconShape = onSetIconShape,
                onSetIconTintMode = onSetIconTintMode,
                onSetIconScale = onSetIconScale
            )
        }
    }

    // Voice Control Sheet
    if (showVoiceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showVoiceSheet = false },
            containerColor = atelier.surface.copy(alpha = 0.93f)
        ) {
            VoiceControlSheet(
                onExecuteCommand = { cmd ->
                    showVoiceSheet = false
                    onVoiceCommand(cmd)
                }
            )
        }
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false },
            onStatusMessage = onNotify
        )
    }

    if (showWidgetQuickDialog) {
        WorkshopWidgetQuickEditDialog(
            widget = editingWidget,
            accentFallback = profile.accentHex,
            isLocalPreview = isLocalPreview,
            onDismiss = {
                showWidgetQuickDialog = false
                editingWidget = null
            },
            onCreateNew = onAddCustomWidget,
            onUpdateExisting = onUpdateCustomWidget,
            onDeleteExisting = onDeleteCustomWidget
        )
    }
    if (showQuickCommand) {
        QuickCommandOverlay(
            installedApps = installedApps,
            folders = folders,
            customWidgets = customWidgets,
            lockedFolderIds = metro.lockedFolderIds,
            recentAppPackages = metro.recentAppPackages,
            undoCount = undoCount,
            onDismiss = { showQuickCommand = false },
            onLaunchApp = { pkg ->
                feedback.tap()
                onLaunchApp(pkg)
            },
            onOpenFolder = { folder -> openFolderWithVaultCheck(folder) },
            onNavigate = onNavigate,
            onOpenSystemApp = onOpenSystemApp,
            onToggleDarkMode = onToggleDarkMode,
            onToggleMinimalMode = onToggleMinimalMode,
            onUndoCustomization = onUndoCustomization,
            onNotify = onNotify
        )
    }

    peekFolderTarget?.let { folder ->
        FolderPeekDialog(
            folder = folder,
            installedApps = installedApps,
            iconShape = iconShape,
            isVaultLocked = folder.id in metro.lockedFolderIds,
            onLaunchApp = { pkg ->
                feedback.tap()
                onLaunchApp(pkg)
            },
            onOpenFullFolder = { openFolderWithVaultCheck(folder) },
            onCustomizeTile = {
                customizerTarget = "folder_${folder.id}" to folder.name
            },
            onDismiss = { peekFolderTarget = null }
        )
    }

    if (showStampEditor) {
        WorkshopStampEditorDialog(
            stamps = metro.workshopStamps,
            stampsEnabled = metro.stampsOverlayEnabled,
            onToggleStampsEnabled = onSetStampsOverlayEnabled,
            onAddStamp = onAddOrUpdateWorkshopStamp,
            onRemoveStamp = onRemoveWorkshopStamp,
            onDismiss = { showStampEditor = false }
        )
    }

    pendingVaultFolder?.let { lockedFolder ->
        VaultUnlockDialog(
            folderName = lockedFolder.name,
            expectedPin = metro.customPinCode,
            biometricEnabled = metro.biometricEnabled,
            onUnlocked = {
                if (lockedFolder.id !in unlockedVaultIds) {
                    unlockedVaultIds.add(lockedFolder.id)
                }
                pendingVaultFolder = null
                folderStackIds.clear()
                folderStackIds.add(lockedFolder.id)
                feedback.confirm()
            },
            onDismiss = { pendingVaultFolder = null }
        )
    }

    if (showRailEditor) {
        RailQuickEditorDialog(
            installedApps = installedApps,
            pinnedPackages = metro.pinnedRailPackages,
            recentPackages = metro.recentAppPackages,
            launchCounts = metro.appLaunchCounts,
            iconShape = iconShape,
            onTogglePinApp = onTogglePinnedRailApp,
            onMovePinApp = onMovePinnedRailApp,
            onClearPinned = { onSetPinnedRailPackages(emptyList()) },
            onDismiss = { showRailEditor = false }
        )
    }

    if (showLockOverlay) {
        ActiveWorkshopLockOverlay(
            profile = profile,
            metro = metro,
            onUnlock = {
                showLockOverlay = false
                feedback.confirm()
            },
            onOpenLockStudio = {
                showLockOverlay = false
                onNavigate(StudioDestination.LOCK_SCREENS)
            }
        )
    }
}

@Composable
private fun LauncherTopBar(
    themeName: String,
    layoutMode: DesktopLayoutMode,
    tileCornerDp: Int,
    gpuSaverMode: Boolean,
    undoCount: Int = 0,
    reachabilityEnabled: Boolean = false,
    onToggleLayout: () -> Unit,
    onUndoClick: () -> Unit = {},
    onToggleReachability: () -> Unit = {},
    onQuickSearchClick: () -> Unit,
    onLockClick: () -> Unit,
    onQuickSettings: () -> Unit,
    onVoiceClick: () -> Unit,
    onHubClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val isMaterial = layoutMode == DesktopLayoutMode.MATERIAL_SCREEN
    val shape = if (isMaterial) RoundedCornerShape(14.dp) else RoundedCornerShape(tileCornerDp.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        MetroButtonTooltipBox(
            tooltipTitle = "Хаб кастомизации",
            tooltipText = "Открывает плиточный хаб настройки иконок, тем, сетки и обоев.",
            modifier = Modifier.weight(1f, fill = false)
        ) {
            LiquidGlassSurface(
                tier = if (isMaterial) LiquidGlassTier.FLOATING else LiquidGlassTier.SUBTLE,
                shape = shape,
                accentColor = atelier.accent,
                onClick = onHubClick,
                modifier = Modifier.testTag("topbar_hub_chip"),
                contentPadding = PaddingValues(horizontal = if (isMaterial) 12.dp else 8.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(if (isMaterial) CircleShape else RoundedCornerShape(1.dp))
                            .background(if (gpuSaverMode) atelier.secondaryAccent else atelier.accent)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isMaterial) themeName else "start · $themeName",
                        style = if (isMaterial) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            if (undoCount > 0) {
                MetroButtonTooltipBox(
                    tooltipTitle = "Отменить шаг ($undoCount)",
                    tooltipText = "Откатывает последнее изменение темы, сетки или стиля плиток."
                ) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.ELEVATED,
                        shape = shape,
                        accentColor = atelier.primary,
                        highlighted = true,
                        onClick = onUndoClick,
                        modifier = Modifier.size(38.dp).testTag("topbar_undo_button")
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Отменить шаг", tint = atelier.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Режим одной руки",
                tooltipText = "Сдвигает верхние плитки и папки ниже к большому пальцу."
            ) {
                LiquidGlassSurface(
                    tier = if (reachabilityEnabled) LiquidGlassTier.ELEVATED else LiquidGlassTier.FLOATING,
                    shape = shape,
                    accentColor = atelier.primary,
                    highlighted = reachabilityEnabled,
                    onClick = onToggleReachability,
                    modifier = Modifier.size(38.dp).testTag("topbar_reachability_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwipeDown,
                            contentDescription = "Одной рукой",
                            tint = if (reachabilityEnabled) atelier.primary else atelier.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Режим стола: Lumia / Material / Win",
                tooltipText = "Переключает рабочий стол между живыми плитками Lumia, сеткой Material и рабочим столом Win."
            ) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = shape,
                    accentColor = atelier.accent,
                    highlighted = true,
                    onClick = onToggleLayout,
                    modifier = Modifier.testTag("topbar_layout_toggle"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = when (layoutMode) {
                            DesktopLayoutMode.LUMIA_TILES -> "Lumia"
                            DesktopLayoutMode.MATERIAL_SCREEN -> "Material"
                            DesktopLayoutMode.WIN_DESKTOP -> "Win"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = atelier.accent
                    )
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Командная строка Win+S",
                tooltipText = "Мгновенный поиск приложений, папок, виджетов и быстрый калькулятор (= 245*18)."
            ) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.FLOATING,
                    shape = shape,
                    accentColor = atelier.accent,
                    onClick = onQuickSearchClick,
                    modifier = Modifier.size(38.dp).testTag("quick_command_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Search, contentDescription = "Командная строка Win+S", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Блокировка экрана",
                tooltipText = "Включает активный экран блокировки мастерской и автоматически закрывает сейф-папки."
            ) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.FLOATING,
                    shape = shape,
                    accentColor = atelier.accent,
                    onClick = onLockClick,
                    modifier = Modifier.size(38.dp).testTag("topbar_lock_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lock, contentDescription = "Блокировать экран", tint = atelier.ink, modifier = Modifier.size(17.dp))
                    }
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Голосовое управление",
                tooltipText = "Открывает голосовой ввод команд: запуск приложений, тем, фотостудии и гида."
            ) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.FLOATING,
                    shape = shape,
                    accentColor = atelier.accent,
                    onClick = onVoiceClick,
                    modifier = Modifier.size(38.dp).testTag("voice_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Mic, contentDescription = "Голосовое управление", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
            MetroButtonTooltipBox(
                tooltipTitle = "Быстрая панель настроек",
                tooltipText = "Открывает быстрые переключатели макета, тем, минимализма, фокуса и гида."
            ) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.FLOATING,
                    shape = shape,
                    accentColor = atelier.accent,
                    onClick = onQuickSettings,
                    modifier = Modifier.size(38.dp).testTag("quick_settings_button")
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Tune, contentDescription = "Быстрая панель настроек", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopPageContent(
    pageIndex: Int,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    gridColumns: Int,
    gridRows: Int,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    iconScale: Float,
    installedApps: List<InstalledApp>,
    folders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    stickers: List<String>,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (LauncherFolder) -> Unit,
    onPeekFolder: (LauncherFolder) -> Unit = {},
    onCreateFolder: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenPhotoEditor: () -> Unit,
    onOpenLockScreens: () -> Unit,
    onOpenWidgetsStudio: () -> Unit,
    onAddQuickWidget: () -> Unit,
    onEditWidget: (CustomWidget) -> Unit,
    onRemoveBoundAppWidget: (Int) -> Unit = {},
    onApplySavedPalette: (SavedPalettePreset) -> Unit = {},
    onSavePalettePreset: () -> Unit = {},
    onOpenThemeEditor: () -> Unit = onOpenHub,
    onSwitchToGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val perPage = (gridColumns * (gridRows - 1)).coerceAtLeast(6)
    val startIdx = (pageIndex * perPage).coerceAtMost(installedApps.size)
    val endIdx = ((pageIndex + 1) * perPage).coerceAtMost(installedApps.size)
    val pageApps = if (startIdx < endIdx) installedApps.subList(startIdx, endIdx) else emptyList()

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (pageIndex == 0) {
            item {
                AtelierHeroClockWidget(
                    minimalMode = profile.minimalMode,
                    gpuSaverMode = profile.gpuSaverMode,
                    stickers = stickers,
                    onOpenLockScreens = onOpenLockScreens,
                    onOpenHub = onOpenHub
                )
            }

            if (!profile.minimalMode) {
                item {
                    WorkshopWidgetSyncBar(
                        isLocalPreview = isLocalPreview,
                        widgetCount = customWidgets.size,
                        cornerDp = 16,
                        onAddQuickWidget = onAddQuickWidget,
                        onOpenWidgetsStudio = onOpenWidgetsStudio,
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
                        onOpenThemeEditor = onOpenThemeEditor
                    )
                }
            }

            if (customWidgets.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(customWidgets, key = { it.id }) { widget ->
                            CustomWidgetCard(
                                widget = widget,
                                minimalMode = profile.minimalMode,
                                onClick = { onEditWidget(widget) }
                            )
                        }
                    }
                }
            }

            if (metro.boundAppWidgetIds.isNotEmpty()) {
                items(metro.boundAppWidgetIds, key = { "mat_appw_$it" }) { widgetId ->
                    EmbeddedSystemAppWidgetCard(
                        appWidgetId = widgetId,
                        cornerDp = 16,
                        widgetHeight = 144.dp,
                        onRemove = { onRemoveBoundAppWidget(widgetId) }
                    )
                }
            }
        }

        if (!profile.minimalMode && pageIndex == 0) {
            item {
                ZuneMetroSectionHeader(
                    title = "папки и программы",
                    subtitle = "${folders.size} папок"
                )
            }
        }

        if (folders.isNotEmpty() || pageIndex == 0) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val appsByPkg = remember(installedApps) { installedApps.associateBy { it.packageName } }
                    val tileShape = resolveComposeIconShape(iconShape)
                    folders.forEach { folder ->
                        val isVault = folder.id in metro.lockedFolderIds
                        val folderPreviewApps = remember(folder.packageNames, appsByPkg) {
                            folder.appPackageNames().mapNotNull { appsByPkg[it] }.take(4)
                        }
                        Surface(
                            shape = tileShape,
                            color = atelier.surface.copy(alpha = 0.92f),
                            border = BorderStroke(1.2.dp, parseHexColor(folder.colorHex)),
                            modifier = Modifier
                                .size(72.dp)
                                .clip(tileShape)
                                .combinedClickable(
                                    onClick = { onOpenFolder(folder) },
                                    onLongClick = { onPeekFolder(folder) }
                                )
                                .testTag("folder_tile_${folder.id}")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isVault) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = folder.name,
                                            tint = parseHexColor(folder.colorHex),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    } else if (folderPreviewApps.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            for (r in 0..1) {
                                                val rowApps = folderPreviewApps.drop(r * 2).take(2)
                                                if (rowApps.isNotEmpty()) {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                        rowApps.forEach { app ->
                                                            val bmp = remember(app.packageName) {
                                                                runCatching { app.icon?.toBitmap(48, 48)?.asImageBitmap() }.getOrNull()
                                                            }
                                                            Box(
                                                                modifier = Modifier.size(16.dp).clip(tileShape),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                if (bmp != null) {
                                                                    Image(
                                                                        bitmap = bmp,
                                                                        contentDescription = app.label,
                                                                        modifier = Modifier.fillMaxSize()
                                                                    )
                                                                } else {
                                                                    Text(
                                                                        text = app.label.take(1).uppercase(),
                                                                        fontSize = 8.sp,
                                                                        color = atelier.ink
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = folder.name,
                                            tint = parseHexColor(folder.colorHex),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = atelier.ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (!profile.minimalMode && pageIndex == 0) {
                        Surface(
                            onClick = onCreateFolder,
                            shape = resolveComposeIconShape(iconShape),
                            color = atelier.surface.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, atelier.hairline),
                            modifier = Modifier.size(64.dp).testTag("create_folder_tile")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CreateNewFolder,
                                    contentDescription = "Создать папку",
                                    tint = atelier.ink.copy(alpha = 0.7f)
                                )
                                Text("Папка", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                            }
                        }
                    }
                }
            }
        }

        // Grid of installed apps
        val chunkedRows = pageApps.chunked(gridColumns)
        items(chunkedRows) { rowApps ->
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
                repeat(gridColumns - rowApps.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        if (pageApps.isEmpty() && pageIndex > 0) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = atelier.surface.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, atelier.hairline),
                    modifier = Modifier.fillMaxWidth().padding(top = 32.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Свободный рабочий стол №${pageIndex + 1}",
                            style = MaterialTheme.typography.titleLarge,
                            color = atelier.ink
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Добавляйте виджеты сторонних разработчиков, фотопроекты или папки через Хаб кастомизации.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = atelier.ink.copy(alpha = 0.72f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(onClick = onOpenPhotoEditor) {
                            Icon(Icons.Default.PhotoFilter, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Открыть фоторедактор")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AtelierHeroClockWidget(
    minimalMode: Boolean,
    gpuSaverMode: Boolean,
    stickers: List<String>,
    onOpenLockScreens: () -> Unit,
    onOpenHub: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()) }

    LiquidGlassSurface(
        tier = if (minimalMode) LiquidGlassTier.SUBTLE else LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(22.dp),
        accentColor = atelier.accent,
        onClick = onOpenLockScreens,
        modifier = Modifier.fillMaxWidth().testTag("hero_clock_widget"),
        contentPadding = PaddingValues(18.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge,
                        color = atelier.ink
                    )
                    if (!minimalMode) {
                        Text(
                            text = dateText.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyMedium,
                            color = atelier.ink.copy(alpha = 0.72f)
                        )
                    }
                }
                if (!minimalMode) {
                    Surface(
                        onClick = onOpenHub,
                        shape = CircleShape,
                        color = atelier.accent
                    ) {
                        Text(
                            text = if (gpuSaverMode) "GPU ЭКО" else "ATELIER",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (!minimalMode && stickers.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    stickers.take(4).forEach { sticker ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = atelier.background.copy(alpha = 0.75f),
                            border = BorderStroke(1.dp, atelier.hairline)
                        ) {
                            Text(
                                text = "✦ $sticker",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomWidgetCard(
    widget: CustomWidget,
    minimalMode: Boolean,
    onClick: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val accent = parseHexColor(widget.accentHex, atelier.accent)
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        accentColor = accent,
        highlighted = !minimalMode,
        onClick = onClick,
        modifier = Modifier.width((widget.spanCols * 84).coerceIn(150, 310).dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = widget.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = atelier.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = widgetTypeShortRu(widget.widgetType),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = widget.bodyText,
                style = MaterialTheme.typography.bodyMedium,
                color = atelier.ink.copy(alpha = 0.78f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (!minimalMode) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "by ${widget.developerName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppTile(
    app: InstalledApp,
    iconShape: IconShapeOption,
    minimalMode: Boolean,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    iconTintMode: IconTintMode = IconTintMode.ORIGINAL,
    iconScale: Float = 1.0f,
    backingStyle: IconBackingStyle = IconBackingStyle.SOLID_SURFACE,
    borderDp: Float = 1.2f,
    borderHex: String = "",
    paddingDp: Int = 7,
    shadowEnabled: Boolean = false,
    override: AppIconOverride? = null
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    val customBitmap = remember(override?.customImagePath) {
        val path = override?.customImagePath.orEmpty()
        if (path.isNotBlank() && File(path).exists()) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        } else null
    }
    val bitmap = remember(app.packageName, customBitmap) {
        customBitmap ?: runCatching { app.icon?.toBitmap(128, 128)?.asImageBitmap() }.getOrNull()
    }
    val accentColor = remember(override?.tintHex, atelier.accent) {
        val hex = override?.tintHex.orEmpty()
        if (hex.isNotBlank()) parseHexColor(hex, atelier.accent) else atelier.accent
    }
    val filter = remember(iconTintMode, accentColor, customBitmap) {
        if (customBitmap != null && override?.tintHex.isNullOrBlank()) null
        else resolveBitmapColorFilter(iconTintMode, accentColor)
    }
    val backingBrush = when (backingStyle) {
        IconBackingStyle.NONE -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
        IconBackingStyle.SOLID_SURFACE -> Brush.linearGradient(listOf(atelier.surface, atelier.surface))
        IconBackingStyle.ACCENT_GRADIENT -> lumiaGradientBrush(accentColor)
        IconBackingStyle.FROSTED_GLASS -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), accentColor.copy(alpha = 0.25f)))
        IconBackingStyle.INK_STAMP -> Brush.linearGradient(listOf(atelier.ink, atelier.ink.copy(alpha = 0.88f)))
    }
    val resolvedBorderColor = when {
        minimalMode -> atelier.hairline
        borderHex.isNotBlank() -> parseHexColor(borderHex, atelier.ink)
        else -> atelier.ink.copy(alpha = 0.45f)
    }
    val outerDp = (54f * iconScale).coerceIn(38f, 70f).dp
    val innerDp = (outerDp - (paddingDp * 2).dp).coerceAtLeast(22.dp)
    val displayLabel = override?.customLabel?.ifBlank { null } ?: app.label
    val badgeText = override?.badgeText.orEmpty()

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(4.dp)
            .testTag("app_tile_${app.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(outerDp)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (shadowEnabled) Modifier.shadow(4.dp, shape) else Modifier)
                    .clip(shape)
                    .background(backingBrush)
                    .then(
                        if (borderDp > 0f) Modifier.border(
                            width = if (minimalMode) 0.5.dp else borderDp.dp,
                            color = resolvedBorderColor,
                            shape = shape
                        ) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = displayLabel,
                        colorFilter = filter,
                        modifier = Modifier.size(innerDp).clip(shape),
                        contentScale = if (customBitmap != null) ContentScale.Crop else ContentScale.Fit
                    )
                } else {
                    Text(
                        text = displayLabel.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (backingStyle == IconBackingStyle.ACCENT_GRADIENT || backingStyle == IconBackingStyle.INK_STAMP) {
                            Color.White
                        } else atelier.ink
                    )
                }
            }
            if (badgeText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = displayLabel,
            style = MaterialTheme.typography.labelSmall,
            color = atelier.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LauncherDock(
    minimalMode: Boolean,
    iconShape: IconShapeOption,
    onOpenDrawer: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenPhotoEditor: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenChat: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(26.dp),
        accentColor = atelier.accent,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockActionButton(Icons.Default.Apps, "Приложения", iconShape, minimalMode, "dock_drawer", onOpenDrawer)
            DockActionButton(Icons.Default.Palette, "30 тем", iconShape, minimalMode, "dock_themes", onOpenThemes)
            DockActionButton(Icons.Default.AutoAwesome, "Хаб", iconShape, minimalMode, "dock_hub", onOpenHub, highlighted = true)
            DockActionButton(Icons.Default.PhotoFilter, "Фото", iconShape, minimalMode, "dock_photo", onOpenPhotoEditor)
            DockActionButton(Icons.Default.Lock, "Облако", iconShape, minimalMode, "dock_cloud", onOpenChat)
        }
    }
}

@Composable
private fun DockActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconShape: IconShapeOption,
    minimalMode: Boolean,
    tag: String,
    onClick: () -> Unit,
    highlighted: Boolean = false
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(shape)
                .background(if (highlighted) atelier.accent else atelier.background)
                .border(1.dp, if (highlighted) atelier.accent else atelier.hairline, shape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) Color.White else atelier.ink,
                modifier = Modifier.size(22.dp)
            )
        }
        if (!minimalMode) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink
            )
        }
    }
}

@Composable
private fun AppDrawerContent(
    installedApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    onLaunchApp: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onAutoGroupCategoryFolders: () -> Unit = {},
    onReassignAppCategory: (InstalledApp, AppCategory) -> Unit = { _, _ -> }
) {
    val atelier = LocalAtelierColors.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var reassignTargetApp by remember { mutableStateOf<InstalledApp?>(null) }

    val categoryCounts = remember(installedApps) {
        installedApps.groupingBy { it.category }.eachCount()
    }
    val filtered = remember(installedApps, query, selectedCategory) {
        installedApps.filter { app ->
            val matchesQuery = query.isBlank() || app.label.contains(query, ignoreCase = true)
            val matchesCategory = selectedCategory == null || app.category == selectedCategory
            matchesQuery && matchesCategory
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(560.dp)
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Все приложения (${filtered.size})", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
            TextButton(onClick = onCreateFolder) {
                Icon(Icons.Default.CreateNewFolder, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Новая папка")
            }
        }
        Spacer(Modifier.height(6.dp))
        AppCategoryFilterStrip(
            selectedCategory = selectedCategory,
            categoryCounts = categoryCounts,
            onSelectCategory = { selectedCategory = it },
            onAutoGroupFolders = onAutoGroupCategoryFolders
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Поиск приложения...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("drawer_search_input")
        )
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.packageName }) { app ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LauncherAppTile(
                        app = app,
                        iconShape = iconShape,
                        minimalMode = false,
                        onClick = { onLaunchApp(app.packageName) },
                        onLongClick = { reassignTargetApp = app }
                    )
                    Text(
                        text = app.category.shortBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = parseHexColor(app.category.defaultColorHex, atelier.accent),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { reassignTargetApp = app }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    reassignTargetApp?.let { target ->
        ReassignAppCategoryDialog(
            app = target,
            onSelectCategory = { newCategory -> onReassignAppCategory(target, newCategory) },
            onDismiss = { reassignTargetApp = null }
        )
    }
}

@Composable
private fun QuickSettingsPanel(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onToggleDarkMode: () -> Unit,
    onToggleMinimalMode: () -> Unit,
    onToggleGpuSaver: () -> Unit,
    onSetAdaptiveRailEnabled: (Boolean) -> Unit = {},
    onSetLetterpressEnabled: (Boolean) -> Unit = {},
    onSetMonetTintEnabled: (Boolean) -> Unit = {},
    onSetReachabilityEnabled: (Boolean) -> Unit = {},
    onSetStampsOverlayEnabled: (Boolean) -> Unit = {},
    onOpenStampEditor: () -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onSelectGrid: (Int) -> Unit,
    onSelectTransition: (DesktopTransitionStyle) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetFocusProfileMode: (FocusProfileMode) -> Unit,
    onLockWorkspace: () -> Unit,
    onOpenLockScreens: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenWinSettings: () -> Unit,
    onAutoGroupCategoryFolders: () -> Unit = {},
    onOpenShareApk: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val currentFocusMode = FocusProfileMode.fromRaw(metro.focusProfileMode)
    val smartResolution = remember(currentFocusMode, context) {
        SmartProfileEvaluator.evaluate(currentFocusMode, context)
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Быстрая панель V.nutryanka.oS", style = MaterialTheme.typography.headlineMedium, color = atelier.ink, modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (undoCount > 0) {
                        OutlinedButton(
                            onClick = onUndoCustomization,
                            modifier = Modifier.testTag("qs_undo_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Отмена ($undoCount)")
                        }
                    }
                    OutlinedButton(
                        onClick = onLockWorkspace,
                        modifier = Modifier.testTag("qs_lock_overlay_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Блок")
                    }
                }
            }
        }
        item {
            Text(
                text = "Умный фокус (${smartResolution.activeBadge})",
                style = MaterialTheme.typography.titleMedium,
                color = atelier.ink
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FocusProfileMode.entries) { mode ->
                    FilterChip(
                        selected = currentFocusMode == mode,
                        onClick = { onSetFocusProfileMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("qs_focus_${mode.name}")
                    )
                }
            }
        }
        item {
            Text("Макет рабочего стола", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DesktopLayoutMode.entries) { mode ->
                    FilterChip(
                        selected = metro.desktopLayout == mode.name,
                        onClick = { onSetDesktopLayout(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("qs_layout_${mode.name}")
                    )
                }
            }
        }
        item {
            Text("Стиль плиток Lumia", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MetroTileStyle.entries) { st ->
                    FilterChip(
                        selected = metro.tileStyle == st.name,
                        onClick = { onSetMetroTileStyle(st) },
                        label = { Text(st.label) }
                    )
                }
            }
        }
        item {
            Text("Форма и цвет иконок", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconShapeOption.entries) { shape ->
                    FilterChip(
                        selected = profile.iconShape == shape.name,
                        onClick = { onSetIconShape(shape) },
                        label = { Text(shape.label) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconTintMode.entries) { mode ->
                    FilterChip(
                        selected = metro.iconTintMode == mode.name,
                        onClick = { onSetIconTintMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = atelier.accent)
                    Spacer(Modifier.width(10.dp))
                    Text("Тёмный режим", color = atelier.ink)
                }
                Switch(checked = profile.darkMode, onCheckedChange = { onToggleDarkMode() }, modifier = Modifier.testTag("qs_dark_switch"))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = atelier.accent)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Режим минимализма", color = atelier.ink)
                        Text("Скрыть системные подписи и рамки", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                }
                Switch(checked = profile.minimalMode, onCheckedChange = { onToggleMinimalMode() }, modifier = Modifier.testTag("qs_minimal_switch"))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BatterySaver, contentDescription = null, tint = atelier.secondaryAccent)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Энергосбережение GPU", color = atelier.ink)
                        Text("Отключает шейдеры, обои и эффекты", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                }
                Switch(checked = profile.gpuSaverMode, onCheckedChange = { onToggleGpuSaver() }, modifier = Modifier.testTag("qs_gpu_switch"))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Гармоничные опции Ателье", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.SwipeDown, contentDescription = null, tint = atelier.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Управление одной рукой", color = atelier.ink)
                    }
                    Switch(checked = metro.reachabilityEnabled, onCheckedChange = onSetReachabilityEnabled, modifier = Modifier.testTag("qs_reachability_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.ViewSidebar, contentDescription = null, tint = atelier.accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Боковая панель (Adaptive Rail)", color = atelier.ink)
                    }
                    Switch(checked = metro.adaptiveRailEnabled, onCheckedChange = onSetAdaptiveRailEnabled, modifier = Modifier.testTag("qs_rail_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = atelier.accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Тиснение бумаги Letterpress", color = atelier.ink)
                    }
                    Switch(checked = metro.letterpressEnabled, onCheckedChange = onSetLetterpressEnabled, modifier = Modifier.testTag("qs_letterpress_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = atelier.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Monet оттенок обоев", color = atelier.ink)
                    }
                    Switch(checked = metro.monetTintEnabled, onCheckedChange = onSetMonetTintEnabled, modifier = Modifier.testTag("qs_monet_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = atelier.secondaryAccent)
                        Spacer(Modifier.width(10.dp))
                        Text("Штампы мастерской на столе", color = atelier.ink)
                    }
                    Switch(checked = metro.stampsOverlayEnabled, onCheckedChange = onSetStampsOverlayEnabled, modifier = Modifier.testTag("qs_stamps_switch"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onApplyMonetFromWallpaper, modifier = Modifier.weight(1f).testTag("qs_apply_monet_button")) {
                        Text("Monet из обоев", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(onClick = onOpenStampEditor, modifier = Modifier.weight(1f).testTag("qs_edit_stamps_button")) {
                        Text("Штампы...", maxLines = 1)
                    }
                }
            }
        }
        item {
            Text("5 сеток иконок", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GridCatalog.grids) { grid ->
                    FilterChip(
                        selected = profile.gridIndex == grid.index,
                        onClick = { onSelectGrid(grid.index) },
                        label = { Text(grid.title) }
                    )
                }
            }
        }
        item {
            Text("Анимация переходов между столами", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DesktopTransitionStyle.entries) { style ->
                    FilterChip(
                        selected = profile.transitionStyle == style.name,
                        onClick = { onSelectTransition(style) },
                        label = { Text(style.label) }
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroButtonTooltipBox(
                    tooltipTitle = "Экраны блокировки",
                    tooltipText = "Открывает выбор стиля часов, шрифта и печати на экране блокировки.",
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedButton(onClick = onOpenLockScreens, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Блокировка")
                    }
                }
                MetroButtonTooltipBox(
                    tooltipTitle = "Хаб студии",
                    tooltipText = "Переход к плиточному хабу кастомизации иконок, тем, сеток и обоев.",
                    modifier = Modifier.weight(1f)
                ) {
                    Button(onClick = onOpenHub, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Хаб студии")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenWinSettings,
                    modifier = Modifier.weight(1f).testTag("qs_win_settings_button")
                ) {
                    Text("Параметры Win", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.weight(1f).testTag("qs_guide_button")
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Гид", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onAutoGroupCategoryFolders,
                modifier = Modifier.fillMaxWidth().testTag("qs_auto_categorize_folders_button")
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Авто-папки по категориям (Firestore)")
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onOpenShareApk,
                modifier = Modifier.fillMaxWidth().testTag("qs_share_friend_button")
            ) {
                Text("Понравилось приложение? Посоветуй другу! 😀")
            }
        }
        item {
            if (isLocalPreview) {
                Button(
                    onClick = onSwitchToGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().testTag("qs_google_signin_button")
                ) {
                    Text("Войти через Google (для облака и чата)")
                }
            } else {
                TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = atelier.secondaryAccent)
                    Spacer(Modifier.width(8.dp))
                    Text("Выйти из аккаунта Google", color = atelier.secondaryAccent)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FolderCreatorDialog(
    installedApps: List<InstalledApp>,
    existingFolders: List<LauncherFolder>,
    lockedParentFolder: LauncherFolder?,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String, entries: List<String>, parentFolderId: String?, vaultLocked: Boolean) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var name by remember { mutableStateOf(if (lockedParentFolder != null) "Подпапка" else "Мастерская") }
    var selectedColor by remember { mutableStateOf(ThemeCatalog.accentSwatches.first()) }
    var chosenParentId by remember(lockedParentFolder) { mutableStateOf(lockedParentFolder?.id) }
    var vaultLocked by remember { mutableStateOf(false) }
    val selectedEntries = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = atelier.surface,
        title = {
            Text(
                text = if (lockedParentFolder != null) "Новая папка внутри «${lockedParentFolder.name}»" else "Создать папку",
                color = atelier.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название папки") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("folder_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Сейф-папка (ПИН / Биометрия)", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                        Text("Требовать замок при открытии", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                    Switch(
                        checked = vaultLocked,
                        onCheckedChange = { vaultLocked = it },
                        modifier = Modifier.testTag("folder_vault_switch")
                    )
                }

                if (lockedParentFolder == null && existingFolders.isNotEmpty()) {
                    Text("Размещение (папка в папке):", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = chosenParentId == null,
                                onClick = { chosenParentId = null },
                                label = { Text("На рабочий стол") }
                            )
                        }
                        items(existingFolders, key = { "parent_${it.id}" }) { parent ->
                            FilterChip(
                                selected = chosenParentId == parent.id,
                                onClick = { chosenParentId = parent.id },
                                label = { Text("Внутри «${parent.name}»") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeCatalog.accentSwatches.take(6).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (selectedColor == hex) 2.5.dp else 1.dp,
                                    color = atelier.ink,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                Text("Вложить приложения или папки:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                LazyColumn(modifier = Modifier.height(160.dp)) {
                    val nestableFolders = existingFolders.filter { it.id != chosenParentId }
                    items(nestableFolders, key = { "nest_${it.id}" }) { sub ->
                        val ref = "$NESTED_FOLDER_PREFIX${sub.id}"
                        val checked = ref in selectedEntries
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedEntries.remove(ref)
                                    else selectedEntries.add(ref)
                                }
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Папка: ${sub.name}", color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(if (checked) "✓" else "+", color = atelier.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(installedApps.take(30), key = { it.packageName }) { app ->
                        val checked = app.packageName in selectedEntries
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedEntries.remove(app.packageName)
                                    else selectedEntries.add(app.packageName)
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (checked) "✓" else "+", color = atelier.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Папка" },
                        selectedColor,
                        selectedEntries.toList(),
                        chosenParentId,
                        vaultLocked
                    )
                },
                modifier = Modifier.testTag("confirm_create_folder")
            ) {
                Text("Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
private fun VoiceControlSheet(
    onExecuteCommand: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var commandText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Нажмите микрофон или введите команду") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun startListening() {
        val sr = speechRecognizer ?: run {
            statusText = "Распознавание речи недоступно — используйте быстрые команды ниже"
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true; statusText = "Слушаю..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false; statusText = "Повторите или введите текстом" }
            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    commandText = text
                    onExecuteCommand(text)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
        }
        sr.startListening(intent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else statusText = "Доступ к микрофону отклонён"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Голосовое управление", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
        Text(statusText, style = MaterialTheme.typography.bodyMedium, color = atelier.ink.copy(alpha = 0.7f))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (granted) startListening() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isListening) atelier.secondaryAccent else atelier.accent
                ),
                modifier = Modifier.height(52.dp).testTag("voice_mic_trigger")
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Слушать")
                Spacer(Modifier.width(6.dp))
                Text(if (isListening) "Слушаю..." else "Говорить")
            }

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = { Text("Команда...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        if (commandText.isNotBlank()) {
            Button(
                onClick = { onExecuteCommand(commandText) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выполнить команду")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val presets = listOf(
                "Открой фоторедактор",
                "Включи тёмную тему",
                "Режим минимализма",
                "Энергосбережение GPU",
                "Экраны блокировки",
                "Облачный чат"
            )
            items(presets) { preset ->
                FilterChip(
                    selected = false,
                    onClick = { onExecuteCommand(preset) },
                    label = { Text(preset) }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

fun resolveComposeIconShape(option: IconShapeOption): Shape = when (option) {
    IconShapeOption.CIRCLE -> CircleShape
    IconShapeOption.SQUIRCLE -> RoundedCornerShape(18.dp)
    IconShapeOption.STAMP -> CutCornerShape(8.dp)
    IconShapeOption.SQUARE -> RoundedCornerShape(4.dp)
    IconShapeOption.TEARDROP -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
}
