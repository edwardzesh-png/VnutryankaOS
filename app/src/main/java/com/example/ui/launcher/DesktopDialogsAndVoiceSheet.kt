package com.example.ui.launcher

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.NESTED_FOLDER_PREFIX
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.theme.LocalAtelierColors

@Composable
internal fun FolderCreatorDialog(
    installedApps: List<InstalledApp>,
    existingFolders: List<LauncherFolder>,
    lockedParentFolder: LauncherFolder?,
    onDismiss: () -> Unit,
    onSave: (name: String, colorHex: String, entries: List<String>, parentFolderId: String?, vaultLocked: Boolean) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var name by remember { mutableStateOf(if (lockedParentFolder != null) "Подпапка" else "Мастерская") }
    var selectedColor by remember { mutableStateOf(ThemeCatalog.accentSwatches.first()) }
    var chosenParentId by remember(lockedParentFolder) { mutableStateOf(lockedParentFolder?.id) }
    var vaultLocked by remember { mutableStateOf(false) }
    val selectedEntries = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = atelier.surface,
        title = {
            Text(
                text = if (lockedParentFolder != null) "Новая папка внутри «${lockedParentFolder.name}»" else "Создать папку",
                color = atelier.ink
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название папки") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("folder_name_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Сейф-папка (ПИН / Биометрия)", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                        Text("Требовать замок при открытии", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                    Switch(
                        checked = vaultLocked,
                        onCheckedChange = { vaultLocked = it },
                        modifier = Modifier.testTag("folder_vault_switch")
                    )
                }

                if (lockedParentFolder == null && existingFolders.isNotEmpty()) {
                    Text("Размещение (папка в папке):", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = chosenParentId == null,
                                onClick = { chosenParentId = null },
                                label = { Text("На рабочий стол") }
                            )
                        }
                        items(existingFolders, key = { "parent_${it.id}" }) { parent ->
                            FilterChip(
                                selected = chosenParentId == parent.id,
                                onClick = { chosenParentId = parent.id },
                                label = { Text("Внутри «${parent.name}»") }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeCatalog.accentSwatches.take(6).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(
                                    width = if (selectedColor == hex) 2.5.dp else 1.dp,
                                    color = atelier.ink,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex }
                        )
                    }
                }

                Text("Вложить приложения или папки:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                LazyColumn(modifier = Modifier.height(160.dp)) {
                    val nestableFolders = existingFolders.filter { it.id != chosenParentId }
                    items(nestableFolders, key = { "nest_${it.id}" }) { sub ->
                        val ref = "$NESTED_FOLDER_PREFIX${sub.id}"
                        val checked = ref in selectedEntries
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedEntries.remove(ref)
                                    else selectedEntries.add(ref)
                                }
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Папка: ${sub.name}", color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Text(if (checked) "✓" else "+", color = atelier.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                    items(installedApps.take(30), key = { it.packageName }) { app ->
                        val checked = app.packageName in selectedEntries
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (checked) selectedEntries.remove(app.packageName)
                                    else selectedEntries.add(app.packageName)
                                }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(if (checked) "✓" else "+", color = atelier.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        name.ifBlank { "Папка" },
                        selectedColor,
                        selectedEntries.toList(),
                        chosenParentId,
                        vaultLocked
                    )
                },
                modifier = Modifier.testTag("confirm_create_folder")
            ) {
                Text("Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
internal fun VoiceControlSheet(
    onExecuteCommand: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var commandText by remember { mutableStateOf("") }
    var isListening by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Нажмите микрофон или введите команду") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun startListening() {
        val sr = speechRecognizer ?: run {
            statusText = "Распознавание речи недоступно — используйте быстрые команды ниже"
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true; statusText = "Слушаю..." }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false; statusText = "Повторите или введите текстом" }
            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (text.isNotBlank()) {
                    commandText = text
                    onExecuteCommand(text)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
        }
        sr.startListening(intent)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening() else statusText = "Доступ к микрофону отклонён"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Голосовое управление", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
        Text(statusText, style = MaterialTheme.typography.bodyMedium, color = atelier.ink.copy(alpha = 0.7f))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                    if (granted) startListening() else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isListening) atelier.secondaryAccent else atelier.accent
                ),
                modifier = Modifier.height(52.dp).testTag("voice_mic_trigger")
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Слушать")
                Spacer(Modifier.width(6.dp))
                Text(if (isListening) "Слушаю..." else "Говорить")
            }

            OutlinedTextField(
                value = commandText,
                onValueChange = { commandText = it },
                placeholder = { Text("Команда...") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        if (commandText.isNotBlank()) {
            Button(
                onClick = { onExecuteCommand(commandText) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Выполнить команду")
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val presets = listOf(
                "Открой фоторедактор",
                "Включи тёмную тему",
                "Режим минимализма",
                "Энергосбережение GPU",
                "Экраны блокировки",
                "Облачный чат"
            )
            items(presets) { preset ->
                FilterChip(
                    selected = false,
                    onClick = { onExecuteCommand(preset) },
                    label = { Text(preset) }
                )
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}
