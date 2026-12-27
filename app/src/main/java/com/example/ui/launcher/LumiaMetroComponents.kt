package com.example.ui.launcher

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.draw.shadow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCachedSettings
import com.example.data.model.AppCategory
import com.example.data.model.AppIconOverride
import com.example.data.model.CustomWidget
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.SavedPalettePreset
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.service.VnutryankaNotificationListener
import com.example.system.MediaSessionBridge
import com.example.system.SystemIntegrationHelper
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import kotlinx.coroutines.delay
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface MetroTilePayload {
    data class FolderPayload(val folder: LauncherFolder) : MetroTilePayload
    data class WidgetPayload(val widget: CustomWidget) : MetroTilePayload
    data class AppPayload(val app: InstalledApp) : MetroTilePayload
    data object CreateFolderPayload : MetroTilePayload
}

data class MetroTileEntry(
    val key: String,
    val title: String,
    val size: MetroTileSize,
    val accentOverride: Color? = null,
    val payload: MetroTilePayload
)

private val LUMIA_UNIT_HEIGHT = 82.dp
private val LUMIA_TILE_GAP = 6.dp

@Composable
fun LumiaStartMosaicPage(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean = false,
    iconShape: IconShapeOption,
    installedApps: List<InstalledApp>,
    folders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    stickers: List<String>,
    hasActivePulse: Boolean = false,
    monetTintHex: String = "",
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (LauncherFolder) -> Unit,
    onPeekFolder: (LauncherFolder) -> Unit = {},
    onCreateFolder: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenThemeEditor: () -> Unit = onOpenThemes,
    onOpenPhotoEditor: () -> Unit,
    onOpenLockScreens: () -> Unit,
    onOpenCloud: () -> Unit,
    onOpenWidgetsStudio: () -> Unit = onOpenHub,
    onAddQuickWidget: () -> Unit = onOpenHub,
    onEditWidget: (CustomWidget) -> Unit = { onOpenHub() },
    onRemoveBoundAppWidget: (Int) -> Unit = {},
    onApplySavedPalette: (SavedPalettePreset) -> Unit = {},
    onSavePalettePreset: () -> Unit = {},
    onSwitchToGoogleSignIn: () -> Unit = {},
    onNotify: (String) -> Unit = {},
    onFeedbackTap: () -> Unit = {},
    parallaxOffset: Offset = Offset.Zero,
    onOpenTileCustomizer: (tileKey: String, tileTitle: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val tileStyle = MetroTileStyle.fromRaw(metro.tileStyle)
    val iconTintMode = IconTintMode.fromRaw(metro.iconTintMode)
    val cornerRadius = metro.tileCornerDp.dp
    val mediaState by MediaSessionBridge.mediaState.collectAsStateWithLifecycle()
    val commEvents by VnutryankaNotificationListener.commEvents.collectAsStateWithLifecycle()
    val hasLivePulse = hasActivePulse || commEvents.isNotEmpty() || mediaState.hasSession
    val pulseAlpha = rememberActivePulseAlpha(hasLivePulse, profile.gpuSaverMode)
    val monetTintColor = remember(metro.monetTintEnabled, monetTintHex) {
        if (metro.monetTintEnabled && monetTintHex.isNotBlank()) parseHexColor(monetTintHex, atelier.accent) else null
    }

    var liveTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(profile.gpuSaverMode, metro.liveTileFlipEnabled) {
        if (!profile.gpuSaverMode && metro.liveTileFlipEnabled) {
            while (true) {
                delay(6500L)
                liveTick = (liveTick + 1) % 4
            }
        }
    }

    val nestedFolderIds = remember(folders) {
        folders.flatMap { it.childFolderIds() }.toSet()
    }
    val rootFolders = remember(folders, nestedFolderIds) {
        folders.filter { it.id !in nestedFolderIds }
    }
    val appsByPkg = remember(installedApps) {
        installedApps.associateBy { it.packageName }
    }

    val dynamicEntries = remember(rootFolders, customWidgets, installedApps, metro.tileSizes, profile.minimalMode) {
        buildList {
            rootFolders.forEach { folder ->
                val key = "folder_${folder.id}"
                add(
                    MetroTileEntry(
                        key = key,
                        title = folder.name,
                        size = metro.tileSizes[key] ?: MetroTileSize.MEDIUM,
                        accentOverride = parseHexColor(folder.colorHex, atelier.accent),
                        payload = MetroTilePayload.FolderPayload(folder)
                    )
                )
            }
            customWidgets.forEach { widget ->
                val key = "widget_${widget.id}"
                add(
                    MetroTileEntry(
                        key = key,
                        title = widget.title,
                        size = metro.tileSizes[key] ?: MetroTileSize.WIDE,
                        accentOverride = parseHexColor(widget.accentHex, atelier.accent),
                        payload = MetroTilePayload.WidgetPayload(widget)
                    )
                )
            }
            installedApps.take(18).forEachIndexed { idx, app ->
                val key = "app_${app.packageName}"
                val defaultSize = when {
                    idx == 0 || idx == 5 -> MetroTileSize.MEDIUM
                    idx % 4 == 1 -> MetroTileSize.WIDE_STRIP
                    else -> MetroTileSize.SMALL
                }
                add(
                    MetroTileEntry(
                        key = key,
                        title = app.label,
                        size = metro.tileSizes[key] ?: defaultSize,
                        payload = MetroTilePayload.AppPayload(app)
                    )
                )
            }
            if (!profile.minimalMode) {
                add(
                    MetroTileEntry(
                        key = "create_folder",
                        title = "новая папка",
                        size = MetroTileSize.SMALL,
                        payload = MetroTilePayload.CreateFolderPayload
                    )
                )
            }
        }
    }

    val packedRows = remember(dynamicEntries) { packMetroRows(dynamicEntries) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
            .testTag("lumia_tile_mosaic"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 14.dp),
        verticalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
    ) {
        // Row 1: Wide 4x2 Live 3D Flip Hero Clock + Workshop Feed Tile
        item {
            LumiaHeroClockLiveTile(
                profile = profile,
                flipEnabled = metro.liveTileFlipEnabled,
                tileStyle = tileStyle,
                cornerRadius = cornerRadius,
                stickers = stickers,
                liveTick = liveTick,
                parallaxOffset = parallaxOffset,
                pulseAlpha = pulseAlpha,
                letterpressEnabled = metro.letterpressEnabled,
                monetTintColor = monetTintColor,
                onClick = { onFeedbackTap(); onOpenLockScreens() },
                onLongClick = { onFeedbackTap(); onOpenTileCustomizer("hero_clock", "Часы и статус") }
            )
        }

        if (!profile.minimalMode) {
            item {
                val pulseModifier = if (pulseAlpha > 0f) {
                    Modifier.border(
                        width = 1.6.dp,
                        color = atelier.accent.copy(alpha = pulseAlpha),
                        shape = RoundedCornerShape(metro.tileCornerDp.dp)
                    )
                } else Modifier
                Box(modifier = pulseModifier) {
                    LiveMediaLumiaTile(
                        media = mediaState,
                        cornerDp = metro.tileCornerDp,
                        gpuSaverMode = profile.gpuSaverMode,
                        onOpenNotificationSettings = { SystemIntegrationHelper.openNotificationListenerSettings(context) },
                        onNotify = onNotify
                    )
                }
            }
            item {
                WorkshopWidgetSyncBar(
                    isLocalPreview = isLocalPreview,
                    widgetCount = customWidgets.size,
                    cornerDp = metro.tileCornerDp,
                    onAddQuickWidget = onAddQuickWidget,
                    onOpenWidgetsStudio = onOpenWidgetsStudio,
                    onSwitchToGoogleSignIn = onSwitchToGoogleSignIn
                )
            }
            item {
                PaletteOfTheDayCard(
                    presets = metro.savedPalettePresets,
                    cornerDp = metro.tileCornerDp,
                    monetBadgeText = if (metro.monetTintEnabled) "Monet" else null,
                    onApplyPreset = onApplySavedPalette,
                    onSaveCurrentAsPreset = onSavePalettePreset,
                    onOpenThemeEditor = onOpenThemeEditor
                )
            }
        }

        if (metro.boundAppWidgetIds.isNotEmpty()) {
            items(metro.boundAppWidgetIds, key = { "host_widget_$it" }) { widgetId ->
                EmbeddedSystemAppWidgetCard(
                    appWidgetId = widgetId,
                    cornerDp = metro.tileCornerDp,
                    onRemove = { onRemoveBoundAppWidget(widgetId) }
                )
            }
        }

        if (!profile.minimalMode) {
            item {
                ZuneMetroSectionHeader(
                    title = "мастерская и плитки",
                    subtitle = ThemeCatalog.byId(profile.activeThemeId).name,
                    accentColor = monetTintColor ?: atelier.accent
                )
            }
        }

        // Row 2: Iconic WP8 2x2 Hub Tile + 2x2 Cluster of four 1x1 Studio Tiles
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LUMIA_UNIT_HEIGHT * 2 + LUMIA_TILE_GAP),
                horizontalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
            ) {
                // Left 2x2 Tile: Customization Hub
                LumiaStudioActionTile(
                    title = "хаб студии",
                    subtitle = ThemeCatalog.byId(profile.activeThemeId).name,
                    badge = "СТУДИЯ",
                    icon = Icons.Default.AutoAwesome,
                    tileStyle = tileStyle,
                    cornerRadius = cornerRadius,
                    accent = atelier.accent,
                    iconShape = iconShape,
                    iconScale = metro.iconScale,
                    iconTintMode = iconTintMode,
                    isHeroAccent = true,
                    liveFlipText = if (!profile.gpuSaverMode && liveTick % 2 == 1) "Иконки · Сетки · Стили" else null,
                    onClick = onOpenHub,
                    onLongClick = { onOpenTileCustomizer("studio_hub", "Хаб студии") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("lumia_tile_hub")
                )

                // Right 2x2 quadrant split into four 1x1 Lumia tiles
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
                    ) {
                        LumiaCompactStudioTile(
                            title = "30 тем",
                            icon = Icons.Default.Palette,
                            tileStyle = tileStyle,
                            cornerRadius = cornerRadius,
                            accent = atelier.secondaryAccent,
                            iconShape = iconShape,
                            iconScale = metro.iconScale,
                            iconTintMode = iconTintMode,
                            onClick = onOpenThemes,
                            onLongClick = { onOpenTileCustomizer("studio_themes", "30 тем") },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("lumia_tile_themes")
                        )
                        LumiaCompactStudioTile(
                            title = "фоторед.",
                            icon = Icons.Default.PhotoFilter,
                            tileStyle = tileStyle,
                            cornerRadius = cornerRadius,
                            accent = atelier.accent,
                            iconShape = iconShape,
                            iconScale = metro.iconScale,
                            iconTintMode = iconTintMode,
                            onClick = onOpenPhotoEditor,
                            onLongClick = { onOpenTileCustomizer("studio_photo", "Фоторедактор") },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("lumia_tile_photo")
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
                    ) {
                        LumiaCompactStudioTile(
                            title = "блок-ка",
                            icon = Icons.Default.Lock,
                            tileStyle = tileStyle,
                            cornerRadius = cornerRadius,
                            accent = Color(0xFF3E4A59),
                            iconShape = iconShape,
                            iconScale = metro.iconScale,
                            iconTintMode = iconTintMode,
                            onClick = onOpenLockScreens,
                            onLongClick = { onOpenTileCustomizer("studio_lock", "Экран блокировки") },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("lumia_tile_lock")
                        )
                        LumiaCompactStudioTile(
                            title = "облако",
                            icon = Icons.Default.CloudSync,
                            tileStyle = tileStyle,
                            cornerRadius = cornerRadius,
                            accent = Color(0xFF3D5A52),
                            iconShape = iconShape,
                            iconScale = metro.iconScale,
                            iconTintMode = iconTintMode,
                            onClick = onOpenCloud,
                            onLongClick = { onOpenTileCustomizer("studio_cloud", "Облако и чат") },
                            modifier = Modifier.weight(1f).fillMaxHeight().testTag("lumia_tile_cloud")
                        )
                    }
                }
            }
        }

        if (!profile.minimalMode && packedRows.isNotEmpty()) {
            item {
                ZuneMetroSectionHeader(
                    title = "папки и приложения",
                    subtitle = "${rootFolders.size} папок · ${installedApps.size} прил.",
                    accentColor = monetTintColor ?: atelier.accent
                )
            }
        }

        // Dynamic Mosaic Rows (Folders, Custom Widgets, Installed Apps)
        items(packedRows) { rowEntries ->
            val maxRowSpan = rowEntries.maxOf { it.size.rows }
            val rowHeight = if (maxRowSpan >= 2) LUMIA_UNIT_HEIGHT * 2 + LUMIA_TILE_GAP else LUMIA_UNIT_HEIGHT
            var usedCols = 0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight),
                horizontalArrangement = Arrangement.spacedBy(LUMIA_TILE_GAP)
            ) {
                rowEntries.forEach { entry ->
                    usedCols += entry.size.cols
                    val weight = entry.size.cols.toFloat()
                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .fillMaxHeight()
                    ) {
                        when (val payload = entry.payload) {
                            is MetroTilePayload.FolderPayload -> LumiaFolderTile(
                                folder = payload.folder,
                                size = entry.size,
                                tileStyle = tileStyle,
                                cornerRadius = cornerRadius,
                                minimalMode = profile.minimalMode,
                                iconShape = iconShape,
                                iconScale = metro.iconScale,
                                iconTintMode = iconTintMode,
                                appsByPkg = appsByPkg,
                                iconOverrides = metro.iconOverrides,
                                isVaultLocked = payload.folder.id in metro.lockedFolderIds,
                                flipEnabled = metro.liveTileFlipEnabled && !profile.gpuSaverMode && liveTick % 2 == 1,
                                letterpressEnabled = metro.letterpressEnabled,
                                gpuSaverMode = profile.gpuSaverMode,
                                onClick = { onFeedbackTap(); onOpenFolder(payload.folder) },
                                onLongClick = { onFeedbackTap(); onPeekFolder(payload.folder) }
                            )
                            is MetroTilePayload.WidgetPayload -> LumiaWidgetTile(
                                widget = payload.widget,
                                tileStyle = tileStyle,
                                cornerRadius = cornerRadius,
                                minimalMode = profile.minimalMode,
                                flipEnabled = metro.liveTileFlipEnabled && !profile.gpuSaverMode,
                                liveTick = liveTick,
                                letterpressEnabled = metro.letterpressEnabled,
                                gpuSaverMode = profile.gpuSaverMode,
                                onClick = { onFeedbackTap(); onEditWidget(payload.widget) },
                                onLongClick = { onFeedbackTap(); onOpenTileCustomizer(entry.key, payload.widget.title) }
                            )
                            is MetroTilePayload.AppPayload -> LumiaAppTile(
                                app = payload.app,
                                size = entry.size,
                                tileStyle = tileStyle,
                                cornerRadius = cornerRadius,
                                minimalMode = profile.minimalMode,
                                iconShape = iconShape,
                                iconScale = metro.iconScale,
                                iconTintMode = iconTintMode,
                                backingStyle = IconBackingStyle.fromRaw(metro.iconBackingStyle),
                                borderDp = metro.iconBorderDp,
                                borderHex = metro.iconBorderHex,
                                paddingDp = metro.iconPaddingDp,
                                shadowEnabled = metro.iconShadowEnabled,
                                letterpressEnabled = metro.letterpressEnabled,
                                gpuSaverMode = profile.gpuSaverMode,
                                override = metro.iconOverrides[payload.app.packageName],
                                onClick = { onLaunchApp(payload.app.packageName) },
                                onLongClick = { onOpenTileCustomizer(entry.key, payload.app.label) }
                            )
                            MetroTilePayload.CreateFolderPayload -> LumiaCompactStudioTile(
                                title = "папка",
                                icon = Icons.Default.CreateNewFolder,
                                tileStyle = tileStyle,
                                cornerRadius = cornerRadius,
                                accent = atelier.accent,
                                iconShape = iconShape,
                                iconScale = metro.iconScale,
                                iconTintMode = iconTintMode,
                                onClick = onCreateFolder,
                                onLongClick = {},
                                modifier = Modifier.fillMaxSize().testTag("create_folder_tile")
                            )
                        }
                    }
                }
                if (usedCols < 4) {
                    Spacer(modifier = Modifier.weight((4 - usedCols).toFloat()))
                }
            }
        }
    }
}

private fun packMetroRows(entries: List<MetroTileEntry>): List<List<MetroTileEntry>> {
    val rows = mutableListOf<List<MetroTileEntry>>()
    var currentRow = mutableListOf<MetroTileEntry>()
    var currentCols = 0
    for (entry in entries) {
        if (currentCols + entry.size.cols > 4) {
            if (currentRow.isNotEmpty()) rows.add(currentRow)
            currentRow = mutableListOf(entry)
            currentCols = entry.size.cols
        } else {
            currentRow.add(entry)
            currentCols += entry.size.cols
        }
        if (currentCols == 4) {
            rows.add(currentRow)
            currentRow = mutableListOf()
            currentCols = 0
        }
    }
    if (currentRow.isNotEmpty()) rows.add(currentRow)
    return rows
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaHeroClockLiveTile(
    profile: LauncherProfile,
    flipEnabled: Boolean,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    stickers: List<String>,
    liveTick: Int,
    parallaxOffset: Offset,
    pulseAlpha: Float = 0f,
    letterpressEnabled: Boolean = true,
    monetTintColor: Color? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val timeText = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateText = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()) }
    val visual = resolveMetroTileVisual(tileStyle, atelier.accent, isPrimaryAccent = false, parallaxOffset = parallaxOffset)
    val effectiveBorder = when {
        pulseAlpha > 0f -> BorderStroke(1.8.dp, atelier.accent.copy(alpha = pulseAlpha))
        monetTintColor != null -> BorderStroke(1.2.dp, monetTintColor.copy(alpha = 0.55f))
        else -> visual.border
    }

    LiveFlipTileContainer(
        flipped = liveTick % 2 == 1,
        enabled = flipEnabled,
        gpuSaverMode = profile.gpuSaverMode,
        modifier = Modifier
            .fillMaxWidth()
            .height(LUMIA_UNIT_HEIGHT * 2 + LUMIA_TILE_GAP)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("hero_clock_widget"),
        frontContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = effectiveBorder,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(visual.brush)
                    .letterpressSurface(letterpressEnabled, profile.gpuSaverMode, cornerRadius, atelier.ink)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = timeText,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Light,
                            color = visual.foreground
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (pulseAlpha > 0f) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(atelier.accent.copy(alpha = pulseAlpha))
                                )
                            }
                            Text(
                                text = if (profile.gpuSaverMode) "ЭНЕРГО ЭКО" else "ЖИВАЯ 3D ПЛИТКА",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column {
                        Text(
                            text = dateText.lowercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = visual.foreground.copy(alpha = 0.85f)
                        )
                        if (!profile.minimalMode) {
                            Text(
                                text = "V.nutryanka.oS · ${ThemeCatalog.byId(profile.activeThemeId).name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = visual.foreground.copy(alpha = 0.65f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        backContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, atelier.primary),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(lumiaGradientBrush(atelier.primary))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "мастерская @vnutryanka",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = stickers.joinToString("  ·  ").ifBlank { "ЭКРАНЫ БЛОКИРОВКИ И ПЛИТКИ" },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 2
                    )
                    Text(
                        text = "нажмите для заставки блокировки · зажмите для размера",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaStudioActionTile(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    accent: Color,
    iconShape: IconShapeOption,
    iconScale: Float,
    iconTintMode: IconTintMode,
    isHeroAccent: Boolean,
    liveFlipText: String?,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = resolveMetroTileVisual(tileStyle, accent, isPrimaryAccent = isHeroAccent)
    val fg = visual.foreground
    val iconColor = resolveVectorIconTint(iconTintMode, fg, accent)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = visual.border,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(visual.brush)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size((42f * iconScale).coerceIn(32f, 54f).dp)
                        .clip(resolveComposeIconShape(iconShape))
                        .background(fg.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title.ifBlank { badge },
                        tint = iconColor,
                        modifier = Modifier.size((24f * iconScale).coerceIn(18f, 32f).dp)
                    )
                }
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.72f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (liveFlipText != null) {
                    Text(
                        text = liveFlipText,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (title.isNotBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (liveFlipText == null && subtitle.isNotBlank() && title.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.74f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaCompactStudioTile(
    title: String,
    icon: ImageVector,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    accent: Color,
    iconShape: IconShapeOption,
    iconScale: Float,
    iconTintMode: IconTintMode,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = resolveMetroTileVisual(tileStyle, accent, isPrimaryAccent = true)
    val fg = visual.foreground
    val iconColor = resolveVectorIconTint(iconTintMode, fg, accent)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = visual.border,
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(visual.brush)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size((32f * iconScale).dp)
                        .clip(resolveComposeIconShape(iconShape)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size((22f * iconScale).dp)
                    )
                }
            }
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaFolderTile(
    folder: LauncherFolder,
    size: MetroTileSize,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    minimalMode: Boolean,
    iconShape: IconShapeOption,
    iconScale: Float,
    iconTintMode: IconTintMode = IconTintMode.ORIGINAL,
    appsByPkg: Map<String, InstalledApp> = emptyMap(),
    iconOverrides: Map<String, AppIconOverride> = emptyMap(),
    isVaultLocked: Boolean = false,
    flipEnabled: Boolean = false,
    letterpressEnabled: Boolean = true,
    gpuSaverMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val accent = parseHexColor(folder.colorHex, atelier.accent)
    val visual = resolveMetroTileVisual(tileStyle, accent, isPrimaryAccent = true)
    val fg = visual.foreground
    val nestedCount = folder.childFolderIds().size
    val folderApps = remember(folder.packageNames, appsByPkg) {
        folder.appPackageNames().mapNotNull { appsByPkg[it] }
    }
    val totalCount = folder.appPackageNames().size + nestedCount
    val composeIconShape = resolveComposeIconShape(iconShape)

    LiveFlipTileContainer(
        flipped = flipEnabled && !isVaultLocked,
        enabled = !isVaultLocked,
        gpuSaverMode = gpuSaverMode,
        modifier = Modifier
            .fillMaxSize()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("folder_tile_${folder.id}"),
        frontContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = visual.border,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(visual.brush)
                    .letterpressSurface(letterpressEnabled, gpuSaverMode, cornerRadius, atelier.ink)
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    if (isVaultLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Сейф-папка ${folder.name}",
                            tint = fg,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(bottom = 14.dp)
                                .size((24f * iconScale).dp)
                        )
                    } else if (folderApps.isNotEmpty()) {
                        val cols = when {
                            size == MetroTileSize.WIDE || size == MetroTileSize.WIDE_STRIP -> 4
                            size == MetroTileSize.MEDIUM && folderApps.size > 4 -> 3
                            else -> 2
                        }
                        val rows = if (size == MetroTileSize.WIDE_STRIP) 1 else 2
                        val maxIcons = cols * rows
                        val miniSize = when {
                            size == MetroTileSize.SMALL -> 15.dp
                            cols >= 3 -> 22.dp
                            else -> 26.dp
                        }
                        val previewApps = folderApps.take(maxIcons)
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(end = 26.dp, bottom = 18.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (r in 0 until rows) {
                                val rowApps = previewApps.drop(r * cols).take(cols)
                                if (rowApps.isNotEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        rowApps.forEach { app ->
                                            val ov = iconOverrides[app.packageName]
                                            val customBmp = remember(ov?.customImagePath) {
                                                val p = ov?.customImagePath.orEmpty()
                                                if (p.isNotBlank() && File(p).exists()) {
                                                    runCatching { BitmapFactory.decodeFile(p)?.asImageBitmap() }.getOrNull()
                                                } else null
                                            }
                                            val bmp = remember(app.packageName, customBmp) {
                                                customBmp ?: runCatching { app.icon?.toBitmap(64, 64)?.asImageBitmap() }.getOrNull()
                                            }
                                            val filter = remember(iconTintMode, accent, customBmp) {
                                                if (customBmp != null && ov?.tintHex.isNullOrBlank()) null
                                                else resolveBitmapColorFilter(iconTintMode, accent)
                                            }
                                            val miniShape = resolveExtendedIconShape(ov?.customShape, iconShape)
                                            val miniMask = ov?.resolvedMask() ?: com.example.data.model.IconMaskOption.NONE
                                            val miniAccent = ov?.tintHex?.takeIf { it.isNotBlank() }?.let { parseHexColor(it, accent) } ?: accent
                                            Box(
                                                modifier = Modifier
                                                    .size(miniSize)
                                                    .clip(miniShape)
                                                    .background(fg.copy(alpha = 0.14f))
                                                    .iconPackMaskOverlay(
                                                        mask = miniMask,
                                                        shape = miniShape,
                                                        accentColor = miniAccent,
                                                        inkColor = atelier.ink,
                                                        intensity = (ov?.clampedMaskIntensity() ?: 0.7f) * 0.85f
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (bmp != null) {
                                                    Image(
                                                        bitmap = bmp,
                                                        contentDescription = app.label,
                                                        colorFilter = filter,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize().clip(miniShape)
                                                    )
                                                } else {
                                                    Text(
                                                        text = app.label.take(2).uppercase(),
                                                        fontSize = if (size == MetroTileSize.SMALL) 7.sp else 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = fg
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = folder.name,
                            tint = fg,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(bottom = 14.dp)
                                .size((24f * iconScale).dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = fg.copy(alpha = 0.14f),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = if (isVaultLocked) "СЕЙФ" else if (nestedCount > 0) "$totalCount (+${nestedCount})" else "$totalCount",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = fg.copy(alpha = 0.92f),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                    Text(
                        text = folder.name,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                    )
                }
            }
        },
        backContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = visual.border,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(visual.brush)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(folder.name, style = MaterialTheme.typography.titleSmall, color = fg, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = when {
                            totalCount == 0 -> "Пустая папка"
                            folderApps.isNotEmpty() -> folderApps.take(3).joinToString(", ") { it.label }
                            else -> "Внутри: $totalCount эл."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = fg.copy(alpha = 0.88f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaWidgetTile(
    widget: CustomWidget,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    minimalMode: Boolean,
    flipEnabled: Boolean = false,
    liveTick: Int,
    letterpressEnabled: Boolean = true,
    gpuSaverMode: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val accent = parseHexColor(widget.accentHex, atelier.accent)
    val visual = resolveMetroTileVisual(tileStyle, accent, isPrimaryAccent = false)
    val fg = visual.foreground

    LiveFlipTileContainer(
        flipped = liveTick % 2 == 1,
        enabled = flipEnabled,
        gpuSaverMode = gpuSaverMode,
        modifier = Modifier
            .fillMaxSize()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        frontContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = visual.border,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(visual.brush)
                    .letterpressSurface(letterpressEnabled, gpuSaverMode, cornerRadius, atelier.ink)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = widget.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = widgetTypeShortRu(widget.widgetType),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        text = widget.bodyText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = fg.copy(alpha = 0.84f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!minimalMode) {
                        Text(
                            text = widget.developerName,
                            style = MaterialTheme.typography.labelSmall,
                            color = fg.copy(alpha = 0.55f)
                        )
                    }
                }
            }
        },
        backContent = {
            Surface(
                shape = RoundedCornerShape(cornerRadius),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, accent),
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(lumiaGradientBrush(accent))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("FIRESTORE · СИНХРОНИЗАЦИЯ", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f), fontWeight = FontWeight.Bold)
                    Text(widget.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1)
                    Text("Нажмите, чтобы изменить текст виджета", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumiaAppTile(
    app: InstalledApp,
    size: MetroTileSize,
    tileStyle: MetroTileStyle,
    cornerRadius: Dp,
    minimalMode: Boolean,
    iconShape: IconShapeOption,
    iconScale: Float,
    iconTintMode: IconTintMode,
    backingStyle: IconBackingStyle = IconBackingStyle.NONE,
    borderDp: Float = 0f,
    borderHex: String = "",
    paddingDp: Int = 4,
    shadowEnabled: Boolean = false,
    letterpressEnabled: Boolean = true,
    gpuSaverMode: Boolean = false,
    override: AppIconOverride? = null,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val tilePalette = listOf(
        atelier.accent,
        atelier.secondaryAccent,
        Color(0xFF343D4B),
        Color(0xFF42544E),
        Color(0xFF5D4648)
    )
    val baseAccent = tilePalette[kotlin.math.abs(app.packageName.hashCode()) % tilePalette.size]
    val chosenAccent = remember(override?.tintHex, baseAccent) {
        val hex = override?.tintHex.orEmpty()
        if (hex.isNotBlank()) parseHexColor(hex, baseAccent) else baseAccent
    }
    val visual = resolveMetroTileVisual(tileStyle, chosenAccent, isPrimaryAccent = size != MetroTileSize.SMALL)
    val fg = visual.foreground
    val customBitmap = remember(override?.customImagePath) {
        val path = override?.customImagePath.orEmpty()
        if (path.isNotBlank() && File(path).exists()) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        } else null
    }
    val bitmap = remember(app.packageName, customBitmap) {
        customBitmap ?: runCatching { app.icon?.toBitmap(128, 128)?.asImageBitmap() }.getOrNull()
    }
    val bitmapFilter = remember(iconTintMode, chosenAccent, customBitmap) {
        if (customBitmap != null && override?.tintHex.isNullOrBlank()) null
        else resolveBitmapColorFilter(iconTintMode, chosenAccent)
    }
    val shape = resolveExtendedIconShape(override?.customShape, iconShape)
    val effectiveMask = override?.resolvedMask() ?: com.example.data.model.IconMaskOption.NONE
    val effectiveMaskIntensity = override?.clampedMaskIntensity() ?: AppIconOverride.DEFAULT_MASK_INTENSITY
    val effectivePaddingDp = override?.resolvedPaddingDp(paddingDp) ?: paddingDp
    val displayLabel = override?.customLabel?.ifBlank { null } ?: app.label
    val badgeText = override?.badgeText.orEmpty()
    val frameBorderColor = if (borderHex.isNotBlank()) parseHexColor(borderHex, fg) else fg.copy(alpha = 0.45f)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        border = visual.border,
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(cornerRadius))
            .background(visual.brush)
            .letterpressSurface(letterpressEnabled, gpuSaverMode, cornerRadius, atelier.ink)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .testTag("app_tile_${app.packageName}")
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(7.dp)) {
            val iconDp = when (size) {
                MetroTileSize.SMALL -> (31f * iconScale).dp
                MetroTileSize.WIDE_STRIP -> (36f * iconScale).dp
                else -> (48f * iconScale).dp
            }
            val innerDp = (iconDp - effectivePaddingDp.dp).coerceAtLeast(20.dp)
            val iconBgBrush = when (backingStyle) {
                IconBackingStyle.NONE -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                IconBackingStyle.SOLID_SURFACE -> Brush.linearGradient(listOf(atelier.surface, atelier.surface))
                IconBackingStyle.ACCENT_GRADIENT -> lumiaGradientBrush(chosenAccent)
                IconBackingStyle.FROSTED_GLASS -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.45f), chosenAccent.copy(alpha = 0.2f)))
                IconBackingStyle.INK_STAMP -> Brush.linearGradient(listOf(atelier.ink, atelier.ink.copy(alpha = 0.85f)))
            }
            val iconAlignment = when (size) {
                MetroTileSize.WIDE_STRIP -> Alignment.CenterStart
                MetroTileSize.SMALL -> Alignment.TopCenter
                else -> Alignment.Center
            }
            Box(
                modifier = Modifier
                    .align(iconAlignment)
                    .padding(top = if (size == MetroTileSize.SMALL) 3.dp else 0.dp)
                    .size(iconDp)
                    .then(if (shadowEnabled) Modifier.shadow(3.dp, shape) else Modifier)
                    .clip(shape)
                    .background(iconBgBrush)
                    .iconPackMaskOverlay(
                        mask = effectiveMask,
                        shape = shape,
                        accentColor = chosenAccent,
                        inkColor = atelier.ink,
                        intensity = effectiveMaskIntensity
                    )
                    .then(
                        if (borderDp > 0f && backingStyle != IconBackingStyle.NONE) {
                            Modifier.border(borderDp.dp, frameBorderColor, shape)
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap,
                        contentDescription = displayLabel,
                        colorFilter = bitmapFilter,
                        contentScale = if (customBitmap != null) ContentScale.Crop else ContentScale.Fit,
                        modifier = Modifier.size(innerDp).clip(shape)
                    )
                } else {
                    Text(
                        text = displayLabel.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = fg
                    )
                }
            }

            if (badgeText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = atelier.secondaryAccent,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }

            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (size == MetroTileSize.SMALL) TextAlign.Center else TextAlign.Start,
                modifier = when (size) {
                    MetroTileSize.WIDE_STRIP -> Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = iconDp + 10.dp, end = if (badgeText.isNotBlank()) 22.dp else 4.dp)
                    MetroTileSize.SMALL -> Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                    else -> Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                }
            )
        }
    }
}

@Composable
fun LumiaAppListPage(
    installedApps: List<InstalledApp>,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    tileCornerDp: Int,
    iconOverrides: Map<String, AppIconOverride> = emptyMap(),
    onLaunchApp: (String) -> Unit,
    onCreateFolder: () -> Unit,
    onAutoGroupCategoryFolders: () -> Unit = {},
    onReassignAppCategory: (InstalledApp, AppCategory) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var reassignTargetApp by remember { mutableStateOf<InstalledApp?>(null) }

    val categoryCounts = remember(installedApps) {
        installedApps.groupingBy { it.category }.eachCount()
    }
    val filtered = remember(installedApps, query, selectedCategory) {
        installedApps.filter { app ->
            val matchesQuery = query.isBlank() || app.label.contains(query, ignoreCase = true)
            val matchesCategory = selectedCategory == null || app.category == selectedCategory
            matchesQuery && matchesCategory
        }
    }
    val grouped = remember(filtered) {
        filtered.groupBy { app ->
            val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            if (ch.isLetter()) ch.toString() else "#"
        }.toSortedMap()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("lumia_app_list_page")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("приложения", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
            Surface(
                onClick = onCreateFolder,
                shape = RoundedCornerShape(tileCornerDp.dp),
                color = atelier.accent,
                modifier = Modifier.testTag("lumia_applist_new_folder")
            ) {
                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("папка", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }

        AppCategoryFilterStrip(
            selectedCategory = selectedCategory,
            categoryCounts = categoryCounts,
            onSelectCategory = { selectedCategory = it },
            onAutoGroupFolders = onAutoGroupCategoryFolders
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("поиск по списку...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(tileCornerDp.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            grouped.forEach { (letter, apps) ->
                item(key = "header_$letter") {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(tileCornerDp.dp))
                            .border(1.5.dp, atelier.accent, RoundedCornerShape(tileCornerDp.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(letter, style = MaterialTheme.typography.titleMedium, color = atelier.accent)
                    }
                }
                items(apps, key = { "wp_${it.packageName}" }) { app ->
                    val override = iconOverrides[app.packageName]
                    val customBitmap = remember(override?.customImagePath) {
                        val path = override?.customImagePath.orEmpty()
                        if (path.isNotBlank() && File(path).exists()) {
                            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
                        } else null
                    }
                    val bitmap = remember(app.packageName, customBitmap) {
                        customBitmap ?: runCatching { app.icon?.toBitmap(96, 96)?.asImageBitmap() }.getOrNull()
                    }
                    val tintColor = remember(override?.tintHex, atelier.accent) {
                        val hex = override?.tintHex.orEmpty()
                        if (hex.isNotBlank()) parseHexColor(hex, atelier.accent) else atelier.accent
                    }
                    val filter = remember(iconTintMode, tintColor, customBitmap) {
                        if (customBitmap != null && override?.tintHex.isNullOrBlank()) null
                        else resolveBitmapColorFilter(iconTintMode, tintColor)
                    }
                    val displayLabel = override?.customLabel?.ifBlank { null } ?: app.label
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLaunchApp(app.packageName) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val listIconShape = resolveExtendedIconShape(override?.customShape, iconShape)
                        val listMask = override?.resolvedMask() ?: com.example.data.model.IconMaskOption.NONE
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(tileCornerDp.dp))
                                .background(tintColor),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = displayLabel,
                                    colorFilter = filter,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(listIconShape)
                                        .iconPackMaskOverlay(
                                            mask = listMask,
                                            shape = listIconShape,
                                            accentColor = tintColor,
                                            inkColor = atelier.ink,
                                            intensity = override?.clampedMaskIntensity() ?: AppIconOverride.DEFAULT_MASK_INTENSITY
                                        ),
                                    contentScale = if (customBitmap != null) ContentScale.Crop else ContentScale.Fit
                                )
                            } else {
                                Text(displayLabel.take(2).uppercase(), color = Color.White, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = displayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = atelier.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (!override?.badgeText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = atelier.secondaryAccent,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                Text(
                                    text = override?.badgeText.orEmpty(),
                                    fontSize = 10.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        AppCategoryPillButton(
                            app = app,
                            onClick = { reassignTargetApp = app }
                        )
                    }
                }
            }
        }
    }

    reassignTargetApp?.let { target ->
        ReassignAppCategoryDialog(
            app = target,
            onSelectCategory = { newCategory -> onReassignAppCategory(target, newCategory) },
            onDismiss = { reassignTargetApp = null }
        )
    }
}

@Composable
fun LumiaMetroAppBar(
    minimalMode: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenPhotoEditor: () -> Unit,
    onOpenChat: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        accentColor = atelier.accent,
        modifier = Modifier.fillMaxWidth().testTag("lumia_app_bar"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MetroAppBarButton(Icons.Default.Apps, "все", "dock_drawer", minimalMode, false, onOpenDrawer)
            MetroAppBarButton(Icons.Default.Palette, "темы", "dock_themes", minimalMode, false, onOpenThemes)
            MetroAppBarButton(Icons.Default.AutoAwesome, "хаб", "dock_hub", minimalMode, true, onOpenHub)
            MetroAppBarButton(Icons.Default.PhotoFilter, "фото", "dock_photo", minimalMode, false, onOpenPhotoEditor)
            MetroAppBarButton(Icons.Default.CloudSync, "чат", "dock_cloud", minimalMode, false, onOpenChat)
        }
    }
}

@Composable
private fun MetroAppBarButton(
    icon: ImageVector,
    label: String,
    tag: String,
    minimalMode: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(if (highlighted) atelier.accent else Color.Transparent)
                .border(1.5.dp, if (highlighted) atelier.accent else atelier.ink, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlighted) Color.White else atelier.ink,
                modifier = Modifier.size(20.dp)
            )
        }
        if (!minimalMode) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink
            )
        }
    }
}

@Composable
fun TileAndIconCustomizerSheet(
    tileKey: String,
    tileTitle: String,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onSetTileSize: (String, MetroTileSize) -> Unit,
    onSetTileStyle: (MetroTileStyle) -> Unit,
    onSetTileCornerDp: (Int) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetIconScale: (Float) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val currentTileSize = metro.tileSizes[tileKey] ?: MetroTileSize.MEDIUM
    val activeShape = IconShapeOption.fromRaw(profile.iconShape)
    val activeStyle = MetroTileStyle.fromRaw(metro.tileStyle)
    val activeTint = IconTintMode.fromRaw(metro.iconTintMode)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
            .testTag("tile_customizer_sheet"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Tune, contentDescription = null, tint = atelier.accent)
            Spacer(Modifier.width(8.dp))
            Text("Настройка плитки «$tileTitle»", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        }

        LiveTileAndIconPreviewCard(
            tileTitle = tileTitle,
            tileStyle = activeStyle,
            tileCornerDp = metro.tileCornerDp,
            iconShape = activeShape,
            iconTintMode = activeTint,
            iconScale = metro.iconScale
        )

        if (!tileKey.startsWith("hero_") && !tileKey.startsWith("studio_")) {
            Text("Размер плитки", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MetroTileSize.entries) { size ->
                    MetroOptionTileChip(
                        selected = currentTileSize == size,
                        label = size.label,
                        cornerDp = metro.tileCornerDp,
                        onClick = { onSetTileSize(tileKey, size) }
                    )
                }
            }
        }

        Text("Стиль плиток Lumia", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MetroTileStyle.entries) { st ->
                MetroOptionTileChip(
                    selected = metro.tileStyle == st.name,
                    label = st.label,
                    cornerDp = metro.tileCornerDp,
                    onClick = { onSetTileStyle(st) }
                )
            }
        }

        Text("Скругление углов плиток", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val corners = listOf(0 to "0dp Острый", 2 to "2dp Metro", 8 to "8dp Мягкий", 16 to "16dp Округлый")
            items(corners) { (dpVal, label) ->
                MetroOptionTileChip(
                    selected = metro.tileCornerDp == dpVal,
                    label = label,
                    cornerDp = metro.tileCornerDp,
                    onClick = { onSetTileCornerDp(dpVal) }
                )
            }
        }

        Text("Форма иконок (наглядный выбор)", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
        VisualIconShapeRow(
            selectedShape = activeShape,
            tileCornerDp = metro.tileCornerDp,
            onSelectShape = onSetIconShape
        )

        Text("Фильтр / цвет иконок", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
        VisualIconFilterRow(
            selectedMode = activeTint,
            iconShape = activeShape,
            tileCornerDp = metro.tileCornerDp,
            onSelectMode = onSetIconTintMode
        )

        Text("Размер иконок", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
        VisualIconScaleRow(
            selectedScale = metro.iconScale,
            iconShape = activeShape,
            tileCornerDp = metro.tileCornerDp,
            onSelectScale = onSetIconScale
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
fun MetroOptionTileChip(
    selected: Boolean,
    label: String,
    cornerDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val brush = if (selected) {
        lumiaGradientBrush(atelier.accent)
    } else {
        Brush.linearGradient(listOf(atelier.surface, atelier.surface.copy(alpha = 0.85f)))
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerDp.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, if (selected) atelier.accent else atelier.hairline),
        modifier = modifier
            .clip(RoundedCornerShape(cornerDp.dp))
            .background(brush)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else atelier.ink,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun LiveTileAndIconPreviewCard(
    tileTitle: String,
    tileStyle: MetroTileStyle,
    tileCornerDp: Int,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    iconScale: Float
) {
    val atelier = LocalAtelierColors.current
    val accentVisual = resolveMetroTileVisual(tileStyle, atelier.accent, isPrimaryAccent = true)
    val neutralVisual = resolveMetroTileVisual(tileStyle, atelier.accent, isPrimaryAccent = false)
    val fg = accentVisual.foreground
    val fgNeutral = neutralVisual.foreground
    val iconShapeObj = resolveComposeIconShape(iconShape)
    val iconColor = resolveVectorIconTint(iconTintMode, fg, atelier.accent)
    val iconColorNeutral = resolveVectorIconTint(iconTintMode, fgNeutral, atelier.accent)

    Surface(
        shape = RoundedCornerShape(tileCornerDp.coerceAtLeast(2).dp),
        color = atelier.background,
        border = BorderStroke(1.dp, atelier.hairline),
        modifier = Modifier.fillMaxWidth().testTag("live_icon_preview_card")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "ПРЕВЬЮ В РЕАЛЬНОМ ВРЕМЕНИ · ${iconShape.label.uppercase()} · ${iconTintMode.label.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.65f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Accent tile preview
                Surface(
                    shape = RoundedCornerShape(tileCornerDp.dp),
                    color = Color.Transparent,
                    border = accentVisual.border,
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clip(RoundedCornerShape(tileCornerDp.dp))
                        .background(accentVisual.brush)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .size((36f * iconScale).coerceIn(24f, 46f).dp)
                                .clip(iconShapeObj)
                                .background(fg.copy(alpha = 0.18f))
                                .border(1.dp, fg.copy(alpha = 0.35f), iconShapeObj),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Превью акцента",
                                tint = iconColor,
                                modifier = Modifier.size((20f * iconScale).coerceIn(14f, 28f).dp)
                            )
                        }
                        Text(
                            text = tileTitle.lowercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Neutral / Material icon preview
                Surface(
                    shape = RoundedCornerShape(tileCornerDp.dp),
                    color = Color.Transparent,
                    border = neutralVisual.border,
                    modifier = Modifier
                        .weight(1f)
                        .height(88.dp)
                        .clip(RoundedCornerShape(tileCornerDp.dp))
                        .background(neutralVisual.brush)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size((36f * iconScale).coerceIn(24f, 46f).dp)
                                    .clip(iconShapeObj)
                                    .background(
                                        when (iconTintMode) {
                                            IconTintMode.ORIGINAL -> atelier.secondaryAccent.copy(alpha = 0.16f)
                                            IconTintMode.METRO_WHITE -> atelier.ink.copy(alpha = 0.85f)
                                            IconTintMode.MONOCHROME_INK -> fgNeutral.copy(alpha = 0.12f)
                                            IconTintMode.ACCENT_DUOTONE -> atelier.accent.copy(alpha = 0.2f)
                                        }
                                    )
                                    .border(1.dp, iconColorNeutral.copy(alpha = 0.45f), iconShapeObj),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Palette,
                                    contentDescription = "Превью фильтра",
                                    tint = when (iconTintMode) {
                                        IconTintMode.ORIGINAL -> atelier.secondaryAccent
                                        IconTintMode.METRO_WHITE -> Color.White
                                        IconTintMode.MONOCHROME_INK -> atelier.ink
                                        IconTintMode.ACCENT_DUOTONE -> atelier.accent
                                    },
                                    modifier = Modifier.size((20f * iconScale).coerceIn(14f, 28f).dp)
                                )
                            }
                            Text(
                                text = "${(iconScale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = fgNeutral.copy(alpha = 0.7f)
                            )
                        }
                        Text(
                            text = "${tileStyle.label.lowercase()} · ${tileCornerDp}dp",
                            style = MaterialTheme.typography.labelSmall,
                            color = fgNeutral,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VisualIconShapeRow(
    selectedShape: IconShapeOption,
    tileCornerDp: Int,
    onSelectShape: (IconShapeOption) -> Unit
) {
    val atelier = LocalAtelierColors.current
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconShapeOption.entries) { shape ->
            val selected = selectedShape == shape
            val composeShape = resolveComposeIconShape(shape)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(tileCornerDp.coerceAtLeast(4).dp))
                    .clickable { onSelectShape(shape) }
                    .background(if (selected) atelier.accent.copy(alpha = 0.14f) else Color.Transparent)
                    .border(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) atelier.accent else atelier.hairline,
                        shape = RoundedCornerShape(tileCornerDp.coerceAtLeast(4).dp)
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("visual_shape_${shape.name}")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(composeShape)
                        .background(if (selected) atelier.accent else atelier.surface)
                        .border(
                            width = 1.5.dp,
                            color = if (selected) atelier.accent else atelier.ink.copy(alpha = 0.55f),
                            shape = composeShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = shape.label,
                        tint = if (selected) Color.White else atelier.ink,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = shape.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) atelier.accent else atelier.ink,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun VisualIconFilterRow(
    selectedMode: IconTintMode,
    iconShape: IconShapeOption,
    tileCornerDp: Int,
    onSelectMode: (IconTintMode) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(IconTintMode.entries) { mode ->
            val selected = selectedMode == mode
            val badgeBg = when (mode) {
                IconTintMode.ORIGINAL -> atelier.secondaryAccent.copy(alpha = 0.18f)
                IconTintMode.METRO_WHITE -> atelier.ink
                IconTintMode.MONOCHROME_INK -> atelier.surface
                IconTintMode.ACCENT_DUOTONE -> atelier.accent.copy(alpha = 0.22f)
            }
            val badgeFg = when (mode) {
                IconTintMode.ORIGINAL -> atelier.secondaryAccent
                IconTintMode.METRO_WHITE -> Color.White
                IconTintMode.MONOCHROME_INK -> atelier.ink
                IconTintMode.ACCENT_DUOTONE -> atelier.accent
            }
            Surface(
                onClick = { onSelectMode(mode) },
                shape = RoundedCornerShape(tileCornerDp.coerceAtLeast(4).dp),
                color = if (selected) atelier.accent.copy(alpha = 0.14f) else Color.Transparent,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) atelier.accent else atelier.hairline),
                modifier = Modifier.testTag("visual_filter_${mode.name}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(shape)
                            .background(badgeBg)
                            .border(1.dp, badgeFg.copy(alpha = 0.45f), shape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoFilter,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) atelier.accent else atelier.ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun VisualIconScaleRow(
    selectedScale: Float,
    iconShape: IconShapeOption,
    tileCornerDp: Int,
    onSelectScale: (Float) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveComposeIconShape(iconShape)
    val scales = listOf(
        Triple(0.85f, "Мелкие", 14.dp),
        Triple(1.0f, "Средние", 20.dp),
        Triple(1.25f, "Крупные", 26.dp)
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(scales) { (scaleVal, label, previewDp) ->
            val selected = kotlin.math.abs(selectedScale - scaleVal) < 0.05f
            Surface(
                onClick = { onSelectScale(scaleVal) },
                shape = RoundedCornerShape(tileCornerDp.coerceAtLeast(4).dp),
                color = if (selected) atelier.accent.copy(alpha = 0.14f) else Color.Transparent,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) atelier.accent else atelier.hairline),
                modifier = Modifier.testTag("visual_scale_${(scaleVal * 100).toInt()}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(previewDp)
                                .clip(shape)
                                .background(if (selected) atelier.accent else atelier.ink.copy(alpha = 0.72f))
                        )
                    }
                    Text(
                        text = "$label · ${(scaleVal * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) atelier.accent else atelier.ink,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

data class MetroTileVisual(
    val brush: Brush,
    val foreground: Color,
    val border: BorderStroke?
)

fun lumiaGradientBrush(base: Color): Brush {
    val top = Color(
        red = (base.red + (1f - base.red) * 0.16f).coerceIn(0f, 1f),
        green = (base.green + (1f - base.green) * 0.16f).coerceIn(0f, 1f),
        blue = (base.blue + (1f - base.blue) * 0.16f).coerceIn(0f, 1f),
        alpha = base.alpha
    )
    val bottom = Color(
        red = (base.red * 0.78f).coerceIn(0f, 1f),
        green = (base.green * 0.78f).coerceIn(0f, 1f),
        blue = (base.blue * 0.78f).coerceIn(0f, 1f),
        alpha = base.alpha
    )
    return Brush.linearGradient(listOf(top, base, bottom))
}

@Composable
fun resolveMetroTileVisual(
    style: MetroTileStyle,
    accent: Color,
    isPrimaryAccent: Boolean,
    parallaxOffset: Offset = Offset.Zero
): MetroTileVisual {
    val atelier = LocalAtelierColors.current
    return when (style) {
        MetroTileStyle.LUMIA_ACCENT -> {
            if (isPrimaryAccent) {
                val bg = accent.copy(alpha = 0.96f)
                val fg = if (bg.luminance() > 0.56f) Color(0xFF141518) else Color.White
                MetroTileVisual(
                    brush = lumiaGradientBrush(bg),
                    foreground = fg,
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.18f))
                )
            } else {
                MetroTileVisual(
                    brush = Brush.linearGradient(
                        listOf(
                            atelier.surface.copy(alpha = 0.94f),
                            atelier.surface.copy(alpha = 0.80f)
                        )
                    ),
                    foreground = atelier.ink,
                    border = BorderStroke(1.dp, atelier.hairline)
                )
            }
        }
        MetroTileStyle.FROSTED_GLASS -> {
            val glareShift = ((parallaxOffset.x + parallaxOffset.y) * 0.006f).coerceIn(-0.14f, 0.14f)
            val topFrost = if (atelier.isDark) {
                Color.White.copy(alpha = (0.18f + glareShift).coerceIn(0.08f, 0.36f))
            } else {
                Color.White.copy(alpha = (0.76f + glareShift).coerceIn(0.55f, 0.92f))
            }
            val midFrost = if (isPrimaryAccent) {
                accent.copy(alpha = if (atelier.isDark) 0.34f else 0.28f)
            } else {
                atelier.surface.copy(alpha = if (atelier.isDark) 0.42f else 0.54f)
            }
            val bottomFrost = atelier.surface.copy(alpha = if (atelier.isDark) 0.28f else 0.40f)
            val rimBrush = Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = if (atelier.isDark) 0.52f else 0.92f),
                    if (isPrimaryAccent) accent.copy(alpha = 0.75f) else atelier.ink.copy(alpha = 0.24f)
                )
            )
            MetroTileVisual(
                brush = Brush.verticalGradient(listOf(topFrost, midFrost, bottomFrost)),
                foreground = atelier.ink,
                border = BorderStroke(1.2.dp, rimBrush)
            )
        }
        MetroTileStyle.MONOCHROME_INK -> {
            if (isPrimaryAccent) {
                MetroTileVisual(
                    brush = Brush.linearGradient(
                        listOf(
                            atelier.ink.copy(alpha = 0.96f),
                            atelier.ink.copy(alpha = 0.86f)
                        )
                    ),
                    foreground = atelier.background,
                    border = null
                )
            } else {
                MetroTileVisual(
                    brush = Brush.linearGradient(
                        listOf(
                            atelier.background.copy(alpha = 0.94f),
                            atelier.surface.copy(alpha = 0.88f)
                        )
                    ),
                    foreground = atelier.ink,
                    border = BorderStroke(1.2.dp, atelier.ink)
                )
            }
        }
    }
}

fun widgetTypeShortRu(rawType: String): String = when (rawType) {
    "ATELIER_CARD" -> "КАРТОЧКА"
    "SYSTEM_MONITOR" -> "СИСТЕМА"
    "WEATHER_INK" -> "ПОГОДА"
    "TODO_STAMP" -> "ЗАДАЧИ"
    "ANDROID_BRIDGE" -> "СИСТ. ВИДЖЕТ"
    else -> rawType
}

private fun resolveVectorIconTint(mode: IconTintMode, defaultFg: Color, accent: Color): Color = when (mode) {
    IconTintMode.ORIGINAL -> defaultFg
    IconTintMode.METRO_WHITE -> if (defaultFg.luminance() < 0.25f) defaultFg else Color.White
    IconTintMode.MONOCHROME_INK -> defaultFg
    IconTintMode.ACCENT_DUOTONE -> if (defaultFg == Color.White) Color.White else accent
}

fun resolveBitmapColorFilter(mode: IconTintMode, accent: Color): ColorFilter? = when (mode) {
    IconTintMode.ORIGINAL -> null
    IconTintMode.METRO_WHITE -> ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0f)
        }
    )
    IconTintMode.MONOCHROME_INK -> ColorFilter.colorMatrix(
        ColorMatrix().apply {
            setToSaturation(0f)
        }
    )
    IconTintMode.ACCENT_DUOTONE -> ColorFilter.tint(accent.copy(alpha = 0.85f))
}
