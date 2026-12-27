package com.example.ui.launcher

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.wallpaper.ParticleWallpaperCanvas
import com.example.ui.wallpaper.ParticleWallpaperConfig
import com.example.ui.wallpaper.ParticleWallpaperPreset
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FrostedStampWatermark(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    blurRadius: Dp = 2.dp,
    alphaValue: Float = 0.22f
) {
    val stampTint = if (isDark) Color.White else Color.Black
    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(blurRadius)
    } else {
        Modifier
    }

    Image(
        painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
        contentDescription = "Печать Внутрянка",
        colorFilter = ColorFilter.tint(stampTint),
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .then(blurMod)
            .alpha(alphaValue)
    )
}

@Composable
fun LiveWallpaperCanvas(
    wallpaperStyle: String,
    customWallpaperPath: String?,
    gpuSaverMode: Boolean,
    showCornerStamp: Boolean = true,
    parallaxOffset: Offset = Offset.Zero,
    particleConfig: ParticleWallpaperConfig = ParticleWallpaperConfig.Default,
    particleTouchNorm: Offset? = null,
    particleRippleEvent: Pair<Offset, Long>? = null,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val hasParticles = particleConfig.preset != ParticleWallpaperPreset.NONE
    val parallaxModifier = if (!gpuSaverMode && (parallaxOffset.x != 0f || parallaxOffset.y != 0f)) {
        Modifier.graphicsLayer {
            translationX = parallaxOffset.x
            translationY = parallaxOffset.y
            scaleX = 1.06f
            scaleY = 1.06f
        }
    } else {
        Modifier
    }

    if (!customWallpaperPath.isNullOrBlank()) {
        Box(modifier = modifier.fillMaxSize().background(atelier.background).then(parallaxModifier)) {
            AsyncImage(
                model = customWallpaperPath,
                contentDescription = "Пользовательские обои",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = if (gpuSaverMode) 0.72f else 0.9f
            )
            if (hasParticles && particleConfig.overlayOnPhoto) {
                if (particleConfig.photoDimAlpha > 0.005f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = particleConfig.photoDimAlpha.coerceIn(0f, 0.80f)))
                    )
                }
                ParticleWallpaperCanvas(
                    config = particleConfig,
                    gpuSaverMode = gpuSaverMode,
                    parallaxOffset = parallaxOffset,
                    externalTouchNorm = particleTouchNorm,
                    externalRippleEvent = particleRippleEvent
                )
            }
            if (showCornerStamp) {
                CornerStampOverlay(isDark = atelier.isDark)
            }
        }
        return
    }

    if (com.example.ui.theme.LocalStudioTokens.current.styleId == com.example.ui.theme.StudioStyleId.WINDOWS_11_ACRYLIC) {
        val tuning = com.example.ui.theme.LocalAcrylicTuning.current
        val reducedMotion = com.example.ui.theme.rememberSystemReducedMotion()
        val staticMode = gpuSaverMode || reducedMotion || !tuning.lightSweepEnabled
        val phase = if (staticMode) {
            0.12f
        } else {
            val transition = rememberInfiniteTransition(label = "win11_bloom_wallpaper")
            val animated by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 18000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "win11_bloom_phase"
            )
            animated
        }
        Box(modifier = modifier.fillMaxSize().then(parallaxModifier)) {
            com.example.ui.theme.Windows11AcrylicBloomBackdrop(
                isDark = atelier.isDark,
                phase = phase,
                blurRadiusDp = tuning.blurRadiusDp,
                ambientLightIntensity = tuning.ambientLightIntensity,
                enableNoise = tuning.noiseEnabled,
                enableLightSweep = !staticMode
            )
            if (hasParticles) {
                ParticleWallpaperCanvas(
                    config = particleConfig,
                    gpuSaverMode = gpuSaverMode,
                    parallaxOffset = parallaxOffset,
                    externalTouchNorm = particleTouchNorm,
                    externalRippleEvent = particleRippleEvent
                )
            }
            if (showCornerStamp) {
                CornerStampOverlay(isDark = atelier.isDark)
            }
        }
        return
    }

    // Use user-supplied matte substrate textures directly when selected or as dark backdrop
    val substrateRes = when {
        wallpaperStyle == "DarkMatteSubstrate" -> R.drawable.bg_vnutryanka_dark_matte
        wallpaperStyle == "SlateSpeckleSubstrate" -> R.drawable.bg_vnutryanka_slate_speckle
        atelier.isDark && wallpaperStyle == "StampInk" -> R.drawable.bg_vnutryanka_dark_matte
        else -> null
    }

    if (substrateRes != null) {
        Box(modifier = modifier.fillMaxSize().background(atelier.background)) {
            Image(
                painter = painterResource(id = substrateRes),
                contentDescription = "Текстурная подложка",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = if (atelier.isDark) 0.96f else 0.14f
            )
            if (hasParticles) {
                ParticleWallpaperCanvas(
                    config = particleConfig,
                    gpuSaverMode = gpuSaverMode,
                    parallaxOffset = parallaxOffset,
                    externalTouchNorm = particleTouchNorm,
                    externalRippleEvent = particleRippleEvent
                )
            }
            if (showCornerStamp) {
                CornerStampOverlay(isDark = atelier.isDark)
            }
        }
        return
    }

    if (wallpaperStyle == "SpotlightStage") {
        Box(modifier = modifier.fillMaxSize().background(atelier.background)) {
            Image(
                painter = painterResource(id = R.drawable.img_vnutryanka_spotlight),
                contentDescription = "Сцена Внутрянки",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                alpha = if (atelier.isDark) 0.55f else 0.24f
            )
            if (hasParticles) {
                ParticleWallpaperCanvas(
                    config = particleConfig,
                    gpuSaverMode = gpuSaverMode,
                    parallaxOffset = parallaxOffset,
                    externalTouchNorm = particleTouchNorm,
                    externalRippleEvent = particleRippleEvent
                )
            }
            if (showCornerStamp) {
                CornerStampOverlay(isDark = atelier.isDark)
            }
        }
        return
    }

    val phase = if (gpuSaverMode) {
        0.25f
    } else {
        val transition = rememberInfiniteTransition(label = "live_wallpaper")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wallpaper_phase"
        )
        animated
    }

    Box(modifier = modifier.fillMaxSize().background(atelier.background)) {
        // Subtle texture base even on light archival paper
        Image(
            painter = painterResource(id = R.drawable.bg_vnutryanka_slate_speckle),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = if (atelier.isDark) 0.35f else 0.05f
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            when (wallpaperStyle) {
                "CrimsonBalloons" -> {
                    val drift = sin(phase * Math.PI * 2.0).toFloat() * (h * 0.03f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                atelier.secondaryAccent.copy(alpha = if (gpuSaverMode) 0.25f else 0.42f),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.72f, h * 0.28f + drift),
                            radius = w * 0.45f
                        ),
                        radius = w * 0.45f,
                        center = Offset(w * 0.72f, h * 0.28f + drift)
                    )
                    drawCircle(
                        color = atelier.secondaryAccent.copy(alpha = 0.22f),
                        radius = w * 0.14f,
                        center = Offset(w * 0.72f, h * 0.28f + drift)
                    )
                    drawLine(
                        color = atelier.ink.copy(alpha = 0.25f),
                        start = Offset(w * 0.72f, h * 0.28f + drift + w * 0.14f),
                        end = Offset(w * 0.68f, h * 0.56f),
                        strokeWidth = 2f
                    )
                }
                "AtelierStarfield" -> {
                    for (i in 0 until 18) {
                        val angle = (i * 20f + phase * 360f) * (Math.PI / 180.0)
                        val dist = w * (0.12f + (i % 5) * 0.09f)
                        val sx = cx + cos(angle).toFloat() * dist
                        val sy = cy + sin(angle).toFloat() * dist * 1.2f
                        drawCircle(
                            color = if (i % 3 == 0) atelier.accent.copy(alpha = 0.35f) else atelier.ink.copy(alpha = 0.2f),
                            radius = (2 + i % 4).toFloat() * 1.6f,
                            center = Offset(sx, sy)
                        )
                    }
                }
                "KineticGrid" -> {
                    val step = w / 8f
                    val shift = (phase * step)
                    for (x in 0..9) {
                        val px = x * step - shift
                        drawLine(
                            color = atelier.ink.copy(alpha = 0.06f),
                            start = Offset(px, 0f),
                            end = Offset(px, h),
                            strokeWidth = 1.5f
                        )
                    }
                    for (y in 0..16) {
                        val py = y * step + shift
                        drawLine(
                            color = atelier.accent.copy(alpha = 0.08f),
                            start = Offset(0f, py),
                            end = Offset(w, py),
                            strokeWidth = 1.5f
                        )
                    }
                }
                "PaperGrain" -> {
                    for (i in 0 until 24) {
                        val x = ((i * 73) % 100) / 100f * w
                        val y = ((i * 137) % 100) / 100f * h
                        drawCircle(
                            color = atelier.ink.copy(alpha = 0.07f),
                            radius = 2.2f,
                            center = Offset(x, y)
                        )
                    }
                }
                else -> {
                    rotate(degrees = phase * 360f, pivot = Offset(cx, cy)) {
                        drawCircle(
                            color = atelier.ink.copy(alpha = 0.06f),
                            radius = w * 0.36f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f)
                        )
                        val starR = w * 0.055f
                        val innerR = starR * 0.28f
                        val star = Path().apply {
                            moveTo(cx, cy - starR)
                            lineTo(cx + innerR, cy - innerR)
                            lineTo(cx + starR, cy)
                            lineTo(cx + innerR, cy + innerR)
                            lineTo(cx, cy + starR)
                            lineTo(cx - innerR, cy + innerR)
                            lineTo(cx - starR, cy)
                            lineTo(cx - innerR, cy - innerR)
                            close()
                        }
                        drawPath(star, color = atelier.ink.copy(alpha = 0.09f))
                    }
                }
            }
        }

        if (hasParticles) {
            ParticleWallpaperCanvas(
                config = particleConfig,
                gpuSaverMode = gpuSaverMode,
                parallaxOffset = parallaxOffset,
                externalTouchNorm = particleTouchNorm,
                externalRippleEvent = particleRippleEvent
            )
        }

        if (showCornerStamp) {
            CornerStampOverlay(isDark = atelier.isDark)
        }
    }
}

@Composable
private fun CornerStampOverlay(isDark: Boolean) {
    Box(modifier = Modifier.fillMaxSize()) {
        FrostedStampWatermark(
            isDark = isDark,
            size = 245.dp,
            blurRadius = 2.2.dp,
            alphaValue = if (isDark) 0.20f else 0.18f,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 42.dp, y = 38.dp)
        )
    }
}
