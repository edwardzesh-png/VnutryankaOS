package com.example.viewmodel

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.CloudSyncConnectionState
import com.example.data.firebase.CloudSyncTelemetry
import com.example.data.firebase.LauncherRepository
import com.example.data.local.DeviceAppsRepository
import com.example.data.local.LocalCachedSettings
import com.example.data.local.LocalPreferencesStore
import com.example.data.model.AppCategory
import com.example.data.model.AppCategoryEntry
import com.example.data.model.AppIconOverride
import com.example.data.model.BuiltInTheme
import com.example.data.model.CloudBackup
import com.example.data.model.CustomTheme
import com.example.data.model.CustomWidget
import com.example.data.model.CustomizationSnapshot
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.DesktopTransitionStyle
import com.example.data.model.FocusProfileMode
import com.example.data.model.HapticProfile
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherExtension
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.NESTED_FOLDER_PREFIX
import com.example.data.model.ParsedCrossPlatformTheme
import com.example.data.model.SavedPalettePreset
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.data.model.SystemWidgetSummary
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.WorkshopStampItem
import com.example.system.LauncherAppWidgetManager
import com.example.system.SmartProfileEvaluator
import com.example.ui.theme.AcrylicTuningConfig
import com.example.ui.theme.StudioDesignCatalog
import com.example.ui.theme.StudioStyleId
import com.example.util.AppMetadataCategorizer
import com.example.util.WallpaperMonetExtractor
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class LauncherViewModel(
    private val repository: LauncherRepository?,
    private val deviceAppsRepository: DeviceAppsRepository,
    private val localPrefs: LocalPreferencesStore,
    private val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val isLocalPreview: Boolean get() = repository == null

    private val _localProfile = MutableStateFlow(
        LauncherProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName
        )
    )

    private val _localFolders = MutableStateFlow(
        listOf(
            LauncherFolder(
                id = "preview_folder_atelier",
                userId = currentUserId,
                name = "Мастерская",
                colorHex = "#2B3440",
                packageNames = emptyList(),
                pageIndex = 0
            ),
            LauncherFolder(
                id = "preview_folder_tools",
                userId = currentUserId,
                name = "Инструменты",
                colorHex = "#A6262E",
                packageNames = emptyList(),
                pageIndex = 0
            )
        )
    )

    private val _localCustomThemes = MutableStateFlow<List<CustomTheme>>(emptyList())

    private val _localWidgets = MutableStateFlow(
        listOf(
            CustomWidget(
                id = "preview_widget_note",
                userId = currentUserId,
                title = "V.nutryanka.oS",
                widgetType = "Карточка мастерской",
                developerName = "Внутрянка",
                accentHex = "#2B3440",
                bodyText = "Монохром и плитки Lumia. Удерживайте плитку для настройки.",
                spanCols = 2,
                spanRows = 1
            )
        )
    )

    private val _localExtensions = MutableStateFlow(
        listOf(
            LauncherExtension(
                id = "preview_ext_ink",
                userId = currentUserId,
                name = "Полутоновые фильтры чернил",
                category = "Фильтры и печать",
                version = "1.2.0",
                author = "Мастерская Внутрянка",
                enabled = true,
                configValues = mapOf("description" to "Добавляет газетный растр, виньетку и 7 фильтров в фотостудию.")
            ),
            LauncherExtension(
                id = "preview_ext_gestures",
                userId = currentUserId,
                name = "Жесты Про",
                category = "Макросы жестов",
                version = "2.0.1",
                author = "Мастерская Внутрянка",
                enabled = true,
                configValues = mapOf("description" to "Включает двойной тап, щипок и свайп от края для быстрого доступа.")
            )
        )
    )

    private val _localBackups = MutableStateFlow(
        listOf(
            CloudBackup(
                id = "preview_bkp_initial",
                userId = currentUserId,
                label = "Снимок превью",
                deviceName = "Локальное превью",
                activeThemeId = "vnutryanka_ink_stamp",
                gridIndex = 0,
                summary = "Тема: Монохромная печать · Сетка 1 · Энерго-эко: выкл",
                snapshotData = mapOf(
                    "activeThemeId" to "vnutryanka_ink_stamp",
                    "darkMode" to false,
                    "accentHex" to "#2B3440",
                    "iconShape" to IconShapeOption.STAMP.name,
                    "fontStyle" to "Playfair Display",
                    "gridIndex" to 0,
                    "transitionStyle" to DesktopTransitionStyle.DEPTH.name,
                    "minimalMode" to false,
                    "gpuSaverMode" to false,
                    "lockScreenIndex" to 0,
                    "wallpaperStyle" to "StampInk"
                )
            )
        )
    )

    val profileState: StateFlow<UiState<LauncherProfile>> = if (repository != null) {
        repository.observeProfile(currentUserId)
            .map<LauncherProfile, UiState<LauncherProfile>> { profile ->
                localPrefs.saveLocalFlags(
                    activeThemeId = profile.activeThemeId,
                    darkMode = profile.darkMode,
                    minimalMode = profile.minimalMode,
                    gpuSaverMode = profile.gpuSaverMode
                )
                UiState.Success(profile)
            }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Profile observe error", root)
                emit(UiState.Error(root.message ?: "Ошибка загрузки профиля"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    } else {
        _localProfile
            .map<LauncherProfile, UiState<LauncherProfile>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(_localProfile.value))
    }

    val foldersState: StateFlow<UiState<List<LauncherFolder>>> =
        if (repository != null) observeList(repository.observeFolders(currentUserId), "folders")
        else observeLocalList(_localFolders)

    val customThemesState: StateFlow<UiState<List<CustomTheme>>> =
        if (repository != null) observeList(repository.observeCustomThemes(currentUserId), "customThemes")
        else observeLocalList(_localCustomThemes)

    val widgetsState: StateFlow<UiState<List<CustomWidget>>> =
        if (repository != null) observeList(repository.observeWidgets(currentUserId), "widgets")
        else observeLocalList(_localWidgets)

    val extensionsState: StateFlow<UiState<List<LauncherExtension>>> =
        if (repository != null) observeList(repository.observeExtensions(currentUserId), "extensions")
        else observeLocalList(_localExtensions)

    private val _syncTelemetry = MutableStateFlow(
        if (repository == null) CloudSyncTelemetry(state = CloudSyncConnectionState.OFFLINE_PREVIEW)
        else CloudSyncTelemetry(state = CloudSyncConnectionState.CONNECTING)
    )
    val syncTelemetry: StateFlow<CloudSyncTelemetry> = _syncTelemetry.asStateFlow()

    private val _backupsRetryTrigger = MutableStateFlow(0)

    @Volatile
    private var appContext: Context? = null

    fun attachAppContext(context: Context) {
        appContext = context.applicationContext
    }

    private fun isOnUnmeteredWifi(context: Context? = appContext): Boolean {
        val ctx = context ?: return false
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun retryBackupsSync() {
        if (repository == null) {
            _syncTelemetry.value = CloudSyncTelemetry(
                state = CloudSyncConnectionState.OFFLINE_PREVIEW,
                snapshotCount = _localBackups.value.size
            )
            return
        }
        _syncTelemetry.value = CloudSyncTelemetry(state = CloudSyncConnectionState.CONNECTING)
        _backupsRetryTrigger.update { it + 1 }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val backupsState: StateFlow<UiState<List<CloudBackup>>> =
        if (repository != null) {
            _backupsRetryTrigger.flatMapLatest {
                flow<UiState<List<CloudBackup>>> {
                    emit(UiState.Loading)
                    repository.observeBackupsWithTelemetry(currentUserId).collect { (items, telemetry) ->
                        _syncTelemetry.value = telemetry
                        emit(UiState.Success(items))
                    }
                }.catch { err ->
                    _syncTelemetry.value = CloudSyncTelemetry(state = CloudSyncConnectionState.ERROR)
                    emit(UiState.Error(err.localizedMessage ?: "Ошибка синхронизации backups"))
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        } else {
            observeLocalList(_localBackups)
        }

    private val _localAppCategories = MutableStateFlow<List<AppCategoryEntry>>(emptyList())

    val appCategoriesState: StateFlow<UiState<List<AppCategoryEntry>>> =
        if (repository != null) observeList(repository.observeAppCategories(currentUserId), "appCategories")
        else observeLocalList(_localAppCategories)

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = combine(_installedApps, appCategoriesState) { apps, catState ->
        val entries = (catState as? UiState.Success)?.data.orEmpty()
        if (entries.isEmpty()) apps
        else {
            val byPkg = entries.associateBy { it.packageName }
            apps.map { app ->
                val saved = byPkg[app.packageName]
                if (saved != null && (saved.manualOverride || app.categorySource == "heuristic")) {
                    app.copy(
                        category = AppCategory.fromRaw(saved.category),
                        categorySource = saved.source,
                        manualOverride = saved.manualOverride
                    )
                } else {
                    app
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _systemWidgets = MutableStateFlow<List<SystemWidgetSummary>>(emptyList())
    val systemWidgets: StateFlow<List<SystemWidgetSummary>> = _systemWidgets.asStateFlow()

    private val _destination = MutableStateFlow(StudioDestination.DESKTOP)
    val destination: StateFlow<StudioDestination> = _destination.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _activeStickers = MutableStateFlow(listOf("ВНУТРЯНКА", "EST. 2026"))
    val activeStickers: StateFlow<List<String>> = _activeStickers.asStateFlow()

    private val _customWallpaperUri = MutableStateFlow<String?>(null)
    val customWallpaperUri: StateFlow<String?> = _customWallpaperUri.asStateFlow()

    private val _pendingSystemAppTab = MutableStateFlow(SystemAppTab.DIALER)
    val pendingSystemAppTab: StateFlow<SystemAppTab> = _pendingSystemAppTab.asStateFlow()

    private val undoStack = ArrayDeque<CustomizationSnapshot>()
    private val _undoCount = MutableStateFlow(0)
    val undoCount: StateFlow<Int> = _undoCount.asStateFlow()

    val metroSettings: StateFlow<LocalCachedSettings> = localPrefs.cachedSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalCachedSettings())

    private val _liveAcrylicTuning = MutableStateFlow<AcrylicTuningConfig?>(null)
    val liveAcrylicTuning: StateFlow<AcrylicTuningConfig?> = _liveAcrylicTuning.asStateFlow()

    private val _liveParticleConfig = MutableStateFlow<com.example.ui.wallpaper.ParticleWallpaperConfig?>(null)
    val liveParticleConfig: StateFlow<com.example.ui.wallpaper.ParticleWallpaperConfig?> = _liveParticleConfig.asStateFlow()

    init {
        viewModelScope.launch {
            val cached = runCatching { localPrefs.cachedSettings.first() }.getOrNull()
            if (cached != null) {
                if (!com.example.util.PinSecurityManager.isHashed(cached.customPinCode)) {
                    val plain = cached.customPinCode.ifBlank { com.example.util.PinSecurityManager.DEFAULT_PIN }
                    localPrefs.saveSecurityConfig(
                        customPinCode = com.example.util.PinSecurityManager.hashPin(plain)
                    )
                }
                if (repository == null) {
                    _localProfile.update { current ->
                        current.copy(
                            activeThemeId = cached.activeThemeId,
                            darkMode = cached.darkMode,
                            accentHex = cached.customAccentHex.ifBlank { current.accentHex },
                            minimalMode = cached.minimalMode,
                            gpuSaverMode = cached.gpuSaverMode
                        )
                    }
                }
            }
            if (repository != null) {
                repository.ensureDefaultProfile(currentUserId, initialDisplayName)
            }
        }
        refreshDeviceApps()
    }

    fun refreshDeviceApps() {
        viewModelScope.launch {
            _installedApps.value = deviceAppsRepository.loadInstalledApps()
            _systemWidgets.value = deviceAppsRepository.loadSystemWidgetProviders()
        }
    }

    fun navigateTo(dest: StudioDestination) {
        _destination.value = dest
    }

    fun openSystemApp(tab: SystemAppTab) {
        _pendingSystemAppTab.value = tab
        _destination.value = StudioDestination.SYSTEM_APPS
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun postBanner(msg: String) {
        _statusBanner.value = msg
    }

    fun launchInstalledApp(packageName: String) {
        val ok = deviceAppsRepository.launchApp(packageName)
        if (!ok) {
            _statusBanner.value = "Не удалось запустить приложение"
        } else {
            viewModelScope.launch {
                localPrefs.recordAppLaunch(packageName)
            }
        }
    }

    private fun pushUndoSnapshot(label: String) {
        val curProfile = (profileState.value as? UiState.Success)?.data ?: _localProfile.value
        val curMetro = metroSettings.value
        undoStack.addLast(
            CustomizationSnapshot(
                label = label,
                activeThemeId = curProfile.activeThemeId,
                darkMode = curProfile.darkMode,
                minimalMode = curProfile.minimalMode,
                gpuSaverMode = curProfile.gpuSaverMode,
                accentHex = curProfile.accentHex,
                iconShape = curProfile.iconShape,
                fontStyle = curProfile.fontStyle,
                gridIndex = curProfile.gridIndex,
                wallpaperStyle = curProfile.wallpaperStyle,
                desktopLayout = curMetro.desktopLayout,
                tileStyle = curMetro.tileStyle,
                tileCornerDp = curMetro.tileCornerDp,
                iconTintMode = curMetro.iconTintMode,
                iconScale = curMetro.iconScale,
                customPrimaryHex = curMetro.customPrimaryHex,
                customAccentHex = curMetro.customAccentHex,
                customBackgroundHex = curMetro.customBackgroundHex,
                customSurfaceHex = curMetro.customSurfaceHex,
                customInkHex = curMetro.customInkHex,
                letterpressEnabled = curMetro.letterpressEnabled,
                adaptiveRailEnabled = curMetro.adaptiveRailEnabled,
                monetTintEnabled = curMetro.monetTintEnabled
            )
        )
        while (undoStack.size > 3) undoStack.removeFirst()
        _undoCount.value = undoStack.size
    }

    fun undoLastCustomization() {
        val snap = undoStack.removeLastOrNull() ?: return
        _undoCount.value = undoStack.size
        viewModelScope.launch {
            localPrefs.saveMetroConfig(
                desktopLayout = snap.desktopLayout,
                tileStyle = snap.tileStyle,
                tileCornerDp = snap.tileCornerDp,
                iconTintMode = snap.iconTintMode,
                iconScale = snap.iconScale,
                customPrimaryHex = snap.customPrimaryHex,
                customAccentHex = snap.customAccentHex,
                customBackgroundHex = snap.customBackgroundHex,
                customSurfaceHex = snap.customSurfaceHex,
                customInkHex = snap.customInkHex
            )
            localPrefs.saveHarmonicUiConfig(
                adaptiveRailEnabled = snap.adaptiveRailEnabled,
                letterpressEnabled = snap.letterpressEnabled,
                monetTintEnabled = snap.monetTintEnabled
            )
            if (repository == null) {
                _localProfile.update {
                    it.copy(
                        activeThemeId = snap.activeThemeId,
                        darkMode = snap.darkMode,
                        minimalMode = snap.minimalMode,
                        gpuSaverMode = snap.gpuSaverMode,
                        accentHex = snap.accentHex,
                        iconShape = snap.iconShape,
                        fontStyle = snap.fontStyle,
                        gridIndex = snap.gridIndex,
                        wallpaperStyle = snap.wallpaperStyle
                    )
                }
                persistLocalPreviewFlags()
            } else {
                repository.updateProfileFields(
                    mapOf(
                        "activeThemeId" to snap.activeThemeId,
                        "darkMode" to snap.darkMode,
                        "minimalMode" to snap.minimalMode,
                        "gpuSaverMode" to snap.gpuSaverMode,
                        "accentHex" to snap.accentHex,
                        "iconShape" to snap.iconShape,
                        "fontStyle" to snap.fontStyle,
                        "gridIndex" to snap.gridIndex,
                        "wallpaperStyle" to snap.wallpaperStyle
                    )
                )
            }
            _statusBanner.value = "Отменён шаг: ${snap.label}"
        }
    }

    fun applyBuiltInTheme(theme: BuiltInTheme) {
        pushUndoSnapshot("Тема «${theme.name}»")
        viewModelScope.launch {
            localPrefs.saveStudioDesignConfig(studioStyleId = "", studioChromePaletteId = "")
            localPrefs.saveMetroConfig(
                desktopLayout = theme.defaultDesktopLayout.name,
                tileStyle = theme.defaultTileStyle.name,
                tileCornerDp = theme.defaultTileCornerDp,
                iconTintMode = theme.defaultIconTintMode.name,
                customPrimaryHex = "",
                customAccentHex = "",
                customBackgroundHex = "",
                customSurfaceHex = "",
                customInkHex = ""
            )
            if (repository == null) {
                _localProfile.update {
                    it.copy(
                        activeThemeId = theme.id,
                        darkMode = theme.darkByDefault,
                        accentHex = theme.accentHex,
                        iconShape = theme.defaultIconShape.name,
                        fontStyle = theme.defaultFontKey,
                        wallpaperStyle = theme.defaultWallpaper,
                        gridIndex = theme.defaultGridIndex,
                        transitionStyle = theme.defaultTransition.name,
                        lockScreenIndex = theme.defaultLockScreenIndex,
                        gestures = theme.defaultGestures
                    )
                }
                persistLocalPreviewFlags()
                _statusBanner.value = "Пространство «${theme.name}» применено"
                return@launch
            }

            val res = repository.updateProfileFields(
                mapOf(
                    "activeThemeId" to theme.id,
                    "darkMode" to theme.darkByDefault,
                    "accentHex" to theme.accentHex,
                    "iconShape" to theme.defaultIconShape.name,
                    "fontStyle" to theme.defaultFontKey,
                    "wallpaperStyle" to theme.defaultWallpaper,
                    "gridIndex" to theme.defaultGridIndex,
                    "transitionStyle" to theme.defaultTransition.name,
                    "lockScreenIndex" to theme.defaultLockScreenIndex,
                    "gestures" to theme.defaultGestures
                )
            )
            _statusBanner.value = if (res.isSuccess) "Пространство «${theme.name}» применено"
            else res.exceptionOrNull()?.localizedMessage ?: "Ошибка применения темы"
        }
    }

    fun setCustomPaletteColors(
        accentHex: String? = null,
        backgroundHex: String? = null,
        surfaceHex: String? = null,
        inkHex: String? = null,
        primaryHex: String? = null
    ) {
        pushUndoSnapshot("Изменение палитры")
        viewModelScope.launch {
            accentHex?.let { setAccentHexInternal(it) }
            localPrefs.saveMetroConfig(
                customPrimaryHex = primaryHex,
                customAccentHex = accentHex,
                customBackgroundHex = backgroundHex,
                customSurfaceHex = surfaceHex,
                customInkHex = inkHex
            )
        }
    }

    fun saveGlobalThemePalette(
        primaryHex: String,
        accentHex: String,
        backgroundHex: String? = null,
        surfaceHex: String? = null,
        inkHex: String? = null,
        darkMode: Boolean? = null
    ) {
        pushUndoSnapshot("Редактор цветов")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(
                customPrimaryHex = primaryHex,
                customAccentHex = accentHex,
                customBackgroundHex = backgroundHex,
                customSurfaceHex = surfaceHex,
                customInkHex = inkHex
            )
            if (accentHex.isNotBlank()) {
                updateProfileField("accentHex", accentHex)
            }
            if (darkMode != null) {
                updateProfileField("darkMode", darkMode)
            }
            _statusBanner.value = if (primaryHex.isBlank() && accentHex.isBlank()) {
                "Цвета темы сброшены к стандарту пространства"
            } else {
                "Палитра сохранена в DataStore и применена ко всему лаунчеру"
            }
        }
    }

    fun saveThemeAndWidgetsConfig(
        primaryHex: String? = null,
        accentHex: String? = null,
        backgroundHex: String? = null,
        surfaceHex: String? = null,
        inkHex: String? = null,
        darkMode: Boolean? = null,
        fontFamilyKey: String? = null,
        fontScale: Float? = null,
        iconShape: IconShapeOption? = null,
        iconTintMode: IconTintMode? = null,
        iconBackingStyle: IconBackingStyle? = null,
        iconScale: Float? = null,
        iconBorderDp: Float? = null,
        iconBorderHex: String? = null,
        iconPaddingDp: Int? = null,
        iconShadowEnabled: Boolean? = null,
        widgetCornerDp: Int? = null,
        widgetElevationDp: Int? = null,
        widgetAccentHex: String? = null,
        widgetTransparentBg: Boolean? = null,
        tileCornerDp: Int? = null,
        tileStyle: String? = null,
        liveTileFlipEnabled: Boolean? = null,
        parallaxEnabled: Boolean? = null
    ) {
        pushUndoSnapshot("Редактор темы и виджетов")
        viewModelScope.launch {
            localPrefs.saveThemeAndWidgetsConfig(
                primaryHex = primaryHex,
                accentHex = accentHex,
                backgroundHex = backgroundHex,
                surfaceHex = surfaceHex,
                inkHex = inkHex,
                darkMode = darkMode,
                fontFamilyKey = fontFamilyKey,
                fontScale = fontScale,
                iconShape = iconShape?.name,
                iconTintMode = iconTintMode?.name,
                iconBackingStyle = iconBackingStyle?.name,
                iconScale = iconScale,
                iconBorderDp = iconBorderDp,
                iconBorderHex = iconBorderHex,
                iconPaddingDp = iconPaddingDp,
                iconShadowEnabled = iconShadowEnabled,
                widgetCornerDp = widgetCornerDp,
                widgetElevationDp = widgetElevationDp,
                widgetAccentHex = widgetAccentHex,
                widgetTransparentBg = widgetTransparentBg,
                tileCornerDp = tileCornerDp,
                tileStyle = tileStyle,
                liveTileFlipEnabled = liveTileFlipEnabled,
                parallaxEnabled = parallaxEnabled
            )

            accentHex?.takeIf { it.isNotBlank() }?.let { updateProfileField("accentHex", it) }
            darkMode?.let { updateProfileField("darkMode", it) }
            fontFamilyKey?.takeIf { it.isNotBlank() }?.let { updateProfileField("fontStyle", it) }
            iconShape?.let { updateProfileField("iconShape", it.name) }

            _statusBanner.value = "Тема, иконки, шрифт и виджеты сохранены в DataStore!"
        }
    }

    fun applyParsedQrTheme(parsed: ParsedCrossPlatformTheme) {
        pushUndoSnapshot("QR «${parsed.name}»")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(
                customPrimaryHex = parsed.primaryHex,
                customAccentHex = parsed.accentHex,
                customBackgroundHex = parsed.backgroundHex,
                customSurfaceHex = parsed.surfaceHex,
                customInkHex = parsed.inkHex
            )
            if (repository == null) {
                _localProfile.update {
                    it.copy(
                        activeThemeId = parsed.id,
                        darkMode = parsed.darkMode,
                        accentHex = parsed.accentHex,
                        iconShape = parsed.iconShape,
                        fontStyle = parsed.fontKey,
                        wallpaperStyle = parsed.wallpaperStyle
                    )
                }
                persistLocalPreviewFlags()
            } else {
                repository.updateProfileFields(
                    mapOf(
                        "activeThemeId" to parsed.id,
                        "darkMode" to parsed.darkMode,
                        "accentHex" to parsed.accentHex,
                        "iconShape" to parsed.iconShape,
                        "fontStyle" to parsed.fontKey,
                        "wallpaperStyle" to parsed.wallpaperStyle
                    )
                )
            }
            _statusBanner.value = "Тема «${parsed.name}» загружена из QR"
        }
    }

    fun saveCurrentPaletteAsPreset(
        name: String,
        primaryHex: String,
        accentHex: String,
        backgroundHex: String,
        surfaceHex: String,
        inkHex: String,
        darkMode: Boolean
    ) {
        viewModelScope.launch {
            val existing = metroSettings.value.savedPalettePresets
            val newPreset = SavedPalettePreset(
                id = "preset_${UUID.randomUUID().toString().take(6)}",
                name = name.ifBlank { "Палитра дня" }.take(18),
                primaryHex = primaryHex,
                accentHex = accentHex,
                backgroundHex = backgroundHex,
                surfaceHex = surfaceHex,
                inkHex = inkHex,
                darkMode = darkMode
            )
            val updated = listOf(newPreset) + existing.take(2)
            localPrefs.saveSavedPalettePresets(updated)
            _statusBanner.value = "Палитра «${newPreset.name}» добавлена в быстрый выбор"
        }
    }

    fun applySavedPalettePreset(preset: SavedPalettePreset) {
        saveGlobalThemePalette(
            primaryHex = preset.primaryHex,
            accentHex = preset.accentHex,
            backgroundHex = preset.backgroundHex.ifBlank { null },
            surfaceHex = preset.surfaceHex.ifBlank { null },
            inkHex = preset.inkHex.ifBlank { null },
            darkMode = preset.darkMode
        )
    }

    fun applyMonetFromWallpaper(customPath: String?, wallpaperStyle: String) {
        val monet = run {
            val file = customPath?.let { java.io.File(it) }
            if (file != null && file.exists()) {
                val bmp = runCatching { android.graphics.BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
                if (bmp != null) WallpaperMonetExtractor.extractFromBitmap(bmp)
                else WallpaperMonetExtractor.extractFromWallpaperStyle(wallpaperStyle)
            } else {
                WallpaperMonetExtractor.extractFromWallpaperStyle(wallpaperStyle)
            }
        }
        saveGlobalThemePalette(
            primaryHex = monet.primaryHex,
            accentHex = monet.accentHex
        )
        _statusBanner.value = "Monet Ателье: цвета обоев (${monet.primaryHex} / ${monet.accentHex}) применены"
    }

    fun applyCustomTheme(theme: CustomTheme) {
        pushUndoSnapshot("Пресет «${theme.name}»")
        viewModelScope.launch {
            _activeStickers.value = theme.stickerLabels
            if (repository == null) {
                _localProfile.update {
                    it.copy(
                        activeThemeId = theme.id,
                        darkMode = theme.darkMode,
                        accentHex = theme.accentHex,
                        iconShape = theme.iconShape,
                        fontStyle = theme.fontKey,
                        wallpaperStyle = theme.wallpaperPattern
                    )
                }
                persistLocalPreviewFlags()
                _statusBanner.value = "Применён пресет «${theme.name}»"
                return@launch
            }

            val res = repository.updateProfileFields(
                mapOf(
                    "activeThemeId" to theme.id,
                    "darkMode" to theme.darkMode,
                    "accentHex" to theme.accentHex,
                    "iconShape" to theme.iconShape,
                    "fontStyle" to theme.fontKey,
                    "wallpaperStyle" to theme.wallpaperPattern
                )
            )
            _statusBanner.value = if (res.isSuccess) "Применён пресет «${theme.name}»"
            else "Не удалось применить пресет"
        }
    }

    fun toggleDarkMode(currentDark: Boolean) {
        pushUndoSnapshot("Тёмная тема")
        updateProfileField("darkMode", !currentDark)
    }

    fun toggleMinimalMode(currentMinimal: Boolean) {
        pushUndoSnapshot("Минимализм")
        updateProfileField("minimalMode", !currentMinimal)
    }

    fun toggleGpuSaverMode(currentGpuSaver: Boolean) {
        pushUndoSnapshot("Энергосбережение GPU")
        updateProfileField("gpuSaverMode", !currentGpuSaver)
    }

    fun setGridIndex(index: Int) {
        pushUndoSnapshot("Сетка экрана")
        updateProfileField("gridIndex", index.coerceIn(0, 4))
    }

    private fun setAccentHexInternal(hex: String) {
        updateProfileField("accentHex", hex)
    }

    fun setAccentHex(hex: String) {
        pushUndoSnapshot("Цвет акцента")
        updateProfileField("accentHex", hex)
    }

    fun setIconShape(shape: IconShapeOption) {
        pushUndoSnapshot("Форма иконок")
        viewModelScope.launch {
            localPrefs.saveThemeAndWidgetsConfig(iconShape = shape.name)
        }
        updateProfileField("iconShape", shape.name)
    }

    fun setFontStyle(fontKey: String) {
        pushUndoSnapshot("Шрифт")
        viewModelScope.launch {
            localPrefs.saveThemeAndWidgetsConfig(fontFamilyKey = fontKey)
        }
        updateProfileField("fontStyle", fontKey)
    }

    fun setTransitionStyle(style: DesktopTransitionStyle) {
        updateProfileField("transitionStyle", style.name)
    }

    fun setWallpaperStyle(style: String) {
        pushUndoSnapshot("Обои")
        _customWallpaperUri.value = null
        updateProfileField("wallpaperStyle", style)
    }

    fun setCustomWallpaperPath(path: String) {
        _customWallpaperUri.value = path
        _statusBanner.value = "Изображение установлено как обои рабочего стола"
    }

    fun setLockScreenStyle(index: Int) {
        updateProfileField("lockScreenIndex", index.coerceIn(0, 4))
    }

    fun updateGesture(gestureKey: String, actionValue: String, currentGestures: Map<String, String>) {
        val updated = currentGestures.toMutableMap().apply { put(gestureKey, actionValue) }
        updateProfileField("gestures", updated)
    }

    fun setDesktopLayout(mode: DesktopLayoutMode) {
        pushUndoSnapshot("Макет ${mode.label}")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(desktopLayout = mode.name)
            _statusBanner.value = "Режим экрана: ${mode.label}"
        }
    }

    fun setMetroTileStyle(style: MetroTileStyle) {
        pushUndoSnapshot("Стиль ${style.label}")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(tileStyle = style.name)
            _statusBanner.value = "Стиль плиток: ${style.label}"
        }
    }

    fun setTileCornerDp(cornerDp: Int) {
        pushUndoSnapshot("Скругление углов")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(tileCornerDp = cornerDp.coerceIn(0, 22))
        }
    }

    fun setIconTintMode(mode: IconTintMode) {
        pushUndoSnapshot("Оттенок иконок")
        viewModelScope.launch {
            localPrefs.saveMetroConfig(iconTintMode = mode.name)
            _statusBanner.value = "Стиль иконок: ${mode.label}"
        }
    }

    fun setAdaptiveRailEnabled(enabled: Boolean) {
        pushUndoSnapshot("Боковая панель")
        viewModelScope.launch {
            localPrefs.saveHarmonicUiConfig(adaptiveRailEnabled = enabled)
            _statusBanner.value = if (enabled) "Адаптивная боковая панель включена" else "Боковая панель переключена в авто-режим"
        }
    }

    fun togglePinnedRailApp(packageName: String) {
        viewModelScope.launch {
            val current = metroSettings.value.pinnedRailPackages
            val exists = packageName in current
            val next = if (exists) current.filterNot { it == packageName }
            else (current + packageName).distinct().take(12)
            localPrefs.savePinnedRailPackages(next)
            _statusBanner.value = if (exists) "Убрано из боковой панели" else "Закреплено в боковой панели"
        }
    }

    fun movePinnedRailApp(packageName: String, delta: Int) {
        viewModelScope.launch {
            val current = metroSettings.value.pinnedRailPackages.toMutableList()
            val idx = current.indexOf(packageName)
            if (idx < 0) return@launch
            val targetIdx = (idx + delta).coerceIn(0, current.lastIndex)
            if (targetIdx == idx) return@launch
            val item = current.removeAt(idx)
            current.add(targetIdx, item)
            localPrefs.savePinnedRailPackages(current)
        }
    }

    fun setPinnedRailPackages(packages: List<String>) {
        viewModelScope.launch {
            localPrefs.savePinnedRailPackages(packages)
        }
    }

    fun setLetterpressEnabled(enabled: Boolean) {
        pushUndoSnapshot("Тиснение Letterpress")
        viewModelScope.launch {
            localPrefs.saveHarmonicUiConfig(letterpressEnabled = enabled)
            _statusBanner.value = if (enabled) "Тиснение бумаги Letterpress включено" else "Тиснение бумаги выключено"
        }
    }

    fun setMonetTintEnabled(enabled: Boolean) {
        pushUndoSnapshot("Оттенок обоев Monet")
        viewModelScope.launch {
            localPrefs.saveHarmonicUiConfig(monetTintEnabled = enabled)
            _statusBanner.value = if (enabled) "Тональный оттенок Monet Ателье включён" else "Тональный оттенок Monet отключён"
        }
    }

    fun setReachabilityEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveHarmonicUiConfig(reachabilityEnabled = enabled)
        }
    }

    fun setStampsOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveHarmonicUiConfig(stampsOverlayEnabled = enabled)
        }
    }

    fun addOrUpdateWorkshopStamp(stamp: WorkshopStampItem) {
        viewModelScope.launch {
            val current = metroSettings.value.workshopStamps.filterNot { it.id == stamp.id } + stamp
            localPrefs.saveWorkshopStamps(current)
            localPrefs.saveHarmonicUiConfig(stampsOverlayEnabled = true)
            _statusBanner.value = "Штамп «${stamp.text}» размещён"
        }
    }

    fun removeWorkshopStamp(stampId: String) {
        viewModelScope.launch {
            val updated = metroSettings.value.workshopStamps.filterNot { it.id == stampId }
            localPrefs.saveWorkshopStamps(updated)
        }
    }

    fun setIconScale(scale: Float) {
        viewModelScope.launch {
            localPrefs.saveMetroConfig(iconScale = scale.coerceIn(0.75f, 1.35f))
        }
    }

    fun setTileSize(tileKey: String, size: MetroTileSize) {
        viewModelScope.launch {
            val updated = metroSettings.value.tileSizes.toMutableMap().apply {
                put(tileKey, size)
            }
            localPrefs.saveMetroConfig(tileSizes = updated)
            _statusBanner.value = "Размер плитки: ${size.label}"
        }
    }

    fun setTaskbarColorHex(hex: String) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarColorHex = hex)
            _statusBanner.value = if (hex.isBlank()) "Цвет панели задач: авто по теме" else "Цвет панели задач обновлён"
        }
    }

    fun setHideTaskbarIcons(hide: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(hideTaskbarIcons = hide)
        }
    }

    fun setEnableStartMenu(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(enableStartMenu = enabled)
        }
    }

    fun setMotionEffectEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(motionEffectEnabled = enabled)
        }
    }

    fun setTaskbarAlignment(alignment: com.example.data.model.TaskbarAlignment) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarAlignment = alignment.name)
            _statusBanner.value = "Панель задач: ${alignment.label.lowercase()}"
        }
    }

    fun setTaskbarAcrylicEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarAcrylicEnabled = enabled)
        }
    }

    fun setTaskbarOpacity(opacity: Float) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarOpacity = opacity.coerceIn(0.20f, 0.95f))
        }
    }

    fun setTaskbarCompact(compact: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarCompact = compact)
        }
    }

    fun setTaskbarShowLabels(showLabels: Boolean) {
        viewModelScope.launch {
            localPrefs.saveDesktopTaskbarConfig(taskbarShowLabels = showLabels)
        }
    }

    fun saveWin11TileOrder(keys: List<String>) {
        viewModelScope.launch {
            localPrefs.saveWin11TileOrder(keys)
        }
    }

    fun resetWin11TileOrder() {
        viewModelScope.launch {
            localPrefs.saveWin11TileOrder(emptyList())
            _statusBanner.value = "Порядок плиток Win11 сброшен"
        }
    }

    fun setCustomPinCode(newPin: String) {
        val clean = newPin.filter { it.isDigit() }.take(4)
        if (clean.length != 4) {
            _statusBanner.value = "ПИН-код должен состоять ровно из 4 цифр"
            return
        }
        viewModelScope.launch {
            localPrefs.saveSecurityConfig(
                customPinCode = com.example.util.PinSecurityManager.hashPin(clean),
                securityOnboardingShown = true
            )
            localPrefs.savePinLockoutState(failedAttempts = 0, lockoutUntilMs = 0L)
            _statusBanner.value = if (clean == com.example.util.PinSecurityManager.DEFAULT_PIN) {
                "ПИН-код сброшен на 1111"
            } else {
                "Новый ПИН-код защищён (SHA-256 + соль)"
            }
        }
    }

    fun recordPinFailure() {
        viewModelScope.launch {
            val cur = metroSettings.value
            val next = com.example.util.PinSecurityManager.recordFailure(
                currentAttempts = cur.pinFailedAttempts,
                currentLockoutUntilMs = cur.pinLockoutUntilMs,
                nowMs = System.currentTimeMillis()
            )
            localPrefs.savePinLockoutState(
                failedAttempts = next.failedAttempts,
                lockoutUntilMs = next.lockoutUntilMs
            )
        }
    }

    fun resetPinFailures() {
        viewModelScope.launch {
            localPrefs.savePinLockoutState(failedAttempts = 0, lockoutUntilMs = 0L)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveSecurityConfig(
                biometricEnabled = enabled,
                securityOnboardingShown = true
            )
            _statusBanner.value = if (enabled) "Вход по биометрии включён" else "Вход по биометрии отключён"
        }
    }

    fun setLockOnLaunchEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveLockOnLaunchEnabled(enabled)
            _statusBanner.value = if (enabled) "Блокировка при входе включена" else "Блокировка при входе отключена"
        }
    }

    fun setLocalOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveLocalOfflineMode(enabled)
        }
    }

    fun markSecurityOnboardingShown() {
        viewModelScope.launch {
            localPrefs.saveSecurityConfig(securityOnboardingShown = true)
        }
    }

    fun markSystemPromptShown() {
        viewModelScope.launch {
            localPrefs.saveSystemPromptShown(true)
        }
    }

    fun updateIconEditorConfig(
        shape: IconShapeOption? = null,
        tintMode: IconTintMode? = null,
        iconScale: Float? = null,
        backingStyle: IconBackingStyle? = null,
        borderDp: Int? = null,
        borderHex: String? = null,
        paddingDp: Int? = null,
        shadowEnabled: Boolean? = null
    ) {
        viewModelScope.launch {
            shape?.let { updateProfileField("iconShape", it.name) }
            tintMode?.let { localPrefs.saveMetroConfig(iconTintMode = it.name) }
            iconScale?.let { localPrefs.saveMetroConfig(iconScale = it.coerceIn(0.75f, 1.35f)) }
            localPrefs.saveIconEditorConfig(
                backingStyle = backingStyle?.name,
                borderDp = borderDp?.toFloat(),
                borderHex = borderHex,
                paddingDp = paddingDp,
                shadowEnabled = shadowEnabled
            )
        }
    }

    fun saveAppIconOverride(override: AppIconOverride) {
        viewModelScope.launch {
            val clean = override.sanitized()
            val updated = metroSettings.value.iconOverrides.toMutableMap()
            if (clean.hasAnyCustomization()) {
                updated[clean.packageName] = clean
                localPrefs.saveIconEditorConfig(overrides = updated)
                _statusBanner.value = "Оформление значка сохранено"
            } else {
                updated.remove(clean.packageName)
                localPrefs.saveIconEditorConfig(overrides = updated)
                _statusBanner.value = "Значок возвращён к стилю темы"
            }
        }
    }

    fun removeAppIconOverride(packageName: String) {
        viewModelScope.launch {
            val updated = metroSettings.value.iconOverrides.toMutableMap().apply {
                remove(packageName)
            }
            localPrefs.saveIconEditorConfig(overrides = updated)
            _statusBanner.value = "Значок сброшен к глобальному стилю"
        }
    }

    fun clearAllIconOverrides() {
        viewModelScope.launch {
            localPrefs.saveIconEditorConfig(overrides = emptyMap())
            _statusBanner.value = "Все индивидуальные иконки сброшены к общему стилю"
        }
    }

    fun setLiveTileFlipEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveExperienceConfig(liveTileFlipEnabled = enabled)
            _statusBanner.value = if (enabled) "Живой 3D-переворот плиток включён" else "3D-переворот плиток выключен"
        }
    }

    fun setParallaxEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveExperienceConfig(parallaxEnabled = enabled)
            _statusBanner.value = if (enabled) "Параллакс гироскопа включён" else "Параллакс гироскопа выключен"
        }
    }

    fun setHapticProfile(profile: HapticProfile) {
        viewModelScope.launch {
            localPrefs.saveExperienceConfig(hapticProfile = profile.name)
            _statusBanner.value = "Тактильный профиль: ${profile.label}"
        }
    }

    fun setUiSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            localPrefs.saveExperienceConfig(uiSoundEnabled = enabled)
            _statusBanner.value = if (enabled) "Системные клики интерфейса включены" else "Звуки кликов выключены"
        }
    }

    fun setFocusProfileMode(mode: FocusProfileMode, context: Context) {
        viewModelScope.launch {
            localPrefs.saveExperienceConfig(focusProfileMode = mode.name)
            applyResolvedSmartProfile(mode, context, announce = true)
        }
    }

    fun applySmartFocusIfNeeded(context: Context) {
        viewModelScope.launch {
            val cached = runCatching { localPrefs.cachedSettings.first() }.getOrNull() ?: return@launch
            val mode = FocusProfileMode.fromRaw(cached.focusProfileMode)
            if (mode != FocusProfileMode.MANUAL) {
                applyResolvedSmartProfile(mode, context, announce = false)
            }
        }
    }

    private suspend fun applyResolvedSmartProfile(mode: FocusProfileMode, context: Context, announce: Boolean) {
        val res = SmartProfileEvaluator.evaluate(mode, context)
        res.suggestedLayout?.let { localPrefs.saveMetroConfig(desktopLayout = it.name) }
        val updates = buildMap<String, Any> {
            res.suggestedDarkMode?.let { put("darkMode", it) }
            res.suggestedMinimalMode?.let { put("minimalMode", it) }
            res.suggestedGpuSaver?.let { put("gpuSaverMode", it) }
        }
        if (updates.isNotEmpty()) {
            if (repository == null) {
                _localProfile.update { cur ->
                    cur.copy(
                        darkMode = res.suggestedDarkMode ?: cur.darkMode,
                        minimalMode = res.suggestedMinimalMode ?: cur.minimalMode,
                        gpuSaverMode = res.suggestedGpuSaver ?: cur.gpuSaverMode
                    )
                }
                persistLocalPreviewFlags()
            } else {
                repository.updateProfileFields(updates)
            }
        }
        if (announce) {
            _statusBanner.value = "Профиль фокуса: ${res.activeBadge}"
        }
    }

    fun setFolderVaultLocked(folderId: String, locked: Boolean) {
        viewModelScope.launch {
            val current = metroSettings.value.lockedFolderIds.toMutableSet()
            if (locked) current.add(folderId) else current.remove(folderId)
            localPrefs.saveExperienceConfig(lockedFolderIds = current)
            _statusBanner.value = if (locked) "Папка защищена замком (Сейф)" else "Защита папки снята"
        }
    }

    fun addBoundAppWidgetId(appWidgetId: Int) {
        if (appWidgetId <= 0) return
        viewModelScope.launch {
            val current = metroSettings.value.boundAppWidgetIds.toMutableList()
            if (appWidgetId !in current) {
                current.add(appWidgetId)
                localPrefs.saveExperienceConfig(boundAppWidgetIds = current)
            }
            _statusBanner.value = "Системный виджет #$appWidgetId добавлен на стол"
        }
    }

    fun removeBoundAppWidgetId(appWidgetId: Int, context: Context) {
        viewModelScope.launch {
            val updated = metroSettings.value.boundAppWidgetIds.filterNot { it == appWidgetId }
            localPrefs.saveExperienceConfig(boundAppWidgetIds = updated)
            LauncherAppWidgetManager.deleteWidgetId(context, appWidgetId)
            _statusBanner.value = "Системный виджет #$appWidgetId удалён"
        }
    }

    fun addStickerToDesktop(label: String) {
        val clean = label.trim().take(24)
        if (clean.isNotEmpty() && _activeStickers.value.size < 12) {
            _activeStickers.value = _activeStickers.value + clean
            _statusBanner.value = "Стикер «$clean» добавлен на рабочий стол"
        }
    }

    fun createOrUpdateFolder(
        name: String,
        colorHex: String,
        packages: List<String>,
        existingId: String = "",
        parentFolderId: String? = null,
        vaultLocked: Boolean = false
    ) {
        viewModelScope.launch {
            val childId = existingId.ifBlank { "folder_${UUID.randomUUID().toString().take(8)}" }
            if (repository == null) {
                val newFolder = LauncherFolder(
                    id = childId,
                    userId = currentUserId,
                    name = name,
                    colorHex = colorHex,
                    packageNames = packages,
                    pageIndex = 0
                )
                _localFolders.update { list ->
                    val updatedList = list.filterNot { it.id == childId } + newFolder
                    if (!parentFolderId.isNullOrBlank()) {
                        val ref = "$NESTED_FOLDER_PREFIX$childId"
                        updatedList.map { folder ->
                            if (folder.id == parentFolderId && ref !in folder.packageNames) {
                                folder.copy(packageNames = folder.packageNames + ref)
                            } else folder
                        }
                    } else updatedList
                }
                if (vaultLocked) {
                    val set = metroSettings.value.lockedFolderIds.toMutableSet().apply { add(childId) }
                    localPrefs.saveExperienceConfig(lockedFolderIds = set)
                }
                _statusBanner.value = if (parentFolderId.isNullOrBlank()) {
                    "Папка «$name» сохранена"
                } else {
                    "Вложенная папка «$name» добавлена"
                }
                return@launch
            }

            val savedId = existingId.ifBlank { "fld_${UUID.randomUUID().toString().take(10)}" }
            val res = repository.saveFolder(
                LauncherFolder(
                    id = savedId,
                    userId = currentUserId,
                    name = name,
                    colorHex = colorHex,
                    packageNames = packages,
                    pageIndex = 0
                )
            )
            if (res.isSuccess && !parentFolderId.isNullOrBlank()) {
                val allFolders = (foldersState.value as? UiState.Success)?.data.orEmpty()
                val parent = allFolders.firstOrNull { it.id == parentFolderId }
                if (parent != null) {
                    val ref = "$NESTED_FOLDER_PREFIX$savedId"
                    if (ref !in parent.packageNames) {
                        repository.saveFolder(parent.copy(packageNames = parent.packageNames + ref))
                    }
                }
            }
            if (res.isSuccess && vaultLocked) {
                val set = metroSettings.value.lockedFolderIds.toMutableSet().apply { add(savedId) }
                localPrefs.saveExperienceConfig(lockedFolderIds = set)
            }
            _statusBanner.value = if (res.isSuccess) "Папка «$name» сохранена" else "Ошибка сохранения папки"
        }
    }

    fun deleteFolder(folderId: String) {
        viewModelScope.launch {
            val ref = "$NESTED_FOLDER_PREFIX$folderId"
            if (repository == null) {
                _localFolders.update { list ->
                    list.filterNot { it.id == folderId }
                        .map { it.copy(packageNames = it.packageNames.filterNot { pkg -> pkg == ref }) }
                }
                return@launch
            }
            repository.deleteFolder(folderId)
            val parents = (foldersState.value as? UiState.Success)?.data.orEmpty()
                .filter { ref in it.packageNames }
            parents.forEach { parent ->
                repository.saveFolder(parent.copy(packageNames = parent.packageNames.filterNot { it == ref }))
            }
        }
    }

    fun autoCategorizeAndGroupFolders() {
        viewModelScope.launch {
            val currentApps = installedApps.value.ifEmpty { _installedApps.value }
            if (currentApps.isEmpty()) {
                _statusBanner.value = "Список приложений ещё загружается"
                return@launch
            }
            val savedEntries = (appCategoriesState.value as? UiState.Success)?.data.orEmpty()
                .associateBy { it.packageName }

            val entriesToSync = currentApps.map { app ->
                val existing = savedEntries[app.packageName]
                val resolvedCategory = if (existing?.manualOverride == true) {
                    AppCategory.fromRaw(existing.category)
                } else {
                    app.category
                }
                val resolvedSource = if (existing?.manualOverride == true) existing.source else app.categorySource
                AppCategoryEntry(
                    id = AppMetadataCategorizer.sanitizeFirestoreDocId(app.packageName),
                    userId = currentUserId,
                    packageName = app.packageName,
                    appLabel = app.label.take(100),
                    category = resolvedCategory.name,
                    source = resolvedSource,
                    manualOverride = existing?.manualOverride == true
                )
            }

            val mergedApps = currentApps.map { app ->
                val existing = savedEntries[app.packageName]
                if (existing?.manualOverride == true) {
                    app.copy(
                        category = AppCategory.fromRaw(existing.category),
                        categorySource = existing.source,
                        manualOverride = true
                    )
                } else app
            }

            val existingFolders = (foldersState.value as? UiState.Success)?.data.orEmpty()
            val generatedFolders = AppMetadataCategorizer.buildAutoGroupedFolders(
                userId = currentUserId,
                apps = mergedApps,
                existingFolders = existingFolders
            )

            if (repository == null) {
                _localAppCategories.value = entriesToSync
                _localFolders.update { current ->
                    val generatedById = generatedFolders.associateBy { it.id }
                    val kept = current.filterNot { it.id in generatedById }
                    kept + generatedFolders
                }
                _statusBanner.value = "Авто-папки (${generatedFolders.size}) и категории (${entriesToSync.size}) обновлены"
                return@launch
            }

            val catRes = repository.syncAppCategoryEntries(entriesToSync)
            var folderOk = true
            for (folder in generatedFolders) {
                if (repository.saveFolder(folder).isFailure) {
                    folderOk = false
                }
            }
            _statusBanner.value = if (catRes.isSuccess && folderOk) {
                "Папки Social / Games / Productivity (${generatedFolders.size}) синхронизированы с Firestore"
            } else {
                catRes.exceptionOrNull()?.localizedMessage ?: "Частичная ошибка синхронизации категорий"
            }
        }
    }

    fun reassignAppCategory(app: InstalledApp, newCategory: AppCategory) {
        viewModelScope.launch {
            val docId = AppMetadataCategorizer.sanitizeFirestoreDocId(app.packageName)
            val entry = AppCategoryEntry(
                id = docId,
                userId = currentUserId,
                packageName = app.packageName,
                appLabel = app.label.take(100),
                category = newCategory.name,
                source = "manual",
                manualOverride = true
            )
            if (repository == null) {
                _localAppCategories.update { list ->
                    list.filterNot { it.packageName == app.packageName } + entry
                }
                _localFolders.update { folders ->
                    syncAppMoveAcrossCategoryFolders(folders, app.packageName, newCategory)
                }
                _statusBanner.value = "«${app.label}» перенесено в ${newCategory.folderName}"
                return@launch
            }

            val res = repository.saveAppCategoryEntry(entry)
            val currentFolders = (foldersState.value as? UiState.Success)?.data.orEmpty()
            val updatedFolders = syncAppMoveAcrossCategoryFolders(currentFolders, app.packageName, newCategory)
            val targetFolderId = AppMetadataCategorizer.autoFolderId(newCategory)
            updatedFolders.filter { folder ->
                folder.id == targetFolderId ||
                    folder.id.startsWith("auto_cat_")
            }.forEach { folder ->
                repository.saveFolder(folder)
            }
            _statusBanner.value = if (res.isSuccess) {
                "«${app.label}» → ${newCategory.folderName} (сохранено в Firestore)"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Ошибка сохранения категории"
            }
        }
    }

    private fun syncAppMoveAcrossCategoryFolders(
        folders: List<LauncherFolder>,
        packageName: String,
        targetCategory: AppCategory
    ): List<LauncherFolder> {
        val targetId = AppMetadataCategorizer.autoFolderId(targetCategory)
        val hasTarget = folders.any { it.id == targetId || it.name.equals(targetCategory.folderName, ignoreCase = true) }
        val cleaned = folders.map { folder ->
            val isAuto = folder.id.startsWith("auto_cat_")
            if (folder.id == targetId || folder.name.equals(targetCategory.folderName, ignoreCase = true)) {
                val updated = (folder.packageNames + packageName).distinct().take(30)
                folder.copy(packageNames = updated)
            } else if (isAuto && packageName in folder.packageNames) {
                folder.copy(packageNames = folder.packageNames.filterNot { it == packageName })
            } else {
                folder
            }
        }
        return if (hasTarget) cleaned else cleaned + LauncherFolder(
            id = targetId,
            userId = currentUserId,
            name = targetCategory.folderName,
            colorHex = targetCategory.defaultColorHex,
            packageNames = listOf(packageName),
            pageIndex = 0
        )
    }

    fun applyStudioDesign2Variant(
        styleId: StudioStyleId,
        paletteId: String? = null,
        darkModeOverride: Boolean? = null
    ) {
        pushUndoSnapshot("Дизайн 2.0: ${styleId.title}")
        viewModelScope.launch {
            val useDark = darkModeOverride ?: styleId.recommendedDark
            val effectivePaletteId = paletteId ?: if (styleId == StudioStyleId.WINDOWS_11_ACRYLIC) {
                styleId.defaultPaletteId
            } else {
                metroSettings.value.studioChromePaletteId
            }
            val effectiveTileStyle = if (styleId == StudioStyleId.WINDOWS_11_ACRYLIC) {
                com.example.data.model.MetroTileStyle.FROSTED_GLASS.name
            } else {
                null
            }
            localPrefs.saveStudioDesignConfig(
                studioStyleId = styleId.name,
                studioChromePaletteId = effectivePaletteId
            )
            localPrefs.saveMetroConfig(
                tileStyle = effectiveTileStyle,
                tileCornerDp = styleId.cardRadiusDp,
                customPrimaryHex = "",
                customAccentHex = "",
                customBackgroundHex = "",
                customSurfaceHex = "",
                customInkHex = ""
            )
            if (repository == null) {
                _localProfile.update { it.copy(darkMode = useDark) }
                persistLocalPreviewFlags()
            } else {
                repository.updateProfileFields(mapOf("darkMode" to useDark))
            }
            _statusBanner.value = "Применён стиль «${styleId.title}»"
        }
    }

    fun cycleDesignDirection() {
        val current = com.example.ui.theme.DesignDirection.fromRawOrNull(metroSettings.value.studioStyleId)
        val next = com.example.ui.theme.DesignSystem.nextDirection(current)
        applyStudioDesign2Variant(next.toStudioStyleId(), null, next.defaultDark)
    }

    fun applyStudioChromePalette(paletteId: String) {
        val palette = StudioDesignCatalog.paletteById(paletteId)
        pushUndoSnapshot("Палитра ${palette?.title ?: "2.0"}")
        viewModelScope.launch {
            val activeStyle = metroSettings.value.studioStyleId.ifBlank { StudioStyleId.OBSIDIAN_NEON.name }
            localPrefs.saveStudioDesignConfig(
                studioStyleId = activeStyle,
                studioChromePaletteId = paletteId
            )
            localPrefs.saveMetroConfig(
                customPrimaryHex = "",
                customAccentHex = "",
                customBackgroundHex = "",
                customSurfaceHex = "",
                customInkHex = ""
            )
            _statusBanner.value = if (palette != null) {
                "Chrome-палитра «${palette.title}» применена"
            } else {
                "Возвращена базовая палитра стиля 2.0"
            }
        }
    }

    fun resetStudioDesign2Override() {
        pushUndoSnapshot("Сброс Дизайна 2.0")
        viewModelScope.launch {
            localPrefs.saveStudioDesignConfig(studioStyleId = "", studioChromePaletteId = "")
            _statusBanner.value = "Возвращена классическая палитра V.nutryanka.oS"
        }
    }

    fun previewAcrylicTuning(config: AcrylicTuningConfig) {
        _liveAcrylicTuning.value = config.clamped()
    }

    fun commitAcrylicTuning(config: AcrylicTuningConfig) {
        val safe = config.clamped()
        _liveAcrylicTuning.value = safe
        viewModelScope.launch {
            localPrefs.saveAcrylicTuning(
                blurRadiusDp = safe.blurRadiusDp,
                ambientLightIntensity = safe.ambientLightIntensity,
                depthEffectsEnabled = safe.depthEffectsEnabled,
                lightSweepEnabled = safe.lightSweepEnabled,
                noiseEnabled = safe.noiseEnabled
            )
            _liveAcrylicTuning.value = null
        }
    }

    fun resetAcrylicTuning() {
        val defaults = AcrylicTuningConfig.Balanced
        _liveAcrylicTuning.value = defaults
        viewModelScope.launch {
            localPrefs.saveAcrylicTuning(
                blurRadiusDp = defaults.blurRadiusDp,
                ambientLightIntensity = defaults.ambientLightIntensity,
                depthEffectsEnabled = defaults.depthEffectsEnabled,
                lightSweepEnabled = defaults.lightSweepEnabled,
                noiseEnabled = defaults.noiseEnabled
            )
            _liveAcrylicTuning.value = null
            _statusBanner.value = "Параметры Windows 11 Acrylic сброшены"
        }
    }

    fun previewParticleConfig(config: com.example.ui.wallpaper.ParticleWallpaperConfig) {
        _liveParticleConfig.value = config.clamped()
    }

    fun commitParticleConfig(config: com.example.ui.wallpaper.ParticleWallpaperConfig) {
        val safe = config.clamped()
        _liveParticleConfig.value = safe
        viewModelScope.launch {
            localPrefs.saveParticleWallpaperConfig(safe)
            _liveParticleConfig.value = null
        }
    }

    fun setParticleWallpaperPreset(preset: com.example.ui.wallpaper.ParticleWallpaperPreset) {
        val current = _liveParticleConfig.value ?: metroSettings.value.toParticleWallpaperConfig()
        val updated = current.copy(preset = preset).clamped()
        _liveParticleConfig.value = updated
        viewModelScope.launch {
            localPrefs.saveParticleWallpaperConfig(updated)
            _liveParticleConfig.value = null
            _statusBanner.value = if (preset.isLive) {
                "Живые обои: ${preset.title}"
            } else {
                "Физика частиц выключена — показан фон темы"
            }
        }
    }

    fun resetParticleConfig() {
        val current = metroSettings.value.toParticleWallpaperConfig()
        val defaults = com.example.ui.wallpaper.ParticleWallpaperConfig(preset = current.preset)
        _liveParticleConfig.value = defaults
        viewModelScope.launch {
            localPrefs.saveParticleWallpaperConfig(defaults)
            _liveParticleConfig.value = null
            _statusBanner.value = "Параметры физики обоев сброшены"
        }
    }

    fun clearCustomWallpaper() {
        _customWallpaperUri.value = null
        _statusBanner.value = "Фотообои сняты — активен фон темы"
    }

    fun saveCustomTheme(theme: CustomTheme) {
        viewModelScope.launch {
            _activeStickers.value = theme.stickerLabels
            if (repository == null) {
                val id = theme.id.ifBlank { "custom_${UUID.randomUUID().toString().take(8)}" }
                val saved = theme.copy(id = id, userId = currentUserId)
                _localCustomThemes.update { list -> list.filterNot { it.id == id } + saved }
                _statusBanner.value = "Тема «${theme.name}» сохранена локально (превью)"
                return@launch
            }

            val res = repository.saveCustomTheme(theme.copy(userId = currentUserId))
            _statusBanner.value = if (res.isSuccess) "Тема «${theme.name}» сохранена в облаке" else "Ошибка сохранения темы"
        }
    }

    fun addCustomWidget(title: String, type: String, developer: String, accentHex: String, body: String, cols: Int, rows: Int) {
        viewModelScope.launch {
            val widget = CustomWidget(
                id = if (isLocalPreview) "widget_${UUID.randomUUID().toString().take(8)}" else "",
                userId = currentUserId,
                title = title,
                widgetType = type,
                developerName = developer,
                accentHex = accentHex,
                bodyText = body,
                spanCols = cols,
                spanRows = rows
            )
            if (repository == null) {
                _localWidgets.update { it + widget }
                _statusBanner.value = "Виджет «$title» добавлен"
                return@launch
            }

            val res = repository.addCustomWidget(widget)
            _statusBanner.value = if (res.isSuccess) "Виджет «$title» синхронизирован с Firestore" else "Ошибка добавления виджета"
        }
    }

    fun updateCustomWidget(widget: CustomWidget) {
        viewModelScope.launch {
            if (repository == null) {
                _localWidgets.update { list ->
                    list.map { if (it.id == widget.id) widget else it }
                }
                _statusBanner.value = "Виджет «${widget.title}» обновлён (превью)"
                return@launch
            }
            val res = repository.updateCustomWidget(widget)
            _statusBanner.value = if (res.isSuccess) {
                "Виджет «${widget.title}» обновлён в Firestore"
            } else {
                res.exceptionOrNull()?.localizedMessage ?: "Ошибка обновления виджета"
            }
        }
    }

    fun deleteWidget(widgetId: String) {
        viewModelScope.launch {
            if (repository == null) {
                _localWidgets.update { list -> list.filterNot { it.id == widgetId } }
                return@launch
            }
            repository.deleteWidget(widgetId)
        }
    }

    fun installOrToggleExtension(ext: LauncherExtension) {
        viewModelScope.launch {
            if (repository == null) {
                val targetId = ext.id.ifBlank { "ext_${UUID.randomUUID().toString().take(8)}" }
                val updated = if (ext.id.isBlank()) {
                    ext.copy(id = targetId, userId = currentUserId)
                } else {
                    ext.copy(enabled = !ext.enabled)
                }
                _localExtensions.update { list ->
                    val exists = list.any { it.id == updated.id }
                    if (exists) list.map { if (it.id == updated.id) updated else it }
                    else list + updated
                }
                _statusBanner.value = "Расширение «${ext.name}» обновлено"
                return@launch
            }

            val target = if (ext.id.isBlank()) ext.copy(userId = currentUserId) else ext.copy(enabled = !ext.enabled)
            val res = repository.saveExtension(target)
            _statusBanner.value = if (res.isSuccess) "Расширение «${ext.name}» обновлено" else "Ошибка обновления расширения"
        }
    }

    fun maybeRunAutoBackup(context: Context, profile: LauncherProfile) {
        attachAppContext(context)
        if (repository == null) return
        viewModelScope.launch {
            val metro = runCatching { localPrefs.cachedSettings.first() }.getOrNull() ?: return@launch
            val onWifi = isOnUnmeteredWifi(context.applicationContext)
            val shouldRun = com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(
                autoBackupEnabled = metro.autoBackupEnabled,
                wifiOnly = metro.backupWifiOnly,
                isOnUnmeteredWifi = onWifi,
                lastSyncTimestampMs = metro.lastSyncTimestamp,
                nowMs = System.currentTimeMillis()
            )
            if (shouldRun) {
                createCloudBackup(
                    label = "Автоснимок · ${ThemeCatalog.byId(profile.activeThemeId).name}",
                    profile = profile,
                    isAuto = true
                )
            }
        }
    }

    fun createCloudBackup(label: String, profile: LauncherProfile, isAuto: Boolean = false) {
        viewModelScope.launch {
            val metro = metroSettings.value
            if (repository != null && metro.backupWifiOnly && !isOnUnmeteredWifi()) {
                if (!isAuto) {
                    _statusBanner.value = "Отменено: включён режим «Только Wi-Fi» (нет Wi-Fi подключения)"
                }
                return@launch
            }
            val folders = (foldersState.value as? UiState.Success)?.data ?: emptyList()
            val widgets = (widgetsState.value as? UiState.Success)?.data ?: emptyList()
            val customThemes = (customThemesState.value as? UiState.Success)?.data ?: emptyList()
            val particleCfg = _liveParticleConfig.value ?: metro.toParticleWallpaperConfig()
            val snapshot = com.example.util.BackupSnapshotCodec.buildSnapshot(
                profile = profile,
                metro = metro,
                folderCount = folders.size,
                folders = folders,
                widgets = widgets,
                customThemes = customThemes,
                lockedFolderIds = metro.lockedFolderIds,
                particleConfig = particleCfg
            )
            if (snapshot.size <= 1) {
                if (!isAuto) {
                    _statusBanner.value = "Включите хотя бы одну категорию (Темы, Макет или Папки)"
                }
                return@launch
            }
            val scopeParts = buildList {
                if (metro.backupThemesEnabled) {
                    val tCount = customThemes.take(com.example.util.BackupSnapshotCodec.MAX_CUSTOM_THEMES).size
                    val base = if (particleCfg.preset.isLive) "тема+частицы" else "тема"
                    add(if (tCount > 0) "$base+свои:$tCount" else base)
                }
                if (metro.backupLayoutEnabled) add("макет+видж:${widgets.size}")
                if (metro.backupFoldersEnabled) add("папки:${folders.size}")
            }.joinToString(" · ")

            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}".take(60)
            val backup = CloudBackup(
                id = if (isLocalPreview) "bkp_${UUID.randomUUID().toString().take(8)}" else "",
                userId = currentUserId,
                label = label.ifBlank { "Снимок ${ThemeCatalog.byId(profile.activeThemeId).name}" }.take(60),
                deviceName = if (isLocalPreview) "Превью ($deviceName)".take(60) else deviceName,
                activeThemeId = profile.activeThemeId,
                gridIndex = profile.gridIndex,
                summary = "Тема: ${ThemeCatalog.byId(profile.activeThemeId).name} · [$scopeParts]".take(300),
                snapshotData = snapshot
            )
            val now = System.currentTimeMillis()
            if (repository == null) {
                _localBackups.update { listOf(backup) + it }
                localPrefs.saveBackupToggles(lastSyncTimestamp = now)
                _syncTelemetry.value = CloudSyncTelemetry(
                    state = CloudSyncConnectionState.OFFLINE_PREVIEW,
                    lastSnapshotAtMs = now,
                    snapshotCount = _localBackups.value.size
                )
                _statusBanner.value = "Локальный снимок создан ($scopeParts)"
                return@launch
            }

            val res = repository.createBackup(backup)
            if (res.isSuccess) {
                localPrefs.saveBackupToggles(lastSyncTimestamp = now)
                _statusBanner.value = if (isAuto) {
                    "Автокопия создана ($scopeParts)"
                } else {
                    "Облачная копия создана ($scopeParts)"
                }
            } else if (!isAuto) {
                _statusBanner.value = "Ошибка создания копии: ${res.exceptionOrNull()?.localizedMessage ?: "нет связи"}"
            }
        }
    }

    fun updateBackupToggles(
        autoBackup: Boolean? = null,
        backupThemes: Boolean? = null,
        backupLayout: Boolean? = null,
        backupFolders: Boolean? = null,
        wifiOnly: Boolean? = null
    ) {
        viewModelScope.launch {
            localPrefs.saveBackupToggles(
                autoBackup = autoBackup,
                backupThemes = backupThemes,
                backupLayout = backupLayout,
                backupFolders = backupFolders,
                wifiOnly = wifiOnly
            )
        }
    }

    fun restoreCloudBackup(backup: CloudBackup) {
        viewModelScope.launch {
            val snap = backup.snapshotData
            val localCfg = com.example.util.BackupSnapshotCodec.decodeLocalConfig(snap)

            val profileFields = buildMap<String, Any> {
                (snap["activeThemeId"] as? String)?.let { put("activeThemeId", it) }
                (snap["darkMode"] as? Boolean)?.let { put("darkMode", it) }
                (snap["accentHex"] as? String)?.let { put("accentHex", it) }
                (snap["iconShape"] as? String)?.let { put("iconShape", it) }
                (snap["fontStyle"] as? String)?.let { put("fontStyle", it) }
                (snap["gridIndex"] as? Number)?.let { put("gridIndex", it.toInt().coerceIn(0, 4)) }
                (snap["transitionStyle"] as? String)?.let { put("transitionStyle", it) }
                (snap["minimalMode"] as? Boolean)?.let { put("minimalMode", it) }
                (snap["gpuSaverMode"] as? Boolean)?.let { put("gpuSaverMode", it) }
                (snap["lockScreenIndex"] as? Number)?.let { put("lockScreenIndex", it.toInt().coerceIn(0, 4)) }
                (snap["wallpaperStyle"] as? String)?.let { put("wallpaperStyle", it) }
            }

            // Stage cloud update FIRST so a Firestore failure never creates split-brain local state.
            if (repository != null && profileFields.isNotEmpty()) {
                val res = repository.updateProfileFields(profileFields)
                if (res.isFailure) {
                    _statusBanner.value = "Восстановление отменено (ошибка облака): ${res.exceptionOrNull()?.localizedMessage ?: "нет связи"}"
                    return@launch
                }
            }

            // Keep an in-memory rollback point before mutating local settings.
            pushUndoSnapshot("До восстановления «${backup.label}»")

            // Commit local DataStore configuration only after cloud write succeeded (or in local preview).
            localPrefs.saveMetroConfig(
                desktopLayout = localCfg.desktopLayout,
                tileStyle = localCfg.tileStyle,
                tileCornerDp = localCfg.tileCornerDp,
                tileSizes = localCfg.tileSizes,
                customPrimaryHex = localCfg.customPrimaryHex,
                customAccentHex = localCfg.customAccentHex,
                customBackgroundHex = localCfg.customBackgroundHex,
                customSurfaceHex = localCfg.customSurfaceHex,
                customInkHex = localCfg.customInkHex
            )
            if (localCfg.acrylicBlurRadiusDp != null || localCfg.acrylicLightIntensity != null ||
                localCfg.acrylicDepthEnabled != null || localCfg.acrylicLightSweepEnabled != null ||
                localCfg.acrylicNoiseEnabled != null
            ) {
                val cur = metroSettings.value
                val restoredTuning = com.example.ui.theme.AcrylicTuningConfig(
                    blurRadiusDp = localCfg.acrylicBlurRadiusDp ?: cur.acrylicBlurRadiusDp,
                    ambientLightIntensity = localCfg.acrylicLightIntensity ?: cur.acrylicLightIntensity,
                    depthEffectsEnabled = localCfg.acrylicDepthEnabled ?: cur.acrylicDepthEnabled,
                    lightSweepEnabled = localCfg.acrylicLightSweepEnabled ?: cur.acrylicLightSweepEnabled,
                    noiseEnabled = localCfg.acrylicNoiseEnabled ?: cur.acrylicNoiseEnabled
                ).clamped()
                _liveAcrylicTuning.value = null
                localPrefs.saveAcrylicTuning(
                    blurRadiusDp = restoredTuning.blurRadiusDp,
                    ambientLightIntensity = restoredTuning.ambientLightIntensity,
                    depthEffectsEnabled = restoredTuning.depthEffectsEnabled,
                    lightSweepEnabled = restoredTuning.lightSweepEnabled,
                    noiseEnabled = restoredTuning.noiseEnabled
                )
            }
            if (localCfg.taskbarAlignment != null || localCfg.taskbarAcrylicEnabled != null ||
                localCfg.taskbarOpacity != null || localCfg.taskbarCompact != null ||
                localCfg.taskbarShowLabels != null || localCfg.taskbarColorHex != null ||
                localCfg.hideTaskbarIcons != null || localCfg.enableStartMenu != null
            ) {
                localPrefs.saveDesktopTaskbarConfig(
                    taskbarColorHex = localCfg.taskbarColorHex,
                    hideTaskbarIcons = localCfg.hideTaskbarIcons,
                    enableStartMenu = localCfg.enableStartMenu,
                    taskbarAlignment = localCfg.taskbarAlignment,
                    taskbarAcrylicEnabled = localCfg.taskbarAcrylicEnabled,
                    taskbarOpacity = localCfg.taskbarOpacity,
                    taskbarCompact = localCfg.taskbarCompact,
                    taskbarShowLabels = localCfg.taskbarShowLabels
                )
            }
            localCfg.particleConfig?.let {
                _liveParticleConfig.value = null
                localPrefs.saveParticleWallpaperConfig(it)
            }
            localCfg.win11TileOrder?.let { localPrefs.saveWin11TileOrder(it) }
            localCfg.pinnedRailPackages?.let { localPrefs.savePinnedRailPackages(it) }
            localCfg.folders?.let { restoredList ->
                val backupIds = restoredList.map { it.id }.toSet()
                val restoredLocked = localCfg.lockedFolderIds.orEmpty()
                val mergedLocked = (metroSettings.value.lockedFolderIds - backupIds) + restoredLocked
                localPrefs.saveExperienceConfig(lockedFolderIds = mergedLocked)
            }

            var restoredFolders = 0
            var restoredWidgets = 0
            var restoredThemes = 0
            var failedItems = 0

            if (repository == null) {
                _localProfile.update { current ->
                    current.copy(
                        activeThemeId = (snap["activeThemeId"] as? String) ?: current.activeThemeId,
                        darkMode = (snap["darkMode"] as? Boolean) ?: current.darkMode,
                        accentHex = (snap["accentHex"] as? String) ?: current.accentHex,
                        iconShape = (snap["iconShape"] as? String) ?: current.iconShape,
                        fontStyle = (snap["fontStyle"] as? String) ?: current.fontStyle,
                        gridIndex = (snap["gridIndex"] as? Number)?.toInt()?.coerceIn(0, 4) ?: current.gridIndex,
                        transitionStyle = (snap["transitionStyle"] as? String) ?: current.transitionStyle,
                        minimalMode = (snap["minimalMode"] as? Boolean) ?: current.minimalMode,
                        gpuSaverMode = (snap["gpuSaverMode"] as? Boolean)?.let { it } ?: current.gpuSaverMode,
                        lockScreenIndex = (snap["lockScreenIndex"] as? Number)?.toInt()?.coerceIn(0, 4) ?: current.lockScreenIndex,
                        wallpaperStyle = (snap["wallpaperStyle"] as? String) ?: current.wallpaperStyle
                    )
                }
                localCfg.folders?.let { folders ->
                    if (folders.isNotEmpty()) {
                        _localFolders.update { existing ->
                            val byId = existing.associateBy { it.id }.toMutableMap()
                            folders.forEach { f -> byId[f.id] = f.copy(userId = currentUserId) }
                            byId.values.toList()
                        }
                        restoredFolders = folders.size
                    }
                }
                localCfg.widgets?.let { widgets ->
                    if (widgets.isNotEmpty()) {
                        _localWidgets.update { existing ->
                            val byId = existing.associateBy { it.id }.toMutableMap()
                            widgets.forEach { w -> byId[w.id] = w.copy(userId = currentUserId) }
                            byId.values.toList()
                        }
                        restoredWidgets = widgets.size
                    }
                }
                localCfg.customThemes?.let { themes ->
                    if (themes.isNotEmpty()) {
                        _localCustomThemes.update { existing ->
                            val byId = existing.associateBy { it.id }.toMutableMap()
                            themes.forEach { t -> byId[t.id] = t.copy(userId = currentUserId) }
                            byId.values.toList()
                        }
                        restoredThemes = themes.size
                    }
                }
                persistLocalPreviewFlags()
            } else {
                localCfg.folders?.forEach { f ->
                    val r = repository.saveFolder(f.copy(userId = currentUserId))
                    if (r.isSuccess) restoredFolders++ else failedItems++
                }
                localCfg.widgets?.forEach { w ->
                    val r = repository.upsertCustomWidget(w.copy(userId = currentUserId))
                    if (r.isSuccess) restoredWidgets++ else failedItems++
                }
                localCfg.customThemes?.forEach { t ->
                    val r = repository.upsertCustomTheme(t.copy(userId = currentUserId))
                    if (r.isSuccess) restoredThemes++ else failedItems++
                }
            }

            val extras = buildList {
                if (restoredThemes > 0) add("тем: $restoredThemes")
                if (restoredFolders > 0) add("папок: $restoredFolders")
                if (restoredWidgets > 0) add("видж.: $restoredWidgets")
                if (failedItems > 0) add("ошибок: $failedItems")
            }.joinToString(", ")

            _statusBanner.value = if (extras.isNotEmpty()) {
                "Восстановлено из «${backup.label}» ($extras)"
            } else {
                "Восстановлено из «${backup.label}»"
            }
        }
    }

    fun deleteBackup(backupId: String) {
        viewModelScope.launch {
            if (repository == null) {
                _localBackups.update { list -> list.filterNot { it.id == backupId } }
                _statusBanner.value = "Локальный снимок удалён"
                return@launch
            }
            val res = repository.deleteBackup(backupId)
            _statusBanner.value = if (res.isSuccess) {
                "Снимок удалён из облака"
            } else {
                "Ошибка удаления снимка: ${res.exceptionOrNull()?.localizedMessage ?: "нет связи"}"
            }
        }
    }

    fun executeVoiceCommand(rawCommand: String, profile: LauncherProfile) {
        val cmd = rawCommand.lowercase().trim()
        when {
            cmd.contains("фото") || cmd.contains("редактор") || cmd.contains("photo") -> {
                _destination.value = StudioDestination.PHOTO_EDITOR
                _statusBanner.value = "Голос: открыт фоторедактор"
            }
            cmd.contains("тем") || cmd.contains("theme") -> {
                if (cmd.contains("тём") || cmd.contains("темн") || cmd.contains("dark")) {
                    updateProfileField("darkMode", true)
                    _statusBanner.value = "Голос: включена тёмная тема"
                } else if (cmd.contains("свет") || cmd.contains("light")) {
                    updateProfileField("darkMode", false)
                    _statusBanner.value = "Голос: включена светлая тема"
                } else {
                    _destination.value = StudioDestination.THEMES
                    _statusBanner.value = "Голос: открыт менеджер тем"
                }
            }
            cmd.contains("миним") || cmd.contains("скр") -> {
                toggleMinimalMode(profile.minimalMode)
                _statusBanner.value = "Голос: переключён режим минимализма"
            }
            cmd.contains("энерг") || cmd.contains("gpu") || cmd.contains("батар") -> {
                toggleGpuSaverMode(profile.gpuSaverMode)
                _statusBanner.value = "Голос: переключён режим энергосбережения GPU"
            }
            cmd.contains("блок") || cmd.contains("lock") -> {
                _destination.value = StudioDestination.LOCK_SCREENS
                _statusBanner.value = "Голос: открыты экраны блокировки"
            }
            cmd.contains("чат") || cmd.contains("облак") || cmd.contains("бэкап") -> {
                _destination.value = StudioDestination.CLOUD_CHAT
                _statusBanner.value = "Голос: открыт облачный чат"
            }
            cmd.contains("параметр") || cmd.contains("настройк") || cmd.contains("settings") -> {
                _destination.value = StudioDestination.WIN_SETTINGS
                _statusBanner.value = "Голос: открыты параметры"
            }
            cmd.contains("win") || cmd.contains("рабоч") || cmd.contains("десктоп") -> {
                setDesktopLayout(DesktopLayoutMode.WIN_DESKTOP)
                _destination.value = StudioDestination.DESKTOP
            }
            cmd.contains("гид") || cmd.contains("руководств") || cmd.contains("справк") || cmd.contains("guide") -> {
                _destination.value = StudioDestination.GUIDE
                _statusBanner.value = "Голос: открыто руководство по лаунчеру"
            }
            cmd.contains("иконк") || cmd.contains("значк") -> {
                _destination.value = StudioDestination.ICON_EDITOR
                _statusBanner.value = "Голос: открыт редактор иконок"
            }
            cmd.contains("цвет") || cmd.contains("палитр") -> {
                _destination.value = StudioDestination.THEME_EDITOR
                _statusBanner.value = "Голос: открыт редактор цветов темы"
            }
            cmd.contains("звон") || cmd.contains("телефон") -> {
                openSystemApp(SystemAppTab.DIALER)
                _statusBanner.value = "Голос: открыт экран звонков"
            }
            cmd.contains("сообщ") || cmd.contains("смс") -> {
                openSystemApp(SystemAppTab.MESSAGES)
                _statusBanner.value = "Голос: открыты сообщения"
            }
            cmd.contains("провод") || cmd.contains("файл") -> {
                openSystemApp(SystemAppTab.EXPLORER)
                _statusBanner.value = "Голос: открыт проводник"
            }
            cmd.contains("галер") -> {
                openSystemApp(SystemAppTab.GALLERY)
                _statusBanner.value = "Голос: открыта галерея"
            }
            cmd.contains("хаб") || cmd.contains("студ") -> {
                _destination.value = StudioDestination.HUB
                _statusBanner.value = "Голос: открыт хаб кастомизации"
            }
            cmd.contains("домой") || cmd.contains("стол") || cmd.contains("home") -> {
                _destination.value = StudioDestination.DESKTOP
            }
            else -> {
                val matchedApp = _installedApps.value.firstOrNull { app ->
                    cmd.contains(app.label.lowercase())
                }
                if (matchedApp != null) {
                    launchInstalledApp(matchedApp.packageName)
                    _statusBanner.value = "Голос: запуск ${matchedApp.label}"
                } else {
                    _statusBanner.value = "Команда «$rawCommand» не распознана"
                }
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun updateProfileField(key: String, value: Any) {
        viewModelScope.launch {
            if (repository == null) {
                _localProfile.update { current ->
                    when (key) {
                        "darkMode" -> current.copy(darkMode = value as? Boolean ?: current.darkMode)
                        "minimalMode" -> current.copy(minimalMode = value as? Boolean ?: current.minimalMode)
                        "gpuSaverMode" -> current.copy(gpuSaverMode = value as? Boolean ?: current.gpuSaverMode)
                        "gridIndex" -> current.copy(gridIndex = (value as? Int ?: current.gridIndex).coerceIn(0, 4))
                        "accentHex" -> current.copy(accentHex = value as? String ?: current.accentHex)
                        "iconShape" -> current.copy(iconShape = value as? String ?: current.iconShape)
                        "fontStyle" -> current.copy(fontStyle = value as? String ?: current.fontStyle)
                        "transitionStyle" -> current.copy(transitionStyle = value as? String ?: current.transitionStyle)
                        "wallpaperStyle" -> current.copy(wallpaperStyle = value as? String ?: current.wallpaperStyle)
                        "lockScreenIndex" -> current.copy(lockScreenIndex = (value as? Int ?: current.lockScreenIndex).coerceIn(0, 4))
                        "gestures" -> current.copy(gestures = (value as? Map<String, String>) ?: current.gestures)
                        else -> current
                    }
                }
                persistLocalPreviewFlags()
                return@launch
            }

            val res = repository.updateProfileFields(mapOf(key to value))
            if (res.isFailure) {
                _statusBanner.value = res.exceptionOrNull()?.localizedMessage ?: "Ошибка синхронизации"
            }
        }
    }

    private suspend fun persistLocalPreviewFlags() {
        val p = _localProfile.value
        localPrefs.saveLocalFlags(
            activeThemeId = p.activeThemeId,
            darkMode = p.darkMode,
            minimalMode = p.minimalMode,
            gpuSaverMode = p.gpuSaverMode
        )
    }

    private fun <T> observeLocalList(flow: StateFlow<List<T>>): StateFlow<UiState<List<T>>> {
        return flow
            .map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(flow.value))
    }

    private fun <T> observeList(flow: Flow<List<T>>, label: String): StateFlow<UiState<List<T>>> {
        return flow
            .map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.message ?: "Ошибка загрузки $label"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
    }

    private companion object {
        const val TAG = "LauncherVM"
    }
}
