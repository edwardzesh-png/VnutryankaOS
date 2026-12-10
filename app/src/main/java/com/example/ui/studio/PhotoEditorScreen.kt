package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BlendStyle
import com.example.data.model.MaskShape
import com.example.data.model.parseHexColor
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.lumiaGradientBrush
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.viewmodel.PhotoEditorViewModel

private data class PhotoFilterPresetUi(
    val name: String,
    val hint: String,
    val swatchHex: String
)

@Composable
fun PhotoEditorScreen(
    viewModel: PhotoEditorViewModel,
    onBack: () -> Unit,
    onApplyAsWallpaper: (String) -> Unit,
    onOpenIconEditor: () -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val layers by viewModel.layers.collectAsStateWithLifecycle()
    val selectedLayerId by viewModel.selectedLayerId.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    val maskShape by viewModel.maskShape.collectAsStateWithLifecycle()
    val previewBitmap by viewModel.previewBitmap.collectAsStateWithLifecycle()
    val exportStatus by viewModel.exportStatus.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (layers.isEmpty()) {
            viewModel.loadDefaultSample(context, useSpotlight = true)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { viewModel.loadPhotoFromUri(context, it) }
    }

    var activeTab by remember { mutableIntStateOf(0) }
    var textInput by remember { mutableStateOf("ВНУТРЯНКА 2026") }
    var selectedTextHex by remember { mutableStateOf("#A6262E") }
    var selectedWashHex by remember { mutableStateOf("#2B3440") }
    var brushDrawEnabled by remember { mutableStateOf(false) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val currentStroke = remember { mutableStateListOf<Offset>() }

    var exportWidth by remember { mutableIntStateOf(2160) }
    var exportPng by remember { mutableStateOf(true) }

    val filterPresets = remember {
        listOf(
            PhotoFilterPresetUi("Оригинал", "Естественные цвета снимка", "#EAE5DB"),
            PhotoFilterPresetUi("Печать Б/Ч", "Чёрно-белый оттиск без полутонов", "#1E2024"),
            PhotoFilterPresetUi("Алый нуар", "Тёмные тени и тёплый красный акцент", "#A6262E"),
            PhotoFilterPresetUi("Тёплая плёнка", "Мягкий свет и золотистая плёнка", "#B86B2B"),
            PhotoFilterPresetUi("Архив 1986", "Спокойный винтаж с виньеткой", "#8C7A5B"),
            PhotoFilterPresetUi("Холодный сланец", "Строгий серо-синий тон", "#2B3440"),
            PhotoFilterPresetUi("Высокий ключ", "Светлый воздушный кадр", "#F5F2EB")
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Liquid Glass Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        modifier = Modifier.testTag("photo_back_button")
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("фотостудия и обои", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                        Text(
                            "Слои, 7 фильтров, жесты слоёв и обои",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Отменить",
                        onClick = { if (canUndo) viewModel.undo() },
                        size = 48.dp,
                        modifier = Modifier.alpha(if (canUndo) 1f else 0.38f).testTag("photo_undo_button")
                    )
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Повторить",
                        onClick = { if (canRedo) viewModel.redo() },
                        size = 48.dp,
                        modifier = Modifier.alpha(if (canRedo) 1f else 0.38f).testTag("photo_redo_button")
                    )
                    LiquidGlassIconBadge(
                        icon = Icons.Default.Apps,
                        contentDescription = "Редактор иконок",
                        onClick = onOpenIconEditor,
                        highlighted = true,
                        size = 48.dp,
                        modifier = Modifier.testTag("photo_open_icon_editor")
                    )
                    LiquidGlassPillButton(
                        text = "Фото",
                        icon = Icons.Default.AddPhotoAlternate,
                        primary = true,
                        height = 48.dp,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.width(106.dp).testTag("photo_picker_button")
                    )
                }
            }

            // Interactive Preview Canvas (Brush mask OR drag active layer!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(232.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(atelier.surface.copy(alpha = 0.85f))
                    .border(1.25.dp, atelier.ink.copy(alpha = 0.3f), RoundedCornerShape(18.dp))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(brushDrawEnabled, canvasSize) {
                        detectDragGestures(
                            onDragStart = { start ->
                                if (brushDrawEnabled) {
                                    currentStroke.clear()
                                    if (canvasSize.width > 0 && canvasSize.height > 0) {
                                        currentStroke.add(
                                            Offset(
                                                (start.x / canvasSize.width).coerceIn(0f, 1f),
                                                (start.y / canvasSize.height).coerceIn(0f, 1f)
                                            )
                                        )
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                    if (brushDrawEnabled) {
                                        currentStroke.add(
                                            Offset(
                                                (change.position.x / canvasSize.width).coerceIn(0f, 1f),
                                                (change.position.y / canvasSize.height).coerceIn(0f, 1f)
                                            )
                                        )
                                    } else {
                                        viewModel.moveSelectedLayerBy(
                                            dragAmount.x / canvasSize.width.toFloat(),
                                            dragAmount.y / canvasSize.height.toFloat()
                                        )
                                    }
                                }
                            },
                            onDragEnd = {
                                if (brushDrawEnabled) {
                                    viewModel.addFreehandStroke(currentStroke.toList())
                                    currentStroke.clear()
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                previewBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "Предпросмотр композиции",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                if (brushDrawEnabled) {
                    Surface(
                        color = atelier.secondaryAccent,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                    ) {
                        Text(
                            "Режим маски кистью: водите пальцем по фото",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (exportStatus != null) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    highlighted = true,
                    shape = RoundedCornerShape(14.dp),
                    onClick = { viewModel.clearExportStatus() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Text(
                        text = exportStatus.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = atelier.ink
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
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        0 to "Слои",
                        1 to "Фильтры",
                        2 to "Маски",
                        3 to "Экспорт"
                    ).forEach { (idx, title) ->
                        val active = activeTab == idx
                        LiquidGlassSurface(
                            tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                            shape = CircleShape,
                            highlighted = active,
                            onClick = {
                                activeTab = idx
                                if (idx != 2) brushDrawEnabled = false
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelMedium,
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Быстрое добавление слоёв", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                Text(
                                    "«+ Штамп» — печать @vnutryanka · «+ Тонировка» — цветовой слой выбранного тона · «Сцена» — вернуть базовое фото",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.68f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    LiquidGlassPillButton(
                                        text = "+ Штамп",
                                        primary = false,
                                        height = 48.dp,
                                        onClick = { viewModel.addWorkshopStampLayer(context) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidGlassPillButton(
                                        text = "+ Тон",
                                        primary = false,
                                        height = 48.dp,
                                        onClick = { viewModel.addColorWashLayer(selectedWashHex) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidGlassPillButton(
                                        text = "Сцена",
                                        primary = false,
                                        height = 48.dp,
                                        onClick = { viewModel.loadDefaultSample(context, useSpotlight = true) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Оттенок тонировки:", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                                    listOf("#2B3440", "#A6262E", "#B86B2B", "#2E7D62", "#3F4B8C").forEach { hex ->
                                        val isChosen = selectedWashHex == hex
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(hex))
                                                .border(if (isChosen) 2.5.dp else 1.dp, atelier.ink, CircleShape)
                                                .clickable { selectedWashHex = hex }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = textInput,
                                        onValueChange = { textInput = it },
                                        label = { Text("Надпись поверх фото (текстовый слой)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    LiquidGlassIconBadge(
                                        icon = Icons.Default.TextFields,
                                        contentDescription = "Добавить текст",
                                        highlighted = true,
                                        size = 52.dp,
                                        onClick = { viewModel.addTextInkLayer(textInput, selectedTextHex) }
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Цвет текста:", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                                    listOf("#A6262E", "#141518", "#F5F2EB", "#2D89EF", "#D97706", "#2E7D62").forEach { hex ->
                                        val isChosen = selectedTextHex == hex
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(parseHexColor(hex))
                                                .border(if (isChosen) 2.5.dp else 1.dp, atelier.ink, CircleShape)
                                                .clickable {
                                                    selectedTextHex = hex
                                                    viewModel.updateSelectedColor(hex)
                                                }
                                        )
                                    }
                                }
                            }
                        }

                        items(layers, key = { it.id }) { layer ->
                            val selected = layer.id == selectedLayerId
                            LiquidGlassSurface(
                                tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(16.dp),
                                highlighted = selected,
                                onClick = { viewModel.selectLayer(layer.id) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(layer.name, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                                        Text("${layer.blendStyle.label} · ${(layer.opacity * 100).toInt()}% · ${(layer.scale * 100).toInt()}% · ${layer.rotationDeg.toInt()}°", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                                    }
                                    Row {
                                        IconButton(onClick = { viewModel.toggleLayerVisibility(layer.id) }) {
                                            Icon(
                                                if (layer.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                contentDescription = "Видимость"
                                            )
                                        }
                                        IconButton(onClick = { viewModel.moveLayerUp(layer.id) }) {
                                            Icon(Icons.Default.ArrowUpward, contentDescription = "Выше")
                                        }
                                        IconButton(onClick = { viewModel.deleteLayer(layer.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = atelier.secondaryAccent)
                                        }
                                    }
                                }
                            }
                        }

                        val activeLayer = layers.firstOrNull { it.id == selectedLayerId }
                        if (activeLayer != null) {
                            item {
                                LiquidGlassSurface(
                                    tier = LiquidGlassTier.CARD,
                                    shape = RoundedCornerShape(18.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(14.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Непрозрачность слоя: ${(activeLayer.opacity * 100).toInt()}%", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        Slider(
                                            value = activeLayer.opacity,
                                            onValueChange = { viewModel.updateSelectedOpacity(it) }
                                        )
                                        Text("Масштаб слоя: ${(activeLayer.scale * 100).toInt()}% (или перетащите слой пальцем по превью)", style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        Slider(
                                            value = activeLayer.scale,
                                            valueRange = 0.3f..2.2f,
                                            onValueChange = { viewModel.updateSelectedLayerTransform(scale = it) }
                                        )
                                        Text("Поворот слоя: ${activeLayer.rotationDeg.toInt()}°", style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        Slider(
                                            value = activeLayer.rotationDeg,
                                            valueRange = -180f..180f,
                                            onValueChange = { viewModel.updateSelectedLayerTransform(rotationDeg = it) }
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            LiquidGlassPillButton(
                                                text = "+90°",
                                                icon = Icons.Default.RotateRight,
                                                primary = false,
                                                height = 48.dp,
                                                onClick = { viewModel.updateSelectedLayerTransform(rotationDeg = activeLayer.rotationDeg + 90f) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            LiquidGlassPillButton(
                                                text = "Отразить",
                                                icon = Icons.Default.Flip,
                                                primary = false,
                                                height = 48.dp,
                                                onClick = { viewModel.updateSelectedLayerTransform(flipHorizontal = !activeLayer.flipHorizontal) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text("Режим наложения", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(BlendStyle.entries) { blend ->
                                                MetroOptionTileChip(
                                                    selected = activeLayer.blendStyle == blend,
                                                    label = blend.label,
                                                    cornerDp = 12,
                                                    onClick = { viewModel.updateSelectedBlend(blend) }
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${activeLayer.blendStyle.label}: ${activeLayer.blendStyle.hint}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = atelier.accent
                                        )
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("7 цветовых фильтров мастерской", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                                Text(
                                    "Нажмите на карточку фильтра для быстрого результата или подкрутите свет и контраст вручную ниже",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.68f)
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filterPresets) { preset ->
                                        val selected = filterState.presetName == preset.name
                                        LiquidGlassSurface(
                                            tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                                            shape = RoundedCornerShape(16.dp),
                                            highlighted = selected,
                                            onClick = { viewModel.applyFilterPreset(preset.name) },
                                            modifier = Modifier.width(138.dp),
                                            contentPadding = PaddingValues(10.dp)
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(22.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(lumiaGradientBrush(parseHexColor(preset.swatchHex)))
                                                        .border(0.8.dp, atelier.ink.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                                                )
                                                Text(
                                                    text = preset.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = atelier.ink,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = preset.hint,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = atelier.ink.copy(alpha = 0.72f),
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Text("Экспозиция (яркость): ${"%.2f".format(filterState.exposure)}", color = atelier.ink)
                            Slider(value = filterState.exposure, valueRange = -1f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(exposure = v) } })
                            Text("Контраст (чёткость теней): ${"%.2f".format(filterState.contrast)}", color = atelier.ink)
                            Slider(value = filterState.contrast, valueRange = 0.5f..2.0f, onValueChange = { v -> viewModel.updateFilter { it.copy(contrast = v) } })
                            Text("Резкость / микроконтраст: ${(filterState.sharpness * 100).toInt()}%", color = atelier.ink)
                            Slider(value = filterState.sharpness, valueRange = 0f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(sharpness = v) } })
                            Text("Насыщенность цвета: ${"%.2f".format(filterState.saturation)}", color = atelier.ink)
                            Slider(value = filterState.saturation, valueRange = 0f..2.0f, onValueChange = { v -> viewModel.updateFilter { it.copy(saturation = v) } })
                            Text("Теплота оттенка: ${"%.2f".format(filterState.warmth)}", color = atelier.ink)
                            Slider(value = filterState.warmth, valueRange = -1f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(warmth = v) } })
                            Text("Тон (зелёный / маджента): ${"%.2f".format(filterState.tint)}", color = atelier.ink)
                            Slider(value = filterState.tint, valueRange = -1f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(tint = v) } })
                            Text("Виньетка (затемнение краёв): ${(filterState.vignette * 100).toInt()}%", color = atelier.ink)
                            Slider(value = filterState.vignette, valueRange = 0f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(vignette = v) } })
                            Text("Зерно плёнки (растр): ${(filterState.grain * 100).toInt()}%", color = atelier.ink)
                            Slider(value = filterState.grain, valueRange = 0f..1f, onValueChange = { v -> viewModel.updateFilter { it.copy(grain = v) } })
                        }
                    }

                    2 -> {
                        item {
                            Text("Маска обрезки и кисть", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                            Text(
                                "Фигурная маска аккуратно вырезает центр композиции, а «Кисть» позволяет выделить область пальцем по фото",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink.copy(alpha = 0.68f)
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val options = listOf(
                                    MaskShape.NONE to "Без маски",
                                    MaskShape.CIRCLE to "Круг",
                                    MaskShape.STAMP_RING to "Печать",
                                    MaskShape.VIGNETTE_FADE to "Мягкие края",
                                    MaskShape.FREEHAND_BRUSH to "Кисть"
                                )
                                items(options) { (shape, label) ->
                                    MetroOptionTileChip(
                                        selected = maskShape == shape,
                                        label = label,
                                        cornerDp = 2,
                                        onClick = {
                                            viewModel.setMaskShape(shape)
                                            brushDrawEnabled = shape == MaskShape.FREEHAND_BRUSH
                                        }
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                LiquidGlassPillButton(
                                    text = if (brushDrawEnabled) "Выключить кисть" else "Рисовать маску",
                                    primary = brushDrawEnabled,
                                    height = 48.dp,
                                    onClick = { brushDrawEnabled = !brushDrawEnabled },
                                    modifier = Modifier.weight(1f)
                                )
                                LiquidGlassPillButton(
                                    text = "Сбросить маску",
                                    primary = false,
                                    height = 48.dp,
                                    onClick = { viewModel.clearFreehandMask(); brushDrawEnabled = false },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    else -> {
                        item {
                            Text("Поставить на обои или сохранить", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                            Text(
                                "Готовое изображение можно сразу сделать фоном рабочего стола под плитками Lumia или сохранить в галерею в высоком качестве",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink.copy(alpha = 0.7f)
                            )
                            Spacer(Modifier.height(8.dp))

                            LiquidGlassPillButton(
                                text = "Поставить как обои рабочего стола",
                                icon = Icons.Default.Wallpaper,
                                primary = true,
                                height = 52.dp,
                                onClick = {
                                    viewModel.exportHighResolution(
                                        context = context,
                                        targetWidth = exportWidth,
                                        formatPng = exportPng,
                                        saveToGallery = false,
                                        onSavedLocalPath = onApplyAsWallpaper
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("export_wallpaper_button")
                            )

                            Spacer(Modifier.height(10.dp))
                            Text("Разрешение итогового файла:", color = atelier.ink)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(1080 to "Full HD 1080p", 2160 to "2K Студия", 3840 to "4K Ультра")) { (w, label) ->
                                    MetroOptionTileChip(
                                        selected = exportWidth == w,
                                        label = label,
                                        cornerDp = 12,
                                        onClick = { exportWidth = w }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Формат файла:", color = atelier.ink)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetroOptionTileChip(selected = exportPng, label = "PNG (без сжатия)", cornerDp = 12, onClick = { exportPng = true })
                                MetroOptionTileChip(selected = !exportPng, label = "JPEG 95%", cornerDp = 12, onClick = { exportPng = false })
                            }
                            Spacer(Modifier.height(10.dp))
                            LiquidGlassPillButton(
                                text = "Сохранить в галерею (${exportWidth}px)",
                                icon = Icons.Default.Download,
                                primary = false,
                                height = 48.dp,
                                onClick = {
                                    viewModel.exportHighResolution(
                                        context = context,
                                        targetWidth = exportWidth,
                                        formatPng = exportPng,
                                        saveToGallery = true
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().testTag("export_gallery_button")
                            )
                        }
                    }
                }
            }
        }
    }
}
