package com.example.ui.launcher

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CustomWidget
import com.example.data.model.InstalledApp
import com.example.data.model.LauncherFolder
import com.example.data.model.StudioDestination
import com.example.data.model.SystemAppTab
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.util.QuickCommandEngine
import com.example.util.QuickCommandIntent

@Composable
fun QuickCommandOverlay(
    installedApps: List<InstalledApp>,
    folders: List<LauncherFolder>,
    customWidgets: List<CustomWidget>,
    lockedFolderIds: Set<String>,
    recentAppPackages: List<String> = emptyList(),
    undoCount: Int = 0,
    onDismiss: () -> Unit,
    onLaunchApp: (String) -> Unit,
    onOpenFolder: (LauncherFolder) -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onOpenSystemApp: (SystemAppTab) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleMinimalMode: () -> Unit,
    onUndoCustomization: () -> Unit = {},
    onNotify: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val parsedIntent = remember(query) { QuickCommandEngine.parseCommandIntent(query) }
    val recentApps = remember(recentAppPackages, installedApps) {
        recentAppPackages.mapNotNull { pkg -> installedApps.firstOrNull { it.packageName == pkg } }.take(4)
    }
    val matchingApps = remember(query, installedApps) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) installedApps.take(6)
        else installedApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }.take(8)
    }
    val matchingFolders = remember(query, folders) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) folders.take(4)
        else folders.filter { it.name.lowercase().contains(q) }.take(6)
    }
    val matchingWidgets = remember(query, customWidgets) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else customWidgets.filter {
            it.title.lowercase().contains(q) || it.bodyText.lowercase().contains(q)
        }.take(4)
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(24.dp),
            highlighted = true,
            modifier = Modifier.fillMaxWidth().testTag("quick_command_dialog"),
            contentPadding = PaddingValues(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Командная строка Win+S",
                        style = MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (undoCount > 0) {
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(10.dp),
                                highlighted = true,
                                onClick = { onUndoCustomization(); onDismiss() },
                                modifier = Modifier.heightIn(min = 48.dp).testTag("quick_command_undo"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(14.dp))
                                    Text("Отмена ($undoCount)", style = MaterialTheme.typography.labelSmall, color = atelier.ink)
                                }
                            }
                        }
                        LiquidGlassIconBadge(
                            icon = Icons.Default.Close,
                            contentDescription = "Закрыть",
                            onClick = onDismiss,
                            size = 48.dp
                        )
                    }
                }
                Text(
                    text = "Приложения, папки, расчёт («= 245*18»), звонок или настройки",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.68f)
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Поиск или = 1280*0.15 ...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("quick_command_input")
                )
                Spacer(Modifier.height(10.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (query.isBlank() && recentApps.isNotEmpty()) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Default.History, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(14.dp))
                                    Text("Недавние (4)", style = MaterialTheme.typography.labelMedium, color = atelier.accent, fontWeight = FontWeight.Bold)
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(recentApps, key = { "rec_${it.packageName}" }) { app ->
                                        Surface(
                                            onClick = { onDismiss(); onLaunchApp(app.packageName) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = atelier.primary.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.4f)),
                                            modifier = Modifier.testTag("recent_chip_${app.packageName}")
                                        ) {
                                            Text(
                                                text = app.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = atelier.ink,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (parsedIntent != null) {
                        item {
                            when (parsedIntent) {
                                is QuickCommandIntent.MathResult -> {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.ELEVATED,
                                        shape = RoundedCornerShape(14.dp),
                                        highlighted = true,
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("Calc", parsedIntent.formatted))
                                            onNotify("Результат ${parsedIntent.formatted} скопирован")
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("quick_command_math_card"),
                                        contentPadding = PaddingValues(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.Calculate, contentDescription = null, tint = atelier.primary)
                                                Column {
                                                    Text("= ${parsedIntent.formatted}", style = MaterialTheme.typography.titleLarge, color = atelier.ink, fontWeight = FontWeight.Bold)
                                                    Text(parsedIntent.expression, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.7f))
                                                }
                                            }
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Копировать", tint = atelier.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                is QuickCommandIntent.OpenDialer -> CommandActionRow(
                                    icon = Icons.Default.Call,
                                    title = if (parsedIntent.query.isBlank()) "Открыть Звонки" else "Позвонить: ${parsedIntent.query}",
                                    subtitle = "Оформленный набор номера",
                                    onClick = { onDismiss(); onOpenSystemApp(SystemAppTab.DIALER) }
                                )
                                is QuickCommandIntent.OpenMessages -> CommandActionRow(
                                    icon = Icons.AutoMirrored.Filled.Message,
                                    title = if (parsedIntent.query.isBlank()) "Открыть Сообщения" else "Написать: ${parsedIntent.query}",
                                    subtitle = "Стиль вашей активной темы",
                                    onClick = { onDismiss(); onOpenSystemApp(SystemAppTab.MESSAGES) }
                                )
                                QuickCommandIntent.OpenSettings -> CommandActionRow(
                                    icon = Icons.Default.Settings,
                                    title = "Открыть Параметры Win",
                                    subtitle = "Компактные настройки системы",
                                    onClick = { onDismiss(); onNavigate(StudioDestination.WIN_SETTINGS) }
                                )
                                QuickCommandIntent.OpenThemeEditor -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Редактор цветов темы",
                                    subtitle = "Primary, Accent и фон",
                                    onClick = { onDismiss(); onNavigate(StudioDestination.THEME_EDITOR) }
                                )
                                QuickCommandIntent.OpenIconEditor -> CommandActionRow(
                                    icon = Icons.Default.Apps,
                                    title = "Редактор иконок",
                                    subtitle = "Форма, подложка и значки",
                                    onClick = { onDismiss(); onNavigate(StudioDestination.ICON_EDITOR) }
                                )
                                QuickCommandIntent.OpenPhotoEditor -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Фото-студия",
                                    subtitle = "Слои, текст и фильтры",
                                    onClick = { onDismiss(); onNavigate(StudioDestination.PHOTO_EDITOR) }
                                )
                                QuickCommandIntent.OpenExplorer -> CommandActionRow(
                                    icon = Icons.Default.Folder,
                                    title = "Проводник файлов",
                                    subtitle = "Память телефона и проекты",
                                    onClick = { onDismiss(); onOpenSystemApp(SystemAppTab.EXPLORER) }
                                )
                                QuickCommandIntent.OpenGallery -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Галерея и обои",
                                    subtitle = "Фотографии и проекты",
                                    onClick = { onDismiss(); onOpenSystemApp(SystemAppTab.GALLERY) }
                                )
                                QuickCommandIntent.OpenGuide -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Интерактивный гид",
                                    subtitle = "Обзор всех возможностей",
                                    onClick = { onDismiss(); onNavigate(StudioDestination.GUIDE) }
                                )
                                QuickCommandIntent.ToggleDarkMode -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Переключить тёмный / светлый режим",
                                    subtitle = "Мгновенная смена темы",
                                    onClick = { onDismiss(); onToggleDarkMode() }
                                )
                                QuickCommandIntent.ToggleMinimalMode -> CommandActionRow(
                                    icon = Icons.Default.AutoAwesome,
                                    title = "Переключить режим минимализма",
                                    subtitle = "Чистый рабочий стол",
                                    onClick = { onDismiss(); onToggleMinimalMode() }
                                )
                            }
                        }
                    }

                    if (matchingFolders.isNotEmpty()) {
                        item {
                            Text("Папки", style = MaterialTheme.typography.labelMedium, color = atelier.ink.copy(alpha = 0.65f))
                        }
                        items(matchingFolders, key = { "qf_${it.id}" }) { folder ->
                            val isLocked = folder.id in lockedFolderIds
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(14.dp),
                                onClick = { onDismiss(); onOpenFolder(folder) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(if (isLocked) Icons.Default.Lock else Icons.Default.Folder, contentDescription = null, tint = atelier.primary)
                                    Text(folder.name, style = MaterialTheme.typography.bodyMedium, color = atelier.ink, modifier = Modifier.weight(1f))
                                    Text(if (isLocked) "Сейф" else "${folder.packageNames.size} эл.", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }

                    if (matchingWidgets.isNotEmpty()) {
                        item {
                            Text("Виджеты мастерской", style = MaterialTheme.typography.labelMedium, color = atelier.ink.copy(alpha = 0.65f))
                        }
                        items(matchingWidgets, key = { "qw_${it.id}" }) { w ->
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Widgets, contentDescription = null, tint = atelier.accent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(w.title, style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                        Text(w.bodyText, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    if (matchingApps.isNotEmpty()) {
                        item {
                            Text("Приложения", style = MaterialTheme.typography.labelMedium, color = atelier.ink.copy(alpha = 0.65f))
                        }
                        items(matchingApps, key = { "qa_${it.packageName}" }) { app ->
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = RoundedCornerShape(14.dp),
                                onClick = { onDismiss(); onLaunchApp(app.packageName) },
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Apps, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(18.dp))
                                    Text(app.label, style = MaterialTheme.typography.bodyMedium, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
private fun CommandActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(14.dp),
        highlighted = true,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = atelier.accent)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.72f))
            }
        }
    }
}
