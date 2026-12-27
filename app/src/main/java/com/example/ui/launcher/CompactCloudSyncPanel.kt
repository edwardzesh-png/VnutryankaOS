package com.example.ui.launcher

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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.sp
import com.example.data.firebase.CloudSyncConnectionState
import com.example.data.firebase.CloudSyncTelemetry
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CloudBackup
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.LauncherProfile
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Compact real-time Firebase cloud sync status & backup management panel
 * embedded directly inside the desktop Quick Settings sheet.
 */
@Composable
fun CompactCloudSyncPanel(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    backupsState: UiState<List<CloudBackup>>,
    syncTelemetry: CloudSyncTelemetry,
    customThemesCount: Int,
    foldersCount: Int,
    widgetsCount: Int,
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
    onOpenFullBackupSettings: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onRetrySync: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val accent = LiquidGlassDefaults.SignatureCobalt

    var showInlineCreate by remember { mutableStateOf(false) }
    var draftLabel by remember(profile.activeThemeId) {
        mutableStateOf("Снимок · ${ThemeCatalog.byId(profile.activeThemeId).name}")
    }
    var restoreCandidate by remember { mutableStateOf<CloudBackup?>(null) }
    var deleteCandidate by remember { mutableStateOf<CloudBackup?>(null) }

    val statusColor = when (syncTelemetry.state) {
        CloudSyncConnectionState.LIVE_SERVER -> Color(0xFF10B981)
        CloudSyncConnectionState.PENDING_UPLOAD -> Color(0xFFF59E0B)
        CloudSyncConnectionState.LOCAL_CACHE -> Color(0xFF38BDF8)
        CloudSyncConnectionState.ERROR -> Color(0xFFEF4444)
        CloudSyncConnectionState.CONNECTING -> accent
        CloudSyncConnectionState.OFFLINE_PREVIEW -> Color(0xFFF59E0B)
    }

    val statusIcon = when (syncTelemetry.state) {
        CloudSyncConnectionState.LIVE_SERVER -> Icons.Default.CloudDone
        CloudSyncConnectionState.PENDING_UPLOAD -> Icons.Default.CloudSync
        CloudSyncConnectionState.LOCAL_CACHE -> Icons.Default.Cloud
        CloudSyncConnectionState.ERROR -> Icons.Default.Warning
        CloudSyncConnectionState.CONNECTING -> Icons.Default.CloudSync
        CloudSyncConnectionState.OFFLINE_PREVIEW -> Icons.Default.CloudOff
    }

    val lastSyncLabel = remember(metro.lastSyncTimestamp) {
        if (metro.lastSyncTimestamp > 0L) {
            SimpleDateFormat("dd.MM · HH:mm", Locale.getDefault()).format(Date(metro.lastSyncTimestamp))
        } else {
            "ещё не было"
        }
    }

    val snapshotCount = (backupsState as? UiState.Success)?.data?.size ?: 0
    val activeThemeName = remember(profile.activeThemeId) { ThemeCatalog.byId(profile.activeThemeId).name }
    val activeLayoutLabel = remember(metro.desktopLayout) { DesktopLayoutMode.fromRaw(metro.desktopLayout).label }

    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(20.dp),
        isDark = isDark,
        accentColor = statusColor,
        highlighted = syncTelemetry.state == CloudSyncConnectionState.LIVE_SERVER || syncTelemetry.state == CloudSyncConnectionState.ERROR,
        modifier = modifier.fillMaxWidth().testTag("compact_cloud_sync_panel"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header: Live status + Last sync
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(alpha = 0.16f))
                            .border(BorderStroke(1.dp, statusColor.copy(alpha = 0.50f)), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(
                            text = "Облачная синхронизация Firebase",
                            style = MaterialTheme.typography.titleSmall,
                            color = atelier.ink,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Снимок: $lastSyncLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.68f),
                            maxLines = 1
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = statusColor.copy(alpha = 0.16f),
                    border = BorderStroke(0.85.dp, statusColor.copy(alpha = 0.50f)),
                    modifier = Modifier.testTag("compact_sync_status_badge")
                ) {
                    Text(
                        text = syncTelemetry.state.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Real-time preset & config telemetry counters
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SyncMetricPill(
                    label = "Копии",
                    value = "$snapshotCount",
                    modifier = Modifier.weight(1f)
                )
                SyncMetricPill(
                    label = "Темы",
                    value = "$customThemesCount",
                    modifier = Modifier.weight(1f)
                )
                SyncMetricPill(
                    label = "Папки",
                    value = "$foldersCount",
                    modifier = Modifier.weight(1f)
                )
                SyncMetricPill(
                    label = "Видж.",
                    value = "$widgetsCount",
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "Активный пресет: $activeThemeName · $activeLayoutLabel",
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Scoped Backup Toggles (now genuinely honored by BackupSnapshotCodec)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    LiquidGlassChip(
                        label = "Темы",
                        selected = metro.backupThemesEnabled,
                        onClick = { onUpdateBackupToggles(null, !metro.backupThemesEnabled, null, null, null) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_toggle_themes")
                    )
                }
                item {
                    LiquidGlassChip(
                        label = "Макет",
                        selected = metro.backupLayoutEnabled,
                        onClick = { onUpdateBackupToggles(null, null, !metro.backupLayoutEnabled, null, null) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_toggle_layout")
                    )
                }
                item {
                    LiquidGlassChip(
                        label = "Папки",
                        selected = metro.backupFoldersEnabled,
                        onClick = { onUpdateBackupToggles(null, null, null, !metro.backupFoldersEnabled, null) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_toggle_folders")
                    )
                }
                item {
                    LiquidGlassChip(
                        label = "Авто 24ч",
                        selected = metro.autoBackupEnabled,
                        onClick = { onUpdateBackupToggles(!metro.autoBackupEnabled, null, null, null, null) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_toggle_auto")
                    )
                }
                item {
                    LiquidGlassChip(
                        label = "Wi-Fi",
                        selected = metro.backupWifiOnly,
                        onClick = { onUpdateBackupToggles(null, null, null, null, !metro.backupWifiOnly) },
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_toggle_wifi")
                    )
                }
            }

            // Inline snapshot creator OR Quick Actions row
            if (showInlineCreate) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftLabel,
                        onValueChange = { draftLabel = it },
                        label = { Text("Название снимка") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("compact_backup_label_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showInlineCreate = false },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Text("Отмена")
                        }
                        OutlinedButton(
                            onClick = {
                                onCreateBackup(draftLabel.trim())
                                showInlineCreate = false
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compact_backup_confirm_btn")
                        ) {
                            Text("Сохранить")
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showInlineCreate = true },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compact_create_backup_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Снимок", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenFullBackupSettings,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("compact_open_cloud_btn")
                    ) {
                        Text("Управление →", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Recent 3 snapshots monitor with Restore / Delete confirmations
            when (backupsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = accent)
                    }
                }
                is UiState.Error -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Ошибка чтения Firestore: ${backupsState.message}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFEF4444)
                        )
                        OutlinedButton(
                            onClick = onRetrySync,
                            modifier = Modifier.heightIn(min = 48.dp).testTag("compact_sync_retry_btn")
                        ) {
                            Text("Повторить синхронизацию")
                        }
                    }
                }
                is UiState.Success -> {
                    val recent = backupsState.data.take(3)
                    if (recent.isEmpty()) {
                        Text(
                            text = if (isLocalPreview) "Локальных снимков пока нет — сохраните текущую тему."
                            else "В Firestore пока нет копий — нажмите «Снимок».",
                            style = MaterialTheme.typography.bodySmall,
                            color = atelier.ink.copy(alpha = 0.65f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            recent.forEach { backup ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = atelier.background.copy(alpha = 0.45f),
                                    border = BorderStroke(0.8.dp, atelier.hairline),
                                    modifier = Modifier.fillMaxWidth().testTag("compact_backup_row_${backup.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = backup.label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = atelier.ink,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${backup.deviceName} · ${backup.summary}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = atelier.ink.copy(alpha = 0.65f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { restoreCandidate = backup },
                                            modifier = Modifier.size(48.dp).testTag("compact_restore_${backup.id}")
                                        ) {
                                            Icon(Icons.Default.Restore, contentDescription = "Восстановить ${backup.label}", tint = accent, modifier = Modifier.size(19.dp))
                                        }
                                        IconButton(
                                            onClick = { deleteCandidate = backup },
                                            modifier = Modifier.size(48.dp).testTag("compact_delete_${backup.id}")
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Удалить ${backup.label}", tint = Color(0xFFEF4444).copy(alpha = 0.85f), modifier = Modifier.size(19.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLocalPreview) {
                TextButton(
                    onClick = onSwitchToGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Подключить Google Cloud Sync", color = accent, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }

    restoreCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { restoreCandidate = null },
            title = { Text("Восстановить снимок?") },
            text = { Text("Применить «${target.label}» (тема, акрил, макет, панель задач) поверх текущих настроек?") },
            confirmButton = {
                TextButton(onClick = {
                    restoreCandidate = null
                    onRestoreBackup(target)
                }) { Text("Восстановить") }
            },
            dismissButton = {
                TextButton(onClick = { restoreCandidate = null }) { Text("Отмена") }
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            title = { Text("Удалить копию?") },
            text = { Text("Снимок «${target.label}» будет удалён без возможности отмены.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteCandidate = null
                    onDeleteBackup(target.id)
                }) { Text("Удалить", color = Color(0xFFEF4444)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun SyncMetricPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = atelier.background.copy(alpha = 0.50f),
        border = BorderStroke(0.8.dp, atelier.hairline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = atelier.ink,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.65f),
                fontSize = 10.sp,
                maxLines = 1
            )
        }
    }
}
