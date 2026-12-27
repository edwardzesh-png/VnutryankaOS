package com.example.ui.wallpaper

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BubbleChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.parseHexColor
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.rememberSystemReducedMotion
import kotlin.math.roundToInt

/**
 * Reusable Liquid Glass control card for configuring the procedural particle &
 * interactive physics live wallpaper engine inside appearance settings.
 */
@Composable
fun ParticleWallpaperSettingsCard(
    config: ParticleWallpaperConfig,
    gpuSaverMode: Boolean,
    hasCustomPhotoWallpaper: Boolean,
    onSelectPreset: (ParticleWallpaperPreset) -> Unit,
    onPreviewConfig: (ParticleWallpaperConfig) -> Unit,
    onCommitConfig: (ParticleWallpaperConfig) -> Unit,
    onResetConfig: () -> Unit,
    onClearCustomPhoto: () -> Unit = {},
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val reducedMotion = rememberSystemReducedMotion()
    val accent = if (atelier.accent == Color.Unspecified) LiquidGlassDefaults.SignatureCobalt else atelier.accent

    val statusText = when {
        !config.preset.isLive -> "Статичный фон темы"
        gpuSaverMode -> "Энерго-эко (кадр заморожен)"
        reducedMotion -> "Системное снижение анимации"
        else -> "Интерактивно · коснитесь превью"
    }

    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(22.dp),
        isDark = isDark,
        accentColor = accent,
        modifier = modifier
            .fillMaxWidth()
            .testTag("particle_wallpaper_settings_card"),
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = if (isDark) 0.22f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BubbleChart,
                            contentDescription = "Движок живых обоев",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Живые частицы и физика",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink
                        )
                        Text(
                            text = if (config.preset.isLive) config.preset.subtitle else "Анимированный фон рабочего стола",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (config.preset.isLive) {
                    TextButton(
                        onClick = onResetConfig,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("particle_reset_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Сбросить параметры", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Сброс", fontSize = 12.sp)
                    }
                }
            }

            if (hasCustomPhotoWallpaper && config.preset.isLive) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = (if (config.overlayOnPhoto) accent else Color(0xFFF59E0B))
                        .copy(alpha = if (isDark) 0.16f else 0.12f),
                    border = BorderStroke(
                        1.dp,
                        (if (config.overlayOnPhoto) accent else Color(0xFFF59E0B)).copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (config.overlayOnPhoto) {
                                    "Частицы рисуются поверх фотообоев."
                                } else {
                                    "Фотообои скрывают частицы. Включите наложение."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onClearCustomPhoto,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("particle_clear_photo_button")
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Снять фотообои", modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Снять фото", fontSize = 12.sp)
                            }
                        }

                        LiquidGlassChip(
                            label = if (config.overlayOnPhoto) "Поверх фото: вкл" else "Поверх фото: выкл",
                            selected = config.overlayOnPhoto,
                            onClick = { onCommitConfig(config.copy(overlayOnPhoto = !config.overlayOnPhoto)) },
                            isDark = isDark,
                            accentColor = accent,
                            modifier = Modifier.testTag("particle_toggle_overlay_photo")
                        )

                        AnimatedVisibility(
                            visible = config.overlayOnPhoto,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            ParticleTuningSlider(
                                label = "Затемнение фото (${(config.photoDimAlpha * 100f).roundToInt()}%)",
                                value = config.photoDimAlpha,
                                range = ParticleWallpaperConfig.MIN_PHOTO_DIM..ParticleWallpaperConfig.MAX_PHOTO_DIM,
                                accent = accent,
                                tag = "particle_slider_photo_dim",
                                onValueChange = { onPreviewConfig(config.copy(photoDimAlpha = it)) },
                                onValueChangeFinished = { onCommitConfig(config) }
                            )
                        }
                    }
                }
            }

            // Interactive live preview canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 142.dp else 188.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = if (isDark) {
                                listOf(Color(0xFF0A0F1D), atelier.background, Color(0xFF0F172A))
                            } else {
                                listOf(atelier.background, atelier.surface, atelier.background)
                            }
                        )
                    )
                    .border(1.dp, atelier.ink.copy(alpha = if (isDark) 0.18f else 0.12f), RoundedCornerShape(18.dp))
                    .testTag("particle_live_preview_stage")
            ) {
                if (config.preset.isLive) {
                    ParticleWallpaperCanvas(
                        config = config,
                        gpuSaverMode = gpuSaverMode,
                        interactiveSelfTouch = true,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = atelier.ink.copy(alpha = 0.45f),
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Выберите режим частиц ниже",
                                style = MaterialTheme.typography.labelMedium,
                                color = atelier.ink.copy(alpha = 0.65f)
                            )
                        }
                    }
                }

                // Bottom status badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = atelier.surface.copy(alpha = if (isDark) 0.72f else 0.84f),
                    border = BorderStroke(0.5.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.45f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (config.preset.isLive && !gpuSaverMode && !reducedMotion) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            // Preset selector carousel
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ParticleWallpaperPreset.entries, key = { it.id }) { preset ->
                    val selected = config.preset == preset
                    LiquidGlassChip(
                        label = preset.title,
                        selected = selected,
                        onClick = { onSelectPreset(preset) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.testTag("particle_preset_${preset.id}")
                    )
                }
            }

            // Detailed physics tuning panel
            AnimatedVisibility(
                visible = config.preset.isLive,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Реакция на касание",
                        style = MaterialTheme.typography.labelLarge,
                        color = atelier.ink.copy(alpha = 0.86f)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ParticleTouchMode.entries, key = { it.name }) { mode ->
                            LiquidGlassChip(
                                label = mode.label,
                                selected = config.touchMode == mode,
                                onClick = {
                                    onCommitConfig(config.copy(touchMode = mode))
                                },
                                isDark = isDark,
                                accentColor = accent,
                                modifier = Modifier.testTag("particle_touch_${mode.name}")
                            )
                        }
                    }

                    ParticleTuningSlider(
                        label = "Плотность (${config.particleCountForPreset()} шт.)",
                        value = config.density,
                        range = ParticleWallpaperConfig.MIN_DENSITY..ParticleWallpaperConfig.MAX_DENSITY,
                        accent = accent,
                        tag = "particle_slider_density",
                        onValueChange = { onPreviewConfig(config.copy(density = it)) },
                        onValueChangeFinished = { onCommitConfig(config) }
                    )

                    ParticleTuningSlider(
                        label = "Скорость (${(config.speed * 100f).roundToInt()}%)",
                        value = config.speed,
                        range = ParticleWallpaperConfig.MIN_SPEED..ParticleWallpaperConfig.MAX_SPEED,
                        accent = accent,
                        tag = "particle_slider_speed",
                        onValueChange = { onPreviewConfig(config.copy(speed = it)) },
                        onValueChangeFinished = { onCommitConfig(config) }
                    )

                    if (config.touchMode != ParticleTouchMode.OFF) {
                        ParticleTuningSlider(
                            label = "Сила касания (${(config.touchStrength * 100f).roundToInt()}%)",
                            value = config.touchStrength,
                            range = ParticleWallpaperConfig.MIN_TOUCH_STRENGTH..ParticleWallpaperConfig.MAX_TOUCH_STRENGTH,
                            accent = accent,
                            tag = "particle_slider_touch_strength",
                            onValueChange = { onPreviewConfig(config.copy(touchStrength = it)) },
                            onValueChangeFinished = { onCommitConfig(config) }
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            LiquidGlassChip(
                                label = "Гироскоп",
                                selected = config.gyroEnabled,
                                onClick = { onCommitConfig(config.copy(gyroEnabled = !config.gyroEnabled)) },
                                isDark = isDark,
                                accentColor = accent,
                                modifier = Modifier.testTag("particle_toggle_gyro")
                            )
                        }
                        if (config.preset != ParticleWallpaperPreset.AURORA_DRIFT && config.preset != ParticleWallpaperPreset.LIQUID_ORBS) {
                            item {
                                val lineLabel = when (config.preset) {
                                    ParticleWallpaperPreset.CONSTELLATION -> "Линии связей"
                                    ParticleWallpaperPreset.CYBER_RAIN -> "Длинные шлейфы"
                                    else -> "Шлейфы искр"
                                }
                                LiquidGlassChip(
                                    label = lineLabel,
                                    selected = config.connectLines,
                                    onClick = { onCommitConfig(config.copy(connectLines = !config.connectLines)) },
                                    isDark = isDark,
                                    accentColor = accent,
                                    modifier = Modifier.testTag("particle_toggle_lines")
                                )
                            }
                        }
                        item {
                            LiquidGlassChip(
                                label = "Палитра темы",
                                selected = config.useThemeColors,
                                onClick = { onCommitConfig(config.copy(useThemeColors = !config.useThemeColors)) },
                                isDark = isDark,
                                accentColor = accent,
                                modifier = Modifier.testTag("particle_toggle_theme_colors")
                            )
                        }
                    }

                    if (!config.useThemeColors) {
                        Text(
                            text = "Свой оттенок частиц",
                            style = MaterialTheme.typography.labelMedium,
                            color = atelier.ink.copy(alpha = 0.78f)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(ParticleWallpaperConfig.PresetSwatches) { hex ->
                                val swatchColor = parseHexColor(hex, accent)
                                val selected = config.customAccentHex.equals(hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) atelier.ink else Color.White.copy(alpha = 0.45f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onCommitConfig(config.copy(useThemeColors = false, customAccentHex = hex))
                                        }
                                        .testTag("particle_swatch_${hex.removePrefix("#")}")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ParticleTuningSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    tag: String,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = atelier.ink.copy(alpha = 0.85f)
        )
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = atelier.ink.copy(alpha = 0.16f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}
