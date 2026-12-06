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
        containerColor = atelier.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Metro Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(2.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.ink),
                        modifier = Modifier.size(42.dp).testTag("photo_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("фотостудия и обои", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                        Text(
                            "Слои, 7 фильтров, жесты слоёв и обои",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.undo() },
                        enabled = canUndo,
                        modifier = Modifier.size(40.dp).testTag("photo_undo_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Undo,
                            contentDescription = "Отменить",
                            tint = if (canUndo) atelier.ink else atelier.ink.copy(alpha = 0.28f)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.redo() },
                        enabled = canRedo,
                        modifier = Modifier.size(40.dp).testTag("photo_redo_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Redo,
                            contentDescription = "Повторить",
                            tint = if (canRedo) atelier.ink else atelier.ink.copy(alpha = 0.28f)
                        )
                    }
                    IconButton(
                        onClick = onOpenIconEditor,
                        modifier = Modifier.size(40.dp).testTag("photo_open_icon_editor")
                    ) {
                        Icon(Icons.Default.Apps, contentDescription = "Редактор иконок", tint = atelier.primary)
                    }
                    Surface(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(2.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(2.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                            .testTag("photo_picker_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Выбрать фото", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Фото", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Interactive Preview Canvas (Brush mask OR drag active layer!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(atelier.surface)
                    .border(1.5.dp, atelier.ink, RoundedCornerShape(2.dp))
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
                Surface(
                    color = atelier.ink,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clickable { viewModel.clearExportStatus() },
                    shape = RoundedCornerShape(2.dp)
                ) {
                    Text(
                        text = exportStatus.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = atelier.background,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Metro Pivot Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                listOf(
                    0 to "слои",
                    1 to "фильтры",
                    2 to "маски",
                    3 to "обои/экспорт"
                ).forEach { (idx, title) ->
                    val active = activeTab == idx
                    Column(
                        modifier = Modifier.clickable {
                            activeTab = idx
                            if (idx != 2) brushDrawEnabled = false
                        }
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.35f),
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                        )
                        if (active) {
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.width(34.dp).height(3.dp).background(atelier.accent))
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
                                    OutlinedButton(
                                        onClick = { viewModel.addWorkshopStampLayer(context) },
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+ Штамп")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.addColorWashLayer(selectedWashHex) },
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+ Тонировка")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.loadDefaultSample(context, useSpotlight = true) },
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Сцена")
                                    }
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
                                        shape = RoundedCornerShape(2.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        onClick = { viewModel.addTextInkLayer(textInput, selectedTextHex) },
                                        shape = RoundedCornerShape(2.dp),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .height(52.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(lumiaGradientBrush(atelier.accent))
                                    ) {
                                        Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.TextFields, contentDescription = "Добавить текст", tint = Color.White)
                                        }
                                    }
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
                            Surface(
                                onClick = { viewModel.selectLayer(layer.id) },
                                shape = RoundedCornerShape(2.dp),
                                color = atelier.surface,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) atelier.accent else atelier.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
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
                                Surface(
                                    shape = RoundedCornerShape(2.dp),
                                    color = atelier.surface,
                                    border = BorderStroke(1.dp, atelier.hairline),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                            OutlinedButton(
                                                onClick = { viewModel.updateSelectedLayerTransform(rotationDeg = activeLayer.rotationDeg + 90f) },
                                                shape = RoundedCornerShape(2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.RotateRight, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("+90°")
                                            }
                                            OutlinedButton(
                                                onClick = { viewModel.updateSelectedLayerTransform(flipHorizontal = !activeLayer.flipHorizontal) },
                                                shape = RoundedCornerShape(2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Отразить")
                                            }
                                        }
                                        Text("Режим наложения", color = atelier.ink, fontWeight = FontWeight.SemiBold)
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            items(BlendStyle.entries) { blend ->
                                                MetroOptionTileChip(
                                                    selected = activeLayer.blendStyle == blend,
                                                    label = blend.label,
                                                    cornerDp = 2,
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
                                        Surface(
                                            onClick = { viewModel.applyFilterPreset(preset.name) },
                                            shape = RoundedCornerShape(2.dp),
                                            color = if (selected) atelier.accent else atelier.surface,
                                            border = BorderStroke(1.dp, if (selected) atelier.accent else atelier.hairline),
                                            modifier = Modifier.width(134.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(22.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(lumiaGradientBrush(parseHexColor(preset.swatchHex)))
                                                        .border(0.8.dp, atelier.ink.copy(alpha = 0.25f), RoundedCornerShape(2.dp))
                                                )
                                                Text(
                                                    text = preset.name,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (selected) Color.White else atelier.ink,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = preset.hint,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) Color.White.copy(alpha = 0.84f) else atelier.ink.copy(alpha = 0.68f),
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
                                OutlinedButton(
                                    onClick = { brushDrawEnabled = !brushDrawEnabled },
                                    shape = RoundedCornerShape(2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(if (brushDrawEnabled) "Выключить кисть" else "Рисовать маску")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.clearFreehandMask(); brushDrawEnabled = false },
                                    shape = RoundedCornerShape(2.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Сбросить маску")
                                }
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

                            Surface(
                                onClick = {
                                    viewModel.exportHighResolution(
                                        context = context,
                                        targetWidth = exportWidth,
                                        formatPng = exportPng,
                                        saveToGallery = false,
                                        onSavedLocalPath = onApplyAsWallpaper
                                    )
                                },
                                shape = RoundedCornerShape(2.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(lumiaGradientBrush(atelier.accent))
                                    .testTag("export_wallpaper_button")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color.White)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Поставить как обои рабочего стола", color = Color.White, style = MaterialTheme.typography.titleSmall)
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Text("Разрешение итогового файла:", color = atelier.ink)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf(1080 to "Full HD 1080p", 2160 to "2K Студия", 3840 to "4K Ультра")) { (w, label) ->
                                    MetroOptionTileChip(
                                        selected = exportWidth == w,
                                        label = label,
                                        cornerDp = 2,
                                        onClick = { exportWidth = w }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Формат файла:", color = atelier.ink)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MetroOptionTileChip(selected = exportPng, label = "PNG (без сжатия)", cornerDp = 2, onClick = { exportPng = true })
                                MetroOptionTileChip(selected = !exportPng, label = "JPEG 95%", cornerDp = 2, onClick = { exportPng = false })
                            }
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    viewModel.exportHighResolution(
                                        context = context,
                                        targetWidth = exportWidth,
                                        formatPng = exportPng,
                                        saveToGallery = true
                                    )
                                },
                                shape = RoundedCornerShape(2.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_gallery_button")
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Сохранить в галерею (${exportWidth}px)")
                            }
                        }
                    }
                }
            }
        }
    }
}
