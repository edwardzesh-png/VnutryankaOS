package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.model.parseHexColor

enum class StudioStyleId(
    val title: String,
    val tag: String,
    val description: String,
    val cardRadiusDp: Int,
    val chipRadiusDp: Int,
    val borderWidthDp: Float,
    val elevationDp: Int,
    val recommendedDark: Boolean,
    val defaultPaletteId: String
) {
    OBSIDIAN_NEON(
        title = "Obsidian Studio",
        tag = "2.0 По умолч.",
        description = "Тёмная премиальная креативная студия с неоново-изумрудным, циановым и фиолетовым акцентами.",
        cardRadiusDp = 18,
        chipRadiusDp = 12,
        borderWidthDp = 1f,
        elevationDp = 4,
        recommendedDark = true,
        defaultPaletteId = "custom_accent"
    ),
    MINIMALIST(
        title = "Paper Minimal",
        tag = "Editorial",
        description = "Светлый скандинавско-швейцарский минимализм без лишних теней и мягкая графитовая ночь.",
        cardRadiusDp = 12,
        chipRadiusDp = 8,
        borderWidthDp = 1f,
        elevationDp = 0,
        recommendedDark = false,
        defaultPaletteId = "cool_steel"
    ),
    BRUTALIST(
        title = "Cyber Brutalism",
        tag = "2dp Бордеры",
        description = "Архитектурная сетка, жёсткие углы 4dp, нулевые тени и выразительные рамки 2dp.",
        cardRadiusDp = 4,
        chipRadiusDp = 4,
        borderWidthDp = 2f,
        elevationDp = 0,
        recommendedDark = true,
        defaultPaletteId = "warm_ochre"
    ),
    PASTEL(
        title = "Pale Mint",
        tag = "Mint & Peach",
        description = "Бледная мята и персик со свежими изумрудными контурами (1.2dp) и мягкой глубиной.",
        cardRadiusDp = 16,
        chipRadiusDp = 12,
        borderWidthDp = 1.2f,
        elevationDp = 2,
        recommendedDark = false,
        defaultPaletteId = "pale_mint"
    ),
    WINDOWS_11_ACRYLIC(
        title = "Windows 11 Acrylic",
        tag = "Acrylic",
        description = "Акриловое размытие, полупрозрачные панели Fluent/Mica, тонкие световые рамки 1dp и фирменный акцент Win 11.",
        cardRadiusDp = 12,
        chipRadiusDp = 8,
        borderWidthDp = 1f,
        elevationDp = 4,
        recommendedDark = true,
        defaultPaletteId = "win11_acrylic"
    );

    companion object {
        fun fromRawOrNull(raw: String?): StudioStyleId? {
            if (raw.isNullOrBlank()) return null
            return entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
        }
    }
}

data class StudioColorSchemeHex(
    val primary: String,
    val onPrimary: String,
    val primaryContainer: String,
    val onPrimaryContainer: String,
    val secondary: String,
    val secondaryContainer: String,
    val onSecondaryContainer: String,
    val tertiary: String,
    val background: String,
    val onBackground: String,
    val surface: String,
    val onSurface: String,
    val surfaceVariant: String,
    val onSurfaceVariant: String,
    val outline: String
)

data class StudioChromePalette(
    val id: String,
    val title: String,
    val topHex: String,
    val bottomLeftHex: String,
    val bottomRightHex: String,
    val lp: String,
    val ls: String,
    val lt: String,
    val lbg: String,
    val lc: String,
    val lo: String,
    val dp: String,
    val ds: String,
    val dt: String,
    val dbg: String,
    val dsf: String,
    val dv: String = "#35373B"
)

@Immutable
data class StudioStyleTokens(
    val isActive: Boolean = false,
    val styleId: StudioStyleId? = null,
    val paletteId: String = "",
    val cardRadiusDp: Int = 12,
    val chipRadiusDp: Int = 8,
    val borderWidthDp: Float = 1f,
    val elevationDp: Int = 0,
    val primary: Color = StampSlate,
    val onPrimary: Color = Color.White,
    val primaryContainer: Color = Color(0xFFEAE5DB),
    val onPrimaryContainer: Color = InkBlack,
    val secondary: Color = StageCrimson,
    val secondaryContainer: Color = Color(0xFFEAE5DB),
    val onSecondaryContainer: Color = InkBlack,
    val tertiary: Color = StageCrimson,
    val background: Color = PaperWhite,
    val onBackground: Color = InkBlack,
    val surface: Color = PaperCard,
    val onSurface: Color = InkBlack,
    val surfaceVariant: Color = Color(0xFFEAE5DB),
    val onSurfaceVariant: Color = Color(0xFF475569),
    val outline: Color = Color(0xFF94A3B8)
)

val LocalStudioTokens = staticCompositionLocalOf { StudioStyleTokens() }

object StudioDesignCatalog {

    private val styleLightSchemes = mapOf(
        StudioStyleId.OBSIDIAN_NEON to StudioColorSchemeHex(
            primary = "#047857", onPrimary = "#FFFFFF", primaryContainer = "#D1FAE5", onPrimaryContainer = "#064E3B",
            secondary = "#0284C7", secondaryContainer = "#E0F2FE", onSecondaryContainer = "#0C4A6E", tertiary = "#6D28D9",
            background = "#F3F6FA", onBackground = "#0F172A", surface = "#FFFFFF", onSurface = "#0F172A",
            surfaceVariant = "#E8EEF5", onSurfaceVariant = "#475569", outline = "#94A3B8"
        ),
        StudioStyleId.MINIMALIST to StudioColorSchemeHex(
            primary = "#0F172A", onPrimary = "#FFFFFF", primaryContainer = "#F1F5F9", onPrimaryContainer = "#0F172A",
            secondary = "#334155", secondaryContainer = "#E2E8F0", onSecondaryContainer = "#1E293B", tertiary = "#2563EB",
            background = "#FAFAFB", onBackground = "#0F172A", surface = "#FFFFFF", onSurface = "#0F172A",
            surfaceVariant = "#F2F5F9", onSurfaceVariant = "#475569", outline = "#CBD5E1"
        ),
        StudioStyleId.BRUTALIST to StudioColorSchemeHex(
            primary = "#18181B", onPrimary = "#FAFAFA", primaryContainer = "#E4E4E7", onPrimaryContainer = "#18181B",
            secondary = "#D97706", secondaryContainer = "#FEF3C7", onSecondaryContainer = "#78350F", tertiary = "#0284C7",
            background = "#FAF9F6", onBackground = "#18181B", surface = "#FFFFFF", onSurface = "#18181B",
            surfaceVariant = "#F0EFEA", onSurfaceVariant = "#27272A", outline = "#18181B"
        ),
        StudioStyleId.PASTEL to StudioColorSchemeHex(
            primary = "#059669", onPrimary = "#FFFFFF", primaryContainer = "#DCFCE7", onPrimaryContainer = "#064E3B",
            secondary = "#F97316", secondaryContainer = "#FFEDD5", onSecondaryContainer = "#7C2D12", tertiary = "#10B981",
            background = "#F4FAF6", onBackground = "#132A20", surface = "#FFFFFF", onSurface = "#132A20",
            surfaceVariant = "#E7F7EE", onSurfaceVariant = "#2D5745", outline = "#10B981"
        ),
        StudioStyleId.WINDOWS_11_ACRYLIC to StudioColorSchemeHex(
            primary = "#0067C0", onPrimary = "#FFFFFF", primaryContainer = "#E5F1FA", onPrimaryContainer = "#003E73",
            secondary = "#0078D4", secondaryContainer = "#DCEBFB", onSecondaryContainer = "#003566", tertiary = "#60CDFF",
            background = "#EEF3FA", onBackground = "#1A1F29", surface = "#FFFFFF", onSurface = "#1A1F29",
            surfaceVariant = "#E4ECF7", onSurfaceVariant = "#4E5B6E", outline = "#C5D0E0"
        )
    )

    private val styleDarkSchemes = mapOf(
        StudioStyleId.OBSIDIAN_NEON to StudioColorSchemeHex(
            primary = "#34D399", onPrimary = "#06281E", primaryContainer = "#123B31", onPrimaryContainer = "#A7F3D0",
            secondary = "#38BDF8", secondaryContainer = "#172D3D", onSecondaryContainer = "#BAE6FD", tertiary = "#A78BFA",
            background = "#0F1218", onBackground = "#F1F5F9", surface = "#161A22", onSurface = "#F1F5F9",
            surfaceVariant = "#202633", onSurfaceVariant = "#94A3B8", outline = "#334155"
        ),
        StudioStyleId.MINIMALIST to StudioColorSchemeHex(
            primary = "#E2E8F0", onPrimary = "#1E2024", primaryContainer = "#2D3239", onPrimaryContainer = "#F1F5F9",
            secondary = "#94A3B8", secondaryContainer = "#333842", onSecondaryContainer = "#E2E8F0", tertiary = "#93C5FD",
            background = "#202124", onBackground = "#E8EAED", surface = "#292A2D", onSurface = "#E8EAED",
            surfaceVariant = "#35373B", onSurfaceVariant = "#9AA0A6", outline = "#5F6368"
        ),
        StudioStyleId.BRUTALIST to StudioColorSchemeHex(
            primary = "#FBBF24", onPrimary = "#202124", primaryContainer = "#382F22", onPrimaryContainer = "#FDE68A",
            secondary = "#E2E8F0", secondaryContainer = "#32363E", onSecondaryContainer = "#F4F4F5", tertiary = "#38BDF8",
            background = "#18191D", onBackground = "#F4F4F5", surface = "#23252B", onSurface = "#F4F4F5",
            surfaceVariant = "#2E313A", onSurfaceVariant = "#A1A1AA", outline = "#FBBF24"
        ),
        StudioStyleId.PASTEL to StudioColorSchemeHex(
            primary = "#34D399", onPrimary = "#1B2421", primaryContainer = "#233B32", onPrimaryContainer = "#A7F3D0",
            secondary = "#FDBA74", secondaryContainer = "#3D2E28", onSecondaryContainer = "#FFEDD5", tertiary = "#5EEAD4",
            background = "#1E2422", onBackground = "#E8F0EC", surface = "#272F2C", onSurface = "#E8F0EC",
            surfaceVariant = "#323D39", onSurfaceVariant = "#A5B8B0", outline = "#10B981"
        ),
        StudioStyleId.WINDOWS_11_ACRYLIC to StudioColorSchemeHex(
            primary = "#60CDFF", onPrimary = "#062033", primaryContainer = "#1B334B", onPrimaryContainer = "#CBEBFF",
            secondary = "#4CC2FF", secondaryContainer = "#1E2E40", onSecondaryContainer = "#C6ECFF", tertiary = "#8A9BFF",
            background = "#161B24", onBackground = "#F3F6FA", surface = "#202733", onSurface = "#F3F6FA",
            surfaceVariant = "#2B3444", onSurfaceVariant = "#A6B2C3", outline = "#3F4B5E"
        )
    )

    val chromePalettes: List<StudioChromePalette> = listOf(
        StudioChromePalette("classic_blue", "Классический синий", "#D2E3FC", "#1A73E8", "#8AB4F8", "#1A73E8", "#185ABC", "#8AB4F8", "#F8FAFD", "#E8F0FE", "#1A73E8", "#8AB4F8", "#AECBFA", "#669DF6", "#202226", "#282B30"),
        StudioChromePalette("royal_cerulean", "Королевский лазурный", "#D3E3FD", "#0B57D0", "#7CA0F2", "#0B57D0", "#0842A0", "#7CA0F2", "#F7F9FE", "#E3EDFD", "#0B57D0", "#A8C7FA", "#7CA0F2", "#4C8DF6", "#1F2228", "#272B33"),
        StudioChromePalette("deep_cobalt", "Глубокий кобальт", "#D3E2FD", "#174EA6", "#AECBFA", "#174EA6", "#1A73E8", "#AECBFA", "#F6F8FD", "#E1EBFD", "#174EA6", "#AECBFA", "#8AB4F8", "#5A95F5", "#20232A", "#282C35"),
        StudioChromePalette("navy_denim", "Морской деним", "#D2E3FC", "#283593", "#9FA8DA", "#283593", "#3949AB", "#9FA8DA", "#F6F7FC", "#E8EAF6", "#283593", "#9FA8DA", "#C5CAE9", "#7986CB", "#212229", "#2A2B34"),
        StudioChromePalette("cool_steel", "Холодная сталь", "#E1E7EE", "#455A64", "#90A4AE", "#455A64", "#607D8B", "#90A4AE", "#F7F9FA", "#ECEFF1", "#455A64", "#B0BEC5", "#90A4AE", "#78909C", "#222426", "#2B2E31"),
        StudioChromePalette("pale_mint", "Бледная мята", "#D1F2EB", "#0D7A68", "#76D7C4", "#0D7A68", "#10B981", "#34D399", "#F4FAF6", "#E7F7EE", "#10B981", "#6EE7B7", "#34D399", "#A7F3D0", "#1E2422", "#272F2C", "#323D39"),
        StudioChromePalette("fresh_lime", "Весенний лайм", "#E8F8D5", "#2E7D32", "#A5D6A7", "#2E7D32", "#43A047", "#A5D6A7", "#F6FAF2", "#E8F5E9", "#2E7D32", "#A5D6A7", "#81C784", "#66BB6A", "#202420", "#282E28"),
        StudioChromePalette("sage_olive", "Шалфей и олива", "#E9EFE6", "#556B2F", "#C5D5C5", "#556B2F", "#6B8E23", "#C5D5C5", "#F7FAF6", "#EBF0E8", "#556B2F", "#C5D5C5", "#A9BFA9", "#8FA98F", "#222421", "#2B2E2A"),
        StudioChromePalette("warm_ochre", "Золотистая охра", "#FEF7D6", "#B26A00", "#FDD663", "#B26A00", "#E37400", "#FDD663", "#FCFAF4", "#FEF7D6", "#B26A00", "#FDD663", "#FEE180", "#FBC02D", "#25231F", "#2E2B25"),
        StudioChromePalette("terracotta_peach", "Терракота и персик", "#FCECE0", "#A85324", "#F8B68E", "#A85324", "#D97706", "#F8B68E", "#FAF6F2", "#FCECE0", "#A85324", "#F8B68E", "#FDBA74", "#FB923C", "#252220", "#2F2A27"),
        StudioChromePalette("sand_taupe", "Тёплый песок", "#F5ECE5", "#6D4C41", "#D7CCC8", "#6D4C41", "#8D6E63", "#D7CCC8", "#FAF7F5", "#EFEBE9", "#6D4C41", "#D7CCC8", "#BCAAA4", "#A1887F", "#242221", "#2D2B29"),
        StudioChromePalette("blush_rose", "Нежная роза", "#FCE8E6", "#C2185B", "#F8BBD0", "#C2185B", "#E91E63", "#F8BBD0", "#FAF5F6", "#FCE4EC", "#C2185B", "#F8BBD0", "#F48FB1", "#EC407A", "#252123", "#2E282B"),
        StudioChromePalette("dusty_mauve", "Пыльный мокко", "#F3E5F5", "#5C5470", "#DBD8E3", "#5C5470", "#352F44", "#DBD8E3", "#F9F7FA", "#F2EFF5", "#5C5470", "#DBD8E3", "#B9B4C7", "#8F8A9E", "#232226", "#2B2A2F"),
        StudioChromePalette("plum_lilac", "Слива и сирень", "#F3E8FD", "#7B1FA2", "#CE93D8", "#7B1FA2", "#8E24AA", "#CE93D8", "#F9F5FC", "#F3E5F5", "#7B1FA2", "#CE93D8", "#BA68C8", "#AB47BC", "#242126", "#2D2930"),
        StudioChromePalette("royal_violet", "Королевский фиолетовый", "#EDE7F6", "#512DA8", "#B39DDB", "#512DA8", "#5E35B1", "#B39DDB", "#F8F6FB", "#EDE7F6", "#512DA8", "#B39DDB", "#9575CD", "#7E57C2", "#232127", "#2B2931"),
        StudioChromePalette("custom_accent", "Студийный авторский", "#D0E7DF", "#10B981", "#FDBA74", "#059669", "#F97316", "#34D399", "#F4FAF6", "#E7F7EE", "#10B981", "#34D399", "#FDBA74", "#6EE7B7", "#1E2422", "#272F2C", "#323D39"),
        StudioChromePalette("win11_acrylic", "Windows 11 Acrylic", "#D6ECFF", "#0067C0", "#60CDFF", "#0067C0", "#0078D4", "#60CDFF", "#EEF3FA", "#E4ECF7", "#0078D4", "#60CDFF", "#4CC2FF", "#8A9BFF", "#161B24", "#202733", "#2B3444")
    )

    fun paletteById(id: String?): StudioChromePalette? {
        if (id.isNullOrBlank()) return null
        return chromePalettes.firstOrNull { it.id == id }
    }

    fun resolveHexScheme(
        styleId: StudioStyleId,
        paletteId: String?,
        isDark: Boolean
    ): StudioColorSchemeHex {
        val palette = paletteById(paletteId)
        if (palette == null) {
            val map = if (isDark) styleDarkSchemes else styleLightSchemes
            return map.getValue(styleId)
        }
        return if (isDark) {
            StudioColorSchemeHex(
                primary = palette.dp,
                onPrimary = "#1E2024",
                primaryContainer = palette.dv,
                onPrimaryContainer = "#E8EAED",
                secondary = palette.ds,
                secondaryContainer = palette.dv,
                onSecondaryContainer = "#E8EAED",
                tertiary = palette.dt,
                background = palette.dbg,
                onBackground = "#E8EAED",
                surface = palette.dsf,
                onSurface = "#E8EAED",
                surfaceVariant = palette.dv,
                onSurfaceVariant = "#9AA0A6",
                outline = palette.dp
            )
        } else {
            StudioColorSchemeHex(
                primary = palette.lp,
                onPrimary = "#FFFFFF",
                primaryContainer = palette.lc,
                onPrimaryContainer = "#0F172A",
                secondary = palette.ls,
                secondaryContainer = palette.lc,
                onSecondaryContainer = "#0F172A",
                tertiary = palette.lt,
                background = palette.lbg,
                onBackground = "#1E2024",
                surface = "#FFFFFF",
                onSurface = "#1E2024",
                surfaceVariant = palette.lc,
                onSurfaceVariant = "#475569",
                outline = palette.lo
            )
        }
    }

    fun resolveTokens(
        styleIdRaw: String?,
        paletteIdRaw: String?,
        isDark: Boolean
    ): StudioStyleTokens {
        val parsedStyle = StudioStyleId.fromRawOrNull(styleIdRaw)
        val parsedPalette = paletteById(paletteIdRaw)
        if (parsedStyle == null && parsedPalette == null) {
            return StudioStyleTokens(isActive = false)
        }
        val activeStyle = parsedStyle ?: StudioStyleId.OBSIDIAN_NEON
        val hexScheme = resolveHexScheme(activeStyle, parsedPalette?.id, isDark)
        return StudioStyleTokens(
            isActive = true,
            styleId = activeStyle,
            paletteId = parsedPalette?.id.orEmpty(),
            cardRadiusDp = activeStyle.cardRadiusDp,
            chipRadiusDp = activeStyle.chipRadiusDp,
            borderWidthDp = activeStyle.borderWidthDp,
            elevationDp = activeStyle.elevationDp,
            primary = parseHexColor(hexScheme.primary),
            onPrimary = parseHexColor(hexScheme.onPrimary),
            primaryContainer = parseHexColor(hexScheme.primaryContainer),
            onPrimaryContainer = parseHexColor(hexScheme.onPrimaryContainer),
            secondary = parseHexColor(hexScheme.secondary),
            secondaryContainer = parseHexColor(hexScheme.secondaryContainer),
            onSecondaryContainer = parseHexColor(hexScheme.onSecondaryContainer),
            tertiary = parseHexColor(hexScheme.tertiary),
            background = parseHexColor(hexScheme.background),
            onBackground = parseHexColor(hexScheme.onBackground),
            surface = parseHexColor(hexScheme.surface),
            onSurface = parseHexColor(hexScheme.onSurface),
            surfaceVariant = parseHexColor(hexScheme.surfaceVariant),
            onSurfaceVariant = parseHexColor(hexScheme.onSurfaceVariant),
            outline = parseHexColor(hexScheme.outline)
        )
    }
}
