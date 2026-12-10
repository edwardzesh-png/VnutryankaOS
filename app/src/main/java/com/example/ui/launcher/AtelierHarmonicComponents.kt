package com.example.ui.launcher

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.example.data.model.IconShapeOption
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.SavedPalettePreset
import com.example.data.model.WorkshopStampItem
import com.example.data.model.colorToHex
import com.example.data.model.parseHexColor
import com.example.service.CommEventKind
import com.example.service.SystemCommNotification
import com.example.system.ActiveMediaState
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

/**
 * 1. Zune / Metro Live Section Divider
 */
@Composable
fun ZuneMetroSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = LocalAtelierColors.current.accent,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(width = 4.dp, height = 18.dp)
                        .background(accentColor)
                )
                Text(
                    text = title.lowercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = atelier.ink,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-0.5).sp
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.62f)
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(atelier.hairline.copy(alpha = 0.7f))
        )
    }
}

/**
 * 2. Letterpress Paper Emboss Modifier (subtle highlight bevel + deboss + grain dots)
 */
fun Modifier.letterpressSurface(
    enabled: Boolean,
    gpuSaverMode: Boolean,
    cornerRadius: Dp,
    inkColor: Color
): Modifier {
    if (!enabled || gpuSaverMode) return this
    return this.drawBehind {
        val r = cornerRadius.toPx()
        // Top-left paper highlight bevel
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            cornerRadius = CornerRadius(r, r),
            style = Stroke(width = 1.2f)
        )
        // Subtle bottom deboss edge
        drawLine(
            color = inkColor.copy(alpha = 0.16f),
            start = Offset(r.coerceAtLeast(4f), size.height - 1f),
            end = Offset((size.width - r).coerceAtLeast(8f), size.height - 1f),
            strokeWidth = 2f
        )
        // Deterministic light archival paper grain specks (cheap: <= 14 points)
        val cols = 4
        val rows = 3
        for (ix in 0 until cols) {
            for (iy in 0 until rows) {
                val px = size.width * (0.14f + ix * 0.24f)
                val py = size.height * (0.20f + iy * 0.28f)
                drawCircle(
                    color = inkColor.copy(alpha = 0.045f),
                    radius = 1.2f,
                    center = Offset(px, py)
                )
            }
        }
    }
}

/**
 * 3. Pulsing Active Tile Breathing Alpha & Dot
 */
@Composable
fun rememberActivePulseAlpha(isActive: Boolean, gpuSaverMode: Boolean): Float {
    if (!isActive) return 0f
    if (gpuSaverMode) return 0.75f
    val transition = rememberInfiniteTransition(label = "tile_pulse")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    return alpha
}

/**
 * 4. Compact "Палитра дня" Widget with HEX badges + 3 saved quick-switch presets
 */
@Composable
fun PaletteOfTheDayCard(
    presets: List<SavedPalettePreset>,
    cornerDp: Int,
    monetBadgeText: String? = null,
    onApplyPreset: (SavedPalettePreset) -> Unit,
    onSaveCurrentAsPreset: () -> Unit,
    onOpenThemeEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val primaryHex = remember(atelier.primary) { colorToHex(atelier.primary) }
    val accentHex = remember(atelier.accent) { colorToHex(atelier.accent) }

    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(cornerDp.coerceAtLeast(14).dp),
        accentColor = atelier.accent,
        modifier = modifier
            .fillMaxWidth()
            .testTag("palette_of_the_day_card"),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Палитра дня",
                        style = MaterialTheme.typography.titleSmall,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    if (!monetBadgeText.isNullOrBlank()) {
                        Text(
                            text = "· $monetBadgeText",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.primary
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSaveCurrentAsPreset,
                        modifier = Modifier.size(30.dp).testTag("palette_save_preset_button")
                    ) {
                        Icon(Icons.Default.BookmarkAdd, contentDescription = "Сохранить в быстрые", tint = atelier.primary, modifier = Modifier.size(18.dp))
                    }
                    TextButton(
                        onClick = onOpenThemeEditor,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Редактор", style = MaterialTheme.typography.labelSmall, color = atelier.accent)
                    }
                }
            }

            // Live Primary + Accent HEX Badges
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                Surface(
                    shape = RoundedCornerShape(cornerDp.coerceAtLeast(4).dp),
                    color = atelier.primary,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Primary $primaryHex",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(cornerDp.coerceAtLeast(4).dp),
                    color = atelier.accent,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Accent $accentHex",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }

            // 3 Quick-Switch Saved Palette Presets
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(presets.take(3), key = { it.id }) { preset ->
                    val pColor = parseHexColor(preset.primaryHex, atelier.primary)
                    val aColor = parseHexColor(preset.accentHex, atelier.accent)
                    Surface(
                        onClick = { onApplyPreset(preset) },
                        shape = RoundedCornerShape(cornerDp.coerceAtLeast(4).dp),
                        color = atelier.background,
                        border = BorderStroke(1.dp, atelier.hairline),
                        modifier = Modifier.testTag("quick_palette_${preset.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(pColor))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(aColor))
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Resolves quick-access rail apps in priority order:
 * 1) User-pinned apps (in saved order)
 * 2) Frequently & recently launched apps sorted by launch count descending, then recency
 * 3) Initial fallback apps if fewer than 4 items exist
 */
fun resolveQuickRailApps(
    installedApps: List<InstalledApp>,
    pinnedPackages: List<String>,
    recentPackages: List<String>,
    launchCounts: Map<String, Int>,
    maxItems: Int = 8
): List<InstalledApp> {
    if (installedApps.isEmpty()) return emptyList()
    val byPkg = installedApps.associateBy { it.packageName }
    val seen = LinkedHashSet<String>()
    val result = mutableListOf<InstalledApp>()

    pinnedPackages.forEach { pkg ->
        val app = byPkg[pkg]
        if (app != null && seen.add(pkg)) {
            result.add(app)
        }
    }

    val recentOrder = recentPackages.withIndex().associate { it.value to it.index }
    val autoFrequentPackages = (launchCounts.keys + recentPackages)
        .distinct()
        .filter { it !in seen && byPkg.containsKey(it) }
        .sortedWith(
            compareByDescending<String> { launchCounts[it] ?: 0 }
                .thenBy { recentOrder[it] ?: Int.MAX_VALUE }
        )

    autoFrequentPackages.forEach { pkg ->
        if (result.size >= maxItems) return@forEach
        val app = byPkg[pkg]
        if (app != null && seen.add(pkg)) {
            result.add(app)
        }
    }

    if (result.size < 4) {
        installedApps.forEach { app ->
            if (result.size >= 4 || result.size >= maxItems) return@forEach
            if (seen.add(app.packageName)) {
                result.add(app)
            }
        }
    }

    return result.take(maxItems)
}

/**
 * 5. Adaptive Pinned Dock Rail (wide screens >= 540dp or toggled on)
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AdaptivePinnedRail(
    railApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    reachabilityEnabled: Boolean,
    pinnedPackages: Set<String> = emptySet(),
    appLaunchCounts: Map<String, Int> = emptyMap(),
    onLaunchApp: (String) -> Unit,
    onOpenQuickSearch: () -> Unit,
    onOpenRailEditor: () -> Unit = {},
    onToggleReachability: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(22.dp),
        accentColor = atelier.accent,
        modifier = modifier
            .width(64.dp)
            .fillMaxHeight()
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("adaptive_pinned_rail"),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onOpenQuickSearch,
                shape = shape,
                color = atelier.accent,
                modifier = Modifier.size(44.dp).testTag("rail_quick_search")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Search, contentDescription = "Win+S", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }

            Surface(
                onClick = onOpenRailEditor,
                shape = shape,
                color = atelier.primary.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.65f)),
                modifier = Modifier.size(42.dp).testTag("rail_edit_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Добавить или изменить быструю панель",
                        tint = atelier.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.width(28.dp), color = atelier.hairline)

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(railApps.take(8), key = { it.packageName }) { app ->
                    val bmp = remember(app.packageName) {
                        runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                    }
                    val isPinned = app.packageName in pinnedPackages
                    val launchCount = appLaunchCounts[app.packageName] ?: 0
                    Surface(
                        shape = shape,
                        color = atelier.background,
                        border = BorderStroke(
                            width = if (isPinned) 1.4.dp else 1.dp,
                            color = if (isPinned) atelier.accent else atelier.hairline
                        ),
                        modifier = Modifier
                            .size(44.dp)
                            .clip(shape)
                            .combinedClickable(
                                onClick = { onLaunchApp(app.packageName) },
                                onLongClick = onOpenRailEditor
                            )
                            .testTag("rail_app_${app.packageName}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = app.label,
                                    modifier = Modifier.size(30.dp).clip(shape)
                                )
                            } else {
                                Text(
                                    text = app.label.take(2).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = atelier.ink
                                )
                            }
                            if (isPinned) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(3.dp)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(atelier.accent)
                                )
                            } else if (launchCount >= 2) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(atelier.primary.copy(alpha = 0.85f))
                                        .padding(horizontal = 3.dp)
                                ) {
                                    Text(
                                        text = "$launchCount",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onToggleReachability,
                    shape = shape,
                    color = if (reachabilityEnabled) atelier.primary else atelier.background,
                    border = BorderStroke(1.dp, if (reachabilityEnabled) atelier.primary else atelier.hairline),
                    modifier = Modifier.size(40.dp).testTag("rail_reachability_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.SwipeDown,
                            contentDescription = "Одной рукой",
                            tint = if (reachabilityEnabled) Color.White else atelier.ink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenSettings,
                    shape = shape,
                    color = atelier.background,
                    border = BorderStroke(1.dp, atelier.hairline),
                    modifier = Modifier.size(40.dp).testTag("rail_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Settings, contentDescription = "Параметры", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

/**
 * 6. Win 12 Glass Notification Center Flyout
 */
@Composable
fun WinNotificationCenterFlyout(
    events: List<SystemCommNotification>,
    mediaState: ActiveMediaState,
    listenerConnected: Boolean,
    onClearAll: () -> Unit,
    onOpenListenerSettings: () -> Unit,
    onOpenDialer: () -> Unit,
    onOpenMessages: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val grouped = remember(events) { events.groupBy { it.kind } }

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(22.dp),
        accentColor = atelier.primary,
        highlighted = true,
        modifier = Modifier
            .widthIn(max = 370.dp)
            .fillMaxWidth()
            .testTag("win_notification_center_flyout"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(20.dp))
                    Text("Центр уведомлений", style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (events.isNotEmpty()) {
                        IconButton(onClick = onClearAll, modifier = Modifier.size(32.dp).testTag("notif_center_clear")) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Очистить", tint = atelier.secondaryAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onOpenSystemSettings, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = "Параметры", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = atelier.ink, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (mediaState.hasSession) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = atelier.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = atelier.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mediaState.title.ifBlank { "Медиаплеер" }, style = MaterialTheme.typography.labelLarge, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(mediaState.artist.ifBlank { if (mediaState.isPlaying) "Воспроизведение" else "Пауза" }, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.72f), maxLines = 1)
                        }
                    }
                }
            }

            if (!listenerConnected) {
                OutlinedButton(onClick = onOpenListenerSettings, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Разрешить доступ к уведомлениям")
                }
            }

            if (events.isEmpty()) {
                Text(
                    text = "Новых уведомлений пока нет. Звонки, СМС и системные события появятся здесь по группам.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    grouped.forEach { (kind, list) ->
                        item(key = "grp_${kind.name}") {
                            Text(
                                text = "${kind.label} (${list.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = atelier.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        items(list.take(4), key = { it.id }) { item ->
                            Surface(
                                onClick = {
                                    onDismiss()
                                    when (kind) {
                                        CommEventKind.CALL -> onOpenDialer()
                                        CommEventKind.MESSAGE -> onOpenMessages()
                                        CommEventKind.SYSTEM -> onOpenSystemSettings()
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = atelier.background,
                                border = BorderStroke(1.dp, atelier.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = when (kind) {
                                            CommEventKind.CALL -> Icons.Default.Call
                                            CommEventKind.MESSAGE -> Icons.AutoMirrored.Filled.Message
                                            CommEventKind.SYSTEM -> Icons.Default.Notifications
                                        },
                                        contentDescription = null,
                                        tint = atelier.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.sender, style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(item.body, style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.72f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(item.timeLabel, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.55f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 7. Minimal Mode Edge Typographic Clock
 */
@Composable
fun MinimalEdgeTypographicClock(
    themeName: String,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEE · d MMM", Locale("ru")).format(Date()) }
    Row(
        modifier = modifier
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .testTag("minimal_edge_clock"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 3.dp, height = 28.dp)
                .background(atelier.accent)
        )
        Column {
            Text(
                text = timeText,
                style = MaterialTheme.typography.headlineSmall,
                color = atelier.ink,
                fontWeight = FontWeight.Light,
                letterSpacing = 1.sp
            )
            Text(
                text = "${dateText.lowercase()} · $themeName",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.62f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * 8. Atelier Workshop Stamp Marks Overlay + Editor Dialog
 */
@Composable
fun AtelierStampOverlayLayer(
    stamps: List<WorkshopStampItem>,
    onMoveStamp: (id: String, newX: Float, newY: Float) -> Unit,
    onOpenStampEditor: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        stamps.forEach { stamp ->
            var dragX by remember(stamp.id, stamp.xFraction) { mutableFloatStateOf(stamp.xFraction) }
            var dragY by remember(stamp.id, stamp.yFraction) { mutableFloatStateOf(stamp.yFraction) }
            val stampColor = if (stamp.colorHex.isNotBlank()) parseHexColor(stamp.colorHex, atelier.secondaryAccent) else atelier.secondaryAccent

            Surface(
                shape = RoundedCornerShape(4.dp),
                color = stampColor.copy(alpha = 0.14f),
                border = BorderStroke(1.8.dp, stampColor.copy(alpha = 0.88f)),
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (dragX * widthPx * 0.78f).roundToInt(),
                            y = (dragY * heightPx * 0.78f).roundToInt()
                        )
                    }
                    .rotate(stamp.rotationDeg)
                    .pointerInput(stamp.id) {
                        detectDragGestures(
                            onDragEnd = { onMoveStamp(stamp.id, dragX, dragY) }
                        ) { change, dragAmount ->
                            change.consume()
                            dragX = (dragX + dragAmount.x / (widthPx * 0.78f)).coerceIn(0.02f, 0.96f)
                            dragY = (dragY + dragAmount.y / (heightPx * 0.78f)).coerceIn(0.05f, 0.94f)
                        }
                    }
                    .clickable { onOpenStampEditor() }
                    .testTag("workshop_stamp_${stamp.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = stampColor, modifier = Modifier.size(12.dp))
                    Text(
                        text = stamp.text.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = stampColor,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
        }
    }
}

@Composable
fun WorkshopStampEditorDialog(
    stamps: List<WorkshopStampItem>,
    stampsEnabled: Boolean,
    onToggleStampsEnabled: (Boolean) -> Unit,
    onAddStamp: (WorkshopStampItem) -> Unit,
    onRemoveStamp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var textInput by remember { mutableStateOf("") }
    val presets = listOf("СРОЧНО", "В РАБОТЕ", "2026", "ЛУЧШЕЕ", "АТЕЛЬЕ")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = atelier.surface,
        title = { Text("Штампы мастерской", color = atelier.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Перетаскивайте штампы прямо по рабочему столу. Они сохраняются в DataStore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.75f)
                )
                FilterChip(
                    selected = stampsEnabled,
                    onClick = { onToggleStampsEnabled(!stampsEnabled) },
                    label = { Text(if (stampsEnabled) "Штампы показаны на столе" else "Показать штампы на столе") }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { label ->
                        OutlinedButton(
                            onClick = {
                                onAddStamp(
                                    WorkshopStampItem(
                                        id = "stamp_${UUID.randomUUID().toString().take(6)}",
                                        text = label,
                                        xFraction = 0.55f,
                                        yFraction = 0.25f,
                                        rotationDeg = if (stamps.size % 2 == 0) -6f else 5f
                                    )
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("+ $label", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { textInput = it.take(18) },
                        label = { Text("Свой штамп") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val clean = textInput.trim()
                            if (clean.isNotEmpty()) {
                                onAddStamp(
                                    WorkshopStampItem(
                                        id = "stamp_${UUID.randomUUID().toString().take(6)}",
                                        text = clean,
                                        xFraction = 0.35f,
                                        yFraction = 0.42f,
                                        rotationDeg = -5f
                                    )
                                )
                                textInput = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить")
                    }
                }
                if (stamps.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        stamps.forEach { s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("✦ ${s.text}", style = MaterialTheme.typography.labelMedium, color = atelier.ink)
                                IconButton(onClick = { onRemoveStamp(s.id) }, modifier = Modifier.size(28.dp)) {
                                    Icon(Icons.Default.Delete, contentDescription = "Удалить штамп", tint = atelier.secondaryAccent, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Готово") }
        }
    )
}

/**
 * 9. Folder Long-Press Peek Preview Dialog
 */
@Composable
fun FolderPeekDialog(
    folder: LauncherFolder,
    installedApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    isVaultLocked: Boolean,
    onLaunchApp: (String) -> Unit,
    onOpenFullFolder: () -> Unit,
    onCustomizeTile: () -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val folderColor = parseHexColor(folder.colorHex, atelier.accent)
    val peekApps = remember(folder.packageNames, installedApps) {
        installedApps.filter { it.packageName in folder.appPackageNames() }.take(4)
    }
    val shape = resolveComposeIconShape(iconShape)

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(22.dp),
            accentColor = folderColor,
            highlighted = true,
            modifier = Modifier.fillMaxWidth().testTag("folder_peek_dialog"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (isVaultLocked) Icons.Default.Lock else Icons.Default.Folder,
                            contentDescription = null,
                            tint = folderColor
                        )
                        Column {
                            Text(folder.name, style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                            Text("Быстрый предпросмотр (Peek)", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = atelier.ink)
                    }
                }

                if (isVaultLocked) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = atelier.primary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, atelier.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = atelier.primary)
                            Text(
                                "Содержимое скрыто защитой Сейфа. Откройте папку с ПИН-кодом или биометрией.",
                                style = MaterialTheme.typography.bodySmall,
                                color = atelier.ink
                            )
                        }
                    }
                } else if (peekApps.isEmpty()) {
                    Text(
                        "В этой папке пока нет приложений (${folder.childFolderIds().size} влож. папок).",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.72f)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        peekApps.forEach { app ->
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(80, 80)?.asImageBitmap() }.getOrNull()
                            }
                            Surface(
                                onClick = {
                                    onDismiss()
                                    onLaunchApp(app.packageName)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = atelier.background,
                                border = BorderStroke(1.dp, atelier.hairline),
                                modifier = Modifier.weight(1f).testTag("peek_app_${app.packageName}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier.size(38.dp).clip(shape).background(folderColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (bmp != null) {
                                            Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(30.dp).clip(shape))
                                        } else {
                                            Text(app.label.take(2).uppercase(), color = atelier.ink, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(app.label, style = MaterialTheme.typography.labelSmall, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onCustomizeTile()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Плитка", maxLines = 1)
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenFullFolder()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isVaultLocked) "Разблокировать" else "Открыть всё", maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * 10. One-Handed Reachability Handle Bar
 */
@Composable
fun ReachabilityHandleBar(
    onReturnNormal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    Surface(
        onClick = onReturnNormal,
        shape = RoundedCornerShape(16.dp),
        color = atelier.primary.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("reachability_handle_bar")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SwipeDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Column {
                    Text("Режим одной руки (Reachability)", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Верхние плитки сдвинуты вниз для удобного хвата", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Вернуть", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Вернуть экран", tint = Color.White)
            }
        }
    }
}

/**
 * 11. Quick-Access Left Rail Editor Dialog
 */
@Composable
fun RailQuickEditorDialog(
    installedApps: List<InstalledApp>,
    pinnedPackages: List<String>,
    recentPackages: List<String>,
    launchCounts: Map<String, Int>,
    iconShape: IconShapeOption,
    onTogglePinApp: (String) -> Unit,
    onMovePinApp: (String, Int) -> Unit,
    onClearPinned: () -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    var query by remember { mutableStateOf("") }
    val appsByPkg = remember(installedApps) { installedApps.associateBy { it.packageName } }
    val pinnedApps = remember(pinnedPackages, appsByPkg) {
        pinnedPackages.mapNotNull { appsByPkg[it] }
    }
    val pinnedSet = remember(pinnedPackages) { pinnedPackages.toSet() }

    val frequentApps = remember(installedApps, recentPackages, launchCounts, pinnedSet, query) {
        val recentOrder = recentPackages.withIndex().associate { it.value to it.index }
        (launchCounts.keys + recentPackages)
            .distinct()
            .mapNotNull { appsByPkg[it] }
            .filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
            .sortedWith(
                compareByDescending<InstalledApp> { launchCounts[it.packageName] ?: 0 }
                    .thenBy { recentOrder[it.packageName] ?: Int.MAX_VALUE }
            )
            .take(10)
    }

    val filteredAllApps = remember(installedApps, query) {
        installedApps
            .filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
            .sortedBy { it.label.lowercase() }
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(24.dp),
            accentColor = atelier.accent,
            highlighted = true,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .testTag("rail_quick_editor_dialog"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Левая панель быстрого доступа",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink
                        )
                        Text(
                            text = "Частые появляются сами · можно закрепить свои",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = atelier.ink)
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Поиск приложения для добавления...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rail_editor_search")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (pinnedApps.isNotEmpty() && query.isBlank()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ЗАКРЕПЛЕНО (${pinnedApps.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = atelier.accent
                                )
                                TextButton(onClick = onClearPinned) {
                                    Text("Сбросить")
                                }
                            }
                        }
                        items(pinnedApps, key = { "pinned_${it.packageName}" }) { app ->
                            val bmp = remember(app.packageName) {
                                runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = atelier.accent.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.size(30.dp).clip(shape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (bmp != null) {
                                            Image(bmp, contentDescription = app.label, modifier = Modifier.fillMaxSize())
                                        } else {
                                            Icon(Icons.Default.Apps, contentDescription = app.label, tint = atelier.ink)
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = atelier.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(
                                        onClick = { onMovePinApp(app.packageName, -1) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Вверх", tint = atelier.ink)
                                    }
                                    IconButton(
                                        onClick = { onMovePinApp(app.packageName, 1) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Вниз", tint = atelier.ink)
                                    }
                                    IconButton(
                                        onClick = { onTogglePinApp(app.packageName) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Убрать", tint = atelier.secondaryAccent)
                                    }
                                }
                            }
                        }
                    }

                    if (frequentApps.isNotEmpty()) {
                        item {
                            Text(
                                text = "ЧАСТЫЕ И НЕДАВНИЕ (АВТО)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = atelier.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                        items(frequentApps, key = { "freq_${it.packageName}" }) { app ->
                            val isPinned = app.packageName in pinnedSet
                            val count = launchCounts[app.packageName] ?: 0
                            RailEditorAppRow(
                                app = app,
                                iconShape = shape,
                                isPinned = isPinned,
                                badge = if (count > 0) "×$count" else "Недавно",
                                onToggle = { onTogglePinApp(app.packageName) }
                            )
                        }
                    }

                    item {
                        Text(
                            text = "ВСЕ ПРИЛОЖЕНИЯ (${filteredAllApps.size})",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink.copy(alpha = 0.65f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(filteredAllApps, key = { "all_${it.packageName}" }) { app ->
                        val isPinned = app.packageName in pinnedSet
                        RailEditorAppRow(
                            app = app,
                            iconShape = shape,
                            isPinned = isPinned,
                            badge = null,
                            onToggle = { onTogglePinApp(app.packageName) }
                        )
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Готово")
                }
            }
        }
    }
}

@Composable
private fun RailEditorAppRow(
    app: InstalledApp,
    iconShape: androidx.compose.ui.graphics.Shape,
    isPinned: Boolean,
    badge: String?,
    onToggle: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val bmp = remember(app.packageName) {
        runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
    }
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (isPinned) atelier.accent.copy(alpha = 0.1f) else atelier.surface.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (isPinned) atelier.accent else atelier.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rail_editor_row_${app.packageName}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(30.dp).clip(iconShape),
                contentAlignment = Alignment.Center
            ) {
                if (bmp != null) {
                    Image(bmp, contentDescription = app.label, modifier = Modifier.fillMaxSize())
                } else {
                    Icon(Icons.Default.Apps, contentDescription = app.label, tint = atelier.ink)
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodySmall,
                color = atelier.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (!badge.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = atelier.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                imageVector = if (isPinned) Icons.Default.Check else Icons.Default.Add,
                contentDescription = if (isPinned) "Закреплено" else "Добавить в колонку",
                tint = if (isPinned) atelier.accent else atelier.ink.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
