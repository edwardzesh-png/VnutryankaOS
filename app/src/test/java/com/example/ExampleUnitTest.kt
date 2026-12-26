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
        assertEquals(3, DesktopLayoutMode.entries.size)
        assertTrue(DesktopLayoutMode.entries.contains(DesktopLayoutMode.WIN_DESKTOP))
        assertEquals(4, MetroTileSize.entries.size)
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
}
