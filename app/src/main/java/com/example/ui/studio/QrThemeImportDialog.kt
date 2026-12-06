package com.example.ui.studio

import android.Manifest
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ParsedCrossPlatformTheme
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.theme.LocalAtelierColors
import com.example.util.QrCodeDecoder
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun QrThemeImportDialog(
    onApplyParsedTheme: (ParsedCrossPlatformTheme) -> Unit,
    onNotify: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeTab by remember { mutableIntStateOf(0) } // 0 = CameraX, 1 = Photo Picker, 2 = JSON/URI
    var rawText by remember { mutableStateOf("") }
    var parsedPreview by remember { mutableStateOf<ParsedCrossPlatformTheme?>(null) }
    var statusText by remember { mutableStateOf("Наведите камеру на QR-код темы V.nutryanka.oS или выберите изображение") }

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPerm = granted
        statusText = if (granted) "Камера активна — наведите на QR темы" else "Доступ к камере отклонён. Используйте выбор из галереи или JSON."
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val decoded = runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.let { bmp ->
                        QrCodeDecoder.decodeBitmap(bmp)
                    }
                }
            }.getOrNull()
            if (decoded != null) {
                rawText = decoded
                val parsed = ThemeCatalog.parseCrossPlatformThemeJson(decoded)
                parsedPreview = parsed
                statusText = if (parsed != null) "QR распознан: «${parsed.name}»" else "QR считан, но это не тема V.nutryanka.oS"
            } else {
                statusText = "Не удалось распознать QR-код на выбранном изображении"
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = atelier.surface,
            border = BorderStroke(1.2.dp, atelier.primary),
            modifier = Modifier.fillMaxWidth().testTag("qr_theme_import_dialog")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = atelier.accent)
                        Text("Импорт темы по QR", style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Закрыть", tint = atelier.ink)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    FilterChip(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        label = { Text("Камера") },
                        leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("qr_tab_camera")
                    )
                    FilterChip(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        label = { Text("Фото") },
                        leadingIcon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("qr_tab_gallery")
                    )
                    FilterChip(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        label = { Text("Код") },
                        leadingIcon = { Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("qr_tab_json")
                    )
                }

                when (activeTab) {
                    0 -> {
                        if (!hasCameraPerm) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = atelier.background,
                                border = BorderStroke(1.dp, atelier.hairline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("Нужен доступ к камере для сканирования QR-кода темы", style = MaterialTheme.typography.bodySmall, color = atelier.ink)
                                    Button(
                                        onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                        modifier = Modifier.testTag("qr_request_camera_button")
                                    ) {
                                        Text("Разрешить камеру")
                                    }
                                }
                            }
                        } else if (parsedPreview == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(210.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, atelier.accent, RoundedCornerShape(12.dp))
                            ) {
                                CameraQrPreviewBox(
                                    lifecycleOwner = lifecycleOwner,
                                    onDecoded = { decoded ->
                                        val parsed = ThemeCatalog.parseCrossPlatformThemeJson(decoded)
                                        if (parsed != null) {
                                            rawText = decoded
                                            parsedPreview = parsed
                                            statusText = "QR распознан: «${parsed.name}»"
                                        }
                                    }
                                )
                            }
                        }
                    }
                    1 -> {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.fillMaxWidth().testTag("qr_pick_image_button")
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Выбрать скриншот QR из галереи")
                        }
                    }
                    2 -> {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                                if (clip.isNotBlank()) {
                                    rawText = clip
                                    val parsed = ThemeCatalog.parseCrossPlatformThemeJson(clip)
                                    parsedPreview = parsed
                                    statusText = if (parsed != null) "Код темы распознан" else "Буфер вставлен, но формат темы не найден"
                                } else {
                                    statusText = "Буфер обмена пуст"
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("qr_paste_clipboard_button")
                        ) {
                            Icon(Icons.Default.ContentPaste, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Вставить из буфера обмена")
                        }
                        OutlinedTextField(
                            value = rawText,
                            onValueChange = {
                                rawText = it
                                parsedPreview = ThemeCatalog.parseCrossPlatformThemeJson(it)
                            },
                            label = { Text("JSON или vnutryanka://theme?...") },
                            minLines = 3,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth().testTag("qr_raw_json_input")
                        )
                    }
                }

                Text(statusText, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.78f))

                parsedPreview?.let { preview ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = parseHexColor(preview.backgroundHex, atelier.background),
                        border = BorderStroke(1.2.dp, parseHexColor(preview.accentHex, atelier.accent)),
                        modifier = Modifier.fillMaxWidth().testTag("qr_parsed_theme_preview")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(parseHexColor(preview.primaryHex, atelier.primary)))
                            Box(modifier = Modifier.size(22.dp).clip(CircleShape).background(parseHexColor(preview.accentHex, atelier.accent)))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preview.name, style = MaterialTheme.typography.titleSmall, color = parseHexColor(preview.inkHex, atelier.ink), fontWeight = FontWeight.Bold)
                                Text(
                                    "${if (preview.darkMode) "Тёмная" else "Светлая"} · ${preview.fontKey} · ${preview.wallpaperStyle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = parseHexColor(preview.inkHex, atelier.ink).copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                    Button(
                        enabled = parsedPreview != null,
                        onClick = {
                            parsedPreview?.let {
                                onApplyParsedTheme(it)
                                onNotify("Тема «${it.name}» импортирована")
                                onDismiss()
                            }
                        },
                        modifier = Modifier.testTag("qr_apply_imported_theme")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Применить тему")
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraQrPreviewBox(
    lifecycleOwner: androidx.lifecycle.LifecycleOwner,
    onDecoded: (String) -> Unit
) {
    val context = LocalContext.current
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val foundFlag = remember { AtomicBoolean(false) }

    DisposableEffect(Unit) {
        onDispose {
            analyzerExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val future = ProcessCameraProvider.getInstance(ctx)
            future.addListener({
                val provider = runCatching { future.get() }.getOrNull() ?: return@addListener
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                    try {
                        if (!foundFlag.get()) {
                            val plane = imageProxy.planes.firstOrNull()
                            if (plane != null) {
                                val buffer = plane.buffer
                                val bytes = ByteArray(buffer.remaining())
                                buffer.get(bytes)
                                val decoded = QrCodeDecoder.decodeLuminancePlane(
                                    lum = bytes,
                                    width = imageProxy.width,
                                    height = imageProxy.height,
                                    rowStride = plane.rowStride
                                )
                                if (!decoded.isNullOrBlank() && foundFlag.compareAndSet(false, true)) {
                                    previewView.post { onDecoded(decoded) }
                                }
                            }
                        }
                    } finally {
                        imageProxy.close()
                    }
                }
                runCatching {
                    provider.unbindAll()
                    provider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        analysis
                    )
                }
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        modifier = Modifier.fillMaxSize().background(Color.Black)
    )
}
