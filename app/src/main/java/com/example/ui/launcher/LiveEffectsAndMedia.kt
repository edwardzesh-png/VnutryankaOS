package com.example.ui.launcher

import android.appwidget.AppWidgetHostView
import android.view.ViewGroup
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.system.ActiveMediaState
import com.example.system.LauncherAppWidgetManager
import com.example.system.MediaSessionBridge
import com.example.system.SystemIntegrationHelper
import com.example.ui.theme.LocalAtelierColors

/**
 * Windows Phone 8.1/10 authentic 3D vertical tile flip.
 * When gpuSaverMode or flip disabled is set, stays cleanly on the front face.
 */
@Composable
fun LiveFlipTileContainer(
    flipped: Boolean,
    enabled: Boolean,
    gpuSaverMode: Boolean,
    modifier: Modifier = Modifier,
    frontContent: @Composable () -> Unit,
    backContent: @Composable () -> Unit
) {
    if (!enabled || gpuSaverMode) {
        Box(modifier = modifier) { frontContent() }
        return
    }
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "lumia_tile_flip"
    )
    Box(
        modifier = modifier.graphicsLayer {
            rotationX = rotation
            cameraDistance = 14f * density
        }
    ) {
        if (rotation <= 90f) {
            frontContent()
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationX = 180f }
            ) {
                backContent()
            }
        }
    }
}

@Composable
fun LiveMediaLumiaTile(
    media: ActiveMediaState,
    cornerDp: Int,
    gpuSaverMode: Boolean,
    onOpenNotificationSettings: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val hasListener = remember(media) { SystemIntegrationHelper.isNotificationListenerEnabled(context) }

    val pulseAlpha = if (!gpuSaverMode && media.isPlaying) {
        val inf = rememberInfiniteTransition(label = "media_eq")
        val p by inf.animateFloat(
            initialValue = 0.45f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
            label = "eq"
        )
        p
    } else 0.75f

    Surface(
        shape = RoundedCornerShape(cornerDp.dp),
        color = atelier.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, if (media.isPlaying) atelier.primary else atelier.hairline),
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                if (!hasListener) onOpenNotificationSettings()
                else if (!media.hasSession) onNotify("Запустите любой аудиоплеер, чтобы управлять треком с плитки")
            }
            .testTag("live_media_lumia_tile")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(cornerDp.coerceAtLeast(4).dp))
                    .background(lumiaGradientBrush(if (media.isPlaying) atelier.primary else atelier.accent)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = "Медиаплеер",
                    tint = Color.White.copy(alpha = pulseAlpha),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (media.hasSession) media.title else "Медиа-дека V.nutryanka",
                    style = MaterialTheme.typography.titleSmall,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        !hasListener -> "Нажмите, чтобы разрешить доступ к медиа-уведомлениям"
                        media.hasSession -> media.artist
                        else -> "Ожидает воспроизведения музыки или подкаста"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (!MediaSessionBridge.skipPrevious()) {
                            onNotify("Нет активного системного плеера")
                        }
                    },
                    modifier = Modifier.size(38.dp).testTag("media_prev_btn")
                ) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Предыдущий", tint = atelier.ink, modifier = Modifier.size(20.dp))
                }
                Surface(
                    onClick = {
                        if (!MediaSessionBridge.togglePlayPause()) {
                            if (!hasListener) onOpenNotificationSettings()
                            else onNotify("Нет активного системного плеера")
                        }
                    },
                    shape = CircleShape,
                    color = atelier.primary,
                    modifier = Modifier.size(40.dp).testTag("media_play_pause_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        val onPrim = if (atelier.primary.luminance() > 0.52f) Color(0xFF141518) else Color.White
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Воспроизвести или пауза",
                            tint = onPrim,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (!MediaSessionBridge.skipNext()) {
                            onNotify("Нет активного системного плеера")
                        }
                    },
                    modifier = Modifier.size(38.dp).testTag("media_next_btn")
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Следующий", tint = atelier.ink, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun WinTaskbarMediaPill(
    media: ActiveMediaState,
    textColor: Color,
    onOpenSettingsIfNeeded: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = atelier.primary.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, textColor.copy(alpha = 0.18f)),
        modifier = modifier
            .clickable {
                if (!MediaSessionBridge.togglePlayPause() && !media.hasSession) {
                    onOpenSettingsIfNeeded()
                }
            }
            .testTag("win_taskbar_media_pill")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (media.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = "Медиа",
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            if (media.hasSession) {
                Text(
                    text = media.title,
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(68.dp)
                )
            }
        }
    }
}

@Composable
fun EmbeddedSystemAppWidgetCard(
    appWidgetId: Int,
    cornerDp: Int,
    widgetHeight: Dp = 148.dp,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val providerInfo = remember(appWidgetId) {
        LauncherAppWidgetManager.getAppWidgetInfo(context, appWidgetId)
    }

    Surface(
        shape = RoundedCornerShape(cornerDp.dp),
        color = atelier.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.55f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("embedded_appwidget_$appWidgetId")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Widgets, contentDescription = null, tint = atelier.primary, modifier = Modifier.size(15.dp))
                    Text(
                        text = providerInfo?.loadLabel(context.packageManager) ?: "Системный виджет #$appWidgetId",
                        style = MaterialTheme.typography.labelMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (onRemove != null) {
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(28.dp).testTag("remove_appwidget_$appWidgetId")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Убрать виджет", tint = atelier.ink, modifier = Modifier.size(15.dp))
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            if (providerInfo != null) {
                AndroidView(
                    factory = { ctx ->
                        val hostView: AppWidgetHostView? = LauncherAppWidgetManager.createHostView(ctx, appWidgetId)
                        hostView?.apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        } ?: android.widget.TextView(ctx).apply {
                            text = "Виджет недоступен"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(widgetHeight)
                        .clip(RoundedCornerShape(cornerDp.coerceAtLeast(4).dp))
                )
            } else {
                Text(
                    text = "Провайдер виджета не найден на устройстве (ID $appWidgetId)",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

fun reactiveGlassBrush(accent: Color, parallaxX: Float, parallaxY: Float): Brush {
    val shift = ((parallaxX + parallaxY) * 0.01f).coerceIn(-0.18f, 0.18f)
    return Brush.linearGradient(
        0.0f to accent.copy(alpha = (0.30f + shift).coerceIn(0.14f, 0.45f)),
        0.5f to accent.copy(alpha = 0.12f),
        1.0f to Color.White.copy(alpha = (0.16f - shift).coerceIn(0.06f, 0.30f))
    )
}
