package com.example.viewmodel

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.model.BlendStyle
import com.example.data.model.EditorLayer
import com.example.data.model.LayerKind
import com.example.data.model.MaskShape
import com.example.data.model.PhotoFilterState
import com.example.data.model.parseHexColor
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class PhotoEditorViewModel : ViewModel() {

    private val _layers = MutableStateFlow<List<EditorLayer>>(emptyList())
    val layers: StateFlow<List<EditorLayer>> = _layers.asStateFlow()

    private val _selectedLayerId = MutableStateFlow<String?>(null)
    val selectedLayerId: StateFlow<String?> = _selectedLayerId.asStateFlow()

    private val _filterState = MutableStateFlow(PhotoFilterState())
    val filterState: StateFlow<PhotoFilterState> = _filterState.asStateFlow()

    private val _maskShape = MutableStateFlow(MaskShape.NONE)
    val maskShape: StateFlow<MaskShape> = _maskShape.asStateFlow()

    private val _freehandMaskStrokes = MutableStateFlow<List<List<Offset>>>(emptyList())
    val freehandMaskStrokes: StateFlow<List<List<Offset>>> = _freehandMaskStrokes.asStateFlow()

    private val _previewBitmap = MutableStateFlow<Bitmap?>(null)
    val previewBitmap: StateFlow<Bitmap?> = _previewBitmap.asStateFlow()

    private val _exportStatus = MutableStateFlow<String?>(null)
    val exportStatus: StateFlow<String?> = _exportStatus.asStateFlow()

    private data class EditorSnapshot(
        val layers: List<EditorLayer>,
        val filterState: PhotoFilterState,
        val maskShape: MaskShape,
        val strokes: List<List<Offset>>
    )

    private val undoStack = ArrayDeque<EditorSnapshot>()
    private val redoStack = ArrayDeque<EditorSnapshot>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private fun pushHistory() {
        if (_layers.value.isEmpty()) return
        undoStack.addLast(
            EditorSnapshot(
                layers = _layers.value,
                filterState = _filterState.value,
                maskShape = _maskShape.value,
                strokes = _freehandMaskStrokes.value
            )
        )
        if (undoStack.size > 20) undoStack.removeFirst()
        redoStack.clear()
        syncHistoryFlags()
    }

    private fun syncHistoryFlags() {
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
    }

    fun undo() {
        val prev = undoStack.removeLastOrNull() ?: return
        redoStack.addLast(
            EditorSnapshot(
                layers = _layers.value,
                filterState = _filterState.value,
                maskShape = _maskShape.value,
                strokes = _freehandMaskStrokes.value
            )
        )
        _layers.value = prev.layers
        _filterState.value = prev.filterState
        _maskShape.value = prev.maskShape
        _freehandMaskStrokes.value = prev.strokes
        if (_selectedLayerId.value !in prev.layers.map { it.id }) {
            _selectedLayerId.value = prev.layers.firstOrNull()?.id
        }
        syncHistoryFlags()
        rerenderPreview()
    }

    fun redo() {
        val next = redoStack.removeLastOrNull() ?: return
        undoStack.addLast(
            EditorSnapshot(
                layers = _layers.value,
                filterState = _filterState.value,
                maskShape = _maskShape.value,
                strokes = _freehandMaskStrokes.value
            )
        )
        _layers.value = next.layers
        _filterState.value = next.filterState
        _maskShape.value = next.maskShape
        _freehandMaskStrokes.value = next.strokes
        if (_selectedLayerId.value !in next.layers.map { it.id }) {
            _selectedLayerId.value = next.layers.firstOrNull()?.id
        }
        syncHistoryFlags()
        rerenderPreview()
    }

    fun loadDefaultSample(context: Context, useSpotlight: Boolean = true) {
        viewModelScope.launch {
            val resId = if (useSpotlight) R.drawable.img_vnutryanka_spotlight else R.drawable.img_vnutryanka_stamp
            val bmp = withContext(Dispatchers.IO) {
                BitmapFactory.decodeResource(context.resources, resId)
            }
            if (bmp != null) {
                val base = EditorLayer(
                    id = "base_" + UUID.randomUUID().toString().take(6),
                    name = if (useSpotlight) "Сцена Внутрянки" else "Штамп Внутрянки",
                    kind = LayerKind.PHOTO,
                    bitmap = bmp
                )
                val stampBmp = withContext(Dispatchers.IO) {
                    BitmapFactory.decodeResource(context.resources, R.drawable.img_vnutryanka_stamp)
                }
                val initialLayers = buildList {
                    add(base)
                    if (stampBmp != null && useSpotlight) {
                        add(
                            EditorLayer(
                                id = "sticker_stamp",
                                name = "Штамп EST. 2026",
                                kind = LayerKind.STICKER,
                                bitmap = stampBmp,
                                opacity = 0.72f,
                                blendStyle = BlendStyle.MULTIPLY,
                                scale = 0.42f,
                                offsetXFraction = 0.78f,
                                offsetYFraction = 0.22f
                            )
                        )
                    }
                }
                _layers.value = initialLayers
                _selectedLayerId.value = base.id
                rerenderPreview()
            }
        }
    }

    fun loadPhotoFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val bmp = withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
            if (bmp != null) {
                pushHistory()
                val newLayer = EditorLayer(
                    id = "photo_" + UUID.randomUUID().toString().take(6),
                    name = "Фотослой",
                    kind = LayerKind.PHOTO,
                    bitmap = bmp
                )
                _layers.value = listOf(newLayer) + _layers.value.filter { it.kind != LayerKind.PHOTO }
                _selectedLayerId.value = newLayer.id
                rerenderPreview()
            } else {
                _exportStatus.value = "Не удалось декодировать изображение"
            }
        }
    }

    fun addTextInkLayer(text: String, colorHex: String) {
        pushHistory()
        val clean = text.trim().take(60).ifBlank { "ВНУТРЯНКА" }
        val layer = EditorLayer(
            id = "txt_" + UUID.randomUUID().toString().take(6),
            name = "Текст: $clean",
            kind = LayerKind.TEXT_INK,
            textContent = clean,
            colorHex = colorHex,
            offsetXFraction = 0.5f,
            offsetYFraction = 0.82f
        )
        _layers.value = _layers.value + layer
        _selectedLayerId.value = layer.id
        rerenderPreview()
    }

    fun addColorWashLayer(colorHex: String) {
        pushHistory()
        val layer = EditorLayer(
            id = "wash_" + UUID.randomUUID().toString().take(6),
            name = "Тонировка $colorHex",
            kind = LayerKind.COLOR_WASH,
            colorHex = colorHex,
            opacity = 0.35f,
            blendStyle = BlendStyle.OVERLAY
        )
        _layers.value = _layers.value + layer
        _selectedLayerId.value = layer.id
        rerenderPreview()
    }

    fun addWorkshopStampLayer(context: Context) {
        viewModelScope.launch {
            val stampBmp = withContext(Dispatchers.IO) {
                BitmapFactory.decodeResource(context.resources, R.drawable.img_vnutryanka_stamp)
            } ?: return@launch
            pushHistory()
            val layer = EditorLayer(
                id = "stamp_" + UUID.randomUUID().toString().take(6),
                name = "Печать Внутрянки",
                kind = LayerKind.STICKER,
                bitmap = stampBmp,
                opacity = 0.8f,
                blendStyle = BlendStyle.MULTIPLY,
                scale = 0.45f
            )
            _layers.value = _layers.value + layer
            _selectedLayerId.value = layer.id
            rerenderPreview()
        }
    }

    fun selectLayer(id: String) {
        _selectedLayerId.value = id
    }

    fun toggleLayerVisibility(id: String) {
        pushHistory()
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(visible = !it.visible) else it
        }
        rerenderPreview()
    }

    fun updateSelectedOpacity(opacity: Float) {
        val id = _selectedLayerId.value ?: return
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(opacity = opacity.coerceIn(0f, 1f)) else it
        }
        rerenderPreview()
    }

    fun updateSelectedBlend(blendStyle: BlendStyle) {
        val id = _selectedLayerId.value ?: return
        pushHistory()
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(blendStyle = blendStyle) else it
        }
        rerenderPreview()
    }

    fun updateSelectedLayerTransform(
        scale: Float? = null,
        rotationDeg: Float? = null,
        flipHorizontal: Boolean? = null,
        flipVertical: Boolean? = null,
        offsetXFraction: Float? = null,
        offsetYFraction: Float? = null
    ) {
        val id = _selectedLayerId.value ?: return
        _layers.value = _layers.value.map { layer ->
            if (layer.id != id) layer
            else layer.copy(
                scale = (scale ?: layer.scale).coerceIn(0.25f, 2.5f),
                rotationDeg = (rotationDeg ?: layer.rotationDeg) % 360f,
                flipHorizontal = flipHorizontal ?: layer.flipHorizontal,
                flipVertical = flipVertical ?: layer.flipVertical,
                offsetXFraction = (offsetXFraction ?: layer.offsetXFraction).coerceIn(0.05f, 0.95f),
                offsetYFraction = (offsetYFraction ?: layer.offsetYFraction).coerceIn(0.05f, 0.95f)
            )
        }
        rerenderPreview()
    }

    fun moveSelectedLayerBy(deltaXFraction: Float, deltaYFraction: Float) {
        val id = _selectedLayerId.value ?: return
        val selected = _layers.value.firstOrNull { it.id == id } ?: return
        if (selected.kind == LayerKind.COLOR_WASH) return
        _layers.value = _layers.value.map { layer ->
            if (layer.id != id) layer
            else layer.copy(
                offsetXFraction = (layer.offsetXFraction + deltaXFraction).coerceIn(0.05f, 0.95f),
                offsetYFraction = (layer.offsetYFraction + deltaYFraction).coerceIn(0.05f, 0.95f)
            )
        }
        rerenderPreview()
    }

    fun updateSelectedColor(colorHex: String) {
        val id = _selectedLayerId.value ?: return
        pushHistory()
        _layers.value = _layers.value.map {
            if (it.id == id) it.copy(colorHex = colorHex) else it
        }
        rerenderPreview()
    }

    fun moveLayerUp(id: String) {
        val list = _layers.value.toMutableList()
        val idx = list.indexOfFirst { it.id == id }
        if (idx in 0 until list.lastIndex) {
            pushHistory()
            val item = list.removeAt(idx)
            list.add(idx + 1, item)
            _layers.value = list
            rerenderPreview()
        }
    }

    fun deleteLayer(id: String) {
        if (_layers.value.size <= 1) return
        pushHistory()
        _layers.value = _layers.value.filterNot { it.id == id }
        if (_selectedLayerId.value == id) {
            _selectedLayerId.value = _layers.value.firstOrNull()?.id
        }
        rerenderPreview()
    }

    fun updateFilter(transform: (PhotoFilterState) -> PhotoFilterState) {
        _filterState.value = transform(_filterState.value)
        rerenderPreview()
    }

    fun applyFilterPreset(presetName: String) {
        pushHistory()
        _filterState.value = when (presetName) {
            "Печать Б/Ч" -> PhotoFilterState(exposure = 0.08f, contrast = 1.45f, saturation = 0f, warmth = -0.1f, vignette = 0.25f, grain = 0.22f, sharpness = 0.35f, presetName = presetName)
            "Алый нуар" -> PhotoFilterState(exposure = -0.12f, contrast = 1.38f, saturation = 1.25f, warmth = 0.2f, tint = 0.14f, vignette = 0.55f, grain = 0.18f, sharpness = 0.25f, presetName = presetName)
            "Тёплая плёнка" -> PhotoFilterState(exposure = 0.06f, contrast = 1.12f, saturation = 1.15f, warmth = 0.35f, vignette = 0.22f, grain = 0.16f, sharpness = 0.12f, presetName = presetName)
            "Архив 1986" -> PhotoFilterState(exposure = 0.04f, contrast = 0.92f, saturation = 0.6f, warmth = 0.32f, tint = -0.1f, vignette = 0.35f, grain = 0.35f, presetName = presetName)
            "Холодный сланец" -> PhotoFilterState(exposure = -0.04f, contrast = 1.24f, saturation = 0.7f, warmth = -0.35f, tint = -0.12f, vignette = 0.30f, grain = 0.12f, sharpness = 0.3f, presetName = presetName)
            "Высокий ключ" -> PhotoFilterState(exposure = 0.26f, contrast = 1.10f, saturation = 0.85f, warmth = 0.05f, vignette = 0.05f, grain = 0.06f, sharpness = 0.15f, presetName = presetName)
            else -> PhotoFilterState(presetName = "Оригинал")
        }
        rerenderPreview()
    }

    fun setMaskShape(shape: MaskShape) {
        pushHistory()
        _maskShape.value = shape
        rerenderPreview()
    }

    fun addFreehandStroke(points: List<Offset>) {
        if (points.size >= 2) {
            pushHistory()
            _freehandMaskStrokes.value = _freehandMaskStrokes.value + listOf(points)
            _maskShape.value = MaskShape.FREEHAND_BRUSH
            rerenderPreview()
        }
    }

    fun clearFreehandMask() {
        pushHistory()
        _freehandMaskStrokes.value = emptyList()
        if (_maskShape.value == MaskShape.FREEHAND_BRUSH) {
            _maskShape.value = MaskShape.NONE
        }
        rerenderPreview()
    }

    fun clearExportStatus() {
        _exportStatus.value = null
    }

    fun exportHighResolution(
        context: Context,
        targetWidth: Int,
        formatPng: Boolean,
        saveToGallery: Boolean,
        onSavedLocalPath: ((String) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _exportStatus.value = "Рендеринг в высоком разрешении..."
            val result = withContext(Dispatchers.Default) {
                val rendered = renderCompositeBitmap(targetWidth = targetWidth)
                    ?: return@withContext Result.failure<String>(IllegalStateException("Нет слоёв для экспорта"))
                withContext(Dispatchers.IO) {
                    runCatching {
                        val ext = if (formatPng) "png" else "jpg"
                        val mime = if (formatPng) "image/png" else "image/jpeg"
                        val compressFormat = if (formatPng) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
                        val quality = if (formatPng) 100 else 95
                        val fileName = "vnutryanka_${System.currentTimeMillis()}.$ext"

                        val localDir = File(context.filesDir, "projects").apply { mkdirs() }
                        val localFile = File(localDir, fileName)
                        FileOutputStream(localFile).use { out ->
                            rendered.compress(compressFormat, quality, out)
                        }

                        if (saveToGallery) {
                            val values = ContentValues().apply {
                                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                                put(MediaStore.Images.Media.MIME_TYPE, mime)
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Vnutryanka")
                                    put(MediaStore.Images.Media.IS_PENDING, 1)
                                }
                            }
                            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                            if (uri != null) {
                                context.contentResolver.openOutputStream(uri)?.use { out ->
                                    rendered.compress(compressFormat, quality, out)
                                }
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    values.clear()
                                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                                    context.contentResolver.update(uri, values, null, null)
                                }
                            }
                        }
                        localFile.absolutePath
                    }
                }
            }
            if (result.isSuccess) {
                val path = result.getOrNull().orEmpty()
                onSavedLocalPath?.invoke(path)
                _exportStatus.value = "Экспорт ${targetWidth}px завершён: ${File(path).name}"
            } else {
                _exportStatus.value = "Ошибка экспорта: ${result.exceptionOrNull()?.localizedMessage}"
            }
        }
    }

    private fun rerenderPreview() {
        viewModelScope.launch(Dispatchers.Default) {
            val bmp = renderCompositeBitmap(targetWidth = 900)
            _previewBitmap.value = bmp
        }
    }

    private fun renderCompositeBitmap(targetWidth: Int): Bitmap? {
        val activeLayers = _layers.value.filter { it.visible }
        if (activeLayers.isEmpty()) return null

        val basePhoto = activeLayers.firstOrNull { it.bitmap != null }?.bitmap
        val aspect = if (basePhoto != null && basePhoto.width > 0) {
            basePhoto.height.toFloat() / basePhoto.width.toFloat()
        } else {
            1.25f
        }
        val width = targetWidth.coerceIn(320, 3840)
        val height = (width * aspect).toInt().coerceIn(320, 4096)

        val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(android.graphics.Color.parseColor("#F7F5F0"))

        val filter = _filterState.value
        val colorMatrix = buildColorMatrix(filter)

        activeLayers.forEach { layer ->
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                alpha = (layer.opacity * 255).toInt().coerceIn(0, 255)
                xfermode = when (layer.blendStyle) {
                    BlendStyle.NORMAL -> null
                    BlendStyle.MULTIPLY -> PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
                    BlendStyle.SCREEN -> PorterDuffXfermode(PorterDuff.Mode.SCREEN)
                    BlendStyle.OVERLAY -> PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
                }
                if (layer.kind == LayerKind.PHOTO) {
                    colorFilter = ColorMatrixColorFilter(colorMatrix)
                }
            }

            when (layer.kind) {
                LayerKind.PHOTO -> {
                    layer.bitmap?.let { src ->
                        val matrix = Matrix()
                        val sx = width.toFloat() / src.width.toFloat()
                        val sy = height.toFloat() / src.height.toFloat()
                        val scale = maxOf(sx, sy) * layer.scale
                        val cx = src.width / 2f
                        val cy = src.height / 2f
                        val fx = if (layer.flipHorizontal) -1f else 1f
                        val fy = if (layer.flipVertical) -1f else 1f
                        matrix.postTranslate(-cx, -cy)
                        matrix.postScale(scale * fx, scale * fy)
                        matrix.postRotate(layer.rotationDeg)
                        matrix.postTranslate(width * layer.offsetXFraction, height * layer.offsetYFraction)
                        canvas.drawBitmap(src, matrix, paint)
                    }
                }
                LayerKind.STICKER -> {
                    layer.bitmap?.let { src ->
                        val targetW = width * 0.55f * layer.scale
                        val ratio = targetW / src.width.toFloat()
                        val fx = if (layer.flipHorizontal) -1f else 1f
                        val fy = if (layer.flipVertical) -1f else 1f
                        val matrix = Matrix().apply {
                            postTranslate(-src.width / 2f, -src.height / 2f)
                            postScale(ratio * fx, ratio * fy)
                            postRotate(layer.rotationDeg)
                            postTranslate(width * layer.offsetXFraction, height * layer.offsetYFraction)
                        }
                        canvas.drawBitmap(src, matrix, paint)
                    }
                }
                LayerKind.COLOR_WASH -> {
                    paint.color = parseHexColor(layer.colorHex).toArgb()
                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                }
                LayerKind.TEXT_INK -> {
                    paint.xfermode = null
                    paint.color = parseHexColor(layer.colorHex).toArgb()
                    paint.textSize = width * 0.085f * layer.scale
                    paint.textAlign = Paint.Align.CENTER
                    paint.isFakeBoldText = true
                    val px = width * layer.offsetXFraction
                    val py = height * layer.offsetYFraction
                    canvas.save()
                    canvas.rotate(layer.rotationDeg, px, py)
                    canvas.scale(if (layer.flipHorizontal) -1f else 1f, if (layer.flipVertical) -1f else 1f, px, py)
                    canvas.drawText(layer.textContent, px, py, paint)
                    canvas.restore()
                }
            }
        }

        // Apply Film Grain overlay (deterministic studio halftone dots)
        if (filter.grain > 0.02f) {
            val grainPaint = Paint().apply {
                strokeWidth = (width / 420f).coerceAtLeast(1.2f)
            }
            val dotCount = (filter.grain * 2400).toInt().coerceIn(80, 2400)
            var seed = 0x5F3759DF
            val grainAlpha = (filter.grain * 92).toInt().coerceIn(10, 95)
            for (i in 0 until dotCount) {
                seed = seed * 1664525 + 1013904223
                val gx = ((seed ushr 16) and 0xFFFF) / 65535f * width
                seed = seed * 1664525 + 1013904223
                val gy = ((seed ushr 16) and 0xFFFF) / 65535f * height
                grainPaint.color = if (i % 2 == 0) {
                    android.graphics.Color.argb(grainAlpha, 20, 20, 22)
                } else {
                    android.graphics.Color.argb(grainAlpha / 2, 248, 244, 236)
                }
                canvas.drawPoint(gx, gy, grainPaint)
            }
        }

        // Apply Vignette
        if (filter.vignette > 0.01f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    width / 2f,
                    height / 2f,
                    maxOf(width, height) * 0.68f,
                    intArrayOf(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.argb((filter.vignette * 195).toInt(), 12, 10, 14)
                    ),
                    floatArrayOf(0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
        }

        // Apply Mask
        val mask = _maskShape.value
        if (mask != MaskShape.NONE) {
            val masked = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val mCanvas = Canvas(masked)
            val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            when (mask) {
                MaskShape.CIRCLE -> {
                    mCanvas.drawCircle(width / 2f, height / 2f, minOf(width, height) * 0.44f, maskPaint)
                }
                MaskShape.STAMP_RING -> {
                    val outerR = minOf(width, height) * 0.46f
                    mCanvas.drawCircle(width / 2f, height / 2f, outerR, maskPaint)
                }
                MaskShape.VIGNETTE_FADE -> {
                    maskPaint.shader = RadialGradient(
                        width / 2f, height / 2f, minOf(width, height) * 0.5f,
                        intArrayOf(android.graphics.Color.BLACK, android.graphics.Color.TRANSPARENT),
                        floatArrayOf(0.55f, 1f),
                        Shader.TileMode.CLAMP
                    )
                    mCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), maskPaint)
                }
                MaskShape.FREEHAND_BRUSH -> {
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        strokeWidth = width * 0.12f
                    }
                    val strokes = _freehandMaskStrokes.value
                    if (strokes.isEmpty()) {
                        mCanvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), maskPaint)
                    } else {
                        strokes.forEach { stroke ->
                            val path = Path()
                            stroke.forEachIndexed { i, pt ->
                                val px = pt.x * width
                                val py = pt.y * height
                                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                            }
                            mCanvas.drawPath(path, strokePaint)
                        }
                    }
                }
                MaskShape.NONE -> Unit
            }
            val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            }
            mCanvas.drawBitmap(output, 0f, 0f, srcInPaint)
            return masked
        }

        return output
    }

    private fun buildColorMatrix(filter: PhotoFilterState): ColorMatrix {
        val cm = ColorMatrix()
        cm.setSaturation(filter.saturation)

        val contrast = filter.contrast + (filter.sharpness * 0.24f)
        val translate = (-0.5f * contrast + 0.5f) * 255f + (filter.exposure * 85f)
        val rWarm = 1f + (filter.warmth * 0.18f) + (filter.tint * 0.10f)
        val gTint = 1f - (filter.tint * 0.14f)
        val bWarm = 1f - (filter.warmth * 0.18f) + (filter.tint * 0.10f)
        val adjust = ColorMatrix(
            floatArrayOf(
                contrast * rWarm, 0f, 0f, 0f, translate,
                0f, contrast * gTint, 0f, 0f, translate,
                0f, 0f, contrast * bWarm, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        cm.postConcat(adjust)
        return cm
    }
}
