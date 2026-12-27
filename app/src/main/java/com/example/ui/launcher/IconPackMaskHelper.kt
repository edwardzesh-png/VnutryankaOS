package com.example.ui.launcher

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.unit.dp
import com.example.data.model.AppIconOverride
import com.example.data.model.CustomIconShapeOption
import com.example.data.model.IconMaskOption
import com.example.data.model.IconShapeOption
import kotlin.math.cos
import kotlin.math.sin

data class IconModifierPreset(
    val id: String,
    val label: String,
    val shape: CustomIconShapeOption,
    val mask: IconMaskOption,
    val maskIntensity: Float = 0.8f,
    val paddingDp: Int = AppIconOverride.INHERIT_PADDING_DP
)

object IconPackModifierHelper {
    val quickPresets: List<IconModifierPreset> = listOf(
        IconModifierPreset(
            id = "glass_circle",
            label = "Стекло-круг",
            shape = CustomIconShapeOption.CIRCLE,
            mask = IconMaskOption.GLASS_RIM,
            maskIntensity = 0.85f
        ),
        IconModifierPreset(
            id = "hex_gloss",
            label = "Гекса-блик",
            shape = CustomIconShapeOption.HEXAGON,
            mask = IconMaskOption.FROST_GLOSS,
            maskIntensity = 0.8f,
            paddingDp = 8
        ),
        IconModifierPreset(
            id = "diamond_frame",
            label = "Ромб-рамка",
            shape = CustomIconShapeOption.DIAMOND,
            mask = IconMaskOption.DOUBLE_FRAME,
            maskIntensity = 0.9f,
            paddingDp = 10
        ),
        IconModifierPreset(
            id = "arch_halftone",
            label = "Арка-полутон",
            shape = CustomIconShapeOption.ARCH,
            mask = IconMaskOption.DOT_HALFTONE,
            maskIntensity = 0.72f
        ),
        IconModifierPreset(
            id = "stamp_perf",
            label = "Перфорация",
            shape = CustomIconShapeOption.OCTAGON,
            mask = IconMaskOption.STAMP_CUT,
            maskIntensity = 0.88f,
            paddingDp = 7
        )
    )

    fun normalizeShapeKey(raw: String?): String =
        CustomIconShapeOption.fromRaw(raw).toOverrideKey()

    fun normalizeMaskKey(raw: String?): String =
        IconMaskOption.fromRaw(raw).toOverrideKey()

    fun countCustomizedOverrides(overrides: Map<String, AppIconOverride>): Int =
        overrides.values.count { it.hasAnyCustomization() }

    fun applyPreset(base: AppIconOverride, preset: IconModifierPreset): AppIconOverride =
        base.copy(
            customShape = preset.shape.toOverrideKey(),
            customMask = preset.mask.toOverrideKey(),
            maskIntensity = preset.maskIntensity,
            customPaddingDp = preset.paddingDp
        ).sanitized()
}

private val HexagonShape: Shape = GenericShape { size, _ ->
    polygonPath(size = size, sides = 6, rotationDeg = -90.0)
}

private val OctagonShape: Shape = GenericShape { size, _ ->
    polygonPath(size = size, sides = 8, rotationDeg = -22.5)
}

private val DiamondShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, h * 0.03f)
    lineTo(w * 0.97f, h * 0.5f)
    lineTo(w * 0.5f, h * 0.97f)
    lineTo(w * 0.03f, h * 0.5f)
    close()
}

private val ArchShape: Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val bottomR = (minOf(w, h) * 0.16f)
    moveTo(0f, h * 0.48f)
    cubicTo(0f, h * 0.06f, w, h * 0.06f, w, h * 0.48f)
    lineTo(w, h - bottomR)
    quadraticTo(w, h, w - bottomR, h)
    lineTo(bottomR, h)
    quadraticTo(0f, h, 0f, h - bottomR)
    close()
}

private val PillShape: Shape = RoundedCornerShape(percent = 50)

private fun Path.polygonPath(size: Size, sides: Int, rotationDeg: Double) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = minOf(size.width, size.height) * 0.49f
    for (i in 0 until sides) {
        val angle = Math.toRadians(rotationDeg + i * (360.0 / sides))
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

fun resolveCustomComposeIconShape(option: CustomIconShapeOption, fallback: IconShapeOption): Shape {
    return when (option) {
        CustomIconShapeOption.GLOBAL -> resolveComposeIconShape(fallback)
        CustomIconShapeOption.STAMP -> CutCornerShape(8.dp)
        CustomIconShapeOption.CIRCLE -> CircleShape
        CustomIconShapeOption.SQUIRCLE -> RoundedCornerShape(18.dp)
        CustomIconShapeOption.SQUARE -> RoundedCornerShape(4.dp)
        CustomIconShapeOption.TEARDROP -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 4.dp)
        CustomIconShapeOption.HEXAGON -> HexagonShape
        CustomIconShapeOption.DIAMOND -> DiamondShape
        CustomIconShapeOption.OCTAGON -> OctagonShape
        CustomIconShapeOption.ARCH -> ArchShape
        CustomIconShapeOption.PILL -> PillShape
    }
}

fun resolveExtendedIconShape(rawShape: String?, fallback: IconShapeOption): Shape {
    return resolveCustomComposeIconShape(CustomIconShapeOption.fromRaw(rawShape), fallback)
}

fun Modifier.iconPackMaskOverlay(
    mask: IconMaskOption,
    shape: Shape,
    accentColor: Color,
    inkColor: Color,
    intensity: Float = AppIconOverride.DEFAULT_MASK_INTENSITY
): Modifier {
    val clamped = intensity.coerceIn(0f, 1f)
    if (mask == IconMaskOption.NONE || clamped <= 0.01f) return this

    return this.drawWithContent {
        drawContent()
        val outline = shape.createOutline(size, layoutDirection, this)
        val clipShapePath = Path().apply { addOutline(outline) }

        when (mask) {
            IconMaskOption.NONE -> Unit

            IconMaskOption.SOFT_RING -> {
                val strokePx = (2.2.dp.toPx() * (0.6f + 0.5f * clamped))
                drawOutline(
                    outline = outline,
                    color = accentColor.copy(alpha = 0.72f * clamped),
                    style = Stroke(width = strokePx)
                )
            }

            IconMaskOption.DOUBLE_FRAME -> {
                clipPath(clipShapePath) {
                    drawOutline(
                        outline = outline,
                        color = inkColor.copy(alpha = 0.65f * clamped),
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                    drawOutline(
                        outline = outline,
                        color = Color.White.copy(alpha = 0.72f * clamped),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }

            IconMaskOption.FROST_GLOSS -> {
                clipPath(clipShapePath) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.52f * clamped),
                                0.40f to Color.White.copy(alpha = 0.14f * clamped),
                                0.55f to Color.Transparent,
                                1.0f to accentColor.copy(alpha = 0.18f * clamped)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.9f, size.height * 0.9f)
                        )
                    )
                }
            }

            IconMaskOption.VIGNETTE_DEPTH -> {
                clipPath(clipShapePath) {
                    val radius = maxOf(size.width, size.height) * 0.72f
                    drawRect(
                        brush = Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Transparent,
                                0.58f to Color.Transparent,
                                1.0f to inkColor.copy(alpha = 0.58f * clamped)
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = radius
                        )
                    )
                }
            }

            IconMaskOption.STAMP_CUT -> {
                val dash = 4.dp.toPx()
                val gap = 2.6.dp.toPx()
                clipPath(clipShapePath) {
                    drawOutline(
                        outline = outline,
                        color = Color.White.copy(alpha = 0.85f * clamped),
                        style = Stroke(
                            width = 2.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f)
                        )
                    )
                }
            }

            IconMaskOption.DOT_HALFTONE -> {
                clipPath(clipShapePath) {
                    val step = (size.minDimension / 6.5f).coerceAtLeast(4f)
                    val dotColor = inkColor.copy(alpha = 0.34f * clamped)
                    var y = step * 0.5f
                    while (y < size.height) {
                        var x = step * 0.5f
                        while (x < size.width) {
                            val nx = x / size.width
                            val ny = y / size.height
                            val cornerWeight = ((nx + ny - 0.8f).coerceAtLeast(0f) * 1.15f)
                            if (cornerWeight > 0.05f) {
                                drawCircle(
                                    color = dotColor,
                                    radius = (step * 0.24f * cornerWeight).coerceAtMost(step * 0.3f),
                                    center = Offset(x, y)
                                )
                            }
                            x += step
                        }
                        y += step
                    }
                }
            }

            IconMaskOption.GLASS_RIM -> {
                clipPath(clipShapePath) {
                    drawOutline(
                        outline = outline,
                        brush = Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.White.copy(alpha = 0.92f * clamped),
                                0.38f to Color.White.copy(alpha = 0.22f * clamped),
                                0.65f to accentColor.copy(alpha = 0.16f * clamped),
                                1.0f to accentColor.copy(alpha = 0.82f * clamped)
                            )
                        ),
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                }
            }
        }
    }
}
