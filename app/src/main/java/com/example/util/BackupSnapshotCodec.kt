package com.example.util

import com.example.data.local.LocalCachedSettings
import com.example.data.model.CustomTheme
import com.example.data.model.CustomWidget
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.ui.wallpaper.ParticleTouchMode
import com.example.ui.wallpaper.ParticleWallpaperConfig
import com.example.ui.wallpaper.ParticleWallpaperPreset

/**
 * Pure JVM encoder/decoder for Firestore CloudBackup.snapshotData maps.
 * Guarantees total map size stays strictly <= 29 keys (firestore.rules enforces <= 30)
 * while capturing theme presets, up to 8 custom themes, particle live wallpaper (including
 * photo overlay & dim settings), acrylic tuning, layout mode, tile sizes, taskbar config,
 * tile order, folders with vaultLocked flags, and custom widgets.
 */
object BackupSnapshotCodec {
    const val SCHEMA_VERSION = 4
    const val MAX_SNAPSHOT_KEYS = 29
    const val MAX_CUSTOM_THEMES = 8
    const val AUTO_BACKUP_INTERVAL_MS = 24L * 60L * 60L * 1000L

    data class DecodedLocalConfig(
        val desktopLayout: String? = null,
        val tileStyle: String? = null,
        val tileCornerDp: Int? = null,
        val customPrimaryHex: String? = null,
        val customBackgroundHex: String? = null,
        val customSurfaceHex: String? = null,
        val customInkHex: String? = null,
        val customAccentHex: String? = null,
        val acrylicBlurRadiusDp: Float? = null,
        val acrylicLightIntensity: Float? = null,
        val acrylicDepthEnabled: Boolean? = null,
        val acrylicLightSweepEnabled: Boolean? = null,
        val acrylicNoiseEnabled: Boolean? = null,
        val taskbarAlignment: String? = null,
        val taskbarAcrylicEnabled: Boolean? = null,
        val taskbarOpacity: Float? = null,
        val taskbarCompact: Boolean? = null,
        val taskbarShowLabels: Boolean? = null,
        val taskbarColorHex: String? = null,
        val hideTaskbarIcons: Boolean? = null,
        val enableStartMenu: Boolean? = null,
        val win11TileOrder: List<String>? = null,
        val pinnedRailPackages: List<String>? = null,
        val tileSizes: Map<String, MetroTileSize>? = null,
        val particleConfig: ParticleWallpaperConfig? = null,
        val folders: List<LauncherFolder>? = null,
        val lockedFolderIds: Set<String>? = null,
        val widgets: List<CustomWidget>? = null,
        val customThemes: List<CustomTheme>? = null
    )

    fun shouldRunAutoBackup(
        autoBackupEnabled: Boolean,
        wifiOnly: Boolean,
        isOnUnmeteredWifi: Boolean,
        lastSyncTimestampMs: Long,
        nowMs: Long
    ): Boolean {
        if (!autoBackupEnabled) return false
        if (wifiOnly && !isOnUnmeteredWifi) return false
        if (lastSyncTimestampMs <= 0L) return true
        return (nowMs - lastSyncTimestampMs) >= AUTO_BACKUP_INTERVAL_MS
    }

    fun buildSnapshot(
        profile: LauncherProfile,
        metro: LocalCachedSettings,
        folderCount: Int,
        folders: List<LauncherFolder> = emptyList(),
        widgets: List<CustomWidget> = emptyList(),
        customThemes: List<CustomTheme> = emptyList(),
        lockedFolderIds: Set<String> = metro.lockedFolderIds,
        particleConfig: ParticleWallpaperConfig = metro.toParticleWallpaperConfig()
    ): Map<String, Any> {
        val map = linkedMapOf<String, Any>("backupScopeVersion" to SCHEMA_VERSION)

        if (metro.backupThemesEnabled) {
            map["activeThemeId"] = profile.activeThemeId.take(64)
            map["darkMode"] = profile.darkMode
            map["accentHex"] = profile.accentHex.take(10)
            map["customPrimaryHex"] = metro.customPrimaryHex.take(10)
            map["customBackgroundHex"] = metro.customBackgroundHex.take(10)
            map["customSurfaceHex"] = metro.customSurfaceHex.take(10)
            map["customInkHex"] = metro.customInkHex.take(10)
            map["iconShape"] = profile.iconShape.take(24)
            map["fontStyle"] = profile.fontStyle.take(40)
            map["wallpaperStyle"] = profile.wallpaperStyle.take(40)
            map["acrylicTuning"] = listOf(
                metro.acrylicBlurRadiusDp.coerceIn(0f, 48f),
                metro.acrylicLightIntensity.coerceIn(0f, 1.5f),
                metro.acrylicDepthEnabled,
                metro.acrylicLightSweepEnabled,
                metro.acrylicNoiseEnabled
            ).joinToString(";")
            val safeP = particleConfig.clamped()
            map["particleWallpaper"] = listOf(
                safeP.preset.id,
                safeP.density,
                safeP.speed,
                safeP.touchMode.name,
                safeP.touchStrength,
                safeP.gyroEnabled,
                safeP.connectLines,
                safeP.useThemeColors,
                safeP.customAccentHex.replace(";", ""),
                safeP.overlayOnPhoto,
                safeP.photoDimAlpha
            ).joinToString(";")
            map["customThemesData"] = encodeCustomThemes(customThemes)
        }

        if (metro.backupLayoutEnabled) {
            map["desktopLayout"] = metro.desktopLayout.take(32)
            map["gridIndex"] = profile.gridIndex.coerceIn(0, 4)
            map["transitionStyle"] = profile.transitionStyle.take(32)
            map["minimalMode"] = profile.minimalMode
            map["gpuSaverMode"] = profile.gpuSaverMode
            map["lockScreenIndex"] = profile.lockScreenIndex.coerceIn(0, 4)
            map["tileStyle"] = metro.tileStyle.take(32)
            map["tileCornerDp"] = metro.tileCornerDp.coerceIn(0, 28)
            map["taskbarConfig"] = listOf(
                metro.taskbarAlignment,
                metro.taskbarAcrylicEnabled,
                metro.taskbarOpacity.coerceIn(0.20f, 0.95f),
                metro.taskbarCompact,
                metro.taskbarShowLabels,
                metro.taskbarColorHex.take(10),
                metro.hideTaskbarIcons,
                metro.enableStartMenu
            ).joinToString(";")
            map["win11TileOrderCsv"] = metro.win11TileOrder.take(32).joinToString(",")
            map["tileSizesCsv"] = metro.tileSizes.entries
                .take(40)
                .joinToString(",") { "${escape(it.key)}=${it.value.name}" }
            map["widgetsData"] = encodeWidgets(widgets)
        }

        if (metro.backupFoldersEnabled) {
            map["folderCount"] = folderCount.coerceAtLeast(folders.size).coerceAtLeast(0)
            map["pinnedRailCsv"] = metro.pinnedRailPackages.take(12).joinToString(",")
            map["foldersData"] = encodeFolders(folders, lockedFolderIds)
        }

        return map
    }

    fun decodeLocalConfig(snap: Map<String, Any>): DecodedLocalConfig {
        val acrylicParts = (snap["acrylicTuning"] as? String)?.split(";")
        val taskbarParts = (snap["taskbarConfig"] as? String)?.split(";")
        val particleParts = (snap["particleWallpaper"] as? String)?.split(";")

        val decodedParticle = if (particleParts != null && particleParts.size >= 8) {
            ParticleWallpaperConfig(
                preset = ParticleWallpaperPreset.fromId(particleParts.getOrNull(0)),
                density = particleParts.getOrNull(1)?.toFloatOrNull() ?: 0.62f,
                speed = particleParts.getOrNull(2)?.toFloatOrNull() ?: 0.68f,
                touchMode = ParticleTouchMode.fromRaw(particleParts.getOrNull(3)),
                touchStrength = particleParts.getOrNull(4)?.toFloatOrNull() ?: 0.78f,
                gyroEnabled = particleParts.getOrNull(5)?.toBooleanStrictOrNull() ?: true,
                connectLines = particleParts.getOrNull(6)?.toBooleanStrictOrNull() ?: true,
                useThemeColors = particleParts.getOrNull(7)?.toBooleanStrictOrNull() ?: true,
                customAccentHex = particleParts.getOrNull(8).orEmpty(),
                overlayOnPhoto = particleParts.getOrNull(9)?.toBooleanStrictOrNull() ?: false,
                photoDimAlpha = particleParts.getOrNull(10)?.toFloatOrNull() ?: 0.42f
            ).clamped()
        } else null

        val decodedTileSizes = (snap["tileSizesCsv"] as? String)?.let { raw ->
            if (raw.isBlank()) emptyMap()
            else raw.split(",").mapNotNull { entry ->
                val idx = entry.indexOf('=')
                if (idx <= 0) null
                else {
                    val key = unescape(entry.substring(0, idx)).trim()
                    val sizeName = entry.substring(idx + 1).trim()
                    if (key.isEmpty()) null else key to MetroTileSize.fromRaw(sizeName)
                }
            }.toMap()
        }

        val decodedFoldersWithLocks = (snap["foldersData"] as? String)?.let { decodeFolders(it) }

        return DecodedLocalConfig(
            desktopLayout = (snap["desktopLayout"] as? String)?.takeIf { it.isNotBlank() },
            tileStyle = (snap["tileStyle"] as? String)?.takeIf { it.isNotBlank() },
            tileCornerDp = (snap["tileCornerDp"] as? Number)?.toInt()?.coerceIn(0, 28),
            customPrimaryHex = snap["customPrimaryHex"] as? String,
            customBackgroundHex = snap["customBackgroundHex"] as? String,
            customSurfaceHex = snap["customSurfaceHex"] as? String,
            customInkHex = snap["customInkHex"] as? String,
            customAccentHex = snap["accentHex"] as? String,
            acrylicBlurRadiusDp = acrylicParts?.getOrNull(0)?.toFloatOrNull()?.coerceIn(0f, 48f),
            acrylicLightIntensity = acrylicParts?.getOrNull(1)?.toFloatOrNull()?.coerceIn(0f, 1.5f),
            acrylicDepthEnabled = acrylicParts?.getOrNull(2)?.toBooleanStrictOrNull(),
            acrylicLightSweepEnabled = acrylicParts?.getOrNull(3)?.toBooleanStrictOrNull(),
            acrylicNoiseEnabled = acrylicParts?.getOrNull(4)?.toBooleanStrictOrNull(),
            taskbarAlignment = taskbarParts?.getOrNull(0)?.takeIf { it.isNotBlank() },
            taskbarAcrylicEnabled = taskbarParts?.getOrNull(1)?.toBooleanStrictOrNull(),
            taskbarOpacity = taskbarParts?.getOrNull(2)?.toFloatOrNull()?.coerceIn(0.20f, 0.95f),
            taskbarCompact = taskbarParts?.getOrNull(3)?.toBooleanStrictOrNull(),
            taskbarShowLabels = taskbarParts?.getOrNull(4)?.toBooleanStrictOrNull(),
            taskbarColorHex = taskbarParts?.getOrNull(5),
            hideTaskbarIcons = taskbarParts?.getOrNull(6)?.toBooleanStrictOrNull(),
            enableStartMenu = taskbarParts?.getOrNull(7)?.toBooleanStrictOrNull(),
            win11TileOrder = (snap["win11TileOrderCsv"] as? String)
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() },
            pinnedRailPackages = (snap["pinnedRailCsv"] as? String)
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() },
            tileSizes = decodedTileSizes,
            particleConfig = decodedParticle,
            folders = decodedFoldersWithLocks?.first,
            lockedFolderIds = decodedFoldersWithLocks?.second,
            widgets = (snap["widgetsData"] as? String)?.let { decodeWidgets(it) },
            customThemes = (snap["customThemesData"] as? String)?.let { decodeCustomThemes(it) }
        )
    }

    private fun encodeFolders(folders: List<LauncherFolder>, lockedFolderIds: Set<String>): String =
        folders.take(16).joinToString("\n") { f ->
            listOf(
                escape(f.id.take(64)),
                escape(f.name.take(40)),
                escape(f.colorHex.take(10)),
                f.pageIndex.coerceIn(0, 10).toString(),
                f.packageNames.take(24).joinToString(",") { escape(it) },
                if (f.id in lockedFolderIds) "1" else "0"
            ).joinToString("|")
        }

    private fun decodeFolders(raw: String): Pair<List<LauncherFolder>, Set<String>> {
        if (raw.isBlank()) return emptyList<LauncherFolder>() to emptySet()
        val locked = linkedSetOf<String>()
        val folders = raw.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 5) null
            else {
                val id = unescape(parts[0])
                if (parts.getOrNull(5) == "1" && id.isNotBlank()) {
                    locked.add(id)
                }
                LauncherFolder(
                    id = id,
                    name = unescape(parts[1]).ifBlank { "Папка" }.take(40),
                    colorHex = unescape(parts[2]).ifBlank { "#2B3440" }.take(10),
                    pageIndex = parts[3].toIntOrNull()?.coerceIn(0, 10) ?: 0,
                    packageNames = parts[4]
                        .split(",")
                        .filter { it.isNotEmpty() }
                        .map { unescape(it) }
                        .take(24)
                )
            }
        }
        return folders to locked
    }

    private fun encodeCustomThemes(themes: List<CustomTheme>): String =
        themes.take(MAX_CUSTOM_THEMES).joinToString("\n") { t ->
            listOf(
                escape(t.id.take(64)),
                escape(t.name.take(50)),
                if (t.darkMode) "1" else "0",
                escape(t.backgroundHex.take(10)),
                escape(t.surfaceHex.take(10)),
                escape(t.inkHex.take(10)),
                escape(t.accentHex.take(10)),
                escape(t.iconShape.take(24)),
                escape(t.fontKey.take(40)),
                escape(t.wallpaperPattern.take(40)),
                t.stickerLabels.take(20).joinToString(",") { escape(it.take(32)) },
                escape(t.crossPlatformTarget.take(32))
            ).joinToString("|")
        }

    private fun decodeCustomThemes(raw: String): List<CustomTheme> {
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").take(MAX_CUSTOM_THEMES).mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 12) null
            else CustomTheme(
                id = unescape(parts[0]),
                name = unescape(parts[1]).ifBlank { "Авторский оттиск" }.take(50),
                darkMode = parts[2] == "1" || parts[2].equals("true", ignoreCase = true),
                backgroundHex = unescape(parts[3]).ifBlank { "#F7F5F0" }.take(10),
                surfaceHex = unescape(parts[4]).ifBlank { "#ECE8DF" }.take(10),
                inkHex = unescape(parts[5]).ifBlank { "#141316" }.take(10),
                accentHex = unescape(parts[6]).ifBlank { "#2B3440" }.take(10),
                iconShape = unescape(parts[7]).ifBlank { "STAMP" }.take(24),
                fontKey = unescape(parts[8]).ifBlank { "Playfair Display" }.take(40),
                wallpaperPattern = unescape(parts[9]).ifBlank { "StampInk" }.take(40),
                stickerLabels = parts[10]
                    .split(",")
                    .filter { it.isNotEmpty() }
                    .map { unescape(it) }
                    .take(20),
                crossPlatformTarget = unescape(parts[11]).ifBlank { "Android" }.take(32)
            )
        }
    }

    private fun encodeWidgets(widgets: List<CustomWidget>): String =
        widgets.take(12).joinToString("\n") { w ->
            listOf(
                escape(w.id.take(64)),
                escape(w.title.take(50)),
                escape(w.widgetType.take(32)),
                escape(w.developerName.take(50)),
                escape(w.accentHex.take(10)),
                escape(w.bodyText.take(240)),
                w.spanCols.coerceIn(1, 5).toString(),
                w.spanRows.coerceIn(1, 4).toString()
            ).joinToString("|")
        }

    private fun decodeWidgets(raw: String): List<CustomWidget> {
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size < 8) null
            else CustomWidget(
                id = unescape(parts[0]),
                title = unescape(parts[1]).ifBlank { "Виджет" }.take(50),
                widgetType = unescape(parts[2]).ifBlank { "ATELIER_CARD" }.take(32),
                developerName = unescape(parts[3]).ifBlank { "Мастерская" }.take(50),
                accentHex = unescape(parts[4]).ifBlank { "#2B3440" }.take(10),
                bodyText = unescape(parts[5]).take(240),
                spanCols = parts[6].toIntOrNull()?.coerceIn(1, 5) ?: 2,
                spanRows = parts[7].toIntOrNull()?.coerceIn(1, 4) ?: 1
            )
        }
    }

    // Minimal percent-encoding for delimiters (%, |, ,, =, \n) so arbitrary text stays reversible in pure JVM.
    private fun escape(s: String): String =
        s.replace("%", "%25")
            .replace("|", "%7C")
            .replace(",", "%2C")
            .replace("=", "%3D")
            .replace("\n", "%0A")

    private fun unescape(s: String): String =
        s.replace("%0A", "\n")
            .replace("%3D", "=")
            .replace("%2C", ",")
            .replace("%7C", "|")
            .replace("%25", "%")
}
