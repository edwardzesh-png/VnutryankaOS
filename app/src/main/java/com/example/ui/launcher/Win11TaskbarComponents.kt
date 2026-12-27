package com.example.ui.launcher

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.local.LocalCachedSettings
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherProfile
import com.example.data.model.TaskbarAlignment
import com.example.data.model.parseHexColor
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAcrylicTuning
import com.example.ui.theme.LocalAtelierColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Windows 11 4-pane Fluent Start emblem drawn crisply without extra asset overhead.
 */
@Composable
fun Win11StartEmblem(
    accentColor: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    val lightPane = lerp(accentColor, Color.White, 0.25f)
    Canvas(modifier = modifier) {
        val gap = size.width * 0.11f
        val cellW = (size.width - gap) / 2f
        val cellH = (size.height - gap) / 2f
        val corner = CornerRadius(cellW * 0.22f, cellW * 0.22f)
        drawRoundRect(color = lightPane, topLeft = Offset.Zero, size = Size(cellW, cellH), cornerRadius = corner)
        drawRoundRect(color = accentColor, topLeft = Offset(cellW + gap, 0f), size = Size(cellW, cellH), cornerRadius = corner)
        drawRoundRect(color = accentColor, topLeft = Offset(0f, cellH + gap), size = Size(cellW, cellH), cornerRadius = corner)
        drawRoundRect(color = lightPane.copy(alpha = 0.9f), topLeft = Offset(cellW + gap, cellH + gap), size = Size(cellW, cellH), cornerRadius = corner)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11AcrylicTaskbar(
    metro: LocalCachedSettings,
    pinnedApps: List<InstalledApp>,
    startMenuOpen: Boolean,
    accentColor: Color,
    onStartClick: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenSettings: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenQuickSettings: () -> Unit,
    onOpenCustomizer: () -> Unit,
    modifier: Modifier = Modifier,
    applyNavigationBarPadding: Boolean = true
) {
    val atelier = LocalAtelierColors.current
    val tuning = LocalAcrylicTuning.current
    val haptic = LocalHapticFeedback.current
    val alignment = TaskbarAlignment.fromRaw(metro.taskbarAlignment)
    val opacity = metro.taskbarOpacity.coerceIn(0.20f, 0.95f)
    val isAcrylic = metro.taskbarAcrylicEnabled
    val isCompact = metro.taskbarCompact
    val showLabels = metro.taskbarShowLabels && !isCompact
    val lightBoost = (tuning.ambientLightIntensity / 1.0f).coerceIn(0.3f, 1.4f)

    val baseBg = remember(metro.taskbarColorHex, atelier.isDark, atelier.surface) {
        if (metro.taskbarColorHex.isNotBlank()) {
            parseHexColor(metro.taskbarColorHex, if (atelier.isDark) Color(0xFF141A26) else Color(0xFFEAF0F8))
        } else {
            if (atelier.isDark) Color(0xFF131924) else Color(0xFFEEF3FA)
        }
    }
    val effectiveAlpha = if (isAcrylic) opacity else opacity.coerceAtLeast(0.88f)
    val isDarkBar = baseBg.luminance() < 0.48f
    val inkColor = if (isDarkBar) Color(0xFFF3F6FA) else Color(0xFF18202C)
    val topSpecular = if (isDarkBar) {
        Color.White.copy(alpha = ((if (isAcrylic) 0.34f else 0.14f) * lightBoost).coerceIn(0.08f, 0.58f))
    } else {
        Color.White.copy(alpha = ((if (isAcrylic) 0.88f else 0.45f) * lightBoost).coerceIn(0.25f, 0.98f))
    }

    val barBrush = remember(baseBg, effectiveAlpha, isAcrylic, isDarkBar, lightBoost) {
        if (isAcrylic) {
            Brush.verticalGradient(
                listOf(
                    baseBg.copy(alpha = (effectiveAlpha * 0.82f).coerceIn(0.18f, 0.95f)),
                    baseBg.copy(alpha = effectiveAlpha)
                )
            )
        } else {
            Brush.verticalGradient(
                listOf(baseBg.copy(alpha = effectiveAlpha), baseBg.copy(alpha = effectiveAlpha))
            )
        }
    }

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }
    val timeStr = remember(nowMillis) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis)) }
    val dateStr = remember(nowMillis) { SimpleDateFormat("dd.MM", Locale.getDefault()).format(Date(nowMillis)) }

    val barHeight = if (isCompact) 54.dp else if (showLabels) 66.dp else 60.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyNavigationBarPadding) Modifier.navigationBarsPadding() else Modifier)
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .height(barHeight)
            .clip(RoundedCornerShape(18.dp))
            .background(barBrush)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(listOf(topSpecular, inkColor.copy(alpha = 0.08f))),
                shape = RoundedCornerShape(18.dp)
            )
            .combinedClickable(
                onClick = {},
                onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onOpenCustomizer()
                }
            )
            .testTag("win11_acrylic_taskbar")
    ) {
        val responsiveMaxPinned = when {
            maxWidth >= 560.dp -> 4
            maxWidth >= 380.dp && !isCompact && !showLabels -> 3
            else -> 2
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val horizontalArrangement = if (alignment == TaskbarAlignment.CENTER) {
                Arrangement.spacedBy(2.dp, Alignment.CenterHorizontally)
            } else {
                Arrangement.spacedBy(2.dp, Alignment.Start)
            }

            if (alignment == TaskbarAlignment.CENTER) {
                // Balanced left spacer button to customize taskbar cleanly
                IconButton(
                    onClick = onOpenCustomizer,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("win11_taskbar_customize_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Настроить панель задач",
                        tint = inkColor.copy(alpha = 0.80f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = horizontalArrangement
            ) {
                TaskbarActionItem(
                    label = "Пуск",
                    showLabel = showLabels,
                    selected = startMenuOpen,
                    accentColor = accentColor,
                    inkColor = inkColor,
                    onClick = onStartClick,
                    contentDescription = "Меню Пуск",
                    testTag = "win11_start_button"
                ) {
                    Win11StartEmblem(accentColor = accentColor, modifier = Modifier.size(22.dp))
                }

                if (!metro.hideTaskbarIcons) {
                    TaskbarActionItem(
                        label = "Поиск",
                        showLabel = showLabels,
                        selected = false,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        onClick = onOpenSearch,
                        contentDescription = "Поиск приложений",
                        testTag = "win11_taskbar_search"
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = inkColor, modifier = Modifier.size(20.dp))
                    }

                    TaskbarActionItem(
                        label = "Хаб",
                        showLabel = showLabels,
                        selected = false,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        onClick = onOpenHub,
                        contentDescription = "Студия Внутрянки",
                        testTag = "win11_taskbar_hub"
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = inkColor, modifier = Modifier.size(20.dp))
                    }

                    pinnedApps.take(responsiveMaxPinned).forEach { app ->
                        val bmp = remember(app.packageName) {
                            runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                        }
                        TaskbarActionItem(
                            label = app.label,
                            showLabel = showLabels,
                            selected = false,
                            accentColor = accentColor,
                            inkColor = inkColor,
                            onClick = { onLaunchApp(app.packageName) },
                            contentDescription = app.label,
                            testTag = "win11_taskbar_app_${app.packageName}"
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp).clip(RoundedCornerShape(6.dp))
                                )
                            } else {
                                Icon(Icons.Default.Apps, contentDescription = null, tint = inkColor, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    if (alignment == TaskbarAlignment.LEFT) {
                        TaskbarActionItem(
                            label = "Вид",
                            showLabel = showLabels,
                            selected = false,
                            accentColor = accentColor,
                            inkColor = inkColor,
                            onClick = onOpenCustomizer,
                            contentDescription = "Настроить панель задач",
                            testTag = "win11_taskbar_customize_btn"
                        ) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = inkColor.copy(alpha = 0.85f), modifier = Modifier.size(19.dp))
                        }
                    }
                } else if (alignment == TaskbarAlignment.LEFT) {
                    TaskbarActionItem(
                        label = "Вид",
                        showLabel = showLabels,
                        selected = false,
                        accentColor = accentColor,
                        inkColor = inkColor,
                        onClick = onOpenCustomizer,
                        contentDescription = "Настроить панель задач",
                        testTag = "win11_taskbar_customize_btn"
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = null, tint = inkColor.copy(alpha = 0.85f), modifier = Modifier.size(19.dp))
                    }
                }
            }

            // System Tray: Clock / Date / Quick Settings
            Surface(
                onClick = onOpenQuickSettings,
                shape = RoundedCornerShape(12.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .widthIn(min = 48.dp)
                    .testTag("win11_taskbar_clock")
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.labelMedium,
                        color = inkColor,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.labelSmall,
                        color = inkColor.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskbarActionItem(
    label: String,
    showLabel: Boolean,
    selected: Boolean,
    accentColor: Color,
    inkColor: Color,
    onClick: () -> Unit,
    contentDescription: String,
    testTag: String,
    iconContent: @Composable () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor.copy(alpha = 0.22f) else Color.Transparent,
        modifier = Modifier
            .widthIn(min = 48.dp)
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            iconContent()
            if (showLabel) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = inkColor.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 52.dp),
                    textAlign = TextAlign.Center
                )
            } else if (selected) {
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun Win11StartMenuOverlay(
    profile: LauncherProfile,
    installedApps: List<InstalledApp>,
    recentPackages: List<String>,
    accentColor: Color,
    onDismiss: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTaskbarCustomizer: () -> Unit,
    onOpenLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    var query by remember { mutableStateOf("") }
    var showAllApps by remember { mutableStateOf(false) }

    val pinnedOrAll = remember(installedApps, query, showAllApps) {
        val clean = query.trim()
        if (clean.isNotEmpty()) {
            installedApps.filter { it.label.contains(clean, ignoreCase = true) }
        } else if (showAllApps) {
            installedApps
        } else {
            installedApps.take(12)
        }
    }
    val recentApps = remember(recentPackages, installedApps) {
        recentPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }.take(4)
    }

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(24.dp),
        isDark = atelier.isDark,
        accentColor = accentColor,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp)
            .height(448.dp)
            .padding(horizontal = 10.dp)
            .testTag("win11_start_menu"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Поиск приложений") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        IconButton(
                            onClick = onOpenVoice,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Голосовой ввод", tint = accentColor)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.weight(1f).testTag("win11_start_search")
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp).testTag("win11_start_close")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть меню Пуск", tint = atelier.ink)
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showAllApps || query.isNotBlank()) "Все приложения" else "Закреплено",
                    style = MaterialTheme.typography.titleSmall,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold
                )
                LiquidGlassChip(
                    label = if (showAllApps) "Назад" else "Все",
                    selected = showAllApps,
                    onClick = { showAllApps = !showAllApps },
                    isDark = atelier.isDark,
                    accentColor = accentColor,
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(pinnedOrAll, key = { "win11_sm_${it.packageName}" }) { app ->
                    val bmp = remember(app.packageName) {
                        runCatching { app.icon?.toBitmap(72, 72)?.asImageBitmap() }.getOrNull()
                    }
                    Surface(
                        onClick = {
                            onDismiss()
                            onLaunchApp(app.packageName)
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Transparent,
                        modifier = Modifier.heightIn(min = 68.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = app.label,
                                    modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp))
                                )
                            } else {
                                Icon(Icons.Default.Apps, contentDescription = app.label, tint = accentColor, modifier = Modifier.size(30.dp))
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            if (query.isBlank() && recentApps.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Рекомендуем",
                    style = MaterialTheme.typography.labelMedium,
                    color = atelier.ink.copy(alpha = 0.72f),
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentApps, key = { "win11_rec_${it.packageName}" }) { app ->
                        LiquidGlassChip(
                            label = app.label,
                            selected = false,
                            onClick = {
                                onDismiss()
                                onLaunchApp(app.packageName)
                            },
                            isDark = atelier.isDark,
                            accentColor = accentColor
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            HorizontalDivider(color = atelier.hairline)
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    color = atelier.ink,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = {
                            onDismiss()
                            onOpenTaskbarCustomizer()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Настроить панель задач", tint = accentColor)
                    }
                    IconButton(
                        onClick = {
                            onDismiss()
                            onOpenSettings()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Параметры", tint = atelier.ink)
                    }
                    IconButton(
                        onClick = {
                            onDismiss()
                            onOpenLockScreen()
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = "Блокировка", tint = atelier.ink)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Win11TaskbarCustomizerSheet(
    metro: LocalCachedSettings,
    installedApps: List<InstalledApp> = emptyList(),
    accentColor: Color,
    onDismiss: () -> Unit,
    onSetTaskbarColorHex: (String) -> Unit,
    onSetHideTaskbarIcons: (Boolean) -> Unit,
    onSetEnableStartMenu: (Boolean) -> Unit,
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit,
    onSetTaskbarAcrylicEnabled: (Boolean) -> Unit,
    onSetTaskbarOpacity: (Float) -> Unit,
    onSetTaskbarCompact: (Boolean) -> Unit,
    onSetTaskbarShowLabels: (Boolean) -> Unit,
    onTogglePinnedRailApp: (String) -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var localOpacity by remember(metro.taskbarOpacity) { mutableFloatStateOf(metro.taskbarOpacity.coerceIn(0.20f, 0.95f)) }
    val activeAlignment = TaskbarAlignment.fromRaw(metro.taskbarAlignment)
    val previewMetro = remember(metro, localOpacity) { metro.copy(taskbarOpacity = localOpacity) }
    val pinnedSet = remember(metro.pinnedRailPackages) { metro.pinnedRailPackages.toSet() }
    val previewApps = remember(installedApps, metro.pinnedRailPackages, metro.recentAppPackages) {
        val preferred = (metro.pinnedRailPackages + metro.recentAppPackages).distinct()
        val mapped = preferred.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }
        (mapped + installedApps).distinctBy { it.packageName }.take(4)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = atelier.surface.copy(alpha = 0.96f),
        contentColor = atelier.ink
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Акриловая панель задач",
                        style = MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Выравнивание, прозрачность, матовость и закреплённые приложения",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Закрыть")
                }
            }

            // Live miniature preview over subtle accent gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                accentColor.copy(alpha = if (atelier.isDark) 0.42f else 0.28f),
                                LiquidGlassDefaults.Win11Cyan.copy(alpha = if (atelier.isDark) 0.28f else 0.22f)
                            )
                        )
                    )
                    .padding(vertical = 8.dp)
                    .testTag("taskbar_live_preview")
            ) {
                Win11AcrylicTaskbar(
                    metro = previewMetro,
                    pinnedApps = previewApps,
                    startMenuOpen = false,
                    accentColor = accentColor,
                    onStartClick = {},
                    onOpenSearch = {},
                    onOpenHub = {},
                    onOpenSettings = {},
                    onLaunchApp = {},
                    onOpenQuickSettings = {},
                    onOpenCustomizer = {},
                    applyNavigationBarPadding = false
                )
            }

            if (installedApps.isNotEmpty()) {
                Text("Закрепить на панели задач", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(installedApps.take(16), key = { "pin_tb_${it.packageName}" }) { app ->
                        val isPinned = app.packageName in pinnedSet
                        LiquidGlassChip(
                            label = if (isPinned) "✓ ${app.label}" else app.label,
                            selected = isPinned,
                            onClick = { onTogglePinnedRailApp(app.packageName) },
                            isDark = atelier.isDark,
                            accentColor = accentColor,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("taskbar_pin_${app.packageName}")
                        )
                    }
                }
            }

            Text("Выравнивание значков", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TaskbarAlignment.entries.forEach { align ->
                    LiquidGlassChip(
                        label = align.label,
                        selected = activeAlignment == align,
                        onClick = { onSetTaskbarAlignment(align) },
                        isDark = atelier.isDark,
                        accentColor = accentColor,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("taskbar_align_${align.name.lowercase()}")
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Плотность (непрозрачность)", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    Text(
                        "${(localOpacity * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = accentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = localOpacity,
                    onValueChange = { localOpacity = it },
                    onValueChangeFinished = { onSetTaskbarOpacity(localOpacity) },
                    valueRange = 0.20f..0.95f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("taskbar_opacity_slider")
                )
            }

            Text("Оттенок панели", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                item {
                    LiquidGlassChip(
                        label = "Авто",
                        selected = metro.taskbarColorHex.isBlank(),
                        onClick = { onSetTaskbarColorHex("") },
                        isDark = atelier.isDark,
                        accentColor = accentColor,
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                items(listOf("#141922", "#1E3A5F", "#0078D4", "#2B3440", "#A6262E", "#E8EFF8")) { hex ->
                    val swatchColor = parseHexColor(hex, LiquidGlassDefaults.Win11Blue)
                    val selected = metro.taskbarColorHex.equals(hex, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSetTaskbarColorHex(hex) },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(swatchColor)
                                .border(if (selected) 2.5.dp else 1.dp, if (selected) accentColor else atelier.hairline, CircleShape)
                        )
                    }
                }
            }

            TaskbarToggleRow(
                icon = Icons.Default.AutoAwesome,
                title = "Акриловое матовое стекло",
                subtitle = "Верхний световой блик и полупрозрачный градиент",
                checked = metro.taskbarAcrylicEnabled,
                onCheckedChange = onSetTaskbarAcrylicEnabled,
                testTag = "taskbar_toggle_acrylic"
            )
            TaskbarToggleRow(
                icon = Icons.Default.Apps,
                title = "Компактная высота",
                subtitle = "Уменьшает высоту панели задач до 54 dp",
                checked = metro.taskbarCompact,
                onCheckedChange = onSetTaskbarCompact,
                testTag = "taskbar_toggle_compact"
            )
            TaskbarToggleRow(
                icon = Icons.Default.Tune,
                title = "Подписи значков",
                subtitle = "Показывать короткие подписи (в обычной высоте)",
                checked = metro.taskbarShowLabels,
                onCheckedChange = onSetTaskbarShowLabels,
                testTag = "taskbar_toggle_labels"
            )
            TaskbarToggleRow(
                icon = Icons.Default.Settings,
                title = "Меню «Пуск»",
                subtitle = "Открывать акриловое меню по кнопке Win11",
                checked = metro.enableStartMenu,
                onCheckedChange = onSetEnableStartMenu,
                testTag = "taskbar_toggle_start_menu"
            )
            TaskbarToggleRow(
                icon = Icons.Default.Close,
                title = "Скрыть значки",
                subtitle = "Оставить только Пуск, настройку и часы",
                checked = metro.hideTaskbarIcons,
                onCheckedChange = onSetHideTaskbarIcons,
                testTag = "taskbar_toggle_hide_icons"
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TaskbarToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val atelier = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = atelier.background.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, atelier.hairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.68f))
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
