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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.IconBackingStyle
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.VisualIconFilterRow
import com.example.ui.launcher.VisualIconShapeRow
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveBitmapColorFilter
import com.example.ui.launcher.resolveComposeIconShape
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
    var selectedPackage by remember(installedApps) { mutableStateOf(installedApps.firstOrNull()?.packageName ?: "") }

    val selectedApp = installedApps.firstOrNull { it.packageName == selectedPackage } ?: installedApps.firstOrNull()
    val existingOverride = selectedApp?.let { metro.iconOverrides[it.packageName] }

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
                            customImagePath = savedPath
                        )
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = atelier.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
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
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.ink),
                    modifier = Modifier.size(48.dp).testTag("icon_editor_back")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                    }
                }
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

            // Pivot Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                listOf(0 to "общий стиль", 1 to "отдельные приложения").forEach { (idx, title) ->
                    val active = selectedTab == idx
                    Column(
                        modifier = Modifier
                            .clickable { selectedTab = idx }
                            .testTag("icon_editor_tab_$idx")
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.35f),
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                        if (active) {
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.width(44.dp).height(3.dp).background(atelier.accent))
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
                    Surface(
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.hairline),
                        modifier = Modifier.fillMaxWidth().testTag("icon_editor_preview_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Surface(
                            shape = RoundedCornerShape(cornerDp.dp),
                            color = atelier.surface,
                            border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth().testTag("icon_batch_constructor_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            selected = false,
                                            label = "Сбросить штучные (${metro.iconOverrides.size})",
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
                        Surface(
                            shape = RoundedCornerShape(cornerDp.dp),
                            color = atelier.surface,
                            border = BorderStroke(1.dp, atelier.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                        Surface(
                            shape = RoundedCornerShape(cornerDp.dp),
                            color = atelier.surface,
                            border = BorderStroke(1.dp, atelier.hairline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                    // Per-App Custom Icons & Badges
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Найти приложение для смены значка...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(cornerDp.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    val filteredApps = installedApps.filter {
                        searchQuery.isBlank() || it.label.contains(searchQuery, ignoreCase = true)
                    }.take(30)

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filteredApps, key = { it.packageName }) { app ->
                                val chosen = app.packageName == selectedApp?.packageName
                                val hasOverride = metro.iconOverrides.containsKey(app.packageName)
                                Surface(
                                    onClick = { selectedPackage = app.packageName },
                                    shape = RoundedCornerShape(cornerDp.dp),
                                    color = if (chosen) atelier.primary.copy(alpha = 0.14f) else atelier.surface,
                                    border = BorderStroke(if (chosen) 2.dp else 1.dp, if (chosen) atelier.primary else if (hasOverride) atelier.accent else atelier.hairline),
                                    modifier = Modifier.width(86.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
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
                            Surface(
                                shape = RoundedCornerShape(cornerDp.dp),
                                color = atelier.surface,
                                border = BorderStroke(1.2.dp, atelier.primary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().testTag("icon_override_editor_card")
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                            iconScale = 1.05f,
                                            override = AppIconOverride(
                                                packageName = selectedApp.packageName,
                                                customLabel = draftLabel,
                                                tintHex = draftTintHex,
                                                badgeText = draftBadge,
                                                customImagePath = draftCustomImagePath
                                            )
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(selectedApp.label, style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                                            Text(selectedApp.packageName, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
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
                                        OutlinedButton(
                                            onClick = {
                                                customIconPicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(cornerDp.dp),
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Своя картинка", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        if (draftCustomImagePath.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = { draftCustomImagePath = "" },
                                                shape = RoundedCornerShape(cornerDp.dp),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Icon(Icons.Default.Delete, contentDescription = "Убрать картинку")
                                            }
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                onSaveAppOverride(
                                                    AppIconOverride(
                                                        packageName = selectedApp.packageName,
                                                        customLabel = draftLabel.trim(),
                                                        tintHex = draftTintHex,
                                                        badgeText = draftBadge.trim().take(6),
                                                        customImagePath = draftCustomImagePath
                                                    )
                                                )
                                            },
                                            shape = RoundedCornerShape(cornerDp.dp),
                                            modifier = Modifier.weight(1f).height(48.dp).testTag("save_app_icon_override")
                                        ) {
                                            Text("Сохранить значок")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                draftLabel = ""
                                                draftBadge = ""
                                                draftTintHex = ""
                                                draftCustomImagePath = ""
                                                onRemoveAppOverride(selectedApp.packageName)
                                            },
                                            shape = RoundedCornerShape(cornerDp.dp),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Icon(Icons.Default.RestartAlt, contentDescription = "Сбросить")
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
    val shape = resolveComposeIconShape(iconShape)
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
    val innerSize = (outerSize - (paddingDp * 2).dp).coerceAtLeast(22.dp)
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
