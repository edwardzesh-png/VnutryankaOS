package com.example.ui.studio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CloudBackup
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.ui.theme.LocalAtelierColors
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full Cloud Synchronization Dashboard rendered inside Settings (WinSettingsCategory.BACKUP).
 * Allows users to toggle backup states, create cloud snapshots, and view Firestore sync history.
 */
@Composable
fun CloudSyncDashboardContent(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    backupsState: UiState<List<CloudBackup>>,
    onCreateBackup: (String) -> Unit,
    onRestoreBackup: (CloudBackup) -> Unit,
    onDeleteBackup: (String) -> Unit,
    onUpdateBackupToggles: (
        autoBackup: Boolean?,
        backupThemes: Boolean?,
        backupLayout: Boolean?,
        backupFolders: Boolean?,
        wifiOnly: Boolean?
    ) -> Unit,
    onOpenCloudChat: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onNotify: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val currentUser = Firebase.auth.currentUser
    var showCreateDialog by remember { mutableStateOf(false) }
    var restoreTargetBackup by remember { mutableStateOf<CloudBackup?>(null) }
    var backupLabelDraft by remember {
        mutableStateOf("Снимок · ${ThemeCatalog.byId(profile.activeThemeId).name}")
    }

    val lastSyncFormatted = remember(metro.lastSyncTimestamp) {
        if (metro.lastSyncTimestamp > 0L) {
            SimpleDateFormat("d MMMM, HH:mm", Locale("ru")).format(Date(metro.lastSyncTimestamp))
        } else "Ещё не выполнялась"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cloud_sync_dashboard_content"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Connection & Account Status Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = atelier.surface,
            border = BorderStroke(1.dp, atelier.hairline),
            modifier = Modifier.fillMaxWidth().testTag("sync_status_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (!isLocalPreview) Color(0xFF10B981).copy(alpha = 0.16f) else atelier.accent.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, if (!isLocalPreview) Color(0xFF10B981) else atelier.accent),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (!isLocalPreview) Icons.Default.CloudDone else Icons.Default.Cloud,
                                    contentDescription = null,
                                    tint = if (!isLocalPreview) Color(0xFF10B981) else atelier.accent,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (!isLocalPreview) (currentUser?.displayName ?: "Google Аккаунт") else "Гостевой режим",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = atelier.ink
                            )
                            Text(
                                text = if (!isLocalPreview) (currentUser?.email ?: "Подключено к Firestore") else "Данные сохраняются локально",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isLocalPreview) Color(0xFF10B981) else atelier.ink.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (!isLocalPreview) Color(0xFF10B981).copy(alpha = 0.12f) else Color(0xFFF59E0B).copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, if (!isLocalPreview) Color(0xFF10B981).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (!isLocalPreview) "Firestore Sync" else "Превью",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!isLocalPreview) Color(0xFF10B981) else Color(0xFFF59E0B),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Последняя синхронизация:",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.65f)
                        )
                        Text(
                            text = lastSyncFormatted,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = atelier.ink
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val autoLabel = "Синхронизация · ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
                                onCreateBackup(autoLabel)
                                onNotify("Синхронизация с Firestore запущена")
                            },
                            modifier = Modifier.testTag("sync_now_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Синхронизировать")
                        }

                        Button(
                            onClick = { showCreateDialog = true },
                            modifier = Modifier.testTag("create_backup_modal_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Новый снимок")
                        }
                    }
                }

                if (isLocalPreview) {
                    Button(
                        onClick = onSwitchToGoogleSignIn,
                        colors = ButtonDefaults.buttonColors(containerColor = atelier.accent),
                        modifier = Modifier.fillMaxWidth().testTag("sync_google_signin_prompt")
                    ) {
                        Text("Войти через Google для включения облачной истории")
                    }
                }
            }
        }

        // 2. Backup State Toggles Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = atelier.surface,
            border = BorderStroke(1.dp, atelier.hairline),
            modifier = Modifier.fillMaxWidth().testTag("sync_toggles_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Параметры резервного копирования",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = atelier.ink
                )
                Text(
                    text = "Выберите, какие элементы рабочего стола и оформление сохранять в облаке Firestore:",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.72f)
                )

                SyncToggleRow(
                    icon = Icons.Default.CloudSync,
                    title = "Автоматическая синхронизация",
                    subtitle = "Автоматически сохранять изменения темы и рабочего стола",
                    checked = metro.autoBackupEnabled,
                    tag = "toggle_auto_backup",
                    onCheckedChange = { onUpdateBackupToggles(it, null, null, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Palette,
                    title = "Темы и авторские палитры",
                    subtitle = "30 встроенных тем, цвета Studio 2.0, шрифты и обои",
                    checked = metro.backupThemesEnabled,
                    tag = "toggle_backup_themes",
                    onCheckedChange = { onUpdateBackupToggles(null, it, null, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.GridView,
                    title = "Макет рабочего стола",
                    subtitle = "Сетка иконок, стиль живых плиток Lumia и переходы",
                    checked = metro.backupLayoutEnabled,
                    tag = "toggle_backup_layout",
                    onCheckedChange = { onUpdateBackupToggles(null, null, it, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Folder,
                    title = "Папки и категории приложений",
                    subtitle = "Пользовательские папки, сейфы и авто-категоризация",
                    checked = metro.backupFoldersEnabled,
                    tag = "toggle_backup_folders",
                    onCheckedChange = { onUpdateBackupToggles(null, null, null, it, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Wifi,
                    title = "Синхронизация только по Wi-Fi",
                    subtitle = "Экономия мобильного интернет-трафика",
                    checked = metro.backupWifiOnly,
                    tag = "toggle_backup_wifi",
                    onCheckedChange = { onUpdateBackupToggles(null, null, null, null, it) }
                )
            }
        }

        // 3. Firestore Sync History Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = atelier.surface,
            border = BorderStroke(1.dp, atelier.hairline),
            modifier = Modifier.fillMaxWidth().testTag("sync_history_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "История синхронизации Firestore",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink
                        )
                        val countText = when (backupsState) {
                            is UiState.Success -> "Снимков в облаке: ${backupsState.data.size}"
                            is UiState.Loading -> "Загрузка снимков..."
                            is UiState.Error -> "Ошибка чтения снимков"
                        }
                        Text(
                            text = countText,
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.65f)
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenCloudChat,
                        modifier = Modifier.testTag("open_cloud_rooms_button")
                    ) {
                        Text("Комнаты чата →")
                    }
                }

                when (backupsState) {
                    is UiState.Loading -> {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        }
                    }

                    is UiState.Error -> {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Не удалось загрузить историю синхронизации: ${backupsState.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    is UiState.Success -> {
                        if (backupsState.data.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = atelier.background,
                                border = BorderStroke(1.dp, atelier.hairline),
                                modifier = Modifier.fillMaxWidth().testTag("sync_history_empty")
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudQueue,
                                        contentDescription = null,
                                        tint = atelier.ink.copy(alpha = 0.45f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "В облаке пока нет сохранённых снимков",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = atelier.ink
                                    )
                                    Text(
                                        text = "Создайте первую резервную копию сейчас, чтобы сохранить текущую тему и макет стола.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.ink.copy(alpha = 0.65f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                backupsState.data.forEach { backup ->
                                    SyncHistoryEntryCard(
                                        backup = backup,
                                        onRestore = { restoreTargetBackup = backup },
                                        onDelete = { onDeleteBackup(backup.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog: Create new backup
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Создать снимок в Firestore", color = atelier.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Укажите название снимка (текущая тема, макет и папки будут сохранены):",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.75f)
                    )
                    OutlinedTextField(
                        value = backupLabelDraft,
                        onValueChange = { backupLabelDraft = it },
                        label = { Text("Название копии") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("backup_label_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateBackup(backupLabelDraft.ifBlank { "Снимок ${profile.activeThemeId}" })
                        showCreateDialog = false
                    },
                    modifier = Modifier.testTag("confirm_create_backup_btn")
                ) {
                    Text("Создать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Modal Dialog: Restore backup confirmation
    restoreTargetBackup?.let { target ->
        AlertDialog(
            onDismissRequest = { restoreTargetBackup = null },
            title = { Text("Восстановить снимок?", color = atelier.ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Снимок: «${target.label}»", fontWeight = FontWeight.Bold, color = atelier.ink)
                    Text(
                        text = "Текущие настройки темы, сетки и экрана будут заменены состоянием из этой копии.",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.8f)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreBackup(target)
                        restoreTargetBackup = null
                        onNotify("Снимок «${target.label}» восстановлен")
                    },
                    modifier = Modifier.testTag("confirm_restore_backup_btn")
                ) {
                    Text("Восстановить")
                }
            },
            dismissButton = {
                TextButton(onClick = { restoreTargetBackup = null }) {
                    Text("Отмена")
                }
            }
        )
    }
}

@Composable
private fun SyncToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val atelier = LocalAtelierColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(atelier.background.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = atelier.accent,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = atelier.ink
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun SyncHistoryEntryCard(
    backup: CloudBackup,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val formattedDate = remember(backup.createdAt) {
        val date = backup.createdAt?.toDate()
        if (date != null) {
            SimpleDateFormat("d MMM yyyy, HH:mm", Locale("ru")).format(date)
        } else "Только что"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = atelier.background,
        border = BorderStroke(1.dp, atelier.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_backup_item_${backup.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = backup.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = atelier.ink.copy(alpha = 0.5f),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${backup.deviceName} · $formattedDate",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.6f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(
                        onClick = onRestore,
                        modifier = Modifier.testTag("restore_btn_${backup.id}")
                    ) {
                        Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Восстановить", style = MaterialTheme.typography.labelSmall)
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(38.dp).testTag("delete_btn_${backup.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Удалить снимок",
                            tint = atelier.secondaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (backup.summary.isNotBlank()) {
                Text(
                    text = backup.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
