package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.model.BuiltInTheme
import com.example.data.model.ResolvedPalette
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor

@Immutable
data class AtelierColors(
    val primary: Color = StampSlate,
    val background: Color = PaperWhite,
    val surface: Color = PaperCard,
    val ink: Color = InkBlack,
    val accent: Color = StampSlate,
    val secondaryAccent: Color = StageCrimson,
    val hairline: Color = InkBlack.copy(alpha = 0.14f),
    val isDark: Boolean = false
)

val LocalAtelierColors = staticCompositionLocalOf { AtelierColors() }

@Composable
fun VnutryankaTheme(
    theme: BuiltInTheme = ThemeCatalog.themes.first(),
    darkTheme: Boolean = theme.darkByDefault,
    customPrimaryHex: String? = null,
    customAccentHex: String? = null,
    customBackgroundHex: String? = null,
    customSurfaceHex: String? = null,
    customInkHex: String? = null,
    fontKey: String = theme.defaultFontKey,
    studioStyleId: String? = null,
    studioChromePaletteId: String? = null,
    acrylicTuning: AcrylicTuningConfig = AcrylicTuningConfig(),
    content: @Composable () -> Unit
) {
    val studioTokens = StudioDesignCatalog.resolveTokens(
        styleIdRaw = studioStyleId,
        paletteIdRaw = studioChromePaletteId,
        isDark = darkTheme
    )

    val basePalette: ResolvedPalette = theme.resolvePalette(
        isDark = darkTheme,
        customPrimaryHex = customPrimaryHex,
        customAccentHex = customAccentHex,
        customBackgroundHex = customBackgroundHex,
        customSurfaceHex = customSurfaceHex,
        customInkHex = customInkHex
    )

    val effectivePrimary = if (studioTokens.isActive && customPrimaryHex.isNullOrBlank()) studioTokens.primary else basePalette.primary
    val effectiveAccent = if (studioTokens.isActive && customAccentHex.isNullOrBlank()) studioTokens.secondary else basePalette.accent
    val effectiveTertiary = if (studioTokens.isActive) studioTokens.tertiary else basePalette.secondaryAccent
    val effectiveBackground = if (studioTokens.isActive && customBackgroundHex.isNullOrBlank()) studioTokens.background else basePalette.background
    val effectiveSurface = if (studioTokens.isActive && customSurfaceHex.isNullOrBlank()) studioTokens.surface else basePalette.surface
    val effectiveInk = if (studioTokens.isActive && customInkHex.isNullOrBlank()) studioTokens.onSurface else basePalette.ink

    val onPrimaryColor = if (studioTokens.isActive && customPrimaryHex.isNullOrBlank()) {
        studioTokens.onPrimary
    } else if (effectivePrimary.luminance() > 0.52f) {
        Color(0xFF141518)
    } else {
        Color.White
    }
    val onAccentColor = if (effectiveAccent.luminance() > 0.52f) Color(0xFF141518) else Color.White

    val primaryContainer = if (studioTokens.isActive) studioTokens.primaryContainer else effectiveSurface
    val onPrimaryContainer = if (studioTokens.isActive) studioTokens.onPrimaryContainer else effectiveInk
    val secondaryContainer = if (studioTokens.isActive) studioTokens.secondaryContainer else effectiveSurface
    val onSecondaryContainer = if (studioTokens.isActive) studioTokens.onSecondaryContainer else effectiveInk
    val surfaceVariant = if (studioTokens.isActive) studioTokens.surfaceVariant else effectiveSurface.copy(alpha = if (darkTheme) 0.85f else 0.9f)
    val onSurfaceVariant = if (studioTokens.isActive) studioTokens.onSurfaceVariant else effectiveInk.copy(alpha = if (darkTheme) 0.72f else 0.68f)
    val outlineColor = if (studioTokens.isActive) studioTokens.outline else effectiveInk.copy(alpha = if (darkTheme) 0.22f else 0.2f)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = effectivePrimary,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = effectiveAccent,
            onSecondary = onAccentColor,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = effectiveTertiary,
            background = effectiveBackground,
            onBackground = effectiveInk,
            surface = effectiveSurface,
            onSurface = effectiveInk,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outlineColor
        )
    } else {
        lightColorScheme(
            primary = effectivePrimary,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = effectiveAccent,
            onSecondary = onAccentColor,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = effectiveTertiary,
            background = effectiveBackground,
            onBackground = effectiveInk,
            surface = effectiveSurface,
            onSurface = effectiveInk,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outlineColor
        )
    }

    val atelierColors = AtelierColors(
        primary = effectivePrimary,
        background = effectiveBackground,
        surface = effectiveSurface,
        ink = effectiveInk,
        accent = effectiveAccent,
        secondaryAccent = effectiveTertiary,
        hairline = if (studioTokens.isActive) outlineColor.copy(alpha = 0.36f) else effectiveInk.copy(alpha = 0.16f),
        isDark = darkTheme
    )

    val resolvedTokens = if (studioTokens.isActive) {
        studioTokens.copy(
            primary = effectivePrimary,
            secondary = effectiveAccent,
            background = effectiveBackground,
            surface = effectiveSurface,
            onSurface = effectiveInk,
            onBackground = effectiveInk
        )
    } else {
        studioTokens.copy(
            primary = effectivePrimary,
            secondary = effectiveAccent,
            tertiary = effectiveTertiary,
            background = effectiveBackground,
            surface = effectiveSurface,
            onSurface = effectiveInk,
            onBackground = effectiveInk,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outlineColor
        )
    }

    val resolvedDirection = DesignDirection.fromRawOrNull(studioStyleId)
        ?: if (studioTokens.isActive) DesignDirection.fromStudioStyleId(studioTokens.styleId) else DesignDirection.OBSIDIAN_NEON
    val designConfig = DesignSystem.buildThemeConfig(
        direction = resolvedDirection,
        isDark = darkTheme,
        chromePaletteId = studioChromePaletteId,
        customFontKey = if (studioTokens.isActive && fontKey == theme.defaultFontKey) null else fontKey
    )

    val shapes = Shapes(
        small = RoundedCornerShape(resolvedTokens.chipRadiusDp.dp),
        medium = RoundedCornerShape(resolvedTokens.cardRadiusDp.dp),
        large = RoundedCornerShape((resolvedTokens.cardRadiusDp + 4).dp)
    )

    val resolvedTypography = if (studioTokens.isActive) {
        designConfig.typography
    } else {
        buildAtelierTypography(fontKey)
    }

    val effectiveDesignConfig = designConfig.copy(
        colorScheme = ColorScheme(
            primary = effectivePrimary,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = effectiveAccent,
            onSecondary = onAccentColor,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = effectiveTertiary,
            onTertiary = Color.White,
            background = effectiveBackground,
            onBackground = effectiveInk,
            surface = effectiveSurface,
            onSurface = effectiveInk,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outlineColor
        ),
        typography = resolvedTypography,
        shapes = shapes
    )

    CompositionLocalProvider(
        LocalAtelierColors provides atelierColors,
        LocalStudioTokens provides resolvedTokens,
        LocalDesignThemeConfig provides effectiveDesignConfig,
        LocalAcrylicTuning provides acrylicTuning
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = resolvedTypography,
            shapes = shapes,
            content = content
        )
    }
}

