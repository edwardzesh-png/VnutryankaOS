package com.example.ui.studio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.local.LocalCachedSettings
import com.example.data.model.AppIconOverride
import com.example.data.model.CustomIconShapeOption
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconMaskOption
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.launcher.IconPackModifierHelper
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.VisualIconFilterRow
import com.example.ui.launcher.VisualIconShapeRow
import com.example.ui.launcher.iconPackMaskOverlay
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveBitmapColorFilter
import com.example.ui.launcher.resolveExtendedIconShape
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@Composable
fun IconEditorScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    installedApps: List<InstalledApp>,
    onBack: () -> Unit,
    onUpdateGlobalIconConfig: (
        shape: IconShapeOption?,
        tintMode: IconTintMode?,
        iconScale: Float?,
        backingStyle: IconBackingStyle?,
        borderDp: Int?,
        borderHex: String?,
        paddingDp: Int?,
        shadowEnabled: Boolean?
    ) -> Unit,
    onSaveAppOverride: (AppIconOverride) -> Unit,
    onRemoveAppOverride: (String) -> Unit,
    onClearAllOverrides: () -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cornerDp = metro.tileCornerDp.coerceAtLeast(2)

    val activeShape = IconShapeOption.fromRaw(profile.iconShape)
    val activeTint = IconTintMode.fromRaw(metro.iconTintMode)
    val activeBacking = IconBackingStyle.fromRaw(metro.iconBackingStyle)

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Global Pack, 1 = Per-App Overrides
    var searchQuery by remember { mutableStateOf("") }
    var showOnlyModified by remember { mutableStateOf(false) }
    var selectedPackage by remember(installedApps) { mutableStateOf(installedApps.firstOrNull()?.packageName ?: "") }

    val selectedApp = installedApps.firstOrNull { it.packageName == selectedPackage } ?: installedApps.firstOrNull()
    val existingOverride = selectedApp?.let { metro.iconOverrides[it.packageName] }
    val customizedCount = remember(metro.iconOverrides) {
        IconPackModifierHelper.countCustomizedOverrides(metro.iconOverrides)
    }

    var draftLabel by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.customLabel ?: "")
    }
    var draftBadge by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.badgeText ?: "")
    }
    var draftTintHex by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.tintHex ?: "")
    }
    var draftCustomImagePath by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.customImagePath ?: "")
    }
    var draftShape by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.customShape ?: "")
    }
    var draftMask by remember(selectedPackage, existingOverride) {
        mutableStateOf(existingOverride?.customMask ?: "")
    }
    var draftMaskIntensity by remember(selectedPackage, existingOverride) {
        mutableFloatStateOf(existingOverride?.clampedMaskIntensity() ?: AppIconOverride.DEFAULT_MASK_INTENSITY)
    }
    var draftPaddingDp by remember(selectedPackage, existingOverride) {
        mutableIntStateOf(existingOverride?.customPaddingDp ?: AppIconOverride.INHERIT_PADDING_DP)
    }

    val customIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val app = selectedApp ?: return@rememberLauncherForActivityResult
        if (uri != null) {
            scope.launch {
                val savedPath = saveCustomIconBitmap(context, uri, app.packageName)
                if (savedPath != null) {
                    draftCustomImagePath = savedPath
                    onSaveAppOverride(
                        AppIconOverride(
                            packageName = app.packageName,
                            customLabel = draftLabel.trim(),
                            tintHex = draftTintHex,
                            badgeText = draftBadge.trim().take(6),
                            customImagePath = savedPath,
                            customShape = draftShape,
                            customMask = draftMask,
                            maskIntensity = draftMaskIntensity,
                            customPaddingDp = draftPaddingDp
                        )
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("icon_editor_screen")
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LiquidGlassIconBadge(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад",
                    onClick = onBack,
                    modifier = Modifier.testTag("icon_editor_back")
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text("редактор иконок", style = MaterialTheme.typography.headlineSmall, color = atelier.ink)
                    Text(
                        "Форма, подложки, обводка, бейджи и индивидуальные иконки для приложений",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.72f),
                        maxLines = 2
                    )
                }
            }

            // Liquid Glass Pill Pivot Tabs
            LiquidGlassSurface(
                tier = LiquidGlassTier.SUBTLE,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "Общий стиль", 1 to "Отдельные приложения").forEach { (idx, title) ->
                        val active = selectedTab == idx
                        LiquidGlassSurface(
                            tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                            shape = CircleShape,
                            highlighted = active,
                            onClick = { selectedTab = idx },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("icon_editor_tab_$idx"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.62f),
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Icon Showcase Card
                item {
                    val sampleApps = installedApps.take(4)
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.ELEVATED,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().testTag("icon_editor_preview_card"),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "ПРЕДПРОСМОТР ЗНАЧКОВ (${activeShape.label.uppercase()} · ${activeBacking.label.uppercase()})",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                if (sampleApps.isEmpty()) {
                                    listOf("Звонки", "Почта", "Камера", "Файлы").forEach { name ->
                                        StyledAppIconBadge(
                                            app = null,
                                            fallbackLabel = name,
                                            iconShape = activeShape,
                                            iconTintMode = activeTint,
                                            backingStyle = activeBacking,
                                            borderDp = metro.iconBorderDp,
                                            borderHex = metro.iconBorderHex,
                                            paddingDp = metro.iconPaddingDp,
                                            shadowEnabled = metro.iconShadowEnabled,
                                            iconScale = metro.iconScale,
                                            override = null
                                        )
                                    }
                                } else {
                                    sampleApps.forEach { app ->
                                        StyledAppIconBadge(
                                            app = app,
                                            fallbackLabel = app.label,
                                            iconShape = activeShape,
                                            iconTintMode = activeTint,
                                            backingStyle = activeBacking,
                                            borderDp = metro.iconBorderDp,
                                            borderHex = metro.iconBorderHex,
                                            paddingDp = metro.iconPaddingDp,
                                            shadowEnabled = metro.iconShadowEnabled,
                                            iconScale = metro.iconScale,
                                            override = metro.iconOverrides[app.packageName]
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    item {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(18.dp),
                            highlighted = true,
                            modifier = Modifier.fillMaxWidth().testTag("icon_batch_constructor_card"),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "ПАКЕТНЫЙ КОНСТРУКТОР В 1 ТАП",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Применяет единый стиль подложки, рамки и фильтра ко всем значкам сразу.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.72f)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        MetroOptionTileChip(
                                            selected = activeBacking == IconBackingStyle.INK_STAMP && activeTint == IconTintMode.MONOCHROME_INK,
                                            label = "Всё в оттиск",
                                            cornerDp = cornerDp,
                                            onClick = {
                                                onUpdateGlobalIconConfig(
                                                    IconShapeOption.STAMP,
                                                    IconTintMode.MONOCHROME_INK,
                                                    1.0f,
                                                    IconBackingStyle.INK_STAMP,
                                                    2,
                                                    "",
                                                    6,
                                                    false
                                                )
                                            },
                                            modifier = Modifier.testTag("icon_batch_ink_stamp")
                                        )
                                    }
                                    item {
                                        MetroOptionTileChip(
                                            selected = activeBacking == IconBackingStyle.ACCENT_GRADIENT && activeTint == IconTintMode.ACCENT_DUOTONE,
                                            label = "Дуотон акцента",
                                            cornerDp = cornerDp,
                                            onClick = {
                                                onUpdateGlobalIconConfig(
                                                    IconShapeOption.SQUIRCLE,
                                                    IconTintMode.ACCENT_DUOTONE,
                                                    1.05f,
                                                    IconBackingStyle.ACCENT_GRADIENT,
                                                    1,
                                                    "",
                                                    6,
                                                    true
                                                )
                                            },
                                            modifier = Modifier.testTag("icon_batch_duotone")
                                        )
                                    }
                                    item {
                                        MetroOptionTileChip(
                                            selected = activeBacking == IconBackingStyle.FROSTED_GLASS && activeTint == IconTintMode.METRO_WHITE,
                                            label = "Матовое стекло",
                                            cornerDp = cornerDp,
                                            onClick = {
                                                onUpdateGlobalIconConfig(
                                                    IconShapeOption.CIRCLE,
                                                    IconTintMode.METRO_WHITE,
                                                    0.98f,
                                                    IconBackingStyle.FROSTED_GLASS,
                                                    1,
                                                    "",
                                                    7,
                                                    true
                                                )
                                            },
                                            modifier = Modifier.testTag("icon_batch_glass")
                                        )
                                    }
                                    item {
                                        MetroOptionTileChip(
                                            selected = customizedCount > 0,
                                            label = "Индивидуальные: $customizedCount",
                                            cornerDp = cornerDp,
                                            onClick = { selectedTab = 1 },
                                            modifier = Modifier.testTag("icon_batch_open_individual")
                                        )
                                    }
                                    item {
                                        MetroOptionTileChip(
                                            selected = false,
                                            label = "Сбросить штучные ($customizedCount)",
                                            cornerDp = cornerDp,
                                            onClick = onClearAllOverrides,
                                            modifier = Modifier.testTag("icon_batch_reset_overrides")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Форма подложки", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                VisualIconShapeRow(
                                    selectedShape = activeShape,
                                    tileCornerDp = cornerDp,
                                    onSelectShape = { onUpdateGlobalIconConfig(it, null, null, null, null, null, null, null) }
                                )

                                Text("Заливка / стиль подложки", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(IconBackingStyle.entries) { backing ->
                                        MetroOptionTileChip(
                                            selected = activeBacking == backing,
                                            label = backing.label,
                                            cornerDp = cornerDp,
                                            onClick = { onUpdateGlobalIconConfig(null, null, null, backing, null, null, null, null) },
                                            modifier = Modifier.testTag("icon_backing_${backing.name}")
                                        )
                                    }
                                }

                                Text("Цветовой фильтр иконок", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                VisualIconFilterRow(
                                    selectedMode = activeTint,
                                    iconShape = activeShape,
                                    tileCornerDp = cornerDp,
                                    onSelectMode = { onUpdateGlobalIconConfig(null, it, null, null, null, null, null, null) }
                                )
                            }
                        }
                    }

                    item {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.CARD,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Масштаб значков: ${(metro.iconScale * 100).toInt()}%", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = metro.iconScale,
                                    valueRange = 0.75f..1.35f,
                                    onValueChange = { onUpdateGlobalIconConfig(null, null, it, null, null, null, null, null) }
                                )

                                Text("Толщина рамки: ${"%.1f".format(metro.iconBorderDp)}dp", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = metro.iconBorderDp,
                                    valueRange = 0f..4f,
                                    steps = 7,
                                    onValueChange = { onUpdateGlobalIconConfig(null, null, null, null, kotlin.math.round(it).toInt(), null, null, null) }
                                )

                                Text("Цвет обводки значков:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    item {
                                        MetroOptionTileChip(
                                            selected = metro.iconBorderHex.isBlank(),
                                            label = "Авто",
                                            cornerDp = cornerDp,
                                            onClick = { onUpdateGlobalIconConfig(null, null, null, null, null, "", null, null) }
                                        )
                                    }
                                    items(ThemeCatalog.accentSwatches) { hex ->
                                        val selected = metro.iconBorderHex.equals(hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(hex))
                                                .border(if (selected) 2.5.dp else 1.dp, atelier.ink, CircleShape)
                                                .clickable { onUpdateGlobalIconConfig(null, null, null, null, null, hex, null, null) }
                                        )
                                    }
                                }

                                Text("Внутренний отступ иконки: ${metro.iconPaddingDp}dp", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                Slider(
                                    value = metro.iconPaddingDp.toFloat(),
                                    valueRange = 0f..14f,
                                    onValueChange = { onUpdateGlobalIconConfig(null, null, null, null, null, null, it.toInt(), null) }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Тень и объём подложки", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        Text("Добавляет мягкое возвышение значков над обоями", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.68f))
                                    }
                                    Switch(
                                        checked = metro.iconShadowEnabled,
                                        onCheckedChange = { onUpdateGlobalIconConfig(null, null, null, null, null, null, null, it) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Per-App Custom Icons, Shapes & Masks
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Найти приложение для смены формы и маски...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(cornerDp.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetroOptionTileChip(
                                    selected = !showOnlyModified,
                                    label = "Все (${installedApps.size})",
                                    cornerDp = cornerDp,
                                    onClick = { showOnlyModified = false },
                                    modifier = Modifier.testTag("icon_override_filter_all")
                                )
                                MetroOptionTileChip(
                                    selected = showOnlyModified,
                                    label = "Изменённые ($customizedCount)",
                                    cornerDp = cornerDp,
                                    onClick = { showOnlyModified = true },
                                    modifier = Modifier.testTag("icon_override_filter_modified")
                                )
                            }
                        }
                    }

                    val filteredApps = installedApps.filter { app ->
                        val matchesQuery = searchQuery.isBlank() || app.label.contains(searchQuery, ignoreCase = true)
                        val matchesModified = !showOnlyModified || (metro.iconOverrides[app.packageName]?.hasAnyCustomization() == true)
                        matchesQuery && matchesModified
                    }.take(30)

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val chosen = app.packageName == selectedApp?.packageName
                                val hasOverride = metro.iconOverrides.containsKey(app.packageName)
                                LiquidGlassSurface(
                                    tier = if (chosen) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                                    shape = RoundedCornerShape(16.dp),
                                    highlighted = chosen || hasOverride,
                                    onClick = { selectedPackage = app.packageName },
                                    modifier = Modifier.width(90.dp),
                                    contentPadding = PaddingValues(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        StyledAppIconBadge(
                                            app = app,
                                            fallbackLabel = app.label,
                                            iconShape = activeShape,
                                            iconTintMode = activeTint,
                                            backingStyle = activeBacking,
                                            borderDp = metro.iconBorderDp,
                                            borderHex = metro.iconBorderHex,
                                            paddingDp = metro.iconPaddingDp,
                                            shadowEnabled = false,
                                            iconScale = 0.86f,
                                            override = metro.iconOverrides[app.packageName]
                                        )
                                        Text(
                                            text = metro.iconOverrides[app.packageName]?.customLabel?.ifBlank { app.label } ?: app.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = atelier.ink,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedApp != null) {
                        item {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.ELEVATED,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.fillMaxWidth().testTag("icon_override_editor_card"),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    val draftAccent = remember(draftTintHex, atelier.accent) {
                                        if (draftTintHex.isNotBlank()) parseHexColor(draftTintHex, atelier.accent) else atelier.accent
                                    }
                                    val draftShapeOption = CustomIconShapeOption.fromRaw(draftShape)
                                    val draftMaskOption = IconMaskOption.fromRaw(draftMask)
                                    val draftOverride = AppIconOverride(
                                        packageName = selectedApp.packageName,
                                        customLabel = draftLabel,
                                        tintHex = draftTintHex,
                                        badgeText = draftBadge,
                                        customImagePath = draftCustomImagePath,
                                        customShape = draftShape,
                                        customMask = draftMask,
                                        maskIntensity = draftMaskIntensity,
                                        customPaddingDp = draftPaddingDp
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        StyledAppIconBadge(
                                            app = selectedApp,
                                            fallbackLabel = selectedApp.label,
                                            iconShape = activeShape,
                                            iconTintMode = activeTint,
                                            backingStyle = activeBacking,
                                            borderDp = metro.iconBorderDp,
                                            borderHex = metro.iconBorderHex,
                                            paddingDp = metro.iconPaddingDp,
                                            shadowEnabled = metro.iconShadowEnabled,
                                            iconScale = 1.12f,
                                            override = draftOverride
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(selectedApp.label, style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                                            Text(selectedApp.packageName, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = "${draftShapeOption.label} · ${draftMaskOption.label}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = atelier.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Text("Быстрые комбинации формы и маски:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                    PerAppModifierPresetRow(
                                        selectedShapeKey = draftShape,
                                        selectedMaskKey = draftMask,
                                        onApplyPreset = { preset ->
                                            draftShape = preset.shape.toOverrideKey()
                                            draftMask = preset.mask.toOverrideKey()
                                            draftMaskIntensity = preset.maskIntensity
                                            draftPaddingDp = preset.paddingDp
                                        }
                                    )

                                    Text("Форма значка (${draftShapeOption.label}):", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                    PerAppShapePickerRow(
                                        globalShape = activeShape,
                                        selectedShapeKey = draftShape,
                                        accentColor = draftAccent,
                                        onSelectShape = { draftShape = it.toOverrideKey() }
                                    )

                                    Text("Маска и оптический эффект (${draftMaskOption.label}):", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                    Text(draftMaskOption.hint, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.66f))
                                    PerAppMaskPickerRow(
                                        globalShape = activeShape,
                                        selectedShapeKey = draftShape,
                                        selectedMaskKey = draftMask,
                                        maskIntensity = draftMaskIntensity,
                                        accentColor = draftAccent,
                                        onSelectMask = { draftMask = it.toOverrideKey() }
                                    )

                                    if (draftMaskOption != IconMaskOption.NONE) {
                                        Column {
                                            Text(
                                                text = "Сила маски: ${(draftMaskIntensity * 100).toInt()}%",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = atelier.ink
                                            )
                                            Slider(
                                                value = draftMaskIntensity,
                                                valueRange = 0.15f..1.0f,
                                                onValueChange = { draftMaskIntensity = it },
                                                modifier = Modifier.testTag("icon_override_mask_slider")
                                            )
                                        }
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (draftPaddingDp < 0) "Отступ внутри: по теме (${metro.iconPaddingDp}dp)" else "Отступ внутри: ${draftPaddingDp}dp",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = atelier.ink
                                            )
                                            if (draftPaddingDp >= 0) {
                                                MetroOptionTileChip(
                                                    selected = false,
                                                    label = "По теме",
                                                    cornerDp = cornerDp,
                                                    onClick = { draftPaddingDp = AppIconOverride.INHERIT_PADDING_DP }
                                                )
                                            }
                                        }
                                        Slider(
                                            value = (if (draftPaddingDp < 0) metro.iconPaddingDp else draftPaddingDp).toFloat(),
                                            valueRange = AppIconOverride.MIN_PADDING_DP.toFloat()..AppIconOverride.MAX_PADDING_DP.toFloat(),
                                            onValueChange = { draftPaddingDp = it.toInt() },
                                            modifier = Modifier.testTag("icon_override_padding_slider")
                                        )
                                    }

                                    OutlinedTextField(
                                        value = draftLabel,
                                        onValueChange = { draftLabel = it },
                                        label = { Text("Своё название под иконкой") },
                                        placeholder = { Text(selectedApp.label) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    OutlinedTextField(
                                        value = draftBadge,
                                        onValueChange = { draftBadge = it.take(6) },
                                        label = { Text("Бейдж (до 6 символов, напр. PRO или NEW)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Text("Индивидуальный тон подложки:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            MetroOptionTileChip(
                                                selected = draftTintHex.isBlank(),
                                                label = "По теме",
                                                cornerDp = cornerDp,
                                                onClick = { draftTintHex = "" }
                                            )
                                        }
                                        items(ThemeCatalog.accentSwatches) { hex ->
                                            val chosen = draftTintHex.equals(hex, ignoreCase = true)
                                            Box(
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(parseHexColor(hex))
                                                    .border(if (chosen) 2.5.dp else 1.dp, atelier.ink, CircleShape)
                                                    .clickable { draftTintHex = hex },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (chosen) {
                                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassPillButton(
                                            text = "Своя картинка",
                                            icon = Icons.Default.AddPhotoAlternate,
                                            primary = false,
                                            height = 48.dp,
                                            onClick = {
                                                customIconPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (draftCustomImagePath.isNotBlank()) {
                                            LiquidGlassIconBadge(
                                                icon = Icons.Default.Delete,
                                                contentDescription = "Убрать картинку",
                                                onClick = { draftCustomImagePath = "" },
                                                size = 48.dp
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        LiquidGlassPillButton(
                                            text = "Сохранить значок",
                                            icon = Icons.Default.Check,
                                            primary = true,
                                            height = 48.dp,
                                            onClick = { onSaveAppOverride(draftOverride) },
                                            modifier = Modifier.weight(1f).testTag("save_app_icon_override")
                                        )
                                        LiquidGlassIconBadge(
                                            icon = Icons.Default.RestartAlt,
                                            contentDescription = "Сбросить",
                                            onClick = {
                                                draftLabel = ""
                                                draftBadge = ""
                                                draftTintHex = ""
                                                draftCustomImagePath = ""
                                                draftShape = ""
                                                draftMask = ""
                                                draftMaskIntensity = AppIconOverride.DEFAULT_MASK_INTENSITY
                                                draftPaddingDp = AppIconOverride.INHERIT_PADDING_DP
                                                onRemoveAppOverride(selectedApp.packageName)
                                            },
                                            size = 48.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StyledAppIconBadge(
    app: InstalledApp?,
    fallbackLabel: String,
    iconShape: IconShapeOption,
    iconTintMode: IconTintMode,
    backingStyle: IconBackingStyle,
    borderDp: Float,
    borderHex: String,
    paddingDp: Int,
    shadowEnabled: Boolean,
    iconScale: Float,
    override: AppIconOverride?,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val shape = resolveExtendedIconShape(override?.customShape, iconShape)
    val effectiveMask = override?.resolvedMask() ?: IconMaskOption.NONE
    val effectiveMaskIntensity = override?.clampedMaskIntensity() ?: AppIconOverride.DEFAULT_MASK_INTENSITY
    val effectivePaddingDp = override?.resolvedPaddingDp(paddingDp) ?: paddingDp
    val customBitmap = remember(override?.customImagePath) {
        val path = override?.customImagePath.orEmpty()
        if (path.isNotBlank() && File(path).exists()) {
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        } else null
    }
    val appBitmap = remember(app?.packageName, customBitmap) {
        customBitmap ?: runCatching { app?.icon?.toBitmap(128, 128)?.asImageBitmap() }.getOrNull()
    }
    val accentColor = remember(override?.tintHex, atelier.accent) {
        val hex = override?.tintHex.orEmpty()
        if (hex.isNotBlank()) parseHexColor(hex, atelier.accent) else atelier.accent
    }
    val filter = remember(iconTintMode, accentColor, customBitmap) {
        if (customBitmap != null && override?.tintHex.isNullOrBlank()) null
        else resolveBitmapColorFilter(iconTintMode, accentColor)
    }
    val backingBrush = when (backingStyle) {
        IconBackingStyle.NONE -> Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
        IconBackingStyle.SOLID_SURFACE -> Brush.linearGradient(listOf(atelier.surface, atelier.surface))
        IconBackingStyle.ACCENT_GRADIENT -> lumiaGradientBrush(accentColor)
        IconBackingStyle.FROSTED_GLASS -> Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f), accentColor.copy(alpha = 0.25f))
        )
        IconBackingStyle.INK_STAMP -> Brush.linearGradient(listOf(atelier.ink, atelier.ink.copy(alpha = 0.88f)))
    }
    val borderColor = if (borderHex.isNotBlank()) parseHexColor(borderHex, atelier.ink) else atelier.ink.copy(alpha = 0.45f)
    val outerSize = (54f * iconScale).coerceIn(38f, 70f).dp
    val innerSize = (outerSize - (effectivePaddingDp * 2).dp).coerceAtLeast(22.dp)
    val label = override?.customLabel?.ifBlank { null } ?: fallbackLabel

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(outerSize)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (shadowEnabled) Modifier.shadow(4.dp, shape) else Modifier)
                    .clip(shape)
                    .background(backingBrush)
                    .iconPackMaskOverlay(
                        mask = effectiveMask,
                        shape = shape,
                        accentColor = accentColor,
                        inkColor = atelier.ink,
                        intensity = effectiveMaskIntensity
                    )
                    .then(
                        if (borderDp > 0f) Modifier.border(borderDp.dp, borderColor, shape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (appBitmap != null) {
                    Image(
                        bitmap = appBitmap,
                        contentDescription = label,
                        colorFilter = filter,
                        modifier = Modifier.size(innerSize).clip(shape),
                        contentScale = if (customBitmap != null) ContentScale.Crop else ContentScale.Fit
                    )
                } else {
                    Text(
                        text = label.take(2).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (backingStyle == IconBackingStyle.ACCENT_GRADIENT || backingStyle == IconBackingStyle.INK_STAMP) {
                            Color.White
                        } else atelier.ink
                    )
                }
            }
            val badge = override?.badgeText.orEmpty()
            if (badge.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = atelier.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

private suspend fun saveCustomIconBitmap(context: Context, uri: Uri, packageName: String): String? {
    return withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return@withContext null
            val scaled = Bitmap.createScaledBitmap(raw, 192, 192, true)
            val dir = File(context.filesDir, "custom_icons").apply { mkdirs() }
            val safeName = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_") + ".png"
            val outFile = File(dir, safeName)
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            outFile.absolutePath
        }.getOrNull()
    }
}
