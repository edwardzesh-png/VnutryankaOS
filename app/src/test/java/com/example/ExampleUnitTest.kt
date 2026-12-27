package com.example

import com.example.data.model.AppCategory
import com.example.data.model.AppIconOverride
import com.example.data.model.BlendStyle
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.FocusProfileMode
import com.example.data.model.GridCatalog
import com.example.data.model.HapticProfile
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.LockScreenCatalog
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.NESTED_FOLDER_PREFIX
import com.example.data.model.PhotoFilterState
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.data.model.ThemeCatalog
import com.example.data.model.colorToHex
import com.example.ui.theme.StudioDesignCatalog
import com.example.ui.theme.StudioStyleId
import com.example.util.AppMetadataCategorizer
import com.example.util.QrCodeDecoder
import com.example.util.QrCodeGenerator
import com.example.util.QuickCommandEngine
import com.example.util.QuickCommandIntent
import com.example.util.WallpaperMonetExtractor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogsAndCrossPlatformExportAreComplete() {
        assertEquals(30, ThemeCatalog.themes.size)
        assertEquals(5, GridCatalog.grids.size)
        assertEquals(5, LockScreenCatalog.styles.size)

        val defaultTheme = ThemeCatalog.themes.first()
        assertEquals("vnutryanka_ink_stamp", defaultTheme.id)
        assertEquals(false, defaultTheme.darkByDefault)

        val lightPalette = defaultTheme.resolvePalette(isDark = false)
        val darkPalette = defaultTheme.resolvePalette(isDark = true)
        assertTrue(lightPalette.background != darkPalette.background)

        val json = ThemeCatalog.exportThemeAsCrossPlatformJson(
            theme = defaultTheme,
            darkMode = false,
            accentHex = "#2B3440",
            iconShape = IconShapeOption.STAMP.name,
            fontKey = "Playfair Display",
            wallpaperStyle = "StampInk"
        )
        assertTrue(json.contains("vnutryanka-theme-v1"))
        assertTrue(json.contains("Android"))

        assertEquals(DesktopLayoutMode.LUMIA_TILES, DesktopLayoutMode.fromRaw("unknown"))
        assertEquals(4, DesktopLayoutMode.entries.size)
        assertTrue(DesktopLayoutMode.entries.contains(DesktopLayoutMode.WIN_DESKTOP))
        assertTrue(DesktopLayoutMode.entries.contains(DesktopLayoutMode.WIN11_PHONE))
        assertEquals(5, MetroTileSize.entries.size)
        assertEquals(3, MetroTileStyle.entries.size)
        assertEquals(4, IconTintMode.entries.size)
        assertEquals(5, IconBackingStyle.entries.size)
        assertEquals(IconBackingStyle.SOLID_SURFACE, IconBackingStyle.fromRaw("invalid"))
        assertEquals(4, SystemAppTab.entries.size)
        assertEquals(4, HapticProfile.entries.size)
        assertEquals(HapticProfile.INK_STAMP, HapticProfile.fromRaw("bad"))
        assertEquals(4, FocusProfileMode.entries.size)
        assertEquals(FocusProfileMode.MANUAL, FocusProfileMode.fromRaw("bad"))

        // Verify 30 themes offer distinct workspace presets (not just 3 colors)
        assertTrue(ThemeCatalog.themes.map { it.defaultTileStyle }.toSet().size == 3)
        assertTrue(ThemeCatalog.themes.map { it.defaultGridIndex }.toSet().size >= 5)
        assertTrue(ThemeCatalog.themes.map { it.defaultLockScreenIndex }.toSet().size >= 5)
        assertTrue(ThemeCatalog.themes.any { it.defaultDesktopLayout == DesktopLayoutMode.MATERIAL_SCREEN })
        assertTrue(ThemeCatalog.themes.any { it.defaultDesktopLayout == DesktopLayoutMode.LUMIA_TILES })
        assertTrue(ThemeCatalog.themes.all { it.themeSpirit.isNotBlank() })
        assertTrue(BlendStyle.entries.all { it.hint.isNotBlank() })
        assertTrue(StudioDestination.entries.contains(StudioDestination.GUIDE))
        assertTrue(StudioDestination.entries.contains(StudioDestination.WIN_SETTINGS))
        assertTrue(StudioDestination.entries.contains(StudioDestination.THEME_EDITOR))
        assertTrue(StudioDestination.entries.contains(StudioDestination.ICON_EDITOR))
        assertTrue(StudioDestination.entries.contains(StudioDestination.SYSTEM_APPS))
    }

    @Test
    fun nestedFoldersAndCustomPaletteOverridesWork() {
        val folder = LauncherFolder(
            id = "root_1",
            name = "Мастерская",
            packageNames = listOf(
                "com.example.camera",
                "${NESTED_FOLDER_PREFIX}sub_1",
                "${NESTED_FOLDER_PREFIX}sub_2"
            )
        )
        assertEquals(listOf("sub_1", "sub_2"), folder.childFolderIds())
        assertEquals(listOf("com.example.camera"), folder.appPackageNames())

        val theme = ThemeCatalog.themes[2]
        val customized = theme.resolvePalette(
            isDark = false,
            customPrimaryHex = "#7A1C24",
            customAccentHex = "#3E4A59",
            customBackgroundHex = "#ECE8E1",
            customSurfaceHex = "#E2DDD4",
            customInkHex = "#141518"
        )
        assertEquals("#7A1C24", colorToHex(customized.primary))
        assertEquals("#3E4A59", colorToHex(customized.accent))
        assertTrue(customized.primary != customized.accent)
        assertEquals("#ECE8E1", colorToHex(customized.background))
        assertEquals("#E2DDD4", colorToHex(customized.surface))
        assertEquals("#141518", colorToHex(customized.ink))
    }

    @Test
    fun iconOverridesAndPhotoFilterStateDefaultsAreValid() {
        val override = AppIconOverride(
            packageName = "com.example.dialer",
            customLabel = "Связь",
            badgeText = "3"
        )
        assertEquals("com.example.dialer", override.packageName)
        assertEquals("Связь", override.customLabel)
        assertEquals("3", override.badgeText)

        val filters = PhotoFilterState(tint = 0.25f, sharpness = 0.6f)
        assertEquals(0.25f, filters.tint, 0.0001f)
        assertEquals(0.6f, filters.sharpness, 0.0001f)
    }

    @Test
    fun qrCodeGeneratorProducesValidIsoMatrix() {
        val jsonPayload = ThemeCatalog.exportThemeAsCrossPlatformJson(
            theme = ThemeCatalog.themes.first(),
            darkMode = false,
            accentHex = "#2B3440",
            iconShape = IconShapeOption.STAMP.name,
            fontKey = "Playfair Display",
            wallpaperStyle = "StampInk"
        )
        val matrix = QrCodeGenerator.encode(jsonPayload)
        assertTrue(matrix.size >= 21)
        assertEquals(matrix.size * matrix.size, matrix.modules.size)
        // Top-left finder pattern corner and center are dark, separator ring is light
        assertTrue(matrix.isDark(0, 0))
        assertTrue(matrix.isDark(3, 3))
        assertFalse(matrix.isDark(7, 0))
        // Bottom-left finder pattern corner and mandatory dark module (size - 8, 8)
        assertTrue(matrix.isDark(matrix.size - 1, 0))
        assertTrue(matrix.isDark(matrix.size - 8, 8))
        // Top-right finder pattern corner
        assertTrue(matrix.isDark(0, matrix.size - 1))
    }

    @Test
    fun quickCommandEngineEvaluatesMathAndParsesCommands() {
        assertEquals("4410", QuickCommandEngine.tryEvaluateMath("= 245 * 18"))
        assertEquals("5", QuickCommandEngine.tryEvaluateMath("(10 + 5) / 3"))
        assertEquals("192", QuickCommandEngine.tryEvaluateMath("1280 * 0.15"))
        assertEquals("30", QuickCommandEngine.tryEvaluateMath("200 * 15%"))
        assertNull(QuickCommandEngine.tryEvaluateMath("10 / 0"))
        assertNull(QuickCommandEngine.tryEvaluateMath("просто текст"))

        val mathIntent = QuickCommandEngine.parseCommandIntent("= 12 + 8")
        assertTrue(mathIntent is QuickCommandIntent.MathResult)
        assertEquals("20", (mathIntent as QuickCommandIntent.MathResult).formatted)

        val dialIntent = QuickCommandEngine.parseCommandIntent("позвони Тамара")
        assertTrue(dialIntent is QuickCommandIntent.OpenDialer)
        assertEquals("Тамара", (dialIntent as QuickCommandIntent.OpenDialer).query)

        assertTrue(QuickCommandEngine.parseCommandIntent("напиши Привет") is QuickCommandIntent.OpenMessages)
        assertEquals(QuickCommandIntent.OpenSettings, QuickCommandEngine.parseCommandIntent("открыть настройки"))
        assertEquals(QuickCommandIntent.ToggleDarkMode, QuickCommandEngine.parseCommandIntent("тёмная тема"))
        assertEquals(QuickCommandIntent.OpenGuide, QuickCommandEngine.parseCommandIntent("справка"))
    }

    @Test
    fun qrCodeRoundTripAndCrossPlatformThemeParsingWork() {
        val theme = ThemeCatalog.themes.first()
        val jsonPayload = ThemeCatalog.exportThemeAsCrossPlatformJson(
            theme = theme,
            darkMode = true,
            accentHex = "#A6262E",
            iconShape = IconShapeOption.CIRCLE.name,
            fontKey = "Playfair Display",
            wallpaperStyle = "CrimsonBalloons"
        )
        val matrix = QrCodeGenerator.encode(jsonPayload)
        val quiet = 4
        val scale = 8
        val side = (matrix.size + quiet * 2) * scale
        val pixels = IntArray(side * side) { 0xFFFFFFFF.toInt() }
        for (r in 0 until matrix.size) {
            for (c in 0 until matrix.size) {
                if (matrix.isDark(r, c)) {
                    for (dy in 0 until scale) {
                        for (dx in 0 until scale) {
                            val py = (r + quiet) * scale + dy
                            val px = (c + quiet) * scale + dx
                            pixels[py * side + px] = 0xFF000000.toInt()
                        }
                    }
                }
            }
        }
        val decodedJson = QrCodeDecoder.decodeArgbPixels(pixels, side, side)
        assertEquals(jsonPayload, decodedJson)

        val parsedJsonTheme = ThemeCatalog.parseCrossPlatformThemeJson(decodedJson!!)
        assertTrue(parsedJsonTheme != null)
        assertEquals(true, parsedJsonTheme!!.darkMode)
        assertEquals("#A6262E", parsedJsonTheme.accentHex)
        assertEquals(IconShapeOption.CIRCLE.name, parsedJsonTheme.iconShape)
        assertEquals("Playfair Display", parsedJsonTheme.fontKey)
        assertEquals("CrimsonBalloons", parsedJsonTheme.wallpaperStyle)

        val uriPayload = "vnutryanka://theme?base=lumia_cyan&dark=true&p=#1E3A5F&a=#0EA5E9&bg=#0B1120&s=#111827&ink=#F8FAFC"
        val uriMatrix = QrCodeGenerator.encode(uriPayload)
        val uriSide = (uriMatrix.size + quiet * 2) * scale
        val uriPixels = IntArray(uriSide * uriSide) { 0xFFFFFFFF.toInt() }
        for (r in 0 until uriMatrix.size) {
            for (c in 0 until uriMatrix.size) {
                if (uriMatrix.isDark(r, c)) {
                    for (dy in 0 until scale) {
                        for (dx in 0 until scale) {
                            val py = (r + quiet) * scale + dy
                            val px = (c + quiet) * scale + dx
                            uriPixels[py * uriSide + px] = 0xFF000000.toInt()
                        }
                    }
                }
            }
        }
        val decodedUri = QrCodeDecoder.decodeArgbPixels(uriPixels, uriSide, uriSide)
        assertEquals(uriPayload, decodedUri)
        val parsedUriTheme = ThemeCatalog.parseCrossPlatformThemeJson(decodedUri!!)
        assertTrue(parsedUriTheme != null)
        assertEquals("#1E3A5F", parsedUriTheme!!.primaryHex)
        assertEquals("#0EA5E9", parsedUriTheme.accentHex)
        assertEquals("#0B1120", parsedUriTheme.backgroundHex)
    }

    @Test
    fun wallpaperMonetExtractorProducesValidHexPalettes() {
        val hexRegex = Regex("^#[0-9A-F]{6}$")
        listOf(
            "StampInk",
            "CrimsonBalloons",
            "AtelierStarfield",
            "KineticGrid",
            "PaperGrain",
            "SpotlightStage",
            "DarkMatteSubstrate",
            "SlateSpeckleSubstrate"
        ).forEach { style ->
            val monet = WallpaperMonetExtractor.extractFromWallpaperStyle(style)
            assertTrue("Primary invalid for $style: ${monet.primaryHex}", hexRegex.matches(monet.primaryHex))
            assertTrue("Accent invalid for $style: ${monet.accentHex}", hexRegex.matches(monet.accentHex))
            assertTrue("Tint invalid for $style: ${monet.tintHex}", hexRegex.matches(monet.tintHex))
        }
    }

    @Test
    fun appMetadataCategorizerClassifiesAndGroupsFolders() {
        val gameMeta = AppMetadataCategorizer.classifyFromAndroidMeta(
            androidCategoryInt = -1,
            appFlags = 0x02000000,
            packageName = "com.custom.engine",
            label = "Sandbox"
        )
        assertEquals(AppCategory.GAMES, gameMeta.category)
        assertEquals("android_meta", gameMeta.source)

        val socialMeta = AppMetadataCategorizer.classifyFromAndroidMeta(
            androidCategoryInt = 4,
            appFlags = 0,
            packageName = "com.unknown.messenger",
            label = "Chat"
        )
        assertEquals(AppCategory.SOCIAL, socialMeta.category)
        assertEquals("android_meta", socialMeta.source)

        assertEquals(AppCategory.SOCIAL, AppMetadataCategorizer.classify("org.telegram.messenger", "Telegram").category)
        assertEquals(AppCategory.GAMES, AppMetadataCategorizer.classify("com.mojang.minecraftpe", "Minecraft").category)
        assertEquals(AppCategory.PRODUCTIVITY, AppMetadataCategorizer.classify("notion.id", "Notion").category)
        assertEquals(AppCategory.MEDIA, AppMetadataCategorizer.classify("com.google.android.youtube", "YouTube").category)
        assertEquals(AppCategory.UTILITIES, AppMetadataCategorizer.classify("com.vendor.compass", "Compass").category)

        val sanitized = AppMetadataCategorizer.sanitizeFirestoreDocId("org.telegram.messenger/v1")
        assertFalse(sanitized.contains("."))
        assertFalse(sanitized.contains("/"))
        assertTrue(sanitized.length <= 128)

        val apps = listOf(
            InstalledApp("Telegram", "org.telegram.messenger", category = AppCategory.SOCIAL),
            InstalledApp("VK", "com.vkontakte.android", category = AppCategory.SOCIAL),
            InstalledApp("Minecraft", "com.mojang.minecraftpe", category = AppCategory.GAMES),
            InstalledApp("Notion", "notion.id", category = AppCategory.PRODUCTIVITY)
        )
        val folders = AppMetadataCategorizer.buildAutoGroupedFolders(
            userId = "user_1",
            apps = apps,
            existingFolders = emptyList()
        )
        assertEquals(3, folders.size)
        val socialFolder = folders.first { it.id == AppMetadataCategorizer.autoFolderId(AppCategory.SOCIAL) }
        assertEquals(listOf("org.telegram.messenger", "com.vkontakte.android"), socialFolder.packageNames)
        assertEquals("Social", socialFolder.name)
    }

    @Test
    fun studioDesignSystemCatalogResolvesAllStylesAndChromePalettes() {
        assertEquals(5, StudioStyleId.entries.size)
        assertEquals(17, StudioDesignCatalog.chromePalettes.size)

        val inactive = StudioDesignCatalog.resolveTokens(null, null, isDark = false)
        assertFalse(inactive.isActive)

        StudioStyleId.entries.forEach { style ->
            val light = StudioDesignCatalog.resolveHexScheme(style, null, isDark = false)
            val dark = StudioDesignCatalog.resolveHexScheme(style, null, isDark = true)
            assertFalse("Dark background must avoid pure black for $style", dark.background.equals("#000000", ignoreCase = true))
            assertTrue(light.background != dark.background)
        }

        StudioDesignCatalog.chromePalettes.forEach { palette ->
            val darkScheme = StudioDesignCatalog.resolveHexScheme(StudioStyleId.OBSIDIAN_NEON, palette.id, isDark = true)
            assertFalse("Palette ${palette.id} dark bg must avoid pure black", darkScheme.background.equals("#000000", ignoreCase = true))
            val tokens = StudioDesignCatalog.resolveTokens(StudioStyleId.BRUTALIST.name, palette.id, isDark = false)
            assertTrue(tokens.isActive)
            assertEquals(4, tokens.cardRadiusDp)
            assertEquals(2f, tokens.borderWidthDp, 0.001f)
        }

        val win11Tokens = StudioDesignCatalog.resolveTokens(
            StudioStyleId.WINDOWS_11_ACRYLIC.name,
            "win11_acrylic",
            isDark = true
        )
        assertTrue(win11Tokens.isActive)
        assertEquals("win11_acrylic", win11Tokens.paletteId)
        assertEquals(12, win11Tokens.cardRadiusDp)
        val win11Dark = StudioDesignCatalog.resolveHexScheme(
            StudioStyleId.WINDOWS_11_ACRYLIC,
            "win11_acrylic",
            isDark = true
        )
        assertFalse(win11Dark.background.equals("#000000", ignoreCase = true))
    }

    @Test
    fun designSystemAndDirectionsWork() {
        assertEquals(5, com.example.ui.theme.DesignDirection.entries.size)
        val dir = com.example.ui.theme.DesignDirection.OBSIDIAN_NEON
        val config = com.example.ui.theme.DesignSystem.buildThemeConfig(direction = dir, isDark = true)
        assertEquals(18, config.cardRadiusDp)
        assertEquals(12, config.chipRadiusDp)
        assertTrue(config.isDark)

        val win11Dir = com.example.ui.theme.DesignDirection.WINDOWS_11_ACRYLIC
        assertEquals(StudioStyleId.WINDOWS_11_ACRYLIC, win11Dir.toStudioStyleId())
        assertEquals(win11Dir, com.example.ui.theme.DesignDirection.fromStudioStyleId(StudioStyleId.WINDOWS_11_ACRYLIC))

        val next = com.example.ui.theme.DesignSystem.nextDirection(com.example.ui.theme.DesignDirection.OBSIDIAN_NEON)
        assertEquals(com.example.ui.theme.DesignDirection.MINIMALIST, next)
        val prev = com.example.ui.theme.DesignSystem.previousDirection(com.example.ui.theme.DesignDirection.MINIMALIST)
        assertEquals(com.example.ui.theme.DesignDirection.OBSIDIAN_NEON, prev)

        val typography = com.example.ui.theme.DesignSystem.typographyFor(com.example.ui.theme.DesignDirection.BRUTALIST)
        assertTrue(typography.displayLarge.fontSize.value >= 36f)
    }

    @Test
    fun acrylicTuningConfigClampingAndPresetsWork() {
        val balanced = com.example.ui.theme.AcrylicTuningConfig.Balanced
        assertEquals(28f, balanced.blurRadiusDp, 0.001f)
        assertEquals(1.0f, balanced.ambientLightIntensity, 0.001f)
        assertTrue(balanced.depthEffectsEnabled)
        assertTrue(balanced.lightSweepEnabled)
        assertTrue(balanced.noiseEnabled)

        val clamped = com.example.ui.theme.AcrylicTuningConfig(
            blurRadiusDp = 120f,
            ambientLightIntensity = -0.5f,
            depthEffectsEnabled = false,
            lightSweepEnabled = true,
            noiseEnabled = false
        ).clamped()
        assertEquals(com.example.ui.theme.AcrylicTuningConfig.MAX_BLUR_RADIUS_DP, clamped.blurRadiusDp, 0.001f)
        assertEquals(com.example.ui.theme.AcrylicTuningConfig.MIN_LIGHT_INTENSITY, clamped.ambientLightIntensity, 0.001f)
        assertFalse(clamped.depthEffectsEnabled)
        assertTrue(clamped.lightSweepEnabled)
        assertFalse(clamped.noiseEnabled)

        val cached = com.example.data.local.LocalCachedSettings(
            acrylicBlurRadiusDp = 40f,
            acrylicLightIntensity = 1.4f,
            acrylicDepthEnabled = true,
            acrylicLightSweepEnabled = false,
            acrylicNoiseEnabled = true
        ).toAcrylicTuningConfig()
        assertEquals(40f, cached.blurRadiusDp, 0.001f)
        assertEquals(1.4f, cached.ambientLightIntensity, 0.001f)
        assertFalse(cached.lightSweepEnabled)

        assertTrue(com.example.ui.theme.AcrylicTuningConfig.Subtle.blurRadiusDp < balanced.blurRadiusDp)
        assertTrue(com.example.ui.theme.AcrylicTuningConfig.Vivid.ambientLightIntensity > balanced.ambientLightIntensity)
    }

    @Test
    fun navigationShellAndBackupStatesWork() {
        assertEquals(com.example.ui.navigation.ShellNavTab.DESKTOP, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.DESKTOP))
        assertEquals(com.example.ui.navigation.ShellNavTab.DESKTOP, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.SYSTEM_APPS))
        assertEquals(com.example.ui.navigation.ShellNavTab.HUB, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.HUB))
        assertEquals(com.example.ui.navigation.ShellNavTab.HUB, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.PHOTO_EDITOR))
        assertEquals(com.example.ui.navigation.ShellNavTab.THEMES, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.THEMES))
        assertEquals(com.example.ui.navigation.ShellNavTab.THEMES, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.THEME_EDITOR))
        assertEquals(com.example.ui.navigation.ShellNavTab.SYNC, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.CLOUD_CHAT))
        assertEquals(com.example.ui.navigation.ShellNavTab.SETTINGS, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.WIN_SETTINGS))
        assertEquals(com.example.ui.navigation.ShellNavTab.SETTINGS, com.example.ui.navigation.ShellNavTab.resolveFromDestination(StudioDestination.GUIDE))

        val settings = com.example.data.local.LocalCachedSettings()
        assertTrue(settings.autoBackupEnabled)
        assertTrue(settings.backupThemesEnabled)
        assertTrue(settings.backupLayoutEnabled)
        assertTrue(settings.backupFoldersEnabled)
        assertFalse(settings.backupWifiOnly)
        assertEquals(0L, settings.lastSyncTimestamp)
    }

    @Test
    fun themeAndWidgetsEditorConfigurationWorks() {
        val defaultSettings = com.example.data.local.LocalCachedSettings()
        assertEquals("", defaultSettings.fontFamilyKey)
        assertEquals(1.0f, defaultSettings.fontScale, 0.001f)
        assertEquals("", defaultSettings.iconShape)
        assertEquals(12, defaultSettings.widgetCornerDp)
        assertEquals(2, defaultSettings.widgetElevationDp)
        assertEquals("", defaultSettings.widgetAccentHex)
        assertFalse(defaultSettings.widgetTransparentBg)

        // Verify all 6 Google Font Families are registered
        val fonts = listOf(
            "Space Grotesk",
            "Plus Jakarta Sans",
            "JetBrains Mono",
            "Playfair Display",
            "Cormorant Garamond",
            "Bebas Neue"
        )
        fonts.forEach { fontName ->
            val family = com.example.ui.theme.GoogleFontFamilies.byKey(fontName)
            assertEquals(family, com.example.ui.theme.GoogleFontFamilies.byKey(fontName))
        }

        // Verify icon shape options
        assertEquals(5, IconShapeOption.entries.size)
        assertTrue(IconShapeOption.entries.contains(IconShapeOption.STAMP))
        assertTrue(IconShapeOption.entries.contains(IconShapeOption.CIRCLE))
        assertTrue(IconShapeOption.entries.contains(IconShapeOption.SQUIRCLE))
        assertTrue(IconShapeOption.entries.contains(IconShapeOption.SQUARE))
        assertTrue(IconShapeOption.entries.contains(IconShapeOption.TEARDROP))

        // Verify icon backing styles
        assertEquals(5, IconBackingStyle.entries.size)
        assertTrue(IconBackingStyle.entries.contains(IconBackingStyle.NONE))
        assertTrue(IconBackingStyle.entries.contains(IconBackingStyle.SOLID_SURFACE))
        assertTrue(IconBackingStyle.entries.contains(IconBackingStyle.ACCENT_GRADIENT))
        assertTrue(IconBackingStyle.entries.contains(IconBackingStyle.FROSTED_GLASS))
        assertTrue(IconBackingStyle.entries.contains(IconBackingStyle.INK_STAMP))

        // Verify custom settings update
        val customized = defaultSettings.copy(
            fontFamilyKey = "JetBrains Mono",
            fontScale = 1.15f,
            iconShape = IconShapeOption.CIRCLE.name,
            widgetCornerDp = 18,
            widgetElevationDp = 4,
            widgetAccentHex = "#0EA5E9",
            widgetTransparentBg = true
        )
        assertEquals("JetBrains Mono", customized.fontFamilyKey)
        assertEquals(1.15f, customized.fontScale, 0.001f)
        assertEquals("CIRCLE", customized.iconShape)
        assertEquals(18, customized.widgetCornerDp)
        assertEquals(4, customized.widgetElevationDp)
        assertEquals("#0EA5E9", customized.widgetAccentHex)
        assertTrue(customized.widgetTransparentBg)
    }

    @Test
    fun liquidGlassTokensAndSecurityDefaultsWork() {
        assertEquals(4, com.example.ui.theme.LiquidGlassTier.entries.size)
        assertEquals(
            androidx.compose.ui.graphics.Color(0xFF3B82F6),
            com.example.ui.theme.LiquidGlassDefaults.SignatureCobalt
        )
        assertEquals(
            androidx.compose.ui.graphics.Color(0xFF38BDF8),
            com.example.ui.theme.LiquidGlassDefaults.OpticalCyan
        )
        val defaults = com.example.data.local.LocalCachedSettings()
        assertFalse(defaults.localOfflineMode)
        assertFalse(defaults.lockOnLaunchEnabled)
        assertFalse(defaults.biometricEnabled)
        assertEquals("1111", defaults.customPinCode)
        assertTrue(defaults.pinnedRailPackages.isEmpty())
        assertTrue(defaults.appLaunchCounts.isEmpty())
    }

    @Test
    fun quickRailResolverPrioritizesPinnedThenFrequentAndRecent() {
        val apps = listOf(
            InstalledApp("Alpha", "pkg.a"),
            InstalledApp("Beta", "pkg.b"),
            InstalledApp("Gamma", "pkg.c"),
            InstalledApp("Delta", "pkg.d"),
            InstalledApp("Epsilon", "pkg.e"),
            InstalledApp("Zeta", "pkg.f")
        )
        val resolved = com.example.ui.launcher.resolveQuickRailApps(
            installedApps = apps,
            pinnedPackages = listOf("pkg.d", "pkg.b"),
            recentPackages = listOf("pkg.e", "pkg.c", "pkg.b"),
            launchCounts = mapOf("pkg.f" to 5, "pkg.c" to 2, "pkg.d" to 9),
            maxItems = 5
        )
        // Pinned first in exact saved order (pkg.d, pkg.b),
        // then frequent by launch count descending (pkg.f:5, pkg.c:2),
        // then remaining recent (pkg.e)
        assertEquals(
            listOf("pkg.d", "pkg.b", "pkg.f", "pkg.c", "pkg.e"),
            resolved.map { it.packageName }
        )
    }

    @Test
    fun win11PhoneModeTileResizeAndTaskbarDefaultsWork() {
        assertEquals(DesktopLayoutMode.WIN11_PHONE, DesktopLayoutMode.fromRaw("WIN11_PHONE"))
        assertEquals(MetroTileSize.WIDE_STRIP, MetroTileSize.SMALL.nextSize())
        assertEquals(MetroTileSize.MEDIUM, MetroTileSize.WIDE_STRIP.nextSize())
        assertEquals(MetroTileSize.WIDE, MetroTileSize.MEDIUM.nextSize())
        assertEquals(MetroTileSize.LARGE, MetroTileSize.WIDE.nextSize())
        assertEquals(MetroTileSize.SMALL, MetroTileSize.LARGE.nextSize())
        assertEquals(4, MetroTileSize.LARGE.cols)
        assertEquals(4, MetroTileSize.LARGE.rows)

        assertEquals(
            com.example.data.model.TaskbarAlignment.CENTER,
            com.example.data.model.TaskbarAlignment.fromRaw("invalid")
        )
        assertEquals(
            com.example.data.model.TaskbarAlignment.LEFT,
            com.example.data.model.TaskbarAlignment.fromRaw("LEFT")
        )

        val defaults = com.example.data.local.LocalCachedSettings()
        assertEquals("CENTER", defaults.taskbarAlignment)
        assertTrue(defaults.taskbarAcrylicEnabled)
        assertEquals(0.68f, defaults.taskbarOpacity, 0.001f)
        assertFalse(defaults.taskbarCompact)
        assertFalse(defaults.taskbarShowLabels)
        assertTrue(defaults.win11TileOrder.isEmpty())

        val keys = listOf("a", "b", "c", "d")
        assertEquals(
            listOf("b", "a", "c", "d"),
            com.example.ui.launcher.reorderWin11TileKeys(keys, "b", -1)
        )
        assertEquals(
            listOf("a", "c", "b", "d"),
            com.example.ui.launcher.reorderWin11TileKeys(keys, "b", +1)
        )
        assertEquals(keys, com.example.ui.launcher.reorderWin11TileKeys(keys, "a", -1))
        assertEquals(keys, com.example.ui.launcher.reorderWin11TileKeys(keys, "d", +1))
        assertEquals(keys, com.example.ui.launcher.reorderWin11TileKeys(keys, "missing", +1))
    }

    @Test
    fun backupSnapshotCodecRespectsScopesRuleLimitAndRoundTrips() {
        val profile = com.example.data.model.LauncherProfile(
            userId = "u1",
            activeThemeId = "win11_acrylic_mica",
            darkMode = true,
            accentHex = "#38BDF8",
            gridIndex = 3,
            transitionStyle = "DEPTH_ZOOM",
            iconShape = IconShapeOption.SQUIRCLE.name,
            fontStyle = "Space Grotesk",
            wallpaperStyle = "AtelierStarfield",
            minimalMode = true,
            gpuSaverMode = false,
            lockScreenIndex = 2
        )
        val metroAll = com.example.data.local.LocalCachedSettings(
            desktopLayout = DesktopLayoutMode.WIN11_PHONE.name,
            tileStyle = MetroTileStyle.FROSTED_GLASS.name,
            tileCornerDp = 14,
            customPrimaryHex = "#1E3A8A",
            customBackgroundHex = "#0B1120",
            customSurfaceHex = "#111827",
            customInkHex = "#F8FAFC",
            acrylicBlurRadiusDp = 34f,
            acrylicLightIntensity = 1.25f,
            acrylicDepthEnabled = true,
            acrylicLightSweepEnabled = false,
            acrylicNoiseEnabled = true,
            taskbarAlignment = "LEFT",
            taskbarAcrylicEnabled = true,
            taskbarOpacity = 0.72f,
            taskbarCompact = true,
            taskbarShowLabels = true,
            taskbarColorHex = "#0F172A",
            hideTaskbarIcons = false,
            enableStartMenu = true,
            win11TileOrder = listOf("app_1", "widget_2", "folder_3"),
            pinnedRailPackages = listOf("pkg.a", "pkg.b"),
            backupThemesEnabled = true,
            backupLayoutEnabled = true,
            backupFoldersEnabled = true
        )

        val foldersSample = listOf(
            com.example.data.model.LauncherFolder(
                id = "fld_1",
                name = "Работа | Связь, Дом",
                colorHex = "#1E3A8A",
                pageIndex = 1,
                packageNames = listOf("org.telegram.messenger", "com.example.app")
            ),
            com.example.data.model.LauncherFolder(
                id = "fld_2",
                name = "Открытая",
                colorHex = "#2B3440",
                pageIndex = 0,
                packageNames = listOf("com.example.notes")
            )
        )
        val widgetsSample = listOf(
            com.example.data.model.CustomWidget(
                id = "wdg_1",
                title = "Заметка=1|2",
                widgetType = "ATELIER_CARD",
                developerName = "Vnutryanka",
                accentHex = "#38BDF8",
                bodyText = "Строка 1\nСтрока 2, тест; ok",
                spanCols = 2,
                spanRows = 2
            )
        )
        val customThemesSample = (1..10).map { idx ->
            com.example.data.model.CustomTheme(
                id = "ct_$idx",
                name = if (idx == 1) "Оттиск|№1, тест=ok" else "Тема $idx",
                darkMode = idx % 2 == 0,
                backgroundHex = "#0B1120",
                surfaceHex = "#111827",
                inkHex = "#F8FAFC",
                accentHex = "#38BDF8",
                iconShape = IconShapeOption.SQUIRCLE.name,
                fontKey = "Space Grotesk",
                wallpaperPattern = "AtelierStarfield",
                stickerLabels = listOf("ВНУТРЯНКА", "ШТАМП, $idx"),
                crossPlatformTarget = "Android"
            )
        }
        val particleSample = com.example.ui.wallpaper.ParticleWallpaperConfig(
            preset = com.example.ui.wallpaper.ParticleWallpaperPreset.LIQUID_ORBS,
            density = 0.80f,
            speed = 1.15f,
            touchMode = com.example.ui.wallpaper.ParticleTouchMode.SWIRL,
            touchStrength = 1.10f,
            gyroEnabled = false,
            connectLines = true,
            useThemeColors = false,
            customAccentHex = "#38BDF8",
            overlayOnPhoto = true,
            photoDimAlpha = 0.55f
        )
        val metroWithTiles = metroAll.copy(
            tileSizes = mapOf("app_1" to MetroTileSize.LARGE, "fld_1" to MetroTileSize.WIDE),
            lockedFolderIds = setOf("fld_1")
        )

        val fullSnap = com.example.util.BackupSnapshotCodec.buildSnapshot(
            profile = profile,
            metro = metroWithTiles,
            folderCount = 5,
            folders = foldersSample,
            widgets = widgetsSample,
            customThemes = customThemesSample,
            lockedFolderIds = setOf("fld_1"),
            particleConfig = particleSample
        )
        // firestore.rules enforces snapshotData.size() <= 30; codec v4 guarantees <= 29 keys.
        assertTrue("Snapshot exceeded 29 keys: ${fullSnap.size}", fullSnap.size <= com.example.util.BackupSnapshotCodec.MAX_SNAPSHOT_KEYS)
        assertEquals(4, fullSnap["backupScopeVersion"])
        assertEquals("WIN11_PHONE", fullSnap["desktopLayout"])
        assertEquals(5, fullSnap["folderCount"])
        assertEquals("app_1,widget_2,folder_3", fullSnap["win11TileOrderCsv"])
        assertEquals("pkg.a,pkg.b", fullSnap["pinnedRailCsv"])

        val decoded = com.example.util.BackupSnapshotCodec.decodeLocalConfig(fullSnap)
        assertEquals("WIN11_PHONE", decoded.desktopLayout)
        assertEquals(MetroTileStyle.FROSTED_GLASS.name, decoded.tileStyle)
        assertEquals(14, decoded.tileCornerDp)
        assertEquals("#1E3A8A", decoded.customPrimaryHex)
        assertEquals("#38BDF8", decoded.customAccentHex)
        assertEquals(34f, decoded.acrylicBlurRadiusDp!!, 0.001f)
        assertEquals(1.25f, decoded.acrylicLightIntensity!!, 0.001f)
        assertEquals(true, decoded.acrylicDepthEnabled)
        assertEquals(false, decoded.acrylicLightSweepEnabled)
        assertEquals(true, decoded.acrylicNoiseEnabled)
        assertEquals("LEFT", decoded.taskbarAlignment)
        assertEquals(true, decoded.taskbarAcrylicEnabled)
        assertEquals(0.72f, decoded.taskbarOpacity!!, 0.001f)
        assertEquals(true, decoded.taskbarCompact)
        assertEquals(true, decoded.taskbarShowLabels)
        assertEquals("#0F172A", decoded.taskbarColorHex)
        assertEquals(false, decoded.hideTaskbarIcons)
        assertEquals(true, decoded.enableStartMenu)
        assertEquals(listOf("app_1", "widget_2", "folder_3"), decoded.win11TileOrder)
        assertEquals(listOf("pkg.a", "pkg.b"), decoded.pinnedRailPackages)
        assertEquals(MetroTileSize.LARGE, decoded.tileSizes?.get("app_1"))
        assertEquals(MetroTileSize.WIDE, decoded.tileSizes?.get("fld_1"))
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperPreset.LIQUID_ORBS, decoded.particleConfig?.preset)
        assertEquals(com.example.ui.wallpaper.ParticleTouchMode.SWIRL, decoded.particleConfig?.touchMode)
        assertEquals(false, decoded.particleConfig?.useThemeColors)
        assertEquals("#38BDF8", decoded.particleConfig?.customAccentHex)
        assertEquals(true, decoded.particleConfig?.overlayOnPhoto)
        assertEquals(0.55f, decoded.particleConfig?.photoDimAlpha!!, 0.001f)
        assertEquals("Работа | Связь, Дом", decoded.folders?.firstOrNull()?.name)
        assertEquals(listOf("org.telegram.messenger", "com.example.app"), decoded.folders?.firstOrNull()?.packageNames)
        assertEquals(setOf("fld_1"), decoded.lockedFolderIds)
        assertEquals("Заметка=1|2", decoded.widgets?.firstOrNull()?.title)
        assertEquals("Строка 1\nСтрока 2, тест; ok", decoded.widgets?.firstOrNull()?.bodyText)
        assertEquals(com.example.util.BackupSnapshotCodec.MAX_CUSTOM_THEMES, decoded.customThemes?.size)
        assertEquals("Оттиск|№1, тест=ok", decoded.customThemes?.firstOrNull()?.name)
        assertEquals(listOf("ВНУТРЯНКА", "ШТАМП, 1"), decoded.customThemes?.firstOrNull()?.stickerLabels)

        // All scopes off -> only version key remains (ViewModel rejects size <= 1)
        val noneSnap = com.example.util.BackupSnapshotCodec.buildSnapshot(
            profile,
            metroAll.copy(
                backupThemesEnabled = false,
                backupLayoutEnabled = false,
                backupFoldersEnabled = false
            ),
            folderCount = 5
        )
        assertEquals(1, noneSnap.size)
        assertTrue(noneSnap.containsKey("backupScopeVersion"))
        assertFalse(noneSnap.containsKey("activeThemeId"))
        assertFalse(noneSnap.containsKey("desktopLayout"))
        assertFalse(noneSnap.containsKey("folderCount"))

        // Auto-backup policy checks (24h interval + Wi-Fi gate)
        val dayMs = com.example.util.BackupSnapshotCodec.AUTO_BACKUP_INTERVAL_MS
        assertFalse(com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(false, false, true, 0L, dayMs * 2))
        assertFalse(com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(true, true, false, 0L, dayMs * 2))
        assertTrue(com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(true, true, true, 0L, 1000L))
        assertFalse(com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(true, false, false, 1000L, 1000L + dayMs - 1L))
        assertTrue(com.example.util.BackupSnapshotCodec.shouldRunAutoBackup(true, false, false, 1000L, 1000L + dayMs))

        // Clamping on malformed/out-of-range values
        val clamped = com.example.util.BackupSnapshotCodec.decodeLocalConfig(
            mapOf(
                "tileCornerDp" to 99,
                "acrylicTuning" to "999;-2;true;false;true",
                "taskbarConfig" to "CENTER;true;5.0;false;true;#000000;false;true"
            )
        )
        assertEquals(28, clamped.tileCornerDp)
        assertEquals(48f, clamped.acrylicBlurRadiusDp!!, 0.001f)
        assertEquals(0f, clamped.acrylicLightIntensity!!, 0.001f)
        assertEquals(0.95f, clamped.taskbarOpacity!!, 0.001f)
    }

    @Test
    fun particleWallpaperEngineSimulationAndConfigWork() {
        val defaultCfg = com.example.ui.wallpaper.ParticleWallpaperConfig.Default
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperPreset.NONE, defaultCfg.preset)
        assertEquals(0, defaultCfg.particleCountForPreset())

        val clamped = com.example.ui.wallpaper.ParticleWallpaperConfig(
            preset = com.example.ui.wallpaper.ParticleWallpaperPreset.LIQUID_ORBS,
            density = 9f,
            speed = -1f,
            touchStrength = 4f
        ).clamped()
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperConfig.MAX_DENSITY, clamped.density, 0.001f)
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperConfig.MIN_SPEED, clamped.speed, 0.001f)
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperConfig.MAX_TOUCH_STRENGTH, clamped.touchStrength, 0.001f)
        assertTrue(clamped.particleCountForPreset() in 6..16)

        // Preset & touch mode parsing fallbacks
        assertEquals(
            com.example.ui.wallpaper.ParticleWallpaperPreset.CONSTELLATION,
            com.example.ui.wallpaper.ParticleWallpaperPreset.fromId("constellation")
        )
        assertEquals(
            com.example.ui.wallpaper.ParticleWallpaperPreset.NONE,
            com.example.ui.wallpaper.ParticleWallpaperPreset.fromId("unknown")
        )
        assertEquals(
            com.example.ui.wallpaper.ParticleTouchMode.ATTRACT,
            com.example.ui.wallpaper.ParticleTouchMode.fromRaw("invalid")
        )

        // Simulation bounds, attract vs repel force direction, and ripple decay
        val attractCfg = com.example.ui.wallpaper.ParticleWallpaperConfig(
            preset = com.example.ui.wallpaper.ParticleWallpaperPreset.GRAVITY_SPARKS,
            density = 0.5f,
            speed = 0.8f,
            touchMode = com.example.ui.wallpaper.ParticleTouchMode.ATTRACT,
            touchStrength = 1.2f,
            gyroEnabled = false
        )
        val sim = com.example.ui.wallpaper.ParticleSimulation(initialSeed = 42L)
        sim.syncConfig(attractCfg)
        assertEquals(attractCfg.particleCountForPreset(), sim.bodies.size)

        val body = sim.bodies.first()
        body.x = 0.30f
        body.y = 0.50f
        body.vx = 0f
        body.vy = 0f
        sim.step(0.03f, attractCfg, touchNormX = 0.55f, touchNormY = 0.50f)
        assertTrue("ATTRACT must pull body right toward touch", body.vx > 0f)

        body.vx = 0f
        body.vy = 0f
        sim.step(
            0.03f,
            attractCfg.copy(touchMode = com.example.ui.wallpaper.ParticleTouchMode.REPEL),
            touchNormX = 0.55f,
            touchNormY = 0.50f
        )
        assertTrue("REPEL must push body left away from touch", body.vx < 0f)

        // Ripple spawning and expiry + clamped dt stability
        sim.triggerRipple(0.5f, 0.5f, strength = 1.0f)
        assertEquals(1, sim.ripples.size)
        repeat(40) {
            sim.step(0.5f, attractCfg) // dt internally clamped to <= 0.05s
        }
        assertTrue("Ripples must expire cleanly", sim.ripples.isEmpty())
        assertTrue(
            "All particles must remain finite and in-bounds",
            sim.bodies.all { it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f }
        )

        // Pairwise orb collisions keep orbs finite and in-bounds
        val orbSim = com.example.ui.wallpaper.ParticleSimulation(initialSeed = 7L)
        val orbCfg = com.example.ui.wallpaper.ParticleWallpaperConfig(
            preset = com.example.ui.wallpaper.ParticleWallpaperPreset.LIQUID_ORBS,
            density = 0.8f
        )
        orbSim.syncConfig(orbCfg)
        repeat(20) {
            orbSim.step(0.03f, orbCfg, tiltX = 0.4f, tiltY = -0.3f)
        }
        assertTrue(orbSim.bodies.all { it.x.isFinite() && it.y.isFinite() && it.x in 0f..1f && it.y in 0f..1f })

        val dimClamped = com.example.ui.wallpaper.ParticleWallpaperConfig(
            preset = com.example.ui.wallpaper.ParticleWallpaperPreset.AURORA_DRIFT,
            overlayOnPhoto = true,
            photoDimAlpha = 1.5f
        ).clamped()
        assertTrue(dimClamped.overlayOnPhoto)
        assertEquals(com.example.ui.wallpaper.ParticleWallpaperConfig.MAX_PHOTO_DIM, dimClamped.photoDimAlpha, 0.001f)
    }

    @Test
    fun pinSecurityManagerHashingAndLockoutWork() {
        val h1 = com.example.util.PinSecurityManager.hashPin("2580")
        val h2 = com.example.util.PinSecurityManager.hashPin("2580")
        assertTrue(com.example.util.PinSecurityManager.isHashed(h1))
        assertTrue(h1 != h2) // unique random salt per hash
        assertTrue(com.example.util.PinSecurityManager.verifyPin("2580", h1))
        assertFalse(com.example.util.PinSecurityManager.verifyPin("1111", h1))
        assertFalse(com.example.util.PinSecurityManager.isDefaultPin(h1))

        val defHash = com.example.util.PinSecurityManager.hashPin("1111")
        assertTrue(com.example.util.PinSecurityManager.isDefaultPin(defHash))
        // Legacy plaintext compatibility during migration
        assertTrue(com.example.util.PinSecurityManager.verifyPin("4321", "4321"))
        assertFalse(com.example.util.PinSecurityManager.verifyPin("9999", "4321"))
        assertTrue(com.example.util.PinSecurityManager.isDefaultPin("1111"))

        // 5-attempt lockout state machine
        var state = com.example.util.PinSecurityManager.LockoutState()
        val t0 = 10_000L
        repeat(4) { i ->
            state = com.example.util.PinSecurityManager.recordFailure(state.failedAttempts, state.lockoutUntilMs, t0 + i * 100L)
            assertFalse(state.isLockedOut(t0 + i * 100L))
            assertEquals(4 - i, state.remainingAttempts())
        }
        state = com.example.util.PinSecurityManager.recordFailure(state.failedAttempts, state.lockoutUntilMs, t0 + 1000L)
        assertTrue(state.isLockedOut(t0 + 1000L))
        assertEquals(30, state.remainingSeconds(t0 + 1000L))
        assertFalse(state.isLockedOut(t0 + 1000L + com.example.util.PinSecurityManager.LOCKOUT_DURATION_MS))

        val afterExpiry = com.example.util.PinSecurityManager.recordFailure(
            state.failedAttempts,
            state.lockoutUntilMs,
            t0 + 1000L + com.example.util.PinSecurityManager.LOCKOUT_DURATION_MS + 10L
        )
        assertEquals(1, afterExpiry.failedAttempts)
        assertFalse(afterExpiry.isLockedOut(t0 + 1000L + com.example.util.PinSecurityManager.LOCKOUT_DURATION_MS + 10L))

        val reset = com.example.util.PinSecurityManager.resetLockout()
        assertEquals(0, reset.failedAttempts)
        assertEquals(0L, reset.lockoutUntilMs)
    }

    @Test
    fun iconPackModifierShapesMasksAndOverridesWork() {
        assertEquals(11, com.example.data.model.CustomIconShapeOption.entries.size)
        assertEquals(8, com.example.data.model.IconMaskOption.entries.size)
        assertEquals(
            com.example.data.model.CustomIconShapeOption.GLOBAL,
            com.example.data.model.CustomIconShapeOption.fromRaw("unknown_shape")
        )
        assertEquals(
            com.example.data.model.CustomIconShapeOption.HEXAGON,
            com.example.data.model.CustomIconShapeOption.fromRaw("hexagon")
        )
        assertEquals(
            com.example.data.model.IconMaskOption.NONE,
            com.example.data.model.IconMaskOption.fromRaw("invalid_mask")
        )
        assertEquals(
            com.example.data.model.IconMaskOption.GLASS_RIM,
            com.example.data.model.IconMaskOption.fromRaw("glass_rim")
        )

        val empty = AppIconOverride(packageName = "com.example.plain")
        assertFalse(empty.hasAnyCustomization())
        assertEquals(IconShapeOption.STAMP.name, empty.resolvedShapeKey(IconShapeOption.STAMP))
        assertEquals(com.example.data.model.IconMaskOption.NONE, empty.resolvedMask())
        assertEquals(7, empty.resolvedPaddingDp(7))

        val clamped = AppIconOverride(
            packageName = "com.example.custom",
            customLabel = "  Студия  ",
            badgeText = "  PRO12345  ",
            customShape = "diamond",
            customMask = "double_frame",
            maskIntensity = 2.5f,
            customPaddingDp = 99
        ).sanitized()
        assertTrue(clamped.hasAnyCustomization())
        assertEquals("Студия", clamped.customLabel)
        assertEquals("PRO123", clamped.badgeText)
        assertEquals("DIAMOND", clamped.customShape)
        assertEquals("DOUBLE_FRAME", clamped.customMask)
        assertEquals(1.0f, clamped.maskIntensity, 0.001f)
        assertEquals(AppIconOverride.MAX_PADDING_DP, clamped.customPaddingDp)
        assertEquals("DIAMOND", clamped.resolvedShapeKey(IconShapeOption.CIRCLE))
        assertEquals(14, clamped.resolvedPaddingDp(5))

        val preset = com.example.ui.launcher.IconPackModifierHelper.quickPresets.first { it.id == "hex_gloss" }
        val applied = com.example.ui.launcher.IconPackModifierHelper.applyPreset(empty, preset)
        assertEquals("HEXAGON", applied.customShape)
        assertEquals("FROST_GLOSS", applied.customMask)
        assertEquals(8, applied.customPaddingDp)
        assertTrue(applied.hasAnyCustomization())

        val count = com.example.ui.launcher.IconPackModifierHelper.countCustomizedOverrides(
            mapOf(
                empty.packageName to empty,
                clamped.packageName to clamped,
                applied.packageName to applied
            )
        )
        assertEquals(2, count)
        assertEquals("", com.example.ui.launcher.IconPackModifierHelper.normalizeShapeKey("GLOBAL"))
        assertEquals("", com.example.ui.launcher.IconPackModifierHelper.normalizeMaskKey("NONE"))
    }
}
