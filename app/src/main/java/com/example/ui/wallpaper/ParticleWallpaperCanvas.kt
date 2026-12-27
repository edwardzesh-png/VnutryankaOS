package com.example.ui.wallpaper

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.example.data.model.parseHexColor
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.rememberSystemReducedMotion
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Renders the procedural particle & interactive physics live wallpaper on a Compose Canvas.
 *
 * - Runs a single `withFrameNanos` simulation loop only when live animation is enabled.
 * - Falls back to a seeded static frame under [gpuSaverMode] or system reduced-motion.
 * - Supports both self-handled touch (in settings preview) and external non-consuming
 *   touch/ripple feeds (on the launcher desktop).
 */
@Composable
fun ParticleWallpaperCanvas(
    config: ParticleWallpaperConfig,
    gpuSaverMode: Boolean,
    parallaxOffset: Offset = Offset.Zero,
    externalTouchNorm: Offset? = null,
    externalRippleEvent: Pair<Offset, Long>? = null,
    interactiveSelfTouch: Boolean = false,
    modifier: Modifier = Modifier
) {
    if (config.preset == ParticleWallpaperPreset.NONE) return

    val atelier = LocalAtelierColors.current
    val reducedMotion = rememberSystemReducedMotion()
    val staticMode = gpuSaverMode || reducedMotion

    val simulation = remember(config.preset) { ParticleSimulation() }
    var frameTick by remember(config.preset) { mutableLongStateOf(0L) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var localTouchNorm by remember { mutableStateOf<Offset?>(null) }

    val customColor = remember(config.useThemeColors, config.customAccentHex, atelier.accent) {
        if (!config.useThemeColors && config.customAccentHex.isNotBlank()) {
            parseHexColor(config.customAccentHex, atelier.accent)
        } else null
    }
    val palette = remember(atelier.primary, atelier.accent, atelier.secondaryAccent, atelier.ink, atelier.isDark, customColor) {
        if (customColor != null) {
            listOf(
                customColor,
                customColor.copy(alpha = 0.78f),
                if (atelier.isDark) Color(0xFFE2E8F0) else atelier.ink
            )
        } else {
            listOf(
                atelier.accent,
                atelier.secondaryAccent,
                if (atelier.isDark) atelier.primary.copy(alpha = 0.92f) else atelier.primary
            )
        }
    }

    // Seed immediately so static previews and the first frame look rich.
    LaunchedEffect(config.preset, config.density, staticMode) {
        simulation.syncConfig(config)
        if (staticMode) {
            // Pre-warm a few frames deterministically for natural spacing
            repeat(8) {
                simulation.step(rawDtSec = 0.032f, config = config)
            }
            frameTick++
        }
    }

    // Trigger shockwave ripple from desktop pointer listener
    LaunchedEffect(externalRippleEvent?.second) {
        val evt = externalRippleEvent ?: return@LaunchedEffect
        if (!staticMode) {
            simulation.triggerRipple(evt.first.x, evt.first.y, config.touchStrength)
        }
    }

    val latestTouch by rememberUpdatedState(
        if (interactiveSelfTouch) localTouchNorm else externalTouchNorm
    )
    val latestTiltX by rememberUpdatedState((parallaxOffset.x / 28f).coerceIn(-1f, 1f))
    val latestTiltY by rememberUpdatedState((parallaxOffset.y / 28f).coerceIn(-1f, 1f))
    val activeTouch = latestTouch

    LaunchedEffect(config, staticMode) {
        if (staticMode) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                val dt = if (lastNanos == 0L) 0.016f else (now - lastNanos) / 1_000_000_000f
                lastNanos = now
                simulation.step(
                    rawDtSec = dt,
                    config = config,
                    touchNormX = latestTouch?.x,
                    touchNormY = latestTouch?.y,
                    tiltX = latestTiltX,
                    tiltY = latestTiltY
                )
                frameTick++
            }
        }
    }

    val pointerMod = if (interactiveSelfTouch && !staticMode) {
        Modifier.pointerInput(config.preset, config.touchMode, config.touchStrength) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val w = canvasSize.width.coerceAtLeast(1).toFloat()
                val h = canvasSize.height.coerceAtLeast(1).toFloat()
                val startNorm = Offset(
                    (down.position.x / w).coerceIn(0f, 1f),
                    (down.position.y / h).coerceIn(0f, 1f)
                )
                localTouchNorm = startNorm
                simulation.triggerRipple(startNorm.x, startNorm.y, config.touchStrength)
                do {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val active = event.changes.firstOrNull { it.pressed }
                    if (active != null) {
                        localTouchNorm = Offset(
                            (active.position.x / w).coerceIn(0f, 1f),
                            (active.position.y / h).coerceIn(0f, 1f)
                        )
                    }
                } while (event.changes.any { it.pressed })
                localTouchNorm = null
            }
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
            .then(pointerMod)
    ) {
        // Read frameTick inside draw lambda to re-draw smoothly without recomposing parent UI.
        val tick = frameTick
        if (tick < 0L) return@Canvas

        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        val isDark = atelier.isDark
        val bodies = simulation.bodies

        // Soft ambient touch glow halo while finger interacts
        if (activeTouch != null && config.touchMode != ParticleTouchMode.OFF && !staticMode) {
            val touchCenter = Offset(activeTouch.x * w, activeTouch.y * h)
            val haloColor = palette.first()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        haloColor.copy(alpha = if (isDark) 0.24f else 0.16f),
                        Color.Transparent
                    ),
                    center = touchCenter,
                    radius = minDim * 0.34f
                ),
                radius = minDim * 0.34f,
                center = touchCenter
            )
        }

        when (config.preset) {
            ParticleWallpaperPreset.AURORA_DRIFT -> drawAuroraDrift(bodies, palette, w, h, minDim, isDark)
            ParticleWallpaperPreset.CONSTELLATION -> drawConstellation(
                bodies = bodies,
                palette = palette,
                w = w,
                h = h,
                minDim = minDim,
                isDark = isDark,
                connectLines = config.connectLines,
                activeTouch = activeTouch
            )
            ParticleWallpaperPreset.GRAVITY_SPARKS -> drawGravitySparks(
                bodies = bodies,
                palette = palette,
                w = w,
                h = h,
                minDim = minDim,
                isDark = isDark,
                drawTrails = config.connectLines
            )
            ParticleWallpaperPreset.LIQUID_ORBS -> drawLiquidOrbs(bodies, palette, w, h, minDim, isDark)
            ParticleWallpaperPreset.CYBER_RAIN -> drawCyberRain(
                bodies = bodies,
                palette = palette,
                w = w,
                h = h,
                minDim = minDim,
                isDark = isDark,
                longTrails = config.connectLines
            )
            ParticleWallpaperPreset.NONE -> Unit
        }

        // Expanding tap shockwave ripples
        for (i in simulation.ripples.indices) {
            val ripple = simulation.ripples[i]
            val ringColor = palette[i % palette.size].copy(alpha = (ripple.life * (if (isDark) 0.42f else 0.30f)).coerceIn(0f, 1f))
            drawCircle(
                color = ringColor,
                radius = ripple.radius * minDim,
                center = Offset(ripple.x * w, ripple.y * h),
                style = Stroke(width = (1.5f + ripple.life * 2.5f).coerceAtLeast(1f))
            )
        }
    }
}

private fun DrawScope.drawAuroraDrift(
    bodies: List<ParticleBody>,
    palette: List<Color>,
    w: Float,
    h: Float,
    minDim: Float,
    isDark: Boolean
) {
    val alphaScale = if (isDark) 1.0f else 0.68f
    for (i in bodies.indices) {
        val b = bodies[i]
        val pulse = 0.88f + sin(b.phase.toDouble()).toFloat() * 0.12f
        val r = b.radius * minDim * pulse
        val center = Offset(b.x * w, b.y * h)
        val color = palette[b.toneIndex % palette.size]
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    color.copy(alpha = (b.alpha * alphaScale).coerceIn(0f, 0.55f)),
                    color.copy(alpha = (b.alpha * alphaScale * 0.28f).coerceIn(0f, 0.22f)),
                    Color.Transparent
                ),
                center = center,
                radius = r
            ),
            radius = r,
            center = center
        )
    }
}

private fun DrawScope.drawConstellation(
    bodies: List<ParticleBody>,
    palette: List<Color>,
    w: Float,
    h: Float,
    minDim: Float,
    isDark: Boolean,
    connectLines: Boolean,
    activeTouch: Offset?
) {
    val maxDistPx = minDim * 0.30f
    val maxDistSq = maxDistPx * maxDistPx

    if (connectLines) {
        for (i in 0 until bodies.size) {
            val a = bodies[i]
            val ax = a.x * w
            val ay = a.y * h
            for (j in i + 1 until bodies.size) {
                val b = bodies[j]
                val bx = b.x * w
                val by = b.y * h
                val dx = bx - ax
                val dy = by - ay
                val dSq = dx * dx + dy * dy
                if (dSq < maxDistSq) {
                    val ratio = 1f - sqrt(dSq) / maxDistPx
                    val alpha = ratio * (if (isDark) 0.42f else 0.28f)
                    drawLine(
                        color = palette[a.toneIndex % palette.size].copy(alpha = alpha),
                        start = Offset(ax, ay),
                        end = Offset(bx, by),
                        strokeWidth = 1.1f + ratio * 1.4f
                    )
                }
            }
            if (activeTouch != null) {
                val tx = activeTouch.x * w
                val ty = activeTouch.y * h
                val dx = tx - ax
                val dy = ty - ay
                val dSq = dx * dx + dy * dy
                val touchRange = maxDistPx * 1.25f
                if (dSq < touchRange * touchRange) {
                    val ratio = 1f - sqrt(dSq) / touchRange
                    drawLine(
                        color = palette.first().copy(alpha = ratio * (if (isDark) 0.65f else 0.45f)),
                        start = Offset(ax, ay),
                        end = Offset(tx, ty),
                        strokeWidth = 1.5f + ratio * 1.5f
                    )
                }
            }
        }
    }

    for (i in bodies.indices) {
        val b = bodies[i]
        val center = Offset(b.x * w, b.y * h)
        val r = (b.radius * minDim).coerceAtLeast(2.6f)
        val c = palette[b.toneIndex % palette.size]
        drawCircle(
            color = c.copy(alpha = (b.alpha * (if (isDark) 0.30f else 0.20f)).coerceIn(0f, 0.4f)),
            radius = r * 2.8f,
            center = center
        )
        drawCircle(
            color = c.copy(alpha = (b.alpha * (if (isDark) 0.92f else 0.72f)).coerceIn(0f, 1f)),
            radius = r,
            center = center
        )
    }
}

private fun DrawScope.drawGravitySparks(
    bodies: List<ParticleBody>,
    palette: List<Color>,
    w: Float,
    h: Float,
    minDim: Float,
    isDark: Boolean,
    drawTrails: Boolean
) {
    for (i in bodies.indices) {
        val b = bodies[i]
        val c = palette[b.toneIndex % palette.size]
        val px = b.x * w
        val py = b.y * h
        val r = (b.radius * minDim).coerceAtLeast(2.4f)

        if (drawTrails) {
            val tailX = px - b.vx * w * 0.085f
            val tailY = py - b.vy * h * 0.085f
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, c.copy(alpha = if (isDark) 0.65f else 0.45f)),
                    start = Offset(tailX, tailY),
                    end = Offset(px, py)
                ),
                start = Offset(tailX, tailY),
                end = Offset(px, py),
                strokeWidth = (r * 1.15f).coerceAtLeast(1.8f),
                cap = StrokeCap.Round
            )
        }

        drawCircle(
            color = c.copy(alpha = (b.alpha * (if (isDark) 0.28f else 0.18f)).coerceIn(0f, 0.4f)),
            radius = r * 3.0f,
            center = Offset(px, py)
        )
        drawCircle(
            color = if (isDark) Color.White.copy(alpha = 0.85f) else c.copy(alpha = 0.9f),
            radius = r * 0.92f,
            center = Offset(px, py)
        )
    }
}

private fun DrawScope.drawLiquidOrbs(
    bodies: List<ParticleBody>,
    palette: List<Color>,
    w: Float,
    h: Float,
    minDim: Float,
    isDark: Boolean
) {
    for (i in bodies.indices) {
        val b = bodies[i]
        val cx = b.x * w
        val cy = b.y * h
        val r = (b.radius * minDim).coerceAtLeast(14f)
        val c = palette[b.toneIndex % palette.size]

        // Translucent refractive glass fill
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.22f else 0.48f),
                    c.copy(alpha = if (isDark) b.alpha * 0.72f else b.alpha * 0.46f),
                    c.copy(alpha = if (isDark) 0.08f else 0.14f)
                ),
                center = Offset(cx - r * 0.30f, cy - r * 0.32f),
                radius = r * 1.25f
            ),
            radius = r,
            center = Offset(cx, cy)
        )
        // Specular optical rim
        drawCircle(
            color = Color.White.copy(alpha = if (isDark) 0.28f else 0.55f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4f)
        )
        // Crisp specular crescent highlight dot
        drawCircle(
            color = Color.White.copy(alpha = if (isDark) 0.52f else 0.75f),
            radius = (r * 0.16f).coerceAtLeast(3f),
            center = Offset(cx - r * 0.36f, cy - r * 0.34f)
        )
    }
}

private fun DrawScope.drawCyberRain(
    bodies: List<ParticleBody>,
    palette: List<Color>,
    w: Float,
    h: Float,
    minDim: Float,
    isDark: Boolean,
    longTrails: Boolean
) {
    val tailScale = if (longTrails) 0.15f else 0.075f
    for (i in bodies.indices) {
        val b = bodies[i]
        val c = palette[b.toneIndex % palette.size]
        val headX = b.x * w
        val headY = b.y * h
        val tailX = headX - b.vx * w * tailScale
        val tailY = headY - b.vy * h * tailScale
        val strokeW = (b.radius * minDim).coerceIn(1.6f, 3.8f)

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, c.copy(alpha = (b.alpha * (if (isDark) 0.85f else 0.58f)).coerceIn(0f, 0.9f))),
                start = Offset(tailX, tailY),
                end = Offset(headX, headY)
            ),
            start = Offset(tailX, tailY),
            end = Offset(headX, headY),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = if (isDark) Color.White.copy(alpha = (b.alpha * 0.85f).coerceIn(0f, 0.9f)) else c,
            radius = strokeW * 0.75f,
            center = Offset(headX, headY)
        )
    }
}
