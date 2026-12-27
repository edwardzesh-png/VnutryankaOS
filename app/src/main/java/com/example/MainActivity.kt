package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.LauncherRepository
import com.example.data.local.DeviceAppsRepository
import com.example.data.local.LocalCachedSettings
import com.example.data.local.LocalPreferencesStore
import com.example.data.model.LauncherProfile
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.colorToHex
import com.example.system.LauncherAppWidgetManager
import com.example.system.MediaSessionBridge
import com.example.system.SystemIntegrationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.common.SystemIntegrationPromptDialog
import com.example.ui.launcher.LauncherDesktopScreen
import com.example.ui.launcher.LiquidGlassLockScreen
import com.example.ui.navigation.VnutryankaNavigationShell
import com.example.ui.studio.CloudSyncAndChatScreen
import com.example.ui.studio.CustomizationHubScreen
import com.example.ui.studio.IconEditorScreen
import com.example.ui.studio.InteractiveLauncherGuideScreen
import com.example.ui.studio.LockScreenStudioScreen
import com.example.ui.studio.PhotoEditorScreen
import com.example.ui.studio.ThemeAndWidgetsEditorScreen
import com.example.ui.studio.ThemedSystemAppsScreen
import com.example.ui.studio.ThemesManagerScreen
import com.example.ui.studio.WidgetsAndExtensionsScreen
import com.example.ui.studio.WinSettingsScreen
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.VnutryankaFrostedBackdrop
import com.example.ui.theme.VnutryankaTheme
import com.example.viewmodel.CollabChatViewModel
import com.example.viewmodel.LauncherViewModel
import com.example.viewmodel.PhotoEditorViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private var inviteDeepLinkCode by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        extractInviteCode(intent)
        setContent {
            VnutryankaRoot(
                pendingInviteCode = inviteDeepLinkCode,
                onConsumedInvite = { inviteDeepLinkCode = null }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        LauncherAppWidgetManager.startListening(this)
        MediaSessionBridge.attach(this)
    }

    override fun onStop() {
        LauncherAppWidgetManager.stopListening(this)
        super.onStop()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractInviteCode(intent)
    }

    private fun extractInviteCode(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "vnutryanka" && data.host == "chat") {
            val code = data.lastPathSegment?.trim()
            if (!code.isNullOrBlank()) {
                inviteDeepLinkCode = code
            }
        }
    }
}

@Composable
fun VnutryankaRoot(
    pendingInviteCode: String?,
    onConsumedInvite: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val rootPrefs = remember(context) { LocalPreferencesStore(context.applicationContext) }
    val loadedSettings by rootPrefs.cachedSettings
        .map<LocalCachedSettings, LocalCachedSettings?> { it }
        .collectAsStateWithLifecycle(initialValue = null)

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var autoSignInChecked by remember { mutableStateOf(Firebase.auth.currentUser != null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                scope.launch { rootPrefs.saveLocalOfflineMode(false) }
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    scope.launch { rootPrefs.saveLocalOfflineMode(false) }
                    autoSignInChecked = true
                },
                onUnauthenticated = {
                    autoSignInChecked = true
                },
                scope = scope
            )
        }
    }

    val user = currentUser
    val effectiveSettings = loadedSettings ?: LocalCachedSettings()
    val rootTheme = ThemeCatalog.byId(effectiveSettings.activeThemeId)

    if (!autoSignInChecked || loadedSettings == null) {
        VnutryankaTheme(
            theme = rootTheme,
            darkTheme = effectiveSettings.darkMode,
            customPrimaryHex = effectiveSettings.customPrimaryHex,
            customAccentHex = effectiveSettings.customAccentHex.ifBlank { null },
            customBackgroundHex = effectiveSettings.customBackgroundHex,
            customSurfaceHex = effectiveSettings.customSurfaceHex,
            customInkHex = effectiveSettings.customInkHex,
            studioStyleId = effectiveSettings.studioStyleId,
            studioChromePaletteId = effectiveSettings.studioChromePaletteId
        ) {
            VnutryankaFrostedBackdrop(
                isDark = effectiveSettings.darkMode,
                accentColor = LiquidGlassDefaults.SignatureCobalt
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LiquidGlassDefaults.SignatureCobalt)
                }
            }
        }
    } else if (user == null && !effectiveSettings.localOfflineMode) {
        VnutryankaTheme(
            theme = rootTheme,
            darkTheme = effectiveSettings.darkMode,
            customPrimaryHex = effectiveSettings.customPrimaryHex,
            customAccentHex = effectiveSettings.customAccentHex.ifBlank { null },
            customBackgroundHex = effectiveSettings.customBackgroundHex,
            customSurfaceHex = effectiveSettings.customSurfaceHex,
            customInkHex = effectiveSettings.customInkHex,
            studioStyleId = effectiveSettings.studioStyleId,
            studioChromePaletteId = effectiveSettings.studioChromePaletteId
        ) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    scope.launch { rootPrefs.saveLocalOfflineMode(false) }
                },
                onContinueLocalOffline = {
                    scope.launch { rootPrefs.saveLocalOfflineMode(true) }
                }
            )
        }
    } else {
        val isLocalPreview = user == null
        val uid = user?.uid ?: "local_offline_user"
        val displayName = user?.displayName ?: "Локальный профиль"
        key(uid) {
            AuthenticatedLauncherApp(
                currentUserId = uid,
                initialDisplayName = displayName,
                isLocalPreview = isLocalPreview,
                initialLockRequired = effectiveSettings.lockOnLaunchEnabled,
                pendingInviteCode = pendingInviteCode,
                onConsumedInvite = onConsumedInvite,
                onSwitchToGoogleSignIn = {
                    scope.launch { rootPrefs.saveLocalOfflineMode(false) }
                },
                onGoogleAuthSuccess = {
                    currentUser = Firebase.auth.currentUser
                    scope.launch { rootPrefs.saveLocalOfflineMode(false) }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedLauncherApp(
    currentUserId: String,
    initialDisplayName: String,
    isLocalPreview: Boolean,
    initialLockRequired: Boolean,
    pendingInviteCode: String?,
    onConsumedInvite: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onGoogleAuthSuccess: () -> Unit
) {
    val launcherViewModel: LauncherViewModel = viewModel(
        key = "${currentUserId}_$isLocalPreview",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = if (isLocalPreview) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    LauncherRepository(FirebaseFirestore.getInstance(databaseId))
                }
                LauncherViewModel(
                    repository = repo,
                    deviceAppsRepository = DeviceAppsRepository(app),
                    localPrefs = LocalPreferencesStore(app),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val chatViewModel: CollabChatViewModel = viewModel(
        key = "chat_${currentUserId}_$isLocalPreview",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val repo = if (isLocalPreview) {
                    null
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    LauncherRepository(FirebaseFirestore.getInstance(databaseId))
                }
                CollabChatViewModel(
                    repository = repo,
                    currentUserId = currentUserId
                )
            }
        }
    )

    val photoEditorViewModel: PhotoEditorViewModel = viewModel(key = "photo_$currentUserId")

    val profileState by launcherViewModel.profileState.collectAsStateWithLifecycle()
    val foldersState by launcherViewModel.foldersState.collectAsStateWithLifecycle()
    val customThemesState by launcherViewModel.customThemesState.collectAsStateWithLifecycle()
    val widgetsState by launcherViewModel.widgetsState.collectAsStateWithLifecycle()
    val extensionsState by launcherViewModel.extensionsState.collectAsStateWithLifecycle()
    val backupsState by launcherViewModel.backupsState.collectAsStateWithLifecycle()
    val syncTelemetry by launcherViewModel.syncTelemetry.collectAsStateWithLifecycle()
    val installedApps by launcherViewModel.installedApps.collectAsStateWithLifecycle()
    val systemWidgets by launcherViewModel.systemWidgets.collectAsStateWithLifecycle()
    val destination by launcherViewModel.destination.collectAsStateWithLifecycle()
    val statusBanner by launcherViewModel.statusBanner.collectAsStateWithLifecycle()
    val activeStickers by launcherViewModel.activeStickers.collectAsStateWithLifecycle()
    val customWallpaperPath by launcherViewModel.customWallpaperUri.collectAsStateWithLifecycle()
    val metroSettings by launcherViewModel.metroSettings.collectAsStateWithLifecycle()
    val liveAcrylicTuning by launcherViewModel.liveAcrylicTuning.collectAsStateWithLifecycle()
    val effectiveAcrylicTuning = liveAcrylicTuning ?: metroSettings.toAcrylicTuningConfig()
    val liveParticleConfig by launcherViewModel.liveParticleConfig.collectAsStateWithLifecycle()
    val effectiveParticleConfig = liveParticleConfig ?: metroSettings.toParticleWallpaperConfig()
    val hasCustomPhotoWallpaper = !customWallpaperPath.isNullOrBlank()
    val pendingSystemAppTab by launcherViewModel.pendingSystemAppTab.collectAsStateWithLifecycle()
    val undoCount by launcherViewModel.undoCount.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var sessionLocked by rememberSaveable(currentUserId) { mutableStateOf(initialLockRequired) }

    LaunchedEffect(Unit) {
        launcherViewModel.attachAppContext(context)
        launcherViewModel.applySmartFocusIfNeeded(context)
    }

    LaunchedEffect(pendingInviteCode) {
        if (!pendingInviteCode.isNullOrBlank()) {
            launcherViewModel.navigateTo(StudioDestination.CLOUD_CHAT)
        }
    }

    val rawProfile = (profileState as? UiState.Success)?.data ?: LauncherProfile(userId = currentUserId, displayName = initialDisplayName)
    val profile = rawProfile.copy(
        fontStyle = metroSettings.fontFamilyKey.ifBlank { rawProfile.fontStyle },
        iconShape = metroSettings.iconShape.ifBlank { rawProfile.iconShape }
    )
    LaunchedEffect(currentUserId, profile.activeThemeId) {
        launcherViewModel.maybeRunAutoBackup(context, profile)
    }
    val activeBuiltIn = ThemeCatalog.byId(profile.activeThemeId)

    VnutryankaTheme(
        theme = activeBuiltIn,
        darkTheme = profile.darkMode,
        customPrimaryHex = metroSettings.customPrimaryHex,
        customAccentHex = metroSettings.customAccentHex.ifBlank { profile.accentHex },
        customBackgroundHex = metroSettings.customBackgroundHex,
        customSurfaceHex = metroSettings.customSurfaceHex,
        customInkHex = metroSettings.customInkHex,
        fontKey = profile.fontStyle,
        studioStyleId = metroSettings.studioStyleId,
        studioChromePaletteId = metroSettings.studioChromePaletteId,
        acrylicTuning = effectiveAcrylicTuning
    ) {
        VnutryankaNavigationShell(
            currentDestination = destination,
            profile = profile,
            metro = metroSettings,
            isLocalPreview = isLocalPreview,
            undoCount = undoCount,
            backupsCount = (backupsState as? UiState.Success)?.data?.size ?: 0,
            onNavigate = { dest -> launcherViewModel.navigateTo(dest) },
            onUndo = { launcherViewModel.undoLastCustomization() },
            onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
            onCycleDesignDirection = { launcherViewModel.cycleDesignDirection() },
            onOpenSyncDashboard = { launcherViewModel.navigateTo(StudioDestination.WIN_SETTINGS) }
        ) {
            when (destination) {
                StudioDestination.DESKTOP -> LauncherDesktopScreen(
                profile = profile,
                metro = metroSettings,
                isLocalPreview = isLocalPreview,
                installedApps = installedApps,
                folders = (foldersState as? UiState.Success)?.data ?: emptyList(),
                customWidgets = (widgetsState as? UiState.Success)?.data ?: emptyList(),
                activeStickers = activeStickers,
                customWallpaperPath = customWallpaperPath,
                statusBanner = statusBanner,
                onDismissBanner = { launcherViewModel.clearBanner() },
                onLaunchApp = { pkg -> launcherViewModel.launchInstalledApp(pkg) },
                onNavigate = { dest -> launcherViewModel.navigateTo(dest) },
                onToggleMinimalMode = { launcherViewModel.toggleMinimalMode(profile.minimalMode) },
                onToggleGpuSaver = { launcherViewModel.toggleGpuSaverMode(profile.gpuSaverMode) },
                onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
                onSelectGrid = { idx -> launcherViewModel.setGridIndex(idx) },
                onSelectTransition = { style -> launcherViewModel.setTransitionStyle(style) },
                onSetDesktopLayout = { mode -> launcherViewModel.setDesktopLayout(mode) },
                onSetMetroTileStyle = { style -> launcherViewModel.setMetroTileStyle(style) },
                onSetTileCornerDp = { dp -> launcherViewModel.setTileCornerDp(dp) },
                onSetIconShape = { shape -> launcherViewModel.setIconShape(shape) },
                onSetIconTintMode = { mode -> launcherViewModel.setIconTintMode(mode) },
                onSetIconScale = { scale -> launcherViewModel.setIconScale(scale) },
                onSetTileSize = { key, size -> launcherViewModel.setTileSize(key, size) },
                onCreateOrUpdateFolder = { name, colorHex, pkgs, id, parentId, vaultLocked ->
                    launcherViewModel.createOrUpdateFolder(name, colorHex, pkgs, id, parentId, vaultLocked)
                },
                onDeleteFolder = { id -> launcherViewModel.deleteFolder(id) },
                onToggleFolderVault = { folderId, locked -> launcherViewModel.setFolderVaultLocked(folderId, locked) },
                onRecordPinFailure = { launcherViewModel.recordPinFailure() },
                onResetPinFailures = { launcherViewModel.resetPinFailures() },
                onSetFocusProfileMode = { mode -> launcherViewModel.setFocusProfileMode(mode, context) },
                onRemoveBoundAppWidget = { widgetId -> launcherViewModel.removeBoundAppWidgetId(widgetId, context) },
                onAddCustomWidget = { title, type, dev, accent, body, cols, rows ->
                    launcherViewModel.addCustomWidget(title, type, dev, accent, body, cols, rows)
                },
                onUpdateCustomWidget = { widget -> launcherViewModel.updateCustomWidget(widget) },
                onDeleteCustomWidget = { id -> launcherViewModel.deleteWidget(id) },
                onOpenSystemApp = { tab -> launcherViewModel.openSystemApp(tab) },
                undoCount = undoCount,
                onUndoCustomization = { launcherViewModel.undoLastCustomization() },
                onSetAdaptiveRailEnabled = { enabled -> launcherViewModel.setAdaptiveRailEnabled(enabled) },
                onSetLetterpressEnabled = { enabled -> launcherViewModel.setLetterpressEnabled(enabled) },
                onSetMonetTintEnabled = { enabled -> launcherViewModel.setMonetTintEnabled(enabled) },
                onSetReachabilityEnabled = { enabled -> launcherViewModel.setReachabilityEnabled(enabled) },
                onSetStampsOverlayEnabled = { enabled -> launcherViewModel.setStampsOverlayEnabled(enabled) },
                onAddOrUpdateWorkshopStamp = { stamp -> launcherViewModel.addOrUpdateWorkshopStamp(stamp) },
                onRemoveWorkshopStamp = { id -> launcherViewModel.removeWorkshopStamp(id) },
                onApplySavedPalette = { preset -> launcherViewModel.applySavedPalettePreset(preset) },
                onSavePalettePreset = {
                    val pal = activeBuiltIn.resolvePalette(
                        isDark = profile.darkMode,
                        customPrimaryHex = metroSettings.customPrimaryHex,
                        customAccentHex = metroSettings.customAccentHex.ifBlank { profile.accentHex },
                        customBackgroundHex = metroSettings.customBackgroundHex,
                        customSurfaceHex = metroSettings.customSurfaceHex,
                        customInkHex = metroSettings.customInkHex
                    )
                    launcherViewModel.saveCurrentPaletteAsPreset(
                        name = activeBuiltIn.name,
                        primaryHex = colorToHex(pal.primary),
                        accentHex = colorToHex(pal.accent),
                        backgroundHex = colorToHex(pal.background),
                        surfaceHex = colorToHex(pal.surface),
                        inkHex = colorToHex(pal.ink),
                        darkMode = profile.darkMode
                    )
                },
                onApplyMonetFromWallpaper = {
                    launcherViewModel.applyMonetFromWallpaper(customWallpaperPath, profile.wallpaperStyle)
                },
                onVoiceCommand = { cmd -> launcherViewModel.executeVoiceCommand(cmd, profile) },
                onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                onNotify = { msg -> launcherViewModel.postBanner(msg) },
                onAutoGroupCategoryFolders = { launcherViewModel.autoCategorizeAndGroupFolders() },
                onReassignAppCategory = { app, category -> launcherViewModel.reassignAppCategory(app, category) },
                onTogglePinnedRailApp = { pkg -> launcherViewModel.togglePinnedRailApp(pkg) },
                onMovePinnedRailApp = { pkg, delta -> launcherViewModel.movePinnedRailApp(pkg, delta) },
                onSetPinnedRailPackages = { pkgs -> launcherViewModel.setPinnedRailPackages(pkgs) },
                onSetTaskbarColorHex = { hex -> launcherViewModel.setTaskbarColorHex(hex) },
                onSetHideTaskbarIcons = { hide -> launcherViewModel.setHideTaskbarIcons(hide) },
                onSetEnableStartMenu = { enabled -> launcherViewModel.setEnableStartMenu(enabled) },
                onSetTaskbarAlignment = { align -> launcherViewModel.setTaskbarAlignment(align) },
                onSetTaskbarAcrylicEnabled = { enabled -> launcherViewModel.setTaskbarAcrylicEnabled(enabled) },
                onSetTaskbarOpacity = { opacity -> launcherViewModel.setTaskbarOpacity(opacity) },
                onSetTaskbarCompact = { compact -> launcherViewModel.setTaskbarCompact(compact) },
                onSetTaskbarShowLabels = { show -> launcherViewModel.setTaskbarShowLabels(show) },
                onSaveWin11TileOrder = { keys -> launcherViewModel.saveWin11TileOrder(keys) },
                onResetWin11TileOrder = { launcherViewModel.resetWin11TileOrder() },
                backupsState = backupsState,
                syncTelemetry = syncTelemetry,
                customThemesCount = (customThemesState as? UiState.Success)?.data?.size ?: 0,
                widgetsCount = (widgetsState as? UiState.Success)?.data?.size ?: 0,
                onCreateBackup = { label -> launcherViewModel.createCloudBackup(label, profile) },
                onRestoreBackup = { backup -> launcherViewModel.restoreCloudBackup(backup) },
                onDeleteBackup = { id -> launcherViewModel.deleteBackup(id) },
                onUpdateBackupToggles = { auto, themes, layout, folders, wifi ->
                    launcherViewModel.updateBackupToggles(
                        autoBackup = auto,
                        backupThemes = themes,
                        backupLayout = layout,
                        backupFolders = folders,
                        wifiOnly = wifi
                    )
                },
                onRetrySync = { launcherViewModel.retryBackupsSync() },
                particleConfig = effectiveParticleConfig
            )

            StudioDestination.HUB -> CustomizationHubScreen(
                profile = profile,
                metro = metroSettings,
                undoCount = undoCount,
                onUndoCustomization = { launcherViewModel.undoLastCustomization() },
                onSetLetterpressEnabled = { enabled -> launcherViewModel.setLetterpressEnabled(enabled) },
                onSetAdaptiveRailEnabled = { enabled -> launcherViewModel.setAdaptiveRailEnabled(enabled) },
                onSetMonetTintEnabled = { enabled -> launcherViewModel.setMonetTintEnabled(enabled) },
                onSetStampsOverlayEnabled = { enabled -> launcherViewModel.setStampsOverlayEnabled(enabled) },
                onBackToDesktop = { launcherViewModel.navigateTo(StudioDestination.DESKTOP) },
                onNavigate = { dest -> launcherViewModel.navigateTo(dest) },
                onUpdateGesture = { key, action ->
                    launcherViewModel.updateGesture(key, action, profile.gestures)
                },
                onSelectGrid = { idx -> launcherViewModel.setGridIndex(idx) },
                onSetIconShape = { shape -> launcherViewModel.setIconShape(shape) },
                onSetAccentHex = { hex -> launcherViewModel.setAccentHex(hex) },
                onSetCustomPaletteColors = { accent, bg, surface, ink ->
                    launcherViewModel.setCustomPaletteColors(
                        accentHex = accent,
                        backgroundHex = bg,
                        surfaceHex = surface,
                        inkHex = ink
                    )
                },
                onSetDesktopLayout = { mode -> launcherViewModel.setDesktopLayout(mode) },
                onSetMetroTileStyle = { style -> launcherViewModel.setMetroTileStyle(style) },
                onSetTileCornerDp = { dp -> launcherViewModel.setTileCornerDp(dp) },
                onSetIconTintMode = { mode -> launcherViewModel.setIconTintMode(mode) },
                onSetIconScale = { scale -> launcherViewModel.setIconScale(scale) },
                onSetWallpaperStyle = { wp -> launcherViewModel.setWallpaperStyle(wp) },
                onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
                onSelectStudioStyle = { style -> launcherViewModel.applyStudioDesign2Variant(style) },
                onSelectChromePalette = { paletteId -> launcherViewModel.applyStudioChromePalette(paletteId) },
                onResetStudioDesign2 = { launcherViewModel.resetStudioDesign2Override() },
                particleConfig = effectiveParticleConfig,
                hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                onSelectParticlePreset = { preset -> launcherViewModel.setParticleWallpaperPreset(preset) },
                onPreviewParticleConfig = { cfg -> launcherViewModel.previewParticleConfig(cfg) },
                onCommitParticleConfig = { cfg -> launcherViewModel.commitParticleConfig(cfg) },
                onResetParticleConfig = { launcherViewModel.resetParticleConfig() },
                onClearCustomPhotoWallpaper = { launcherViewModel.clearCustomWallpaper() }
            )

            StudioDestination.THEMES -> ThemesManagerScreen(
                profile = profile,
                metro = metroSettings,
                customThemesState = customThemesState,
                undoCount = undoCount,
                onUndoCustomization = { launcherViewModel.undoLastCustomization() },
                onApplyParsedQrTheme = { parsed -> launcherViewModel.applyParsedQrTheme(parsed) },
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onApplyBuiltInTheme = { theme -> launcherViewModel.applyBuiltInTheme(theme) },
                onApplyCustomTheme = { custom -> launcherViewModel.applyCustomTheme(custom) },
                onSaveCustomTheme = { custom -> launcherViewModel.saveCustomTheme(custom) },
                onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
                onSetAccentHex = { hex -> launcherViewModel.setAccentHex(hex) },
                onSetCustomColors = { accent, bg, surface, ink, primary ->
                    launcherViewModel.setCustomPaletteColors(
                        accentHex = accent,
                        backgroundHex = bg,
                        surfaceHex = surface,
                        inkHex = ink,
                        primaryHex = primary
                    )
                },
                onSetIconShape = { shape -> launcherViewModel.setIconShape(shape) },
                onSetFontStyle = { font -> launcherViewModel.setFontStyle(font) },
                onSetWallpaperStyle = { wp -> launcherViewModel.setWallpaperStyle(wp) },
                onAddSticker = { label -> launcherViewModel.addStickerToDesktop(label) },
                onOpenThemeEditor = { launcherViewModel.navigateTo(StudioDestination.THEME_EDITOR) },
                onNotify = { msg -> launcherViewModel.postBanner(msg) },
                onSelectStudioStyle = { style -> launcherViewModel.applyStudioDesign2Variant(style) },
                onSelectChromePalette = { paletteId -> launcherViewModel.applyStudioChromePalette(paletteId) },
                onResetStudioDesign2 = { launcherViewModel.resetStudioDesign2Override() },
                acrylicTuning = effectiveAcrylicTuning,
                onPreviewAcrylicTuning = { config -> launcherViewModel.previewAcrylicTuning(config) },
                onCommitAcrylicTuning = { config -> launcherViewModel.commitAcrylicTuning(config) },
                onResetAcrylicTuning = { launcherViewModel.resetAcrylicTuning() },
                particleConfig = effectiveParticleConfig,
                hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                onSelectParticlePreset = { preset -> launcherViewModel.setParticleWallpaperPreset(preset) },
                onPreviewParticleConfig = { cfg -> launcherViewModel.previewParticleConfig(cfg) },
                onCommitParticleConfig = { cfg -> launcherViewModel.commitParticleConfig(cfg) },
                onResetParticleConfig = { launcherViewModel.resetParticleConfig() },
                onClearCustomPhotoWallpaper = { launcherViewModel.clearCustomWallpaper() }
            )

            StudioDestination.THEME_EDITOR -> ThemeAndWidgetsEditorScreen(
                profile = profile,
                metro = metroSettings,
                undoCount = undoCount,
                onUndoCustomization = { launcherViewModel.undoLastCustomization() },
                onApplyMonetFromWallpaper = {
                    launcherViewModel.applyMonetFromWallpaper(customWallpaperPath, profile.wallpaperStyle)
                },
                onSaveThemeAndWidgetsConfig = { primary, accent, bg, surface, ink, dark, fontKey, fScale, shape, tint, backing, iScale, borderDp, borderHex, paddingDp, shadow, wCorner, wElev, wAccent, wTrans, tCorner, tStyle, flip, parallax ->
                    launcherViewModel.saveThemeAndWidgetsConfig(
                        primaryHex = primary,
                        accentHex = accent,
                        backgroundHex = bg,
                        surfaceHex = surface,
                        inkHex = ink,
                        darkMode = dark,
                        fontFamilyKey = fontKey,
                        fontScale = fScale,
                        iconShape = shape,
                        iconTintMode = tint,
                        iconBackingStyle = backing,
                        iconScale = iScale,
                        iconBorderDp = borderDp,
                        iconBorderHex = borderHex,
                        iconPaddingDp = paddingDp,
                        iconShadowEnabled = shadow,
                        widgetCornerDp = wCorner,
                        widgetElevationDp = wElev,
                        widgetAccentHex = wAccent,
                        widgetTransparentBg = wTrans,
                        tileCornerDp = tCorner,
                        tileStyle = tStyle,
                        liveTileFlipEnabled = flip,
                        parallaxEnabled = parallax
                    )
                },
                onSaveQuickPreset = { name, primary, accent, bg, surface, ink, dark ->
                    launcherViewModel.saveCurrentPaletteAsPreset(name, primary, accent, bg, surface, ink, dark)
                },
                onApplyQuickPreset = { preset -> launcherViewModel.applySavedPalettePreset(preset) },
                onSelectStudioStyle = { style -> launcherViewModel.applyStudioDesign2Variant(style) },
                onSelectChromePalette = { paletteId -> launcherViewModel.applyStudioChromePalette(paletteId) },
                onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
                onResetStudioDesign2 = { launcherViewModel.resetStudioDesign2Override() },
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) }
            )

            StudioDestination.ICON_EDITOR -> IconEditorScreen(
                profile = profile,
                metro = metroSettings,
                installedApps = installedApps,
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onUpdateGlobalIconConfig = { shape, tintMode, iconScale, backingStyle, borderDp, borderHex, paddingDp, shadowEnabled ->
                    launcherViewModel.updateIconEditorConfig(
                        shape = shape,
                        tintMode = tintMode,
                        iconScale = iconScale,
                        backingStyle = backingStyle,
                        borderDp = borderDp,
                        borderHex = borderHex,
                        paddingDp = paddingDp,
                        shadowEnabled = shadowEnabled
                    )
                },
                onSaveAppOverride = { override -> launcherViewModel.saveAppIconOverride(override) },
                onRemoveAppOverride = { pkg -> launcherViewModel.removeAppIconOverride(pkg) },
                onClearAllOverrides = { launcherViewModel.clearAllIconOverrides() }
            )

            StudioDestination.PHOTO_EDITOR -> PhotoEditorScreen(
                viewModel = photoEditorViewModel,
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onApplyAsWallpaper = { path ->
                    launcherViewModel.setCustomWallpaperPath(path)
                    launcherViewModel.navigateTo(StudioDestination.DESKTOP)
                },
                onOpenIconEditor = { launcherViewModel.navigateTo(StudioDestination.ICON_EDITOR) }
            )

            StudioDestination.LOCK_SCREENS -> LockScreenStudioScreen(
                profile = profile,
                onBack = { launcherViewModel.navigateTo(StudioDestination.DESKTOP) },
                onSelectLockScreenStyle = { idx -> launcherViewModel.setLockScreenStyle(idx) }
            )

            StudioDestination.WIDGETS_EXTENSIONS -> WidgetsAndExtensionsScreen(
                widgetsState = widgetsState,
                extensionsState = extensionsState,
                systemWidgets = systemWidgets,
                boundAppWidgetIds = metroSettings.boundAppWidgetIds,
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onAddCustomWidget = { title, type, dev, accent, body, cols, rows ->
                    launcherViewModel.addCustomWidget(title, type, dev, accent, body, cols, rows)
                },
                onDeleteWidget = { id -> launcherViewModel.deleteWidget(id) },
                onBindAppWidget = { widgetId -> launcherViewModel.addBoundAppWidgetId(widgetId) },
                onRemoveBoundAppWidget = { widgetId -> launcherViewModel.removeBoundAppWidgetId(widgetId, context) },
                onInstallOrToggleExtension = { ext -> launcherViewModel.installOrToggleExtension(ext) }
            )

            StudioDestination.CLOUD_CHAT -> CloudSyncAndChatScreen(
                profile = profile,
                currentUserId = currentUserId,
                isLocalPreview = isLocalPreview,
                backupsState = backupsState,
                chatViewModel = chatViewModel,
                pendingInviteCode = pendingInviteCode,
                onConsumedInvite = onConsumedInvite,
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onCreateBackup = { label -> launcherViewModel.createCloudBackup(label, profile) },
                onRestoreBackup = { bkp -> launcherViewModel.restoreCloudBackup(bkp) },
                onDeleteBackup = { id -> launcherViewModel.deleteBackup(id) },
                onNotify = { msg -> launcherViewModel.postBanner(msg) },
                onGoogleAuthSuccess = onGoogleAuthSuccess
            )

            StudioDestination.GUIDE -> InteractiveLauncherGuideScreen(
                profile = profile,
                metro = metroSettings,
                onBack = { launcherViewModel.navigateTo(StudioDestination.HUB) },
                onNavigate = { dest -> launcherViewModel.navigateTo(dest) },
                onSetIconShape = { shape -> launcherViewModel.setIconShape(shape) },
                onSetIconTintMode = { mode -> launcherViewModel.setIconTintMode(mode) },
                onSetMetroTileStyle = { style -> launcherViewModel.setMetroTileStyle(style) },
                onSelectDesignDirection = { style -> launcherViewModel.applyStudioDesign2Variant(style) },
                onSelectDesktopLayout = { mode -> launcherViewModel.setDesktopLayout(mode) },
                onSelectFontKey = { fontKey -> launcherViewModel.setFontStyle(fontKey) }
            )

            StudioDestination.WIN_SETTINGS -> WinSettingsScreen(
                profile = profile,
                metro = metroSettings,
                isLocalPreview = isLocalPreview,
                onBack = { launcherViewModel.navigateTo(StudioDestination.DESKTOP) },
                onNavigate = { dest -> launcherViewModel.navigateTo(dest) },
                onSetDesktopLayout = { mode -> launcherViewModel.setDesktopLayout(mode) },
                onSelectGrid = { idx -> launcherViewModel.setGridIndex(idx) },
                onSelectTransition = { style -> launcherViewModel.setTransitionStyle(style) },
                onSetIconShape = { shape -> launcherViewModel.setIconShape(shape) },
                onToggleDarkMode = { launcherViewModel.toggleDarkMode(profile.darkMode) },
                onToggleMinimalMode = { launcherViewModel.toggleMinimalMode(profile.minimalMode) },
                onToggleGpuSaver = { launcherViewModel.toggleGpuSaverMode(profile.gpuSaverMode) },
                onSetTaskbarColorHex = { hex -> launcherViewModel.setTaskbarColorHex(hex) },
                onSetHideTaskbarIcons = { hide -> launcherViewModel.setHideTaskbarIcons(hide) },
                onSetEnableStartMenu = { enabled -> launcherViewModel.setEnableStartMenu(enabled) },
                onSetTaskbarAlignment = { align -> launcherViewModel.setTaskbarAlignment(align) },
                onSetTaskbarAcrylicEnabled = { enabled -> launcherViewModel.setTaskbarAcrylicEnabled(enabled) },
                onSetTaskbarOpacity = { opacity -> launcherViewModel.setTaskbarOpacity(opacity) },
                onSetTaskbarCompact = { compact -> launcherViewModel.setTaskbarCompact(compact) },
                onSetTaskbarShowLabels = { show -> launcherViewModel.setTaskbarShowLabels(show) },
                onSetMotionEffectEnabled = { enabled -> launcherViewModel.setMotionEffectEnabled(enabled) },
                onSetLiveTileFlipEnabled = { enabled -> launcherViewModel.setLiveTileFlipEnabled(enabled) },
                onSetParallaxEnabled = { enabled -> launcherViewModel.setParallaxEnabled(enabled) },
                onSetHapticProfile = { hp -> launcherViewModel.setHapticProfile(hp) },
                onSetUiSoundEnabled = { enabled -> launcherViewModel.setUiSoundEnabled(enabled) },
                onSetFocusProfileMode = { mode -> launcherViewModel.setFocusProfileMode(mode, context) },
                undoCount = undoCount,
                onUndoCustomization = { launcherViewModel.undoLastCustomization() },
                onSetAdaptiveRailEnabled = { enabled -> launcherViewModel.setAdaptiveRailEnabled(enabled) },
                onSetLetterpressEnabled = { enabled -> launcherViewModel.setLetterpressEnabled(enabled) },
                onSetMonetTintEnabled = { enabled -> launcherViewModel.setMonetTintEnabled(enabled) },
                onSetReachabilityEnabled = { enabled -> launcherViewModel.setReachabilityEnabled(enabled) },
                onSetStampsOverlayEnabled = { enabled -> launcherViewModel.setStampsOverlayEnabled(enabled) },
                onApplyMonetFromWallpaper = {
                    launcherViewModel.applyMonetFromWallpaper(customWallpaperPath, profile.wallpaperStyle)
                },
                onSetCustomPinCode = { pin -> launcherViewModel.setCustomPinCode(pin) },
                onSetBiometricEnabled = { enabled -> launcherViewModel.setBiometricEnabled(enabled) },
                onSetLockOnLaunchEnabled = { enabled -> launcherViewModel.setLockOnLaunchEnabled(enabled) },
                onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                onNotify = { msg -> launcherViewModel.postBanner(msg) },
                backupsState = backupsState,
                onCreateBackup = { label -> launcherViewModel.createCloudBackup(label, profile) },
                onRestoreBackup = { bkp -> launcherViewModel.restoreCloudBackup(bkp) },
                onDeleteBackup = { id -> launcherViewModel.deleteBackup(id) },
                onUpdateBackupToggles = { auto, themes, layout, folders, wifi ->
                    launcherViewModel.updateBackupToggles(auto, themes, layout, folders, wifi)
                },
                particleConfig = effectiveParticleConfig,
                hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                onSelectParticlePreset = { preset -> launcherViewModel.setParticleWallpaperPreset(preset) },
                onPreviewParticleConfig = { cfg -> launcherViewModel.previewParticleConfig(cfg) },
                onCommitParticleConfig = { cfg -> launcherViewModel.commitParticleConfig(cfg) },
                onResetParticleConfig = { launcherViewModel.resetParticleConfig() },
                onClearCustomPhotoWallpaper = { launcherViewModel.clearCustomWallpaper() }
            )

            StudioDestination.SYSTEM_APPS -> ThemedSystemAppsScreen(
                initialTab = pendingSystemAppTab,
                profile = profile,
                metro = metroSettings,
                onBack = { launcherViewModel.navigateTo(StudioDestination.DESKTOP) },
                onApplyWallpaperPath = { path ->
                    launcherViewModel.setCustomWallpaperPath(path)
                    launcherViewModel.navigateTo(StudioDestination.DESKTOP)
                },
                onNotify = { msg -> launcherViewModel.postBanner(msg) }
            )
        }
    }

        if (!metroSettings.systemPromptShown && !sessionLocked) {
            val integrationStatus = remember(context, metroSettings.systemPromptShown) {
                SystemIntegrationHelper.inspect(context)
            }
            if (!integrationStatus.isDefaultHome ||
                !integrationStatus.isAccessibilityEnabled ||
                !integrationStatus.isNotificationListenerEnabled
            ) {
                SystemIntegrationPromptDialog(
                    onDismiss = { launcherViewModel.markSystemPromptShown() },
                    onOpenSystemApps = {
                        launcherViewModel.markSystemPromptShown()
                        launcherViewModel.openSystemApp(SystemAppTab.DIALER)
                    }
                )
            }
        }

        if (sessionLocked) {
            LiquidGlassLockScreen(
                profile = profile,
                metro = metroSettings,
                onUnlock = { sessionLocked = false },
                onRecordPinFailure = { launcherViewModel.recordPinFailure() },
                onResetPinFailures = { launcherViewModel.resetPinFailures() }
            )
        }
    }
}
