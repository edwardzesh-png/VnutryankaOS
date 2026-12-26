package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * The 4 core design directions supported across V.nutryanka.oS & Studio Design System 2.0.
 */
enum class DesignDirection(
    val id: String,
    val title: String,
    val badge: String,
    val description: String,
    val cardRadiusDp: Int,
    val chipRadiusDp: Int,
    val borderWidthDp: Float,
    val elevationDp: Int,
    val defaultDark: Boolean,
    val defaultChromePaletteId: String
) {
    OBSIDIAN_NEON(
        id = "obsidian_neon",
        title = "Obsidian Studio",
        badge = "2.0 По умолч.",
        description = "Тёмная премиальная креативная студия с изумрудным, циановым и фиолетовым акцентами.",
        cardRadiusDp = 18,
        chipRadiusDp = 12,
        borderWidthDp = 1f,
        elevationDp = 4,
        defaultDark = true,
        defaultChromePaletteId = "custom_accent"
    ),
    MINIMALIST(
        id = "minimalist",
        title = "Paper Minimal",
        badge = "Editorial",
        description = "Чистый швейцарско-скандинавский минимализм и мягкая графитовая ночь без лишних теней.",
        cardRadiusDp = 12,
        chipRadiusDp = 8,
        borderWidthDp = 1f,
        elevationDp = 0,
        defaultDark = false,
        defaultChromePaletteId = "cool_steel"
    ),
    BRUTALIST(
        id = "brutalist",
        title = "Cyber Brutalism",
        badge = "2dp Контур",
        description = "Архитектурная сетка, чёткие углы 4dp, нулевые тени и выразительные рамки 2dp.",
        cardRadiusDp = 4,
        chipRadiusDp = 4,
        borderWidthDp = 2f,
        elevationDp = 0,
        defaultDark = true,
        defaultChromePaletteId = "warm_ochre"
    ),
    PASTEL(
        id = "pastel",
        title = "Pale Mint",
        badge = "Mint & Peach",
        description = "Мятно-персиковая палитра с мягкими 16dp карточками и выразительными контурами 1.2dp.",
        cardRadiusDp = 16,
        chipRadiusDp = 12,
        borderWidthDp = 1.2f,
        elevationDp = 2,
        defaultDark = false,
        defaultChromePaletteId = "pale_mint"
    ),
    WINDOWS_11_ACRYLIC(
        id = "windows_11_acrylic",
        title = "Windows 11 Acrylic",
        badge = "Acrylic",
        description = "Акриловое размытие, полупрозрачные панели Fluent/Mica, тонкие рамки 1dp и фирменный голубой акцент.",
        cardRadiusDp = 12,
        chipRadiusDp = 8,
        borderWidthDp = 1f,
        elevationDp = 4,
        defaultDark = true,
        defaultChromePaletteId = "win11_acrylic"
    );

    fun toStudioStyleId(): StudioStyleId = when (this) {
        OBSIDIAN_NEON -> StudioStyleId.OBSIDIAN_NEON
        MINIMALIST -> StudioStyleId.MINIMALIST
        BRUTALIST -> StudioStyleId.BRUTALIST
        PASTEL -> StudioStyleId.PASTEL
        WINDOWS_11_ACRYLIC -> StudioStyleId.WINDOWS_11_ACRYLIC
    }

    companion object {
        fun fromStudioStyleId(styleId: StudioStyleId?): DesignDirection = when (styleId) {
            StudioStyleId.OBSIDIAN_NEON -> OBSIDIAN_NEON
            StudioStyleId.MINIMALIST -> MINIMALIST
            StudioStyleId.BRUTALIST -> BRUTALIST
            StudioStyleId.PASTEL -> PASTEL
            StudioStyleId.WINDOWS_11_ACRYLIC -> WINDOWS_11_ACRYLIC
            null -> OBSIDIAN_NEON
        }

        fun fromRawOrNull(raw: String?): DesignDirection? {
            if (raw.isNullOrBlank()) return null
            val trimmed = raw.trim()
            return entries.firstOrNull {
                it.name.equals(trimmed, ignoreCase = true) ||
                    it.id.equals(trimmed, ignoreCase = true)
            }
        }
    }
}

/**
 * Reusable semantic ColorScheme data class for V.nutryanka.oS Design System.
 * Supports seamless light & soft-dark tokens and maps directly to Material 3 ColorScheme.
 */
@Immutable
data class ColorScheme(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color = outline.copy(alpha = 0.45f),
    val error: Color = Color(0xFFDC2626),
    val onError: Color = Color.White
) {
    fun toMaterialColorScheme(isDark: Boolean): androidx.compose.material3.ColorScheme =
        if (isDark) {
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                background = background,
                onBackground = onBackground,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                outlineVariant = outlineVariant,
                error = error,
                onError = onError
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                background = background,
                onBackground = onBackground,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                outline = outline,
                outlineVariant = outlineVariant,
                error = error,
                onError = onError
            )
        }
}

/**
 * Bundled Google Fonts (Space Grotesk, Plus Jakarta Sans, JetBrains Mono, Playfair Display)
 * installed locally under res/font/ per Android typography requirements.
 */
object GoogleFontFamilies {
    val SpaceGrotesk = FontFamily(Font(R.font.space_grotesk, FontWeight.Normal))
    val PlusJakartaSans = FontFamily(Font(R.font.plus_jakarta_sans, FontWeight.Normal))
    val JetBrainsMono = FontFamily(Font(R.font.jetbrains_mono, FontWeight.Normal))
    val PlayfairDisplay = FontFamily(Font(R.font.playfair_display, FontWeight.Normal))
    val CormorantGaramond = FontFamily(Font(R.font.cormorant_garamond, FontWeight.Normal))
    val BebasNeue = FontFamily(Font(R.font.bebas_neue, FontWeight.Normal))

    fun byKey(fontKey: String?): FontFamily = when (fontKey) {
        "Space Grotesk" -> SpaceGrotesk
        "Plus Jakarta Sans" -> PlusJakartaSans
        "JetBrains Mono" -> JetBrainsMono
        "Playfair Display" -> PlayfairDisplay
        "Cormorant Garamond" -> CormorantGaramond
        "Bebas Neue" -> BebasNeue
        else -> SpaceGrotesk
    }
}

@Immutable
data class DesignThemeConfig(
    val direction: DesignDirection,
    val isDark: Boolean,
    val chromePaletteId: String,
    val colorScheme: ColorScheme,
    val typography: Typography,
    val shapes: Shapes,
    val cardRadiusDp: Int,
    val chipRadiusDp: Int,
    val borderWidthDp: Float,
    val elevationDp: Int
)

val LocalDesignThemeConfig = staticCompositionLocalOf {
    DesignSystem.buildThemeConfig()
}

/**
 * Reusable Design System entry point: exposes ColorScheme presets, Google Fonts Typography,
 * and direction-switching helpers across all 4 visual directions.
 */
object DesignSystem {

    val LightObsidianNeonScheme = ColorScheme(
        primary = Color(0xFF047857),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFF0284C7),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0F2FE),
        onSecondaryContainer = Color(0xFF0C4A6E),
        tertiary = Color(0xFF6D28D9),
        onTertiary = Color.White,
        background = Color(0xFFF3F6FA),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFE8EEF5),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFF94A3B8)
    )

    val DarkObsidianNeonScheme = ColorScheme(
        primary = Color(0xFF34D399),
        onPrimary = Color(0xFF06281E),
        primaryContainer = Color(0xFF123B31),
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = Color(0xFF38BDF8),
        onSecondary = Color(0xFF082F49),
        secondaryContainer = Color(0xFF172D3D),
        onSecondaryContainer = Color(0xFFBAE6FD),
        tertiary = Color(0xFFA78BFA),
        onTertiary = Color(0xFF2E1065),
        background = Color(0xFF0F1218),
        onBackground = Color(0xFFF1F5F9),
        surface = Color(0xFF161A22),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF202633),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0xFF334155)
    )

    val LightMinimalistScheme = ColorScheme(
        primary = Color(0xFF0F172A),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF1F5F9),
        onPrimaryContainer = Color(0xFF0F172A),
        secondary = Color(0xFF334155),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE2E8F0),
        onSecondaryContainer = Color(0xFF1E293B),
        tertiary = Color(0xFF2563EB),
        onTertiary = Color.White,
        background = Color(0xFFFAFAFB),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFF2F5F9),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFFCBD5E1)
    )

    val DarkMinimalistScheme = ColorScheme(
        primary = Color(0xFFE2E8F0),
        onPrimary = Color(0xFF1E2024),
        primaryContainer = Color(0xFF2D3239),
        onPrimaryContainer = Color(0xFFF1F5F9),
        secondary = Color(0xFF94A3B8),
        onSecondary = Color(0xFF1E2024),
        secondaryContainer = Color(0xFF333842),
        onSecondaryContainer = Color(0xFFE2E8F0),
        tertiary = Color(0xFF93C5FD),
        onTertiary = Color(0xFF1E3A8A),
        background = Color(0xFF202124),
        onBackground = Color(0xFFE8EAED),
        surface = Color(0xFF292A2D),
        onSurface = Color(0xFFE8EAED),
        surfaceVariant = Color(0xFF35373B),
        onSurfaceVariant = Color(0xFF9AA0A6),
        outline = Color(0xFF5F6368)
    )

    val LightBrutalistScheme = ColorScheme(
        primary = Color(0xFF18181B),
        onPrimary = Color(0xFFFAFAFA),
        primaryContainer = Color(0xFFE4E4E7),
        onPrimaryContainer = Color(0xFF18181B),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        tertiary = Color(0xFF0284C7),
        onTertiary = Color.White,
        background = Color(0xFFFAF9F6),
        onBackground = Color(0xFF18181B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF18181B),
        surfaceVariant = Color(0xFFF0EFEA),
        onSurfaceVariant = Color(0xFF27272A),
        outline = Color(0xFF18181B)
    )

    val DarkBrutalistScheme = ColorScheme(
        primary = Color(0xFFFBBF24),
        onPrimary = Color(0xFF202124),
        primaryContainer = Color(0xFF382F22),
        onPrimaryContainer = Color(0xFFFDE68A),
        secondary = Color(0xFFE2E8F0),
        onSecondary = Color(0xFF18191D),
        secondaryContainer = Color(0xFF32363E),
        onSecondaryContainer = Color(0xFFF4F4F5),
        tertiary = Color(0xFF38BDF8),
        onTertiary = Color(0xFF082F49),
        background = Color(0xFF18191D),
        onBackground = Color(0xFFF4F4F5),
        surface = Color(0xFF23252B),
        onSurface = Color(0xFFF4F4F5),
        surfaceVariant = Color(0xFF2E313A),
        onSurfaceVariant = Color(0xFFA1A1AA),
        outline = Color(0xFFFBBF24)
    )

    val LightPastelScheme = ColorScheme(
        primary = Color(0xFF059669),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDCFCE7),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFFF97316),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFEDD5),
        onSecondaryContainer = Color(0xFF7C2D12),
        tertiary = Color(0xFF10B981),
        onTertiary = Color.White,
        background = Color(0xFFF4FAF6),
        onBackground = Color(0xFF132A20),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF132A20),
        surfaceVariant = Color(0xFFE7F7EE),
        onSurfaceVariant = Color(0xFF2D5745),
        outline = Color(0xFF10B981)
    )

    val DarkPastelScheme = ColorScheme(
        primary = Color(0xFF34D399),
        onPrimary = Color(0xFF1B2421),
        primaryContainer = Color(0xFF233B32),
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = Color(0xFFFDBA74),
        onSecondary = Color(0xFF3D2E28),
        secondaryContainer = Color(0xFF3D2E28),
        onSecondaryContainer = Color(0xFFFFEDD5),
        tertiary = Color(0xFF5EEAD4),
        onTertiary = Color(0xFF134E4A),
        background = Color(0xFF1E2422),
        onBackground = Color(0xFFE8F0EC),
        surface = Color(0xFF272F2C),
        onSurface = Color(0xFFE8F0EC),
        surfaceVariant = Color(0xFF323D39),
        onSurfaceVariant = Color(0xFFA5B8B0),
        outline = Color(0xFF10B981)
    )

    val LightWindows11AcrylicScheme = ColorScheme(
        primary = Color(0xFF0067C0),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE5F1FA),
        onPrimaryContainer = Color(0xFF003E73),
        secondary = Color(0xFF0078D4),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDCEBFB),
        onSecondaryContainer = Color(0xFF003566),
        tertiary = Color(0xFF60CDFF),
        onTertiary = Color(0xFF062033),
        background = Color(0xFFEEF3FA),
        onBackground = Color(0xFF1A1F29),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1F29),
        surfaceVariant = Color(0xFFE4ECF7),
        onSurfaceVariant = Color(0xFF4E5B6E),
        outline = Color(0xFFC5D0E0)
    )

    val DarkWindows11AcrylicScheme = ColorScheme(
        primary = Color(0xFF60CDFF),
        onPrimary = Color(0xFF062033),
        primaryContainer = Color(0xFF1B334B),
        onPrimaryContainer = Color(0xFFCBEBFF),
        secondary = Color(0xFF4CC2FF),
        onSecondary = Color(0xFF062033),
        secondaryContainer = Color(0xFF1E2E40),
        onSecondaryContainer = Color(0xFFC6ECFF),
        tertiary = Color(0xFF8A9BFF),
        onTertiary = Color(0xFF141838),
        background = Color(0xFF161B24),
        onBackground = Color(0xFFF3F6FA),
        surface = Color(0xFF202733),
        onSurface = Color(0xFFF3F6FA),
        surfaceVariant = Color(0xFF2B3444),
        onSurfaceVariant = Color(0xFFA6B2C3),
        outline = Color(0xFF3F4B5E)
    )

    fun colorSchemeFor(
        direction: DesignDirection,
        isDark: Boolean,
        chromePaletteId: String? = null
    ): ColorScheme {
        val palette = StudioDesignCatalog.paletteById(chromePaletteId)
        if (palette != null) {
            val tokens = StudioDesignCatalog.resolveTokens(
                styleIdRaw = direction.toStudioStyleId().name,
                paletteIdRaw = palette.id,
                isDark = isDark
            )
            return ColorScheme(
                primary = tokens.primary,
                onPrimary = tokens.onPrimary,
                primaryContainer = tokens.primaryContainer,
                onPrimaryContainer = tokens.onPrimaryContainer,
                secondary = tokens.secondary,
                onSecondary = if (isDark) Color(0xFF1E2024) else Color.White,
                secondaryContainer = tokens.secondaryContainer,
                onSecondaryContainer = tokens.onSecondaryContainer,
                tertiary = tokens.tertiary,
                onTertiary = if (isDark) Color(0xFF1E2024) else Color.White,
                background = tokens.background,
                onBackground = tokens.onBackground,
                surface = tokens.surface,
                onSurface = tokens.onSurface,
                surfaceVariant = tokens.surfaceVariant,
                onSurfaceVariant = tokens.onSurfaceVariant,
                outline = tokens.outline
            )
        }
        return when (direction) {
            DesignDirection.OBSIDIAN_NEON -> if (isDark) DarkObsidianNeonScheme else LightObsidianNeonScheme
            DesignDirection.MINIMALIST -> if (isDark) DarkMinimalistScheme else LightMinimalistScheme
            DesignDirection.BRUTALIST -> if (isDark) DarkBrutalistScheme else LightBrutalistScheme
            DesignDirection.PASTEL -> if (isDark) DarkPastelScheme else LightPastelScheme
            DesignDirection.WINDOWS_11_ACRYLIC -> if (isDark) DarkWindows11AcrylicScheme else LightWindows11AcrylicScheme
        }
    }

    fun typographyFor(
        direction: DesignDirection,
        customFontKey: String? = null
    ): Typography {
        val displayFamily = if (!customFontKey.isNullOrBlank()) {
            GoogleFontFamilies.byKey(customFontKey)
        } else {
            when (direction) {
                DesignDirection.OBSIDIAN_NEON -> GoogleFontFamilies.SpaceGrotesk
                DesignDirection.MINIMALIST -> GoogleFontFamilies.PlayfairDisplay
                DesignDirection.BRUTALIST -> GoogleFontFamilies.SpaceGrotesk
                DesignDirection.PASTEL -> GoogleFontFamilies.PlusJakartaSans
                DesignDirection.WINDOWS_11_ACRYLIC -> GoogleFontFamilies.PlusJakartaSans
            }
        }
        val bodyFamily = when {
            customFontKey == "JetBrains Mono" -> GoogleFontFamilies.JetBrainsMono
            direction == DesignDirection.BRUTALIST -> GoogleFontFamilies.PlusJakartaSans
            else -> GoogleFontFamilies.PlusJakartaSans
        }
        val monoFamily = GoogleFontFamilies.JetBrainsMono
        val displayTracking = when (direction) {
            DesignDirection.BRUTALIST -> (-0.8).sp
            DesignDirection.MINIMALIST -> (-0.2).sp
            DesignDirection.PASTEL -> (-0.3).sp
            DesignDirection.WINDOWS_11_ACRYLIC -> (-0.25).sp
            DesignDirection.OBSIDIAN_NEON -> (-0.5).sp
        }
        val labelTracking = when (direction) {
            DesignDirection.BRUTALIST -> 0.8.sp
            DesignDirection.MINIMALIST -> 0.3.sp
            else -> 0.4.sp
        }

        return Typography(
            displayLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                letterSpacing = displayTracking
            ),
            displayMedium = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = displayTracking
            ),
            headlineLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                letterSpacing = displayTracking
            ),
            headlineMedium = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp
            ),
            titleLarge = TextStyle(
                fontFamily = displayFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp
            ),
            titleMedium = TextStyle(
                fontFamily = GoogleFontFamilies.SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 22.sp
            ),
            titleSmall = TextStyle(
                fontFamily = GoogleFontFamilies.SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                lineHeight = 20.sp
            ),
            bodyLarge = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp
            ),
            bodySmall = TextStyle(
                fontFamily = bodyFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp
            ),
            labelLarge = TextStyle(
                fontFamily = GoogleFontFamilies.SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                letterSpacing = labelTracking
            ),
            labelMedium = TextStyle(
                fontFamily = GoogleFontFamilies.SpaceGrotesk,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 15.sp,
                letterSpacing = labelTracking
            ),
            labelSmall = TextStyle(
                fontFamily = monoFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.3.sp
            )
        )
    }

    fun buildThemeConfig(
        direction: DesignDirection = DesignDirection.OBSIDIAN_NEON,
        isDark: Boolean = direction.defaultDark,
        chromePaletteId: String? = null,
        customFontKey: String? = null
    ): DesignThemeConfig {
        val scheme = colorSchemeFor(direction, isDark, chromePaletteId)
        val typography = typographyFor(direction, customFontKey)
        val shapes = Shapes(
            small = RoundedCornerShape(direction.chipRadiusDp.dp),
            medium = RoundedCornerShape(direction.cardRadiusDp.dp),
            large = RoundedCornerShape((direction.cardRadiusDp + 4).dp)
        )
        return DesignThemeConfig(
            direction = direction,
            isDark = isDark,
            chromePaletteId = chromePaletteId.orEmpty(),
            colorScheme = scheme,
            typography = typography,
            shapes = shapes,
            cardRadiusDp = direction.cardRadiusDp,
            chipRadiusDp = direction.chipRadiusDp,
            borderWidthDp = direction.borderWidthDp,
            elevationDp = direction.elevationDp
        )
    }

    fun nextDirection(current: DesignDirection?): DesignDirection {
        val entries = DesignDirection.entries
        if (current == null) return entries.first()
        val nextIndex = (entries.indexOf(current) + 1) % entries.size
        return entries[nextIndex]
    }

    fun previousDirection(current: DesignDirection?): DesignDirection {
        val entries = DesignDirection.entries
        if (current == null) return entries.last()
        val prevIndex = (entries.indexOf(current) - 1 + entries.size) % entries.size
        return entries[prevIndex]
    }

    fun switchDirection(
        target: DesignDirection,
        onApply: (StudioStyleId, Boolean) -> Unit
    ) {
        onApply(target.toStudioStyleId(), target.defaultDark)
    }

    fun cycleDirection(
        currentStyleIdRaw: String?,
        onApply: (StudioStyleId, Boolean) -> Unit
    ): DesignDirection {
        val current = DesignDirection.fromRawOrNull(currentStyleIdRaw)
        val next = nextDirection(current)
        switchDirection(next, onApply)
        return next
    }
}

/**
 * Standalone reusable theme composable powered by [DesignSystem], [ColorScheme],
 * and Google Fonts [Typography]. Can wrap any screen or standalone preview.
 */
@Composable
fun DesignSystemTheme(
    direction: DesignDirection = DesignDirection.OBSIDIAN_NEON,
    isDark: Boolean = direction.defaultDark,
    chromePaletteId: String? = null,
    customFontKey: String? = null,
    content: @Composable () -> Unit
) {
    val config = DesignSystem.buildThemeConfig(
        direction = direction,
        isDark = isDark,
        chromePaletteId = chromePaletteId,
        customFontKey = customFontKey
    )
    CompositionLocalProvider(LocalDesignThemeConfig provides config) {
        MaterialTheme(
            colorScheme = config.colorScheme.toMaterialColorScheme(isDark),
            typography = config.typography,
            shapes = config.shapes,
            content = content
        )
    }
}
