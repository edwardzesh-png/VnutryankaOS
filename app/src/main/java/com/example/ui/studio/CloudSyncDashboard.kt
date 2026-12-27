package com.example.ui.studio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.Login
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CloudBackup
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Liquid Glass Cloud Synchronization Dashboard inside Settings (WinSettingsCategory.BACKUP).
 * Allows users to toggle backup states, create cloud snapshots, view Firestore sync history,
 * or switch from Local Offline Mode into Google Cloud Sync.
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
    val isDark = atelier.isDark
    val accent = LiquidGlassDefaults.SignatureCobalt
    val currentUser = Firebase.auth.currentUser
    var showCreateDialog by remember { mutableStateOf(false) }
    var restoreTargetBackup by remember { mutableStateOf<CloudBackup?>(null) }
    var deleteTargetBackup by remember { mutableStateOf<CloudBackup?>(null) }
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
        // 1. Elevated Optical Status Card
        LiquidGlassSurface(
            tier = LiquidGlassTier.ELEVATED,
            shape = RoundedCornerShape(22.dp),
            isDark = isDark,
            accentColor = accent,
            highlighted = !isLocalPreview,
            modifier = Modifier.fillMaxWidth().testTag("sync_status_card"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val badgeAccent = if (!isLocalPreview) Color(0xFF10B981) else accent
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(badgeAccent.copy(alpha = 0.16f))
                                .border(BorderStroke(1.dp, badgeAccent.copy(alpha = 0.55f)), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (!isLocalPreview) Icons.Default.CloudDone else Icons.Default.Cloud,
                                contentDescription = null,
                                tint = badgeAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (!isLocalPreview) (currentUser?.displayName ?: "Google Аккаунт") else "Автономный режим (офлайн)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = atelier.ink
                            )
                            Text(
                                text = if (!isLocalPreview) (currentUser?.email ?: "Подключено к Firestore") else "Данные и настройки хранятся только локально",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isLocalPreview) Color(0xFF10B981) else atelier.ink.copy(alpha = 0.72f)
                            )
                        }
                    }

                    val pillAccent = if (!isLocalPreview) Color(0xFF10B981) else Color(0xFFF59E0B)
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(pillAccent.copy(alpha = 0.14f))
                            .border(BorderStroke(0.9.dp, pillAccent.copy(alpha = 0.45f)), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (!isLocalPreview) "Firestore Sync" else "Локально",
                            style = MaterialTheme.typography.labelSmall,
                            color = pillAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassPillButton(
                        text = "Синхронизировать",
                        icon = Icons.Default.Refresh,
                        primary = false,
                        height = 48.dp,
                        accentColor = accent,
                        isDark = isDark,
                        onClick = {
                            val autoLabel = "Синхронизация · ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}"
                            onCreateBackup(autoLabel)
                            onNotify(if (isLocalPreview) "Локальный снимок обновлён" else "Синхронизация с Firestore запущена")
                        },
                        modifier = Modifier.weight(1f).testTag("sync_now_button")
                    )

                    LiquidGlassPillButton(
                        text = "Новый снимок",
                        icon = Icons.Default.Add,
                        primary = true,
                        height = 48.dp,
                        accentColor = accent,
                        isDark = isDark,
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.weight(1f).testTag("create_backup_modal_button")
                    )
                }

                if (isLocalPreview) {
                    LiquidGlassPillButton(
                        text = "Войти через Google (включить облако)",
                        icon = Icons.AutoMirrored.Rounded.Login,
                        primary = true,
                        height = 50.dp,
                        accentColor = accent,
                        isDark = isDark,
                        onClick = onSwitchToGoogleSignIn,
                        modifier = Modifier.fillMaxWidth().testTag("sync_google_signin_prompt")
                    )
                }
            }
        }

        // 2. Backup State Toggles Card
        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(20.dp),
            isDark = isDark,
            accentColor = accent,
            modifier = Modifier.fillMaxWidth().testTag("sync_toggles_card"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    title = "Автокопия (раз в 24 ч)",
                    subtitle = "Создаёт снимок при открытии лаунчера, если с прошлой копии прошли сутки",
                    checked = metro.autoBackupEnabled,
                    tag = "toggle_auto_backup",
                    onCheckedChange = { onUpdateBackupToggles(it, null, null, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Palette,
                    title = "Темы и живые частицы",
                    subtitle = "Тема, палитры, шрифт, акрил Windows 11 и физика живых обоев",
                    checked = metro.backupThemesEnabled,
                    tag = "toggle_backup_themes",
                    onCheckedChange = { onUpdateBackupToggles(null, it, null, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.GridView,
                    title = "Макет, плитки и виджеты",
                    subtitle = "Сетка, размеры плиток, порядок Win11, таскбар и карточки виджетов",
                    checked = metro.backupLayoutEnabled,
                    tag = "toggle_backup_layout",
                    onCheckedChange = { onUpdateBackupToggles(null, null, it, null, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Folder,
                    title = "Папки и закреплённые приложения",
                    subtitle = "Содержимое до 16 папок и быстрая панель избранного",
                    checked = metro.backupFoldersEnabled,
                    tag = "toggle_backup_folders",
                    onCheckedChange = { onUpdateBackupToggles(null, null, null, it, null) }
                )

                SyncToggleRow(
                    icon = Icons.Default.Wifi,
                    title = "Синхронизация только по Wi-Fi",
                    subtitle = "Жёстко блокирует ручные и автовыгрузки через мобильную сеть",
                    checked = metro.backupWifiOnly,
                    tag = "toggle_backup_wifi",
                    onCheckedChange = { onUpdateBackupToggles(null, null, null, null, it) }
                )
            }
        }

        // 3. Firestore Sync History Card
        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(20.dp),
            isDark = isDark,
            accentColor = accent,
            modifier = Modifier.fillMaxWidth().testTag("sync_history_card"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLocalPreview) "Локальные снимки" else "История синхронизации Firestore",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = atelier.ink
                        )
                        val countText = when (backupsState) {
                            is UiState.Success -> "Сохранено снимков: ${backupsState.data.size}"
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
                            CircularProgressIndicator(modifier = Modifier.size(32.dp), color = accent)
                        }
                    }

                    is UiState.Error -> {
                        LiquidGlassSurface(
                            tier = LiquidGlassTier.SUBTLE,
                            shape = RoundedCornerShape(14.dp),
                            isDark = isDark,
                            accentColor = Color(0xFFEF4444),
                            highlighted = true,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(
                                text = "Не удалось загрузить историю синхронизации: ${backupsState.message}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                            )
                        }
                    }

                    is UiState.Success -> {
                        if (backupsState.data.isEmpty()) {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.SUBTLE,
                                shape = RoundedCornerShape(16.dp),
                                isDark = isDark,
                                accentColor = accent,
                                modifier = Modifier.fillMaxWidth().testTag("sync_history_empty"),
                                contentPadding = PaddingValues(20.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudQueue,
                                        contentDescription = null,
                                        tint = atelier.ink.copy(alpha = 0.55f),
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "Сохранённых снимков пока нет",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = atelier.ink
                                    )
                                    Text(
                                        text = "Создайте первую резервную копию сейчас, чтобы зафиксировать тему и макет стола.",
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
                                        onDelete = { deleteTargetBackup = backup }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        Dialog(onDismissRequest = { showCreateDialog = false }) {
            LiquidGlassSurface(
                tier = LiquidGlassTier.FLOATING,
                shape = RoundedCornerShape(24.dp),
                isDark = isDark,
                accentColor = accent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isLocalPreview) "Создать локальный снимок" else "Создать снимок в Firestore",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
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
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("backup_label_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showCreateDialog = false }) {
                            Text("Отмена")
                        }
                        LiquidGlassPillButton(
                            text = "Создать",
                            primary = true,
                            height = 48.dp,
                            accentColor = accent,
                            isDark = isDark,
                            onClick = {
                                onCreateBackup(backupLabelDraft.ifBlank { "Снимок ${profile.activeThemeId}" })
                                showCreateDialog = false
                            },
                            modifier = Modifier.weight(1f).testTag("confirm_create_backup_btn")
                        )
                    }
                }
            }
        }
    }

    restoreTargetBackup?.let { target ->
        Dialog(onDismissRequest = { restoreTargetBackup = null }) {
            LiquidGlassSurface(
                tier = LiquidGlassTier.FLOATING,
                shape = RoundedCornerShape(24.dp),
                isDark = isDark,
                accentColor = accent,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Восстановить снимок?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
                    Text("Снимок: «${target.label}»", fontWeight = FontWeight.Bold, color = atelier.ink)
                    Text(
                        text = "Текущие настройки темы, сетки и экрана будут заменены состоянием из этой копии.",
                        style = MaterialTheme.typography.bodySmall,
                        color = atelier.ink.copy(alpha = 0.8f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { restoreTargetBackup = null }) {
                            Text("Отмена")
                        }
                        LiquidGlassPillButton(
                            text = "Восстановить",
                            primary = true,
                            height = 48.dp,
                            accentColor = accent,
                            isDark = isDark,
                            onClick = {
                                onRestoreBackup(target)
                                restoreTargetBackup = null
                            },
                            modifier = Modifier.weight(1f).testTag("confirm_restore_backup_btn")
                        )
                    }
                }
            }
        }
    }

    deleteTargetBackup?.let { target ->
        Dialog(onDismissRequest = { deleteTargetBackup = null }) {
            LiquidGlassSurface(
                tier = LiquidGlassTier.FLOATING,
                shape = RoundedCornerShape(24.dp),
                isDark = isDark,
                accentColor = Color(0xFFEF4444),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Удалить снимок?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
                    Text("«${target.label}» будет удалён без возможности восстановления.", style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.8f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { deleteTargetBackup = null }) {
                            Text("Отмена")
                        }
                        LiquidGlassPillButton(
                            text = "Удалить",
                            primary = true,
                            height = 48.dp,
                            accentColor = Color(0xFFEF4444),
                            isDark = isDark,
                            onClick = {
                                onDeleteBackup(target.id)
                                deleteTargetBackup = null
                            },
                            modifier = Modifier.weight(1f).testTag("confirm_delete_backup_btn")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.SUBTLE,
        shape = RoundedCornerShape(14.dp),
        isDark = atelier.isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        highlighted = checked,
        onClick = { onCheckedChange(!checked) },
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                    tint = LiquidGlassDefaults.SignatureCobalt,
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

    LiquidGlassSurface(
        tier = LiquidGlassTier.SUBTLE,
        shape = RoundedCornerShape(16.dp),
        isDark = atelier.isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sync_backup_item_${backup.id}"),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        modifier = Modifier.size(48.dp).testTag("delete_btn_${backup.id}")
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
