package com.example.ui.theme

import android.graphics.Bitmap
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 4 Optical Depth Tiers of Vnutryanka Workshop — Liquid Glass Design System.
 */
enum class LiquidGlassTier {
    SUBTLE,
    CARD,
    ELEVATED,
    FLOATING
}

/**
 * Signature tokens for V.nutryanka.oS Liquid Glass Edition:
 * Cold Cobalt (#3B82F6) + Optical Cyan (#38BDF8) over Wet Asphalt (dark) / Architectural Concrete (light).
 */
object LiquidGlassDefaults {
    val SignatureCobalt = Color(0xFF3B82F6)
    val OpticalCyan = Color(0xFF38BDF8)
    val DeepWetAsphalt = Color(0xFF0A0D12)
    val WetSlateBase = Color(0xFF121720)
    val ConcreteLightBase = Color(0xFFE7EAEE)
    val ConcreteLightWarm = Color(0xFFF3F5F8)
    val Win11Blue = Color(0xFF0078D4)
    val Win11Cyan = Color(0xFF60CDFF)
    val Win11Iris = Color(0xFF5B6EE1)
    val Win11DarkBase = Color(0xFF141922)
    val Win11LightBase = Color(0xFFEEF3FA)
}

/**
 * Real-time user-tunable parameters for Windows 11 Acrylic frosted glass surfaces.
 * Clamped safely so GPU usage stays bounded across Android 7–15 devices.
 */
@Immutable
data class AcrylicTuningConfig(
    val blurRadiusDp: Float = DEFAULT_BLUR_RADIUS_DP,
    val ambientLightIntensity: Float = DEFAULT_LIGHT_INTENSITY,
    val depthEffectsEnabled: Boolean = true,
    val lightSweepEnabled: Boolean = true,
    val noiseEnabled: Boolean = true
) {
    fun clamped(): AcrylicTuningConfig = copy(
        blurRadiusDp = blurRadiusDp.coerceIn(MIN_BLUR_RADIUS_DP, MAX_BLUR_RADIUS_DP),
        ambientLightIntensity = ambientLightIntensity.coerceIn(MIN_LIGHT_INTENSITY, MAX_LIGHT_INTENSITY)
    )

    companion object {
        const val MIN_BLUR_RADIUS_DP = 0f
        const val MAX_BLUR_RADIUS_DP = 48f
        const val DEFAULT_BLUR_RADIUS_DP = 28f

        const val MIN_LIGHT_INTENSITY = 0f
        const val MAX_LIGHT_INTENSITY = 1.5f
        const val DEFAULT_LIGHT_INTENSITY = 1.0f

        val Subtle = AcrylicTuningConfig(
            blurRadiusDp = 16f,
            ambientLightIntensity = 0.55f,
            depthEffectsEnabled = false,
            lightSweepEnabled = false,
            noiseEnabled = true
        )
        val Balanced = AcrylicTuningConfig()
        val Vivid = AcrylicTuningConfig(
            blurRadiusDp = 40f,
            ambientLightIntensity = 1.40f,
            depthEffectsEnabled = true,
            lightSweepEnabled = true,
            noiseEnabled = true
        )
    }
}

val LocalAcrylicTuning = staticCompositionLocalOf { AcrylicTuningConfig() }

/**
 * Shared 64x64 procedural monochrome acrylic noise texture (cached once process-wide)
 * to eliminate gradient banding and give frosted glass physical grain, matching
 * Windows 11 Fluent Acrylic noise layering at zero per-frame allocation cost.
 */
internal object AcrylicNoiseCache {
    val brush: ShaderBrush by lazy {
        val size = 64
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(size * size)
        var seed = 0x5A17E3D1
        for (i in pixels.indices) {
            seed = seed * 1664525 + 1013904223
            val luma = (seed ushr 24) and 0xFF
            // Pre-scaled subtle white/black micro-grain with variable alpha
            val alpha = 28 + ((seed ushr 16) and 0x2F)
            pixels[i] = (alpha shl 24) or (luma shl 16) or (luma shl 8) or luma
        }
        bitmap.setPixels(pixels, 0, size, 0, 0, size, size)
        ShaderBrush(
            ImageShader(
                image = bitmap.asImageBitmap(),
                tileModeX = TileMode.Repeated,
                tileModeY = TileMode.Repeated
            )
        )
    }
}

/**
 * Reads system animator duration scale so acrylic lighting drifts and spring depth transitions
 * automatically respect Android Accessibility "Remove animations" / reduced motion.
 */
@Composable
fun rememberSystemReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        } catch (_: Throwable) {
            false
        }
    }
}

@Immutable
data class LiquidGlassSpec(
    val fillBrush: Brush,
    val borderBrush: Brush,
    val borderWidth: Dp,
    val shadowElevation: Dp,
    val contentColor: Color
)

private data class LiquidGlassTierMetrics(
    val topAlpha: Float,
    val bottomAlpha: Float,
    val borderTopAlpha: Float,
    val borderBottomAlpha: Float,
    val elevation: Dp
)

/**
 * Computes lightweight optical refraction brushes (top specular sheen + translucent tint + hairline highlight)
 * so 60/120fps scrolling remains smooth without heavy per-item RenderEffect blur.
 */
@Composable
fun rememberLiquidGlassSpec(
    tier: LiquidGlassTier,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LocalAtelierColors.current.accent,
    highlighted: Boolean = false,
    isAcrylic: Boolean = LocalStudioTokens.current.styleId == StudioStyleId.WINDOWS_11_ACRYLIC
): LiquidGlassSpec {
    val activeAccent = if (accentColor == Color.Unspecified) {
        if (isAcrylic) LiquidGlassDefaults.Win11Blue else LiquidGlassDefaults.SignatureCobalt
    } else {
        accentColor
    }
    return remember(tier, isDark, activeAccent, highlighted, isAcrylic) {
        if (isAcrylic) {
            if (isDark) {
                val (topA, bodyA, borderTopA, borderBotA, elev) = when (tier) {
                    LiquidGlassTier.SUBTLE -> arrayOf(0.11f, 0.36f, 0.22f, 0.08f, 0f)
                    LiquidGlassTier.CARD -> arrayOf(0.15f, 0.48f, 0.30f, 0.10f, 3f)
                    LiquidGlassTier.ELEVATED -> arrayOf(0.20f, 0.56f, 0.38f, 0.14f, 8f)
                    LiquidGlassTier.FLOATING -> arrayOf(0.24f, 0.64f, 0.46f, 0.18f, 14f)
                }
                val fill = if (highlighted) {
                    Brush.verticalGradient(
                        listOf(
                            activeAccent.copy(alpha = 0.28f),
                            Color(0xFF1B2433).copy(alpha = bodyA + 0.10f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF283447).copy(alpha = bodyA * 0.85f + topA * 0.45f),
                            Color(0xFF161D29).copy(alpha = bodyA)
                        )
                    )
                }
                val border = Brush.verticalGradient(
                    listOf(
                        if (highlighted) activeAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = borderTopA),
                        Color.White.copy(alpha = borderBotA)
                    )
                )
                LiquidGlassSpec(
                    fillBrush = fill,
                    borderBrush = border,
                    borderWidth = if (highlighted) 1.2.dp else 1.0.dp,
                    shadowElevation = elev.dp,
                    contentColor = Color(0xFFF3F6FA)
                )
            } else {
                val (topA, bodyA, borderTopA, borderBotA, elev) = when (tier) {
                    LiquidGlassTier.SUBTLE -> arrayOf(0.42f, 0.34f, 0.78f, 0.22f, 0f)
                    LiquidGlassTier.CARD -> arrayOf(0.62f, 0.50f, 0.88f, 0.28f, 3f)
                    LiquidGlassTier.ELEVATED -> arrayOf(0.74f, 0.62f, 0.94f, 0.34f, 7f)
                    LiquidGlassTier.FLOATING -> arrayOf(0.82f, 0.70f, 1.0f, 0.40f, 12f)
                }
                val fill = if (highlighted) {
                    Brush.verticalGradient(
                        listOf(
                            activeAccent.copy(alpha = 0.18f),
                            Color.White.copy(alpha = topA + 0.08f)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = topA),
                            Color(0xFFEAF1FA).copy(alpha = bodyA)
                        )
                    )
                }
                val border = Brush.verticalGradient(
                    listOf(
                        if (highlighted) activeAccent.copy(alpha = 0.68f) else Color.White.copy(alpha = borderTopA),
                        Color(0xFF8FA2BC).copy(alpha = borderBotA)
                    )
                )
                LiquidGlassSpec(
                    fillBrush = fill,
                    borderBrush = border,
                    borderWidth = if (highlighted) 1.2.dp else 1.0.dp,
                    shadowElevation = elev.dp,
                    contentColor = Color(0xFF1A1F29)
                )
            }
        } else if (isDark) {
            val metrics = when (tier) {
                LiquidGlassTier.SUBTLE -> LiquidGlassTierMetrics(0.08f, 0.04f, 0.18f, 0.06f, 0.dp)
                LiquidGlassTier.CARD -> LiquidGlassTierMetrics(0.14f, 0.07f, 0.26f, 0.09f, 2.dp)
                LiquidGlassTier.ELEVATED -> LiquidGlassTierMetrics(0.20f, 0.11f, 0.36f, 0.13f, 6.dp)
                LiquidGlassTier.FLOATING -> LiquidGlassTierMetrics(0.26f, 0.16f, 0.44f, 0.17f, 12.dp)
            }
            val borderW = if (highlighted) 1.25.dp else 0.95.dp

            val fill = if (highlighted) {
                Brush.verticalGradient(
                    listOf(
                        activeAccent.copy(alpha = 0.30f),
                        Color(0xFF131924).copy(alpha = 0.78f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = metrics.topAlpha),
                        Color(0xFF10151E).copy(alpha = 0.62f + metrics.bottomAlpha)
                    )
                )
            }
            val border = Brush.verticalGradient(
                listOf(
                    if (highlighted) activeAccent.copy(alpha = 0.78f) else Color.White.copy(alpha = metrics.borderTopAlpha),
                    Color.White.copy(alpha = metrics.borderBottomAlpha)
                )
            )
            LiquidGlassSpec(
                fillBrush = fill,
                borderBrush = border,
                borderWidth = borderW,
                shadowElevation = metrics.elevation,
                contentColor = Color(0xFFF3F6FA)
            )
        } else {
            val metrics = when (tier) {
                LiquidGlassTier.SUBTLE -> LiquidGlassTierMetrics(0.55f, 0.42f, 0.85f, 0.25f, 0.dp)
                LiquidGlassTier.CARD -> LiquidGlassTierMetrics(0.76f, 0.58f, 0.92f, 0.35f, 2.dp)
                LiquidGlassTier.ELEVATED -> LiquidGlassTierMetrics(0.86f, 0.70f, 0.96f, 0.42f, 6.dp)
                LiquidGlassTier.FLOATING -> LiquidGlassTierMetrics(0.92f, 0.80f, 1.0f, 0.50f, 10.dp)
            }
            val borderW = if (highlighted) 1.25.dp else 1.0.dp

            val fill = if (highlighted) {
                Brush.verticalGradient(
                    listOf(
                        activeAccent.copy(alpha = 0.16f),
                        Color.White.copy(alpha = 0.84f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = metrics.topAlpha),
                        Color(0xFFF1F5F9).copy(alpha = metrics.bottomAlpha)
                    )
                )
            }
            val border = Brush.verticalGradient(
                listOf(
                    if (highlighted) activeAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = metrics.borderTopAlpha),
                    Color(0xFF94A3B8).copy(alpha = metrics.borderBottomAlpha)
                )
            )
            LiquidGlassSpec(
                fillBrush = fill,
                borderBrush = border,
                borderWidth = borderW,
                shadowElevation = metrics.elevation,
                contentColor = Color(0xFF0F172A)
            )
        }
    }
}

/**
 * Unified Backdrop across all screens:
 * Layer 1 (Material): Seamless wet asphalt (dark) or tactile architectural concrete (light).
 * Layer 2 (Optics & Light): 2 soft radial caustics in Cold Cobalt & Optical Cyan + top sheen.
 * Layer 3 (Workshop Seal): Centered transparent `vnutryanka_logo` deeply behind glass (alpha 0.12-0.16, blur on Android 12+).
 */
@Composable
fun Windows11AcrylicBloomBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    phase: Float = 0f,
    blurRadiusDp: Float = LocalAcrylicTuning.current.blurRadiusDp,
    ambientLightIntensity: Float = LocalAcrylicTuning.current.ambientLightIntensity,
    enableNoise: Boolean = LocalAcrylicTuning.current.noiseEnabled,
    enableLightSweep: Boolean = LocalAcrylicTuning.current.lightSweepEnabled
) {
    val safeBlur = blurRadiusDp.coerceIn(
        AcrylicTuningConfig.MIN_BLUR_RADIUS_DP,
        AcrylicTuningConfig.MAX_BLUR_RADIUS_DP
    )
    val lightFactor = ambientLightIntensity.coerceIn(
        AcrylicTuningConfig.MIN_LIGHT_INTENSITY,
        AcrylicTuningConfig.MAX_LIGHT_INTENSITY
    )
    val bloomBlurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && safeBlur >= 0.5f) {
        Modifier.blur(safeBlur.dp)
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0E141F),
                            LiquidGlassDefaults.Win11DarkBase,
                            Color(0xFF1A2438)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFFE6EFFB),
                            LiquidGlassDefaults.Win11LightBase,
                            Color(0xFFD9E6FA)
                        )
                    )
                }
            )
    ) {
        // Blurred Bloom color lobes — authentic Windows 11 Acrylic ambient light
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(bloomBlurMod)
        ) {
            val w = size.width
            val h = size.height
            val angle = phase * PI * 2.0
            val shiftX = sin(angle).toFloat() * (w * 0.065f)
            val shiftY = cos(angle).toFloat() * (h * 0.04f)

            // Primary Fluent Cobalt Bloom lobe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidGlassDefaults.Win11Blue.copy(
                            alpha = ((if (isDark) 0.62f else 0.36f) * lightFactor).coerceIn(0f, 0.92f)
                        ),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.50f + shiftX, h * 0.44f + shiftY),
                    radius = w * 0.80f
                ),
                radius = w * 0.80f,
                center = Offset(w * 0.50f + shiftX, h * 0.44f + shiftY)
            )
            // Secondary Optical Cyan caustic lobe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidGlassDefaults.Win11Cyan.copy(
                            alpha = ((if (isDark) 0.48f else 0.40f) * lightFactor).coerceIn(0f, 0.82f)
                        ),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f - shiftX * 0.7f, h * 0.20f + shiftY * 0.6f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.18f - shiftX * 0.7f, h * 0.20f + shiftY * 0.6f)
            )
            // Tertiary Iris depth lobe
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LiquidGlassDefaults.Win11Iris.copy(
                            alpha = ((if (isDark) 0.46f else 0.28f) * lightFactor).coerceIn(0f, 0.78f)
                        ),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f - shiftX * 0.4f, h * 0.74f - shiftY * 0.8f),
                    radius = w * 0.66f
                ),
                radius = w * 0.66f,
                center = Offset(w * 0.86f - shiftX * 0.4f, h * 0.74f - shiftY * 0.8f)
            )
            // Dynamic upper specular petal sheen
            drawOval(
                color = (if (isDark) LiquidGlassDefaults.Win11Cyan else Color.White)
                    .copy(alpha = ((if (isDark) 0.16f else 0.48f) * lightFactor).coerceIn(0f, 0.72f)),
                topLeft = Offset(w * 0.06f + shiftX * 0.5f, h * 0.34f - shiftY * 0.35f),
                size = Size(w * 0.88f, h * 0.26f)
            )
        }

        // Dynamic frosted glass diagonal caustic light sweep + luminosity wash
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Luminosity tint veil
            drawRect(
                color = if (isDark) Color(0xFF0E131B).copy(alpha = 0.24f)
                else Color.White.copy(alpha = 0.18f)
            )
            if (enableLightSweep && lightFactor > 0.02f) {
                val sweep = (sin(phase * PI * 2.0) * 0.5 + 0.5).toFloat()
                val bandStart = -w * 0.35f + sweep * (w * 1.15f)
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            (if (isDark) Color(0xFF93D5FF) else Color.White)
                                .copy(alpha = ((if (isDark) 0.075f else 0.26f) * lightFactor).coerceIn(0f, 0.48f)),
                            Color.Transparent
                        ),
                        start = Offset(bandStart, 0f),
                        end = Offset(bandStart + w * 0.65f, h * 0.85f)
                    )
                )
            }
            // Subtle top-lit ambient horizon reflection
            if (lightFactor > 0.02f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            (if (isDark) Color(0xFFC9E7FF) else Color.White)
                                .copy(alpha = ((if (isDark) 0.08f else 0.34f) * lightFactor).coerceIn(0f, 0.56f)),
                            Color.Transparent
                        ),
                        endY = h * 0.42f
                    )
                )
            }
            // Fluent micro-grain noise layer to eliminate color banding
            if (enableNoise) {
                drawRect(
                    brush = AcrylicNoiseCache.brush,
                    alpha = if (isDark) 0.18f else 0.14f
                )
            }
        }
    }
}

@Composable
fun VnutryankaFrostedBackdrop(
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt,
    showWatermarkLogo: Boolean = true,
    isAcrylic: Boolean = LocalStudioTokens.current.styleId == StudioStyleId.WINDOWS_11_ACRYLIC,
    content: @Composable BoxScope.() -> Unit = {}
) {
    if (isAcrylic) {
        val tuning = LocalAcrylicTuning.current
        val reducedMotion = rememberSystemReducedMotion()
        val animateAmbient = !reducedMotion && tuning.lightSweepEnabled
        val phase = if (!animateAmbient) {
            0.12f
        } else {
            val transition = rememberInfiniteTransition(label = "acrylic_backdrop_light")
            val animated by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 20000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "acrylic_backdrop_phase"
            )
            animated
        }
        Box(modifier = modifier.fillMaxSize()) {
            Windows11AcrylicBloomBackdrop(
                isDark = isDark,
                phase = phase,
                blurRadiusDp = tuning.blurRadiusDp,
                ambientLightIntensity = tuning.ambientLightIntensity,
                enableNoise = tuning.noiseEnabled,
                enableLightSweep = animateAmbient
            )
            if (showWatermarkLogo) {
                val watermarkBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Modifier.blur(3.dp)
                } else {
                    Modifier
                }
                Image(
                    painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(if (isDark) Color.White else Color(0xFF0F2C4C)),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(270.dp)
                        .then(watermarkBlur)
                        .alpha(if (isDark) 0.08f else 0.06f)
                )
            }
            content()
        }
        return
    }

    val activeAccent = if (accentColor == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else accentColor
    val secondaryCaustic = LiquidGlassDefaults.OpticalCyan

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (isDark) LiquidGlassDefaults.DeepWetAsphalt
                else LiquidGlassDefaults.ConcreteLightBase
            )
    ) {
        // Layer 1: Seamless tactile substrate (Wet Asphalt vs Architectural Concrete)
        if (isDark) {
            Image(
                painter = painterResource(id = R.drawable.bg_vnutryanka_slate_speckle),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.76f)
            )
            Image(
                painter = painterResource(id = R.drawable.bg_vnutryanka_dark_matte),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.42f)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.bg_vnutryanka_slate_speckle),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.11f)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                LiquidGlassDefaults.ConcreteLightWarm.copy(alpha = 0.85f),
                                LiquidGlassDefaults.ConcreteLightBase.copy(alpha = 0.92f),
                                Color(0xFFDCE2EA).copy(alpha = 0.88f)
                            )
                        )
                    )
            )
        }

        // Layer 2: Two soft radial caustics + top optical reflection gradient
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeAccent.copy(alpha = if (isDark) 0.24f else 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.20f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.18f, h * 0.20f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryCaustic.copy(alpha = if (isDark) 0.16f else 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.86f, h * 0.74f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.86f, h * 0.74f)
            )
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.05f else 0.25f),
                        Color.Transparent
                    )
                )
            )
        }

        // Layer 3: Workshop seal (`vnutryanka_logo` / `img_vnutryanka_stamp_alpha`) deeply under glass
        if (showWatermarkLogo) {
            val watermarkBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.blur(2.5.dp)
            } else {
                Modifier
            }
            Image(
                painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
                contentDescription = null,
                colorFilter = ColorFilter.tint(if (isDark) Color.White else Color(0xFF1E293B)),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(290.dp)
                    .then(watermarkBlur)
                    .alpha(if (isDark) 0.14f else 0.11f)
            )
        }

        content()
    }
}

/**
 * Core Liquid Glass container supporting 4 optical depth tiers and spring press physics.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    tier: LiquidGlassTier = LiquidGlassTier.CARD,
    shape: Shape = RoundedCornerShape(18.dp),
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val isAcrylic = LocalStudioTokens.current.styleId == StudioStyleId.WINDOWS_11_ACRYLIC
    val tuning = LocalAcrylicTuning.current
    val reducedMotion = rememberSystemReducedMotion()
    val useDepth = isAcrylic && tuning.depthEffectsEnabled && !reducedMotion
    val useReveal = isAcrylic && tuning.lightSweepEnabled && tuning.ambientLightIntensity > 0.02f
    val lightFactor = tuning.ambientLightIntensity.coerceIn(
        AcrylicTuningConfig.MIN_LIGHT_INTENSITY,
        AcrylicTuningConfig.MAX_LIGHT_INTENSITY
    )
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val interactive = onClick != null

    var pointerOffset by remember { mutableStateOf(Offset.Unspecified) }
    var pointerActive by remember { mutableStateOf(false) }

    val spec = rememberLiquidGlassSpec(
        tier = tier,
        isDark = isDark,
        accentColor = accentColor,
        highlighted = highlighted,
        isAcrylic = isAcrylic
    )

    // Physical Fluent depth transitions:
    // Hover / Focus subtly lifts Z-elevation; Press dips inward (Rest -> Hover lift -> Pressed inset).
    val targetScale = when {
        reducedMotion -> 1f
        isAcrylic && !tuning.depthEffectsEnabled -> 1f
        pressed && interactive -> 0.972f
        (hovered || focused) && interactive && useDepth -> 1.012f
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = if (pressed) Spring.StiffnessMedium else Spring.StiffnessLow
        ),
        label = "liquid_glass_press_scale"
    )

    val baseElevation = if (isAcrylic && !tuning.depthEffectsEnabled) 0.dp else spec.shadowElevation
    val targetElevation = when {
        !interactive -> baseElevation
        pressed && useDepth -> (baseElevation - 2.dp).coerceAtLeast(1.dp)
        (hovered || focused) && useDepth -> baseElevation + 4.dp
        else -> baseElevation
    }
    val animatedElevation by animateDpAsState(
        targetValue = targetElevation,
        animationSpec = if (reducedMotion) tween(0) else spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "acrylic_depth_elevation"
    )

    val spotlightTarget = when {
        !useReveal -> 0f
        pressed -> 1f
        pointerActive && interactive -> 0.78f
        hovered || focused -> 0.58f
        highlighted -> 0.30f
        else -> 0f
    }
    val spotlightAlpha by animateFloatAsState(
        targetValue = spotlightTarget,
        animationSpec = tween(durationMillis = if (pressed) 90 else 220),
        label = "acrylic_reveal_spotlight"
    )

    val depthLiftAlpha by animateFloatAsState(
        targetValue = when {
            !isAcrylic || lightFactor <= 0.02f -> 0f
            pressed -> 0.14f * lightFactor
            hovered || focused -> 0.08f * lightFactor
            else -> 0f
        }.coerceIn(0f, 0.28f),
        animationSpec = tween(durationMillis = 160),
        label = "acrylic_surface_sheen"
    )

    val activeAccent = if (accentColor == Color.Unspecified) {
        if (isAcrylic) LiquidGlassDefaults.Win11Cyan else LiquidGlassDefaults.SignatureCobalt
    } else {
        accentColor
    }

    val pointerModifier = if (useReveal && interactive) {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull()
                    when (event.type) {
                        PointerEventType.Press,
                        PointerEventType.Move,
                        PointerEventType.Enter -> {
                            if (change != null) {
                                pointerOffset = change.position
                                pointerActive = true
                            }
                        }
                        PointerEventType.Release,
                        PointerEventType.Exit -> {
                            pointerActive = false
                        }
                        else -> Unit
                    }
                }
            }
        }
    } else {
        Modifier
    }

    val clickModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(
                color = if (isAcrylic) activeAccent else Color.Unspecified
            ),
            role = Role.Button,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationY = if (useDepth && interactive && (hovered || focused) && !pressed) -1.5f else 0f
            }
            .then(
                if (animatedElevation > 0.dp) {
                    Modifier.shadow(
                        elevation = animatedElevation,
                        shape = shape,
                        ambientColor = activeAccent.copy(alpha = if (isAcrylic) (0.30f * lightFactor).coerceIn(0.08f, 0.45f) else 0.25f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.44f else 0.24f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(spec.fillBrush)
            .then(pointerModifier)
            .drawWithContent {
                if (isAcrylic) {
                    // Subtle frosted micro-grain inside acrylic panels prevents banding
                    if (tuning.noiseEnabled) {
                        drawRect(
                            brush = AcrylicNoiseCache.brush,
                            alpha = if (isDark) 0.14f else 0.10f
                        )
                    }
                    // Dynamic frosted interior sheen during hover / focus / press
                    if (depthLiftAlpha > 0.005f) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = (if (isDark) depthLiftAlpha else depthLiftAlpha * 1.8f).coerceIn(0f, 0.42f)),
                                    activeAccent.copy(alpha = (depthLiftAlpha * 0.35f).coerceIn(0f, 0.20f))
                                )
                            )
                        )
                    }
                    // Localized Fluent Reveal glow under pointer / touch
                    if (spotlightAlpha > 0.01f && useReveal) {
                        val center = if (pointerOffset != Offset.Unspecified) {
                            pointerOffset
                        } else {
                            Offset(size.width * 0.5f, size.height * 0.28f)
                        }
                        val glowRadius = (size.maxDimension * 0.72f).coerceAtLeast(140f)
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    (if (isDark) Color(0xFFD8F0FF) else Color.White)
                                        .copy(alpha = ((if (isDark) 0.16f else 0.36f) * spotlightAlpha * lightFactor).coerceIn(0f, 0.56f)),
                                    activeAccent.copy(alpha = ((if (isDark) 0.10f else 0.12f) * spotlightAlpha * lightFactor).coerceIn(0f, 0.30f)),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = glowRadius
                            )
                        )
                    }
                }

                drawContent()

                // Crisp top-lit acrylic rim + pointer-reactive Reveal spotlight border
                if (isAcrylic && spotlightAlpha > 0.01f && useReveal) {
                    val center = if (pointerOffset != Offset.Unspecified) {
                        pointerOffset
                    } else {
                        Offset(size.width * 0.5f, 0f)
                    }
                    val rimRadius = (size.maxDimension * 0.58f).coerceAtLeast(120f)
                    val outline = shape.createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDark) Color.White else activeAccent)
                                    .copy(alpha = ((if (isDark) 0.85f else 0.65f) * spotlightAlpha * lightFactor).coerceIn(0f, 0.96f)),
                                activeAccent.copy(alpha = (0.42f * spotlightAlpha * lightFactor).coerceIn(0f, 0.72f)),
                                Color.Transparent
                            ),
                            center = center,
                            radius = rimRadius
                        ),
                        style = Stroke(width = 2.2.dp.toPx())
                    )
                }
            }
            .border(BorderStroke(spec.borderWidth, spec.borderBrush), shape)
            .then(clickModifier)
            .padding(contentPadding),
        content = content
    )
}

/**
 * Primary (accent cobalt glass) and Secondary (frosted matte glass) interactive pill button.
 */
@Composable
fun LiquidGlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = if (primary) 54.dp else 50.dp,
    enabled: Boolean = true,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    trailing: (@Composable () -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pill_press"
    )

    val fillBrush = if (primary) {
        Brush.verticalGradient(
            listOf(
                accentColor.copy(alpha = if (enabled) 0.96f else 0.45f),
                accentColor.copy(alpha = if (enabled) 0.78f else 0.35f)
            )
        )
    } else {
        if (isDark) {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), Color(0xFF131924).copy(alpha = 0.72f)))
        } else {
            Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.88f), Color(0xFFE2E8F0).copy(alpha = 0.72f)))
        }
    }

    val borderBrush = if (primary) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.55f), accentColor.copy(alpha = 0.35f)))
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.32f else 0.95f),
                (if (isDark) Color.White else Color(0xFF94A3B8)).copy(alpha = 0.16f)
            )
        )
    }

    val fgColor = if (primary) Color.White else if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .heightIn(min = 48.dp)
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (primary) 8.dp else 2.dp,
                shape = CircleShape,
                ambientColor = if (primary) accentColor.copy(alpha = 0.45f) else Color.Black.copy(alpha = 0.2f)
            )
            .clip(CircleShape)
            .background(fillBrush)
            .border(BorderStroke(1.dp, borderBrush), CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = Color.White),
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .padding(horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fgColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailing != null) {
                Spacer(Modifier.width(8.dp))
                trailing()
            }
        }
    }
}

/**
 * Navigation item model for LiquidGlassFloatingNavBar.
 */
data class LiquidNavItem(
    val title: String,
    val icon: ImageVector,
    val testTag: String,
    val selected: Boolean,
    val onClick: () -> Unit
)

/**
 * Tier 4 Floating Liquid Glass bottom navigation bar with spring-sliding active pill indicator
 * and safe WindowInsets.navigationBars padding.
 */
@Composable
fun LiquidGlassFloatingNavBar(
    items: List<LiquidNavItem>,
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(28.dp),
            isDark = isDark,
            accentColor = accentColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .testTag("app_bottom_navigation_bar")
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val count = items.size.coerceAtLeast(1)
                val slotWidth = maxWidth / count
                val indicatorOffset by animateDpAsState(
                    targetValue = slotWidth * selectedIndex,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "liquid_nav_indicator"
                )

                // Spring-animated floating refraction indicator
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(slotWidth)
                        .fillMaxHeight()
                        .padding(2.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    accentColor.copy(alpha = if (isDark) 0.34f else 0.20f),
                                    accentColor.copy(alpha = if (isDark) 0.18f else 0.10f)
                                )
                            )
                        )
                        .border(
                            BorderStroke(0.9.dp, accentColor.copy(alpha = if (isDark) 0.55f else 0.42f)),
                            RoundedCornerShape(22.dp)
                        )
                )

                Row(modifier = Modifier.fillMaxSize()) {
                    items.forEach { item ->
                        val itemColor by animateColorAsState(
                            targetValue = if (item.selected) {
                                if (isDark) Color.White else accentColor
                            } else {
                                if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            },
                            label = "nav_item_color"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    item.onClick()
                                }
                                .testTag(item.testTag),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = itemColor,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = if (item.selected) FontWeight.Bold else FontWeight.Medium,
                                    color = itemColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact glass feature capsule for Start Screen and Settings status summaries.
 */
@Composable
fun LiquidGlassFeatureCapsule(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.22f else 0.14f))
                    .border(BorderStroke(0.85.dp, accentColor.copy(alpha = 0.45f)), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF93C5FD) else accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Tactile Liquid Glass selectable chip with >=48dp touch target and specular cobalt highlight.
 */
@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    LiquidGlassSurface(
        tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
        shape = CircleShape,
        isDark = isDark,
        accentColor = accentColor,
        highlighted = selected,
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) {
                        if (isDark) Color(0xFF93C5FD) else accentColor
                    } else {
                        if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                    },
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    if (isDark) Color.White else Color(0xFF0F172A)
                } else {
                    if (isDark) Color(0xFFCBD5E1) else Color(0xFF334155)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Circular or squircle glass icon button with >=48dp touch target for headers and toolbars.
 */
@Composable
fun LiquidGlassIconBadge(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    size: Dp = 48.dp,
    shape: Shape = CircleShape,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    LiquidGlassSurface(
        tier = if (highlighted) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
        shape = shape,
        isDark = isDark,
        accentColor = accentColor,
        highlighted = highlighted,
        onClick = onClick,
        modifier = modifier.size(size)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) {
                    if (isDark) Color(0xFF93C5FD) else accentColor
                } else {
                    if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                },
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Unified Liquid Glass action row card for Settings, Sync, and Studios.
 */
@Composable
fun LiquidGlassActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    badgeText: String? = null,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    LiquidGlassSurface(
        tier = if (highlighted) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        highlighted = highlighted,
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = if (isDark) 0.18f else 0.12f))
                    .border(BorderStroke(0.85.dp, accentColor.copy(alpha = 0.40f)), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF93C5FD) else accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = if (isDark) 0.24f else 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF93C5FD) else accentColor
                    )
                }
            }
        }
    }
}

/**
 * Unified Liquid Glass toggle card for Settings and Sync Dashboard.
 */
@Composable
fun LiquidGlassSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    switchTag: String? = null,
    isDark: Boolean = LocalAtelierColors.current.isDark,
    accentColor: Color = LiquidGlassDefaults.SignatureCobalt
) {
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(18.dp),
        isDark = isDark,
        accentColor = accentColor,
        highlighted = checked,
        onClick = { onCheckedChange(!checked) },
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (checked) accentColor.copy(alpha = if (isDark) 0.24f else 0.14f)
                            else (if (isDark) Color.White else Color(0xFF64748B)).copy(alpha = 0.10f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) {
                            if (isDark) Color(0xFF93C5FD) else accentColor
                        } else {
                            if (isDark) Color(0xFFCBD5E1) else Color(0xFF475569)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A)
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            androidx.compose.material3.Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = if (switchTag != null) Modifier.testTag(switchTag) else Modifier
            )
        }
    }
}

