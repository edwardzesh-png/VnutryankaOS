package com.example.data.model

import androidx.compose.ui.graphics.Color

data class BuiltInTheme(
    val id: String,
    val number: Int,
    val name: String,
    val category: String,
    val darkByDefault: Boolean,
    val lightBackgroundHex: String,
    val lightSurfaceHex: String,
    val lightInkHex: String,
    val darkBackgroundHex: String,
    val darkSurfaceHex: String,
    val darkInkHex: String,
    val accentHex: String,
    val secondaryAccentHex: String,
    val defaultFontKey: String,
    val defaultIconShape: IconShapeOption,
    val defaultWallpaper: String,
    val defaultTileStyle: MetroTileStyle = when {
        number % 3 == 0 -> MetroTileStyle.FROSTED_GLASS
        number == 1 || number == 20 || number == 27 -> MetroTileStyle.MONOCHROME_INK
        else -> MetroTileStyle.LUMIA_ACCENT
    },
    val defaultTileCornerDp: Int = when (defaultIconShape) {
        IconShapeOption.SQUARE -> 0
        IconShapeOption.STAMP -> 2
        IconShapeOption.SQUIRCLE -> 10
        IconShapeOption.CIRCLE -> 16
        IconShapeOption.TEARDROP -> 12
    },
    val defaultGridIndex: Int = (number - 1) % 5,
    val defaultTransition: DesktopTransitionStyle = DesktopTransitionStyle.entries[(number - 1) % DesktopTransitionStyle.entries.size],
    val defaultIconTintMode: IconTintMode = when {
        number == 1 || number == 27 -> IconTintMode.MONOCHROME_INK
        number % 4 == 0 -> IconTintMode.ACCENT_DUOTONE
        number % 2 == 0 -> IconTintMode.METRO_WHITE
        else -> IconTintMode.ORIGINAL
    },
    val defaultLockScreenIndex: Int = (number - 1) % 5,
    val defaultDesktopLayout: DesktopLayoutMode = if (number == 16 || number == 23) DesktopLayoutMode.MATERIAL_SCREEN else DesktopLayoutMode.LUMIA_TILES,
    val themeSpirit: String = when {
        number == 1 -> "Бумажная печать, острые углы, монохром и штамп мастерской"
        number == 2 -> "Тёмная сцена с красным светом, контрастные плитки и нуар-блокировка"
        number == 16 || number == 23 -> "Воздушный минимализм Material с круглыми иконками и мягким стеклом"
        number % 3 == 0 -> "Полупрозрачное матовое стекло, мягкие грани и плавное растворение"
        number % 5 == 0 -> "Техническая плотная сетка 5×6, чёткие квадраты и быстрый доступ к фотостудии"
        else -> "Градиентные плитки Lumia, индивидуальный шрифт и авторские обои"
    },
    val defaultGestures: Map<String, String> = when {
        number == 2 || number == 25 -> mapOf(
            "swipeUp" to "DRAWER",
            "swipeDown" to "QUICK_SETTINGS",
            "doubleTap" to "PHOTO_EDITOR",
            "pinchIn" to "CUSTOMIZATION_HUB",
            "edgeSwipe" to "LOCK_SCREEN"
        )
        number % 3 == 0 -> mapOf(
            "swipeUp" to "DRAWER",
            "swipeDown" to "QUICK_SETTINGS",
            "doubleTap" to "MINIMAL_MODE",
            "pinchIn" to "CUSTOMIZATION_HUB",
            "edgeSwipe" to "VOICE_COMMAND"
        )
        else -> mapOf(
            "swipeUp" to "DRAWER",
            "swipeDown" to "QUICK_SETTINGS",
            "doubleTap" to "LOCK_SCREEN",
            "pinchIn" to "CUSTOMIZATION_HUB",
            "edgeSwipe" to "VOICE_COMMAND"
        )
    }
) {
    fun resolvePalette(
        isDark: Boolean,
        customPrimaryHex: String? = null,
        customAccentHex: String? = null,
        customBackgroundHex: String? = null,
        customSurfaceHex: String? = null,
        customInkHex: String? = null
    ): ResolvedPalette {
        val accent = parseHexColor(customAccentHex?.takeIf { it.isNotBlank() } ?: accentHex, Color(0xFF2B3440))
        val secondary = parseHexColor(secondaryAccentHex, Color(0xFFA6262E))
        return if (isDark) {
            val bg = parseHexColor(customBackgroundHex?.takeIf { it.isNotBlank() } ?: darkBackgroundHex, Color(0xFF0F1115))
            val surface = parseHexColor(customSurfaceHex?.takeIf { it.isNotBlank() } ?: darkSurfaceHex, Color(0xFF191C22))
            val ink = parseHexColor(customInkHex?.takeIf { it.isNotBlank() } ?: darkInkHex, Color(0xFFF2EFE9))
            val primary = parseHexColor(customPrimaryHex?.takeIf { it.isNotBlank() } ?: accentHex, accent)
            ResolvedPalette(
                primary = primary,
                background = bg,
                surface = surface,
                ink = ink,
                accent = accent,
                secondaryAccent = secondary,
                isDark = true
            )
        } else {
            val bg = parseHexColor(customBackgroundHex?.takeIf { it.isNotBlank() } ?: lightBackgroundHex, Color(0xFFF5F2EB))
            val surface = parseHexColor(customSurfaceHex?.takeIf { it.isNotBlank() } ?: lightSurfaceHex, Color(0xFFEAE5DB))
            val ink = parseHexColor(customInkHex?.takeIf { it.isNotBlank() } ?: lightInkHex, Color(0xFF141518))
            val primary = parseHexColor(customPrimaryHex?.takeIf { it.isNotBlank() } ?: lightInkHex, ink)
            ResolvedPalette(
                primary = primary,
                background = bg,
                surface = surface,
                ink = ink,
                accent = accent,
                secondaryAccent = secondary,
                isDark = false
            )
        }
    }
}

data class ResolvedPalette(
    val primary: Color,
    val background: Color,
    val surface: Color,
    val ink: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val isDark: Boolean
)

fun parseHexColor(hex: String, fallback: Color = Color(0xFF2B3440)): Color {
    return try {
        val clean = hex.trim().removePrefix("#")
        val value = when (clean.length) {
            6 -> 0xFF000000L or clean.toLong(16)
            8 -> clean.toLong(16)
            else -> return fallback
        }
        Color(value)
    } catch (_: Exception) {
        fallback
    }
}

fun colorToHex(color: Color): String {
    val r = (color.red * 255f).toInt().coerceIn(0, 255)
    val g = (color.green * 255f).toInt().coerceIn(0, 255)
    val b = (color.blue * 255f).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

object ThemeCatalog {
    val availableFonts = listOf(
        "Playfair Display",
        "Space Grotesk",
        "Plus Jakarta Sans",
        "JetBrains Mono",
        "Cormorant Garamond",
        "Bebas Neue"
    )

    val availableWallpapers = listOf(
        "StampInk" to "Печать Внутрянки",
        "DarkMatteSubstrate" to "Тёмный мат (подложка)",
        "SlateSpeckleSubstrate" to "Сланец с крапинками",
        "CrimsonBalloons" to "Алый шар на сцене",
        "AtelierStarfield" to "Звёздный оттиск",
        "KineticGrid" to "Кинетическая сетка",
        "PaperGrain" to "Архивная бумага",
        "SpotlightStage" to "Прожектор мастерской"
    )

    val primarySwatches = listOf(
        "#141518", "#2B3440", "#1E3A5F", "#7F1D1D",
        "#14532D", "#4C1D95", "#92400E", "#334155",
        "#831843", "#0F766E", "#3F3F46", "#E5E0D5"
    )

    val accentSwatches = listOf(
        "#2B3440", "#A6262E", "#6E568C", "#2D5D8C",
        "#3B6E5C", "#A88B4A", "#B8532A", "#5C4D42",
        "#4F5D75", "#8B4757", "#1F242B", "#7A6A53"
    )

    val backgroundSwatchesLight = listOf(
        "#F5F2EB", "#EFECE4", "#E6E7E3", "#F2F4F7", "#F4F0EC", "#ECE8E1"
    )

    val backgroundSwatchesDark = listOf(
        "#0F1115", "#13151A", "#171618", "#0E1418", "#161412", "#111316"
    )

    // 30 cohesive, tasteful Light & Dark themes (complete workspaces: style, corners, grid, wallpaper, gestures)
    val themes: List<BuiltInTheme> = listOf(
        BuiltInTheme("vnutryanka_ink_stamp", 1, "Внутрянка · Монохромная печать", "Арт-мастерская", false, "#F5F2EB", "#EAE5DB", "#141518", "#0F1115", "#191C22", "#F2EFE9", "#2B3440", "#A6262E", "Playfair Display", IconShapeOption.STAMP, "StampInk"),
        BuiltInTheme("crimson_spotlight_noir", 2, "Алый оттиск · Нуар", "Театральная", true, "#F7F3F2", "#EBE3E1", "#1B1516", "#111115", "#1C1A20", "#F3EFEA", "#9E2A33", "#4A7C59", "Bebas Neue", IconShapeOption.SQUARE, "DarkMatteSubstrate"),
        BuiltInTheme("atelier_violet_dust", 3, "Сиреневый сланец", "Арт-мастерская", false, "#F5F3F7", "#EAE6F0", "#1E1A24", "#121017", "#1D1A24", "#EFEBF5", "#5B4E73", "#8E5A72", "Cormorant Garamond", IconShapeOption.STAMP, "AtelierStarfield"),
        BuiltInTheme("bauhaus_drafting_paper", 4, "Баухаус Чертёж", "Минимализм", false, "#F3F0E6", "#E5E0D2", "#181818", "#151515", "#222220", "#F0EDE4", "#B8432E", "#355C8C", "Space Grotesk", IconShapeOption.SQUARE, "KineticGrid"),
        BuiltInTheme("obsidian_terminal", 5, "Обсидиан Терминал", "Техно", true, "#EFF3F0", "#E0E7E2", "#141D17", "#0C110E", "#151D18", "#D9E8DE", "#3E8E63", "#52796F", "JetBrains Mono", IconShapeOption.SQUARE, "KineticGrid"),
        BuiltInTheme("warsaw_tram_copper", 6, "Медь и Трамвай", "Городская", false, "#F7F2EC", "#EBE2D6", "#231B16", "#16120F", "#241D18", "#F2EAE0", "#A6532B", "#8C6D46", "Space Grotesk", IconShapeOption.SQUIRCLE, "PaperGrain"),
        BuiltInTheme("velvet_rose_salon", 7, "Пыльная роза · Салон", "Редакционная", false, "#F6F1F2", "#EAE1E3", "#24191C", "#161113", "#231B1E", "#F2E9EC", "#8B4757", "#A66370", "Cormorant Garamond", IconShapeOption.TEARDROP, "SpotlightStage"),
        BuiltInTheme("emerald_stealth", 8, "Изумрудный стелс", "Техно", true, "#EFF5F2", "#DFEAE4", "#14221B", "#0B1410", "#14221C", "#E4EFE9", "#2E7D62", "#4E8D7C", "Plus Jakarta Sans", IconShapeOption.SQUIRCLE, "SlateSpeckleSubstrate"),
        BuiltInTheme("champagne_obsidian", 9, "Шампань и Обсидиан", "Премиум", true, "#F7F5EE", "#EBE7DC", "#1E1B16", "#100F0D", "#1B1915", "#F2ECE0", "#A88B4A", "#8B7340", "Playfair Display", IconShapeOption.CIRCLE, "DarkMatteSubstrate"),
        BuiltInTheme("polaroid_cream", 10, "Полароид 1986", "Ретро", false, "#F7F2E8", "#EAE1D0", "#26211B", "#181512", "#26211D", "#F5EFE4", "#A44A3F", "#3D6A89", "Space Grotesk", IconShapeOption.SQUARE, "PaperGrain"),
        BuiltInTheme("blueprint_cobalt", 11, "Кобальтовый чертёж", "Архитектура", true, "#F0F4FA", "#E0E8F2", "#142033", "#0D1624", "#162338", "#E5EEF7", "#2D5D8C", "#4F7CAC", "JetBrains Mono", IconShapeOption.SQUARE, "KineticGrid"),
        BuiltInTheme("concrete_brutalist", 12, "Сырой бетон", "Брутализм", false, "#E4E5E1", "#D6D8D3", "#181A18", "#161715", "#232522", "#E4E5E1", "#B8532A", "#4A5248", "Bebas Neue", IconShapeOption.SQUARE, "PaperGrain"),
        BuiltInTheme("matcha_ceremony", 13, "Матча Церемония", "Органика", false, "#F2F4EC", "#E3E7D8", "#1E2618", "#11160E", "#1C2417", "#EBF0E2", "#5D7A3C", "#7B935B", "Plus Jakarta Sans", IconShapeOption.TEARDROP, "PaperGrain"),
        BuiltInTheme("solarized_parchment", 14, "Пергамент и Перо", "Редакционная", false, "#F8F3E4", "#EAE3D0", "#1E3038", "#0F222A", "#182F39", "#EAE3D2", "#3B7496", "#A65B38", "JetBrains Mono", IconShapeOption.SQUIRCLE, "PaperGrain"),
        BuiltInTheme("midnight_cyber_plum", 15, "Сливовый сумрак", "Вечерняя", true, "#F5F1F8", "#E8E1EE", "#1F1629", "#100C16", "#1B1524", "#EFE8F5", "#6A4E7D", "#47788C", "Space Grotesk", IconShapeOption.STAMP, "AtelierStarfield"),
        BuiltInTheme("arctic_slate", 16, "Арктический сланец (Material)", "Минимализм", false, "#F2F5F8", "#E2E8EE", "#141D29", "#0F1620", "#1B2533", "#EDF2F7", "#3D6F91", "#5C85A3", "Plus Jakarta Sans", IconShapeOption.CIRCLE, "SlateSpeckleSubstrate"),
        BuiltInTheme("terracotta_kiln", 17, "Терракота печь", "Органика", false, "#F8F1EC", "#EDE0D7", "#2A1B14", "#19110D", "#271B15", "#F5EBE4", "#A44E32", "#8C5E49", "Playfair Display", IconShapeOption.TEARDROP, "PaperGrain"),
        BuiltInTheme("acid_lime_zine", 18, "Оливковый зин", "Андеграунд", true, "#F4F6EE", "#E6EAD9", "#1A1E12", "#10130C", "#1B2014", "#EDF2E0", "#6B8E3A", "#9C8F3D", "Bebas Neue", IconShapeOption.STAMP, "KineticGrid"),
        BuiltInTheme("indigo_woodblock", 19, "Индиго гравюра", "Арт-мастерская", false, "#F1F2F7", "#E1E4EE", "#161B30", "#0E1120", "#181D33", "#E9ECF5", "#3F4B8C", "#8C4655", "Cormorant Garamond", IconShapeOption.STAMP, "StampInk"),
        BuiltInTheme("graphite_journal", 20, "Графитовый скетчбук", "Минимализм", false, "#F3F3F1", "#E5E4E0", "#1C1B19", "#141312", "#21201E", "#F0EFEA", "#57534E", "#9E3B33", "Plus Jakarta Sans", IconShapeOption.SQUIRCLE, "PaperGrain"),
        BuiltInTheme("cherry_soda_pop", 21, "Вишнёвый этюд", "Редакционная", false, "#F9F3F4", "#EFE3E5", "#281418", "#180D10", "#26161A", "#F7EBEE", "#A1384B", "#B86B77", "Space Grotesk", IconShapeOption.CIRCLE, "PaperGrain"),
        BuiltInTheme("amber_oscilloscope", 22, "Янтарный прибор", "Техно", true, "#F8F4EA", "#ECE4D2", "#261E0D", "#120F08", "#1F190D", "#F2E2BA", "#B57E28", "#8F6A36", "JetBrains Mono", IconShapeOption.SQUARE, "KineticGrid"),
        BuiltInTheme("lavender_fog", 23, "Светлый туман (Material)", "Минимализм", false, "#F5F4F8", "#E7E4EF", "#201C2C", "#13111C", "#201D2E", "#EDEAF5", "#5D577A", "#7A7299", "Plus Jakarta Sans", IconShapeOption.CIRCLE, "AtelierStarfield"),
        BuiltInTheme("nordic_pine", 24, "Северная сосна", "Органика", true, "#F1F5F2", "#E1E8E3", "#142219", "#0D1610", "#16241B", "#E4EFE7", "#366B4C", "#5B8A6E", "Playfair Display", IconShapeOption.SQUIRCLE, "PaperGrain"),
        BuiltInTheme("sepia_darkroom", 25, "Тёмная комната фотографа", "Фото", true, "#F7F1E8", "#EAE0D0", "#261B10", "#140F0A", "#221911", "#F0E3D2", "#9A4A33", "#A67B3D", "Cormorant Garamond", IconShapeOption.SQUARE, "SpotlightStage"),
        BuiltInTheme("electric_tangerine", 26, "Тёплая охра", "Редакционная", false, "#F8F3EC", "#EDE3D5", "#28190D", "#16100A", "#241A11", "#F5ECE0", "#B86B2B", "#8F5A45", "Bebas Neue", IconShapeOption.SQUIRCLE, "PaperGrain"),
        BuiltInTheme("prussian_ink", 27, "Прусская тушь", "Редакционная", false, "#F0F4F7", "#E0E7ED", "#101C29", "#0B131C", "#152230", "#E9EFF5", "#27537A", "#4A7294", "Playfair Display", IconShapeOption.STAMP, "StampInk"),
        BuiltInTheme("silver_halide", 28, "Серебряный галогенид", "Фото", true, "#F5F5F7", "#E6E6EA", "#141418", "#0C0C10", "#18181E", "#F0F0F4", "#6C7280", "#9CA3AF", "Space Grotesk", IconShapeOption.CIRCLE, "DarkMatteSubstrate"),
        BuiltInTheme("moss_and_brass", 29, "Мох и Латунь", "Премиум", true, "#F4F4ED", "#E5E5D8", "#1F2118", "#12130D", "#1E2017", "#EDEDDF", "#8C7032", "#5A7844", "Cormorant Garamond", IconShapeOption.TEARDROP, "PaperGrain"),
        BuiltInTheme("vnutryanka_stage_finale", 30, "Внутрянка · Сцена и сланец", "Арт-мастерская", true, "#F4F2F0", "#E6E2DE", "#171516", "#0D0E12", "#181B22", "#F2EFE9", "#465161", "#A6262E", "Playfair Display", IconShapeOption.STAMP, "SlateSpeckleSubstrate")
    )

    fun byId(id: String): BuiltInTheme =
        themes.firstOrNull { it.id == id } ?: themes.first()

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")

    fun exportThemeAsCrossPlatformJson(
        theme: BuiltInTheme,
        darkMode: Boolean,
        accentHex: String,
        iconShape: String,
        fontKey: String,
        wallpaperStyle: String
    ): String {
        return """
            |{
            |  "schema": "vnutryanka-theme-v1",
            |  "crossPlatformTargets": ["Android", "Web-CSS", "Desktop-Compose", "iOS-SwiftUI"],
            |  "id": "${escapeJson(theme.id)}",
            |  "name": "${escapeJson(theme.name)}",
            |  "darkMode": $darkMode,
            |  "lightBackground": "${escapeJson(theme.lightBackgroundHex)}",
            |  "lightSurface": "${escapeJson(theme.lightSurfaceHex)}",
            |  "lightInk": "${escapeJson(theme.lightInkHex)}",
            |  "darkBackground": "${escapeJson(theme.darkBackgroundHex)}",
            |  "darkSurface": "${escapeJson(theme.darkSurfaceHex)}",
            |  "darkInk": "${escapeJson(theme.darkInkHex)}",
            |  "accent": "${escapeJson(accentHex)}",
            |  "secondaryAccent": "${escapeJson(theme.secondaryAccentHex)}",
            |  "iconShape": "${escapeJson(iconShape)}",
            |  "fontFamily": "${escapeJson(fontKey)}",
            |  "wallpaperStyle": "${escapeJson(wallpaperStyle)}"
            |}
        """.trimMargin()
    }

    fun parseCrossPlatformThemeJson(raw: String): ParsedCrossPlatformTheme? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null

        // Support compact URI QR codes generated by ThemeEditorScreen:
        // vnutryanka://theme?base=...&dark=...&p=...&a=...&bg=...&s=...&ink=...
        if (trimmed.startsWith("vnutryanka://theme", ignoreCase = true)) {
            val queryPart = trimmed.substringAfter('?', "")
            if (queryPart.isBlank()) return null
            val params = queryPart.split('&').mapNotNull { kv ->
                val idx = kv.indexOf('=')
                if (idx <= 0) null
                else kv.substring(0, idx) to java.net.URLDecoder.decode(kv.substring(idx + 1), "UTF-8")
            }.toMap()
            val base = byId(params["base"].orEmpty())
            val dark = params["dark"]?.toBooleanStrictOrNull() ?: base.darkByDefault
            val fallbackPalette = base.resolvePalette(isDark = dark)
            val accent = params["a"]?.takeIf { it.startsWith("#") } ?: colorToHex(fallbackPalette.accent)
            val primary = params["p"]?.takeIf { it.startsWith("#") } ?: colorToHex(fallbackPalette.primary)
            val bg = params["bg"]?.takeIf { it.startsWith("#") } ?: colorToHex(fallbackPalette.background)
            val surface = params["s"]?.takeIf { it.startsWith("#") } ?: colorToHex(fallbackPalette.surface)
            val ink = params["ink"]?.takeIf { it.startsWith("#") } ?: colorToHex(fallbackPalette.ink)
            return ParsedCrossPlatformTheme(
                schema = "vnutryanka-theme-uri",
                id = base.id,
                name = "${base.name} (QR)",
                darkMode = dark,
                primaryHex = primary,
                accentHex = accent,
                backgroundHex = bg,
                surfaceHex = surface,
                inkHex = ink,
                iconShape = base.defaultIconShape.name,
                fontKey = base.defaultFontKey,
                wallpaperStyle = base.defaultWallpaper
            )
        }

        // Support full JSON schema "vnutryanka-theme-v1" in pure Kotlin (no android.jar JSONObject stub issues)
        if (!trimmed.startsWith("{")) return null
        fun jsonString(key: String): String? {
            val regex = Regex("\"${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
            val match = regex.find(trimmed) ?: return null
            return match.groupValues[1]
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
        }
        fun jsonBool(key: String): Boolean? {
            val regex = Regex("\"${Regex.escape(key)}\"\\s*:\\s*(true|false)", RegexOption.IGNORE_CASE)
            return regex.find(trimmed)?.groupValues?.get(1)?.lowercase()?.toBooleanStrictOrNull()
        }

        if (jsonString("schema") == null && jsonString("accent") == null && jsonString("id") == null) {
            return null
        }
        val schema = jsonString("schema") ?: "vnutryanka-theme-v1"
        val id = jsonString("id") ?: themes.first().id
        val base = byId(id)
        val darkMode = jsonBool("darkMode") ?: base.darkByDefault
        val bg = if (darkMode) {
            jsonString("darkBackground") ?: base.darkBackgroundHex
        } else {
            jsonString("lightBackground") ?: base.lightBackgroundHex
        }
        val surface = if (darkMode) {
            jsonString("darkSurface") ?: base.darkSurfaceHex
        } else {
            jsonString("lightSurface") ?: base.lightSurfaceHex
        }
        val ink = if (darkMode) {
            jsonString("darkInk") ?: base.darkInkHex
        } else {
            jsonString("lightInk") ?: base.lightInkHex
        }
        val accent = jsonString("accent") ?: base.accentHex
        val primary = jsonString("primary") ?: jsonString("secondaryAccent") ?: accent
        return ParsedCrossPlatformTheme(
            schema = schema,
            id = id,
            name = jsonString("name") ?: base.name,
            darkMode = darkMode,
            primaryHex = primary,
            accentHex = accent,
            backgroundHex = bg,
            surfaceHex = surface,
            inkHex = ink,
            iconShape = jsonString("iconShape") ?: base.defaultIconShape.name,
            fontKey = jsonString("fontFamily") ?: base.defaultFontKey,
            wallpaperStyle = jsonString("wallpaperStyle") ?: base.defaultWallpaper
        )
    }
}

