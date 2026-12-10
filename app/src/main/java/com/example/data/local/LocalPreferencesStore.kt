package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppIconOverride
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.FocusProfileMode
import com.example.data.model.HapticProfile
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconTintMode
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.SavedPalettePreset
import com.example.data.model.WorkshopStampItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.vnutryankaDataStore by preferencesDataStore(name = "vnutryanka_launcher_prefs")

fun defaultSavedPalettePresets(): List<SavedPalettePreset> = listOf(
    SavedPalettePreset(
        id = "preset_ink",
        name = "Чернила 2026",
        primaryHex = "#2B3440",
        accentHex = "#A6262E",
        backgroundHex = "#F5F2EB",
        surfaceHex = "#EAE5DB",
        inkHex = "#141518",
        darkMode = false
    ),
    SavedPalettePreset(
        id = "preset_cobalt",
        name = "Кобальт Lumia",
        primaryHex = "#1E3A5F",
        accentHex = "#2D5D8C",
        backgroundHex = "#F0F4FA",
        surfaceHex = "#E0E8F2",
        inkHex = "#142033",
        darkMode = false
    ),
    SavedPalettePreset(
        id = "preset_noir",
        name = "Ночной салон",
        primaryHex = "#A88B4A",
        accentHex = "#8B4757",
        backgroundHex = "#100F0D",
        surfaceHex = "#1B1915",
        inkHex = "#F2ECE0",
        darkMode = true
    )
)

fun defaultWorkshopStamps(): List<WorkshopStampItem> = listOf(
    WorkshopStampItem(id = "stamp_work", text = "В РАБОТЕ", xFraction = 0.72f, yFraction = 0.16f, rotationDeg = -7f),
    WorkshopStampItem(id = "stamp_year", text = "2026", xFraction = 0.16f, yFraction = 0.78f, rotationDeg = 5f)
)

data class LocalCachedSettings(
    val activeThemeId: String = "vnutryanka_ink_stamp",
    val darkMode: Boolean = false,
    val minimalMode: Boolean = false,
    val gpuSaverMode: Boolean = false,
    val desktopLayout: String = DesktopLayoutMode.LUMIA_TILES.name,
    val tileStyle: String = MetroTileStyle.LUMIA_ACCENT.name,
    val tileCornerDp: Int = 2,
    val iconTintMode: String = IconTintMode.ORIGINAL.name,
    val iconScale: Float = 1.0f,
    val tileSizes: Map<String, MetroTileSize> = emptyMap(),
    val customPrimaryHex: String = "",
    val customAccentHex: String = "",
    val customBackgroundHex: String = "",
    val customSurfaceHex: String = "",
    val customInkHex: String = "",
    val taskbarColorHex: String = "",
    val hideTaskbarIcons: Boolean = false,
    val enableStartMenu: Boolean = true,
    val motionEffectEnabled: Boolean = true,
    val customPinCode: String = "1111",
    val biometricEnabled: Boolean = false,
    val securityOnboardingShown: Boolean = false,
    val iconBackingStyle: String = IconBackingStyle.SOLID_SURFACE.name,
    val iconBorderDp: Float = 1.2f,
    val iconBorderHex: String = "",
    val iconPaddingDp: Int = 7,
    val iconShadowEnabled: Boolean = false,
    val iconOverrides: Map<String, AppIconOverride> = emptyMap(),
    val systemPromptShown: Boolean = false,
    val liveTileFlipEnabled: Boolean = true,
    val parallaxEnabled: Boolean = true,
    val hapticProfile: String = HapticProfile.INK_STAMP.name,
    val uiSoundEnabled: Boolean = false,
    val focusProfileMode: String = FocusProfileMode.MANUAL.name,
    val lockedFolderIds: Set<String> = emptySet(),
    val boundAppWidgetIds: List<Int> = emptyList(),
    val adaptiveRailEnabled: Boolean = false,
    val letterpressEnabled: Boolean = true,
    val monetTintEnabled: Boolean = true,
    val reachabilityEnabled: Boolean = false,
    val stampsOverlayEnabled: Boolean = false,
    val savedPalettePresets: List<SavedPalettePreset> = defaultSavedPalettePresets(),
    val workshopStamps: List<WorkshopStampItem> = defaultWorkshopStamps(),
    val recentAppPackages: List<String> = emptyList(),
    val studioStyleId: String = "",
    val studioChromePaletteId: String = "",
    val autoBackupEnabled: Boolean = true,
    val backupThemesEnabled: Boolean = true,
    val backupLayoutEnabled: Boolean = true,
    val backupFoldersEnabled: Boolean = true,
    val backupWifiOnly: Boolean = false,
    val lastSyncTimestamp: Long = 0L,
    val fontFamilyKey: String = "",
    val fontScale: Float = 1.0f,
    val iconShape: String = "",
    val widgetCornerDp: Int = 12,
    val widgetElevationDp: Int = 2,
    val widgetAccentHex: String = "",
    val widgetTransparentBg: Boolean = false,
    val localOfflineMode: Boolean = false,
    val lockOnLaunchEnabled: Boolean = false,
    val pinnedRailPackages: List<String> = emptyList(),
    val appLaunchCounts: Map<String, Int> = emptyMap()
)

class LocalPreferencesStore(private val context: Context) {
    private object Keys {
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val MINIMAL_MODE = booleanPreferencesKey("minimal_mode")
        val GPU_SAVER_MODE = booleanPreferencesKey("gpu_saver_mode")
        val DESKTOP_LAYOUT = stringPreferencesKey("desktop_layout")
        val TILE_STYLE = stringPreferencesKey("tile_style")
        val TILE_CORNER_DP = intPreferencesKey("tile_corner_dp")
        val ICON_TINT_MODE = stringPreferencesKey("icon_tint_mode")
        val ICON_SCALE = floatPreferencesKey("icon_scale")
        val TILE_SIZES = stringPreferencesKey("tile_sizes")
        val CUSTOM_PRIMARY_HEX = stringPreferencesKey("custom_primary_hex")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val CUSTOM_BG_HEX = stringPreferencesKey("custom_bg_hex")
        val CUSTOM_SURFACE_HEX = stringPreferencesKey("custom_surface_hex")
        val CUSTOM_INK_HEX = stringPreferencesKey("custom_ink_hex")
        val TASKBAR_COLOR_HEX = stringPreferencesKey("taskbar_color_hex")
        val HIDE_TASKBAR_ICONS = booleanPreferencesKey("hide_taskbar_icons")
        val ENABLE_START_MENU = booleanPreferencesKey("enable_start_menu")
        val MOTION_EFFECT_ENABLED = booleanPreferencesKey("motion_effect_enabled")
        val CUSTOM_PIN_CODE = stringPreferencesKey("custom_pin_code")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val SECURITY_ONBOARDING_SHOWN = booleanPreferencesKey("security_onboarding_shown")
        val ICON_BACKING_STYLE = stringPreferencesKey("icon_backing_style")
        val ICON_BORDER_DP = floatPreferencesKey("icon_border_dp")
        val ICON_BORDER_HEX = stringPreferencesKey("icon_border_hex")
        val ICON_PADDING_DP = intPreferencesKey("icon_padding_dp")
        val ICON_SHADOW_ENABLED = booleanPreferencesKey("icon_shadow_enabled")
        val ICON_OVERRIDES_JSON = stringPreferencesKey("icon_overrides_json")
        val SYSTEM_PROMPT_SHOWN = booleanPreferencesKey("system_prompt_shown")
        val LIVE_TILE_FLIP_ENABLED = booleanPreferencesKey("live_tile_flip_enabled")
        val PARALLAX_ENABLED = booleanPreferencesKey("parallax_enabled")
        val HAPTIC_PROFILE = stringPreferencesKey("haptic_profile")
        val UI_SOUND_ENABLED = booleanPreferencesKey("ui_sound_enabled")
        val FOCUS_PROFILE_MODE = stringPreferencesKey("focus_profile_mode")
        val LOCKED_FOLDER_IDS = stringPreferencesKey("locked_folder_ids")
        val BOUND_APP_WIDGET_IDS = stringPreferencesKey("bound_app_widget_ids")
        val ADAPTIVE_RAIL_ENABLED = booleanPreferencesKey("adaptive_rail_enabled")
        val LETTERPRESS_ENABLED = booleanPreferencesKey("letterpress_enabled")
        val MONET_TINT_ENABLED = booleanPreferencesKey("monet_tint_enabled")
        val REACHABILITY_ENABLED = booleanPreferencesKey("reachability_enabled")
        val STAMPS_OVERLAY_ENABLED = booleanPreferencesKey("stamps_overlay_enabled")
        val SAVED_PALETTES_JSON = stringPreferencesKey("saved_palettes_json")
        val WORKSHOP_STAMPS_JSON = stringPreferencesKey("workshop_stamps_json")
        val RECENT_APP_PACKAGES = stringPreferencesKey("recent_app_packages")
        val STUDIO_STYLE_ID = stringPreferencesKey("studio_style_id")
        val STUDIO_CHROME_PALETTE_ID = stringPreferencesKey("studio_chrome_palette_id")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val BACKUP_THEMES_ENABLED = booleanPreferencesKey("backup_themes_enabled")
        val BACKUP_LAYOUT_ENABLED = booleanPreferencesKey("backup_layout_enabled")
        val BACKUP_FOLDERS_ENABLED = booleanPreferencesKey("backup_folders_enabled")
        val BACKUP_WIFI_ONLY = booleanPreferencesKey("backup_wifi_only")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
        val FONT_FAMILY_KEY = stringPreferencesKey("font_family_key")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val WIDGET_CORNER_DP = intPreferencesKey("widget_corner_dp")
        val WIDGET_ELEVATION_DP = intPreferencesKey("widget_elevation_dp")
        val WIDGET_ACCENT_HEX = stringPreferencesKey("widget_accent_hex")
        val WIDGET_TRANSPARENT_BG = booleanPreferencesKey("widget_transparent_bg")
        val LOCAL_OFFLINE_MODE = booleanPreferencesKey("local_offline_mode")
        val LOCK_ON_LAUNCH_ENABLED = booleanPreferencesKey("lock_on_launch_enabled")
        val PINNED_RAIL_PACKAGES = stringPreferencesKey("pinned_rail_packages")
        val APP_LAUNCH_COUNTS = stringPreferencesKey("app_launch_counts")
    }

    val cachedSettings: Flow<LocalCachedSettings> = context.vnutryankaDataStore.data.map { prefs ->
        LocalCachedSettings(
            activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: "vnutryanka_ink_stamp",
            darkMode = prefs[Keys.DARK_MODE] ?: false,
            minimalMode = prefs[Keys.MINIMAL_MODE] ?: false,
            gpuSaverMode = prefs[Keys.GPU_SAVER_MODE] ?: false,
            desktopLayout = prefs[Keys.DESKTOP_LAYOUT] ?: DesktopLayoutMode.LUMIA_TILES.name,
            tileStyle = prefs[Keys.TILE_STYLE] ?: MetroTileStyle.LUMIA_ACCENT.name,
            tileCornerDp = prefs[Keys.TILE_CORNER_DP] ?: 2,
            iconTintMode = prefs[Keys.ICON_TINT_MODE] ?: IconTintMode.ORIGINAL.name,
            iconScale = prefs[Keys.ICON_SCALE] ?: 1.0f,
            tileSizes = decodeTileSizes(prefs[Keys.TILE_SIZES].orEmpty()),
            customPrimaryHex = prefs[Keys.CUSTOM_PRIMARY_HEX].orEmpty(),
            customAccentHex = prefs[Keys.CUSTOM_ACCENT_HEX].orEmpty(),
            customBackgroundHex = prefs[Keys.CUSTOM_BG_HEX].orEmpty(),
            customSurfaceHex = prefs[Keys.CUSTOM_SURFACE_HEX].orEmpty(),
            customInkHex = prefs[Keys.CUSTOM_INK_HEX].orEmpty(),
            taskbarColorHex = prefs[Keys.TASKBAR_COLOR_HEX].orEmpty(),
            hideTaskbarIcons = prefs[Keys.HIDE_TASKBAR_ICONS] ?: false,
            enableStartMenu = prefs[Keys.ENABLE_START_MENU] ?: true,
            motionEffectEnabled = prefs[Keys.MOTION_EFFECT_ENABLED] ?: true,
            customPinCode = prefs[Keys.CUSTOM_PIN_CODE] ?: "1111",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            securityOnboardingShown = prefs[Keys.SECURITY_ONBOARDING_SHOWN] ?: false,
            iconBackingStyle = prefs[Keys.ICON_BACKING_STYLE] ?: IconBackingStyle.SOLID_SURFACE.name,
            iconBorderDp = prefs[Keys.ICON_BORDER_DP] ?: 1.2f,
            iconBorderHex = prefs[Keys.ICON_BORDER_HEX].orEmpty(),
            iconPaddingDp = prefs[Keys.ICON_PADDING_DP] ?: 7,
            iconShadowEnabled = prefs[Keys.ICON_SHADOW_ENABLED] ?: false,
            iconOverrides = decodeIconOverrides(prefs[Keys.ICON_OVERRIDES_JSON].orEmpty()),
            systemPromptShown = prefs[Keys.SYSTEM_PROMPT_SHOWN] ?: false,
            liveTileFlipEnabled = prefs[Keys.LIVE_TILE_FLIP_ENABLED] ?: true,
            parallaxEnabled = prefs[Keys.PARALLAX_ENABLED] ?: true,
            hapticProfile = prefs[Keys.HAPTIC_PROFILE] ?: HapticProfile.INK_STAMP.name,
            uiSoundEnabled = prefs[Keys.UI_SOUND_ENABLED] ?: false,
            focusProfileMode = prefs[Keys.FOCUS_PROFILE_MODE] ?: FocusProfileMode.MANUAL.name,
            lockedFolderIds = decodeStringSet(prefs[Keys.LOCKED_FOLDER_IDS].orEmpty()),
            boundAppWidgetIds = decodeIntList(prefs[Keys.BOUND_APP_WIDGET_IDS].orEmpty()),
            adaptiveRailEnabled = prefs[Keys.ADAPTIVE_RAIL_ENABLED] ?: false,
            letterpressEnabled = prefs[Keys.LETTERPRESS_ENABLED] ?: true,
            monetTintEnabled = prefs[Keys.MONET_TINT_ENABLED] ?: true,
            reachabilityEnabled = prefs[Keys.REACHABILITY_ENABLED] ?: false,
            stampsOverlayEnabled = prefs[Keys.STAMPS_OVERLAY_ENABLED] ?: false,
            savedPalettePresets = decodePalettePresets(prefs[Keys.SAVED_PALETTES_JSON].orEmpty()),
            workshopStamps = decodeWorkshopStamps(prefs[Keys.WORKSHOP_STAMPS_JSON].orEmpty()),
            recentAppPackages = decodeStringList(prefs[Keys.RECENT_APP_PACKAGES].orEmpty()),
            studioStyleId = prefs[Keys.STUDIO_STYLE_ID].orEmpty(),
            studioChromePaletteId = prefs[Keys.STUDIO_CHROME_PALETTE_ID].orEmpty(),
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
            backupThemesEnabled = prefs[Keys.BACKUP_THEMES_ENABLED] ?: true,
            backupLayoutEnabled = prefs[Keys.BACKUP_LAYOUT_ENABLED] ?: true,
            backupFoldersEnabled = prefs[Keys.BACKUP_FOLDERS_ENABLED] ?: true,
            backupWifiOnly = prefs[Keys.BACKUP_WIFI_ONLY] ?: false,
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
            fontFamilyKey = prefs[Keys.FONT_FAMILY_KEY].orEmpty(),
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            iconShape = prefs[Keys.ICON_SHAPE].orEmpty(),
            widgetCornerDp = prefs[Keys.WIDGET_CORNER_DP] ?: 12,
            widgetElevationDp = prefs[Keys.WIDGET_ELEVATION_DP] ?: 2,
            widgetAccentHex = prefs[Keys.WIDGET_ACCENT_HEX].orEmpty(),
            widgetTransparentBg = prefs[Keys.WIDGET_TRANSPARENT_BG] ?: false,
            localOfflineMode = prefs[Keys.LOCAL_OFFLINE_MODE] ?: false,
            lockOnLaunchEnabled = prefs[Keys.LOCK_ON_LAUNCH_ENABLED] ?: false,
            pinnedRailPackages = decodeStringList(prefs[Keys.PINNED_RAIL_PACKAGES].orEmpty()),
            appLaunchCounts = decodeLaunchCounts(prefs[Keys.APP_LAUNCH_COUNTS].orEmpty())
        )
    }

    suspend fun saveLocalFlags(
        activeThemeId: String,
        darkMode: Boolean,
        minimalMode: Boolean,
        gpuSaverMode: Boolean
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME_ID] = activeThemeId
            prefs[Keys.DARK_MODE] = darkMode
            prefs[Keys.MINIMAL_MODE] = minimalMode
            prefs[Keys.GPU_SAVER_MODE] = gpuSaverMode
        }
    }

    suspend fun saveMetroConfig(
        desktopLayout: String? = null,
        tileStyle: String? = null,
        tileCornerDp: Int? = null,
        iconTintMode: String? = null,
        iconScale: Float? = null,
        tileSizes: Map<String, MetroTileSize>? = null,
        customPrimaryHex: String? = null,
        customAccentHex: String? = null,
        customBackgroundHex: String? = null,
        customSurfaceHex: String? = null,
        customInkHex: String? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            desktopLayout?.let { prefs[Keys.DESKTOP_LAYOUT] = it }
            tileStyle?.let { prefs[Keys.TILE_STYLE] = it }
            tileCornerDp?.let { prefs[Keys.TILE_CORNER_DP] = it }
            iconTintMode?.let { prefs[Keys.ICON_TINT_MODE] = it }
            iconScale?.let { prefs[Keys.ICON_SCALE] = it }
            tileSizes?.let { prefs[Keys.TILE_SIZES] = encodeTileSizes(it) }
            customPrimaryHex?.let { prefs[Keys.CUSTOM_PRIMARY_HEX] = it }
            customAccentHex?.let { prefs[Keys.CUSTOM_ACCENT_HEX] = it }
            customBackgroundHex?.let { prefs[Keys.CUSTOM_BG_HEX] = it }
            customSurfaceHex?.let { prefs[Keys.CUSTOM_SURFACE_HEX] = it }
            customInkHex?.let { prefs[Keys.CUSTOM_INK_HEX] = it }
        }
    }

    suspend fun saveIconEditorConfig(
        backingStyle: String? = null,
        borderDp: Float? = null,
        borderHex: String? = null,
        paddingDp: Int? = null,
        shadowEnabled: Boolean? = null,
        iconTintMode: String? = null,
        iconScale: Float? = null,
        overrides: Map<String, AppIconOverride>? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            backingStyle?.let { prefs[Keys.ICON_BACKING_STYLE] = it }
            borderDp?.let { prefs[Keys.ICON_BORDER_DP] = it }
            borderHex?.let { prefs[Keys.ICON_BORDER_HEX] = it }
            paddingDp?.let { prefs[Keys.ICON_PADDING_DP] = it }
            shadowEnabled?.let { prefs[Keys.ICON_SHADOW_ENABLED] = it }
            iconTintMode?.let { prefs[Keys.ICON_TINT_MODE] = it }
            iconScale?.let { prefs[Keys.ICON_SCALE] = it }
            overrides?.let { prefs[Keys.ICON_OVERRIDES_JSON] = encodeIconOverrides(it) }
        }
    }

    suspend fun saveDesktopTaskbarConfig(
        taskbarColorHex: String? = null,
        hideTaskbarIcons: Boolean? = null,
        enableStartMenu: Boolean? = null,
        motionEffectEnabled: Boolean? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            taskbarColorHex?.let { prefs[Keys.TASKBAR_COLOR_HEX] = it }
            hideTaskbarIcons?.let { prefs[Keys.HIDE_TASKBAR_ICONS] = it }
            enableStartMenu?.let { prefs[Keys.ENABLE_START_MENU] = it }
            motionEffectEnabled?.let { prefs[Keys.MOTION_EFFECT_ENABLED] = it }
        }
    }

    suspend fun saveSecurityConfig(
        customPinCode: String? = null,
        biometricEnabled: Boolean? = null,
        securityOnboardingShown: Boolean? = null,
        lockOnLaunchEnabled: Boolean? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            customPinCode?.let { prefs[Keys.CUSTOM_PIN_CODE] = it }
            biometricEnabled?.let { prefs[Keys.BIOMETRIC_ENABLED] = it }
            securityOnboardingShown?.let { prefs[Keys.SECURITY_ONBOARDING_SHOWN] = it }
            lockOnLaunchEnabled?.let { prefs[Keys.LOCK_ON_LAUNCH_ENABLED] = it }
        }
    }

    suspend fun saveLocalOfflineMode(enabled: Boolean) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.LOCAL_OFFLINE_MODE] = enabled
        }
    }

    suspend fun saveLockOnLaunchEnabled(enabled: Boolean) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.LOCK_ON_LAUNCH_ENABLED] = enabled
        }
    }

    suspend fun saveSystemPromptShown(shown: Boolean) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.SYSTEM_PROMPT_SHOWN] = shown
        }
    }

    suspend fun saveExperienceConfig(
        liveTileFlipEnabled: Boolean? = null,
        parallaxEnabled: Boolean? = null,
        hapticProfile: String? = null,
        uiSoundEnabled: Boolean? = null,
        focusProfileMode: String? = null,
        lockedFolderIds: Set<String>? = null,
        boundAppWidgetIds: List<Int>? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            liveTileFlipEnabled?.let { prefs[Keys.LIVE_TILE_FLIP_ENABLED] = it }
            parallaxEnabled?.let { prefs[Keys.PARALLAX_ENABLED] = it }
            hapticProfile?.let { prefs[Keys.HAPTIC_PROFILE] = it }
            uiSoundEnabled?.let { prefs[Keys.UI_SOUND_ENABLED] = it }
            focusProfileMode?.let { prefs[Keys.FOCUS_PROFILE_MODE] = it }
            lockedFolderIds?.let { prefs[Keys.LOCKED_FOLDER_IDS] = it.joinToString(",") }
            boundAppWidgetIds?.let { prefs[Keys.BOUND_APP_WIDGET_IDS] = it.joinToString(",") }
        }
    }

    suspend fun saveHarmonicUiConfig(
        adaptiveRailEnabled: Boolean? = null,
        letterpressEnabled: Boolean? = null,
        monetTintEnabled: Boolean? = null,
        reachabilityEnabled: Boolean? = null,
        stampsOverlayEnabled: Boolean? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            adaptiveRailEnabled?.let { prefs[Keys.ADAPTIVE_RAIL_ENABLED] = it }
            letterpressEnabled?.let { prefs[Keys.LETTERPRESS_ENABLED] = it }
            monetTintEnabled?.let { prefs[Keys.MONET_TINT_ENABLED] = it }
            reachabilityEnabled?.let { prefs[Keys.REACHABILITY_ENABLED] = it }
            stampsOverlayEnabled?.let { prefs[Keys.STAMPS_OVERLAY_ENABLED] = it }
        }
    }

    suspend fun saveSavedPalettePresets(presets: List<SavedPalettePreset>) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.SAVED_PALETTES_JSON] = encodePalettePresets(presets.take(3))
        }
    }

    suspend fun saveWorkshopStamps(stamps: List<WorkshopStampItem>) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.WORKSHOP_STAMPS_JSON] = encodeWorkshopStamps(stamps.take(6))
        }
    }

    suspend fun saveRecentAppPackages(packages: List<String>) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.RECENT_APP_PACKAGES] = packages.distinct().take(8).joinToString(",")
        }
    }

    suspend fun savePinnedRailPackages(packages: List<String>) {
        context.vnutryankaDataStore.edit { prefs ->
            prefs[Keys.PINNED_RAIL_PACKAGES] = packages.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(12).joinToString(",")
        }
    }

    suspend fun recordAppLaunch(packageName: String) {
        val pkg = packageName.trim()
        if (pkg.isEmpty()) return
        context.vnutryankaDataStore.edit { prefs ->
            val currentRecent = decodeStringList(prefs[Keys.RECENT_APP_PACKAGES].orEmpty())
            val nextRecent = (listOf(pkg) + currentRecent.filterNot { it == pkg }).take(8)
            prefs[Keys.RECENT_APP_PACKAGES] = nextRecent.joinToString(",")

            val currentCounts = decodeLaunchCounts(prefs[Keys.APP_LAUNCH_COUNTS].orEmpty()).toMutableMap()
            currentCounts[pkg] = (currentCounts[pkg] ?: 0) + 1
            val trimmed = currentCounts.entries
                .sortedByDescending { it.value }
                .take(60)
                .associate { it.key to it.value }
            prefs[Keys.APP_LAUNCH_COUNTS] = encodeLaunchCounts(trimmed)
        }
    }

    suspend fun saveStudioDesignConfig(
        studioStyleId: String? = null,
        studioChromePaletteId: String? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            studioStyleId?.let { prefs[Keys.STUDIO_STYLE_ID] = it }
            studioChromePaletteId?.let { prefs[Keys.STUDIO_CHROME_PALETTE_ID] = it }
        }
    }

    private fun encodeTileSizes(map: Map<String, MetroTileSize>): String =
        map.entries.joinToString(";") { "${it.key}=${it.value.name}" }

    private fun decodeTileSizes(raw: String): Map<String, MetroTileSize> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val idx = entry.indexOf('=')
            if (idx <= 0) null
            else {
                val key = entry.substring(0, idx)
                val valName = entry.substring(idx + 1)
                key to MetroTileSize.fromRaw(valName)
            }
        }.toMap()
    }

    private fun encodeIconOverrides(map: Map<String, AppIconOverride>): String {
        val arr = JSONArray()
        map.values.forEach { ov ->
            arr.put(
                JSONObject().apply {
                    put("pkg", ov.packageName)
                    put("lbl", ov.customLabel)
                    put("bdg", ov.badgeText)
                    put("tint", ov.tintHex)
                    put("img", ov.customImagePath)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeIconOverrides(raw: String): Map<String, AppIconOverride> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val pkg = obj.optString("pkg")
                    if (pkg.isNotBlank()) {
                        put(
                            pkg,
                            AppIconOverride(
                                packageName = pkg,
                                customLabel = obj.optString("lbl"),
                                badgeText = obj.optString("bdg"),
                                tintHex = obj.optString("tint"),
                                customImagePath = obj.optString("img")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodePalettePresets(presets: List<SavedPalettePreset>): String {
        val arr = JSONArray()
        presets.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("primary", p.primaryHex)
                    put("accent", p.accentHex)
                    put("bg", p.backgroundHex)
                    put("surface", p.surfaceHex)
                    put("ink", p.inkHex)
                    put("dark", p.darkMode)
                }
            )
        }
        return arr.toString()
    }

    private fun decodePalettePresets(raw: String): List<SavedPalettePreset> {
        if (raw.isBlank()) return defaultSavedPalettePresets()
        return runCatching {
            val arr = JSONArray(raw)
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        SavedPalettePreset(
                            id = o.optString("id", "preset_$i"),
                            name = o.optString("name", "Палитра ${i + 1}"),
                            primaryHex = o.optString("primary", "#2B3440"),
                            accentHex = o.optString("accent", "#A6262E"),
                            backgroundHex = o.optString("bg"),
                            surfaceHex = o.optString("surface"),
                            inkHex = o.optString("ink"),
                            darkMode = o.optBoolean("dark", false)
                        )
                    )
                }
            }
            list.ifEmpty { defaultSavedPalettePresets() }
        }.getOrDefault(defaultSavedPalettePresets())
    }

    private fun encodeWorkshopStamps(stamps: List<WorkshopStampItem>): String {
        val arr = JSONArray()
        stamps.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("text", s.text)
                    put("x", s.xFraction.toDouble())
                    put("y", s.yFraction.toDouble())
                    put("rot", s.rotationDeg.toDouble())
                    put("col", s.colorHex)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeWorkshopStamps(raw: String): List<WorkshopStampItem> {
        if (raw.isBlank()) return defaultWorkshopStamps()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val text = o.optString("text")
                    if (text.isNotBlank()) {
                        add(
                            WorkshopStampItem(
                                id = o.optString("id", "stamp_$i"),
                                text = text,
                                xFraction = o.optDouble("x", 0.7).toFloat().coerceIn(0.05f, 0.9f),
                                yFraction = o.optDouble("y", 0.2).toFloat().coerceIn(0.08f, 0.88f),
                                rotationDeg = o.optDouble("rot", -6.0).toFloat(),
                                colorHex = o.optString("col")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(defaultWorkshopStamps())
    }

    suspend fun saveBackupToggles(
        autoBackup: Boolean? = null,
        backupThemes: Boolean? = null,
        backupLayout: Boolean? = null,
        backupFolders: Boolean? = null,
        wifiOnly: Boolean? = null,
        lastSyncTimestamp: Long? = null
    ) {
        context.vnutryankaDataStore.edit { prefs ->
            if (autoBackup != null) prefs[Keys.AUTO_BACKUP_ENABLED] = autoBackup
            if (backupThemes != null) prefs[Keys.BACKUP_THEMES_ENABLED] = backupThemes
            if (backupLayout != null) prefs[Keys.BACKUP_LAYOUT_ENABLED] = backupLayout
            if (backupFolders != null) prefs[Keys.BACKUP_FOLDERS_ENABLED] = backupFolders
            if (wifiOnly != null) prefs[Keys.BACKUP_WIFI_ONLY] = wifiOnly
            if (lastSyncTimestamp != null) prefs[Keys.LAST_SYNC_TIMESTAMP] = lastSyncTimestamp
        }
    }

    suspend fun saveThemeAndWidgetsConfig(
        primaryHex: String? = null,
        accentHex: String? = null,
        backgroundHex: String? = null,
        surfaceHex: String? = null,
        inkHex: String? = null,
        darkMode: Boolean? = null,
        fontFamilyKey: String? = null,
        fontScale: Float? = null,
        iconShape: String? = null,
        iconTintMode: String? = null,
        iconBackingStyle: String? = null,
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
        context.vnutryankaDataStore.edit { prefs ->
            primaryHex?.let { prefs[Keys.CUSTOM_PRIMARY_HEX] = it }
            accentHex?.let { prefs[Keys.CUSTOM_ACCENT_HEX] = it }
            backgroundHex?.let { prefs[Keys.CUSTOM_BG_HEX] = it }
            surfaceHex?.let { prefs[Keys.CUSTOM_SURFACE_HEX] = it }
            inkHex?.let { prefs[Keys.CUSTOM_INK_HEX] = it }
            darkMode?.let { prefs[Keys.DARK_MODE] = it }
            fontFamilyKey?.let { prefs[Keys.FONT_FAMILY_KEY] = it }
            fontScale?.let { prefs[Keys.FONT_SCALE] = it.coerceIn(0.75f, 1.4f) }
            iconShape?.let { prefs[Keys.ICON_SHAPE] = it }
            iconTintMode?.let { prefs[Keys.ICON_TINT_MODE] = it }
            iconBackingStyle?.let { prefs[Keys.ICON_BACKING_STYLE] = it }
            iconScale?.let { prefs[Keys.ICON_SCALE] = it.coerceIn(0.75f, 1.35f) }
            iconBorderDp?.let { prefs[Keys.ICON_BORDER_DP] = it.coerceIn(0f, 6f) }
            iconBorderHex?.let { prefs[Keys.ICON_BORDER_HEX] = it }
            iconPaddingDp?.let { prefs[Keys.ICON_PADDING_DP] = it.coerceIn(0, 16) }
            iconShadowEnabled?.let { prefs[Keys.ICON_SHADOW_ENABLED] = it }
            widgetCornerDp?.let { prefs[Keys.WIDGET_CORNER_DP] = it.coerceIn(0, 28) }
            widgetElevationDp?.let { prefs[Keys.WIDGET_ELEVATION_DP] = it.coerceIn(0, 12) }
            widgetAccentHex?.let { prefs[Keys.WIDGET_ACCENT_HEX] = it }
            widgetTransparentBg?.let { prefs[Keys.WIDGET_TRANSPARENT_BG] = it }
            tileCornerDp?.let { prefs[Keys.TILE_CORNER_DP] = it.coerceIn(0, 28) }
            tileStyle?.let { prefs[Keys.TILE_STYLE] = it }
            liveTileFlipEnabled?.let { prefs[Keys.LIVE_TILE_FLIP_ENABLED] = it }
            parallaxEnabled?.let { prefs[Keys.PARALLAX_ENABLED] = it }
        }
    }

    private fun decodeStringSet(raw: String): Set<String> =
        raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    private fun decodeStringList(raw: String): List<String> =
        raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }.distinct()

    private fun decodeIntList(raw: String): List<Int> =
        raw.split(',').mapNotNull { it.trim().toIntOrNull() }.distinct()

    private fun encodeLaunchCounts(map: Map<String, Int>): String =
        map.entries.joinToString(";") { "${it.key}=${it.value}" }

    private fun decodeLaunchCounts(raw: String): Map<String, Int> {
        if (raw.isBlank()) return emptyMap()
        return raw.split(";").mapNotNull { entry ->
            val idx = entry.indexOf('=')
            if (idx <= 0) null
            else {
                val key = entry.substring(0, idx).trim()
                val count = entry.substring(idx + 1).trim().toIntOrNull()
                if (key.isNotEmpty() && count != null && count > 0) key to count else null
            }
        }.toMap()
    }
}
