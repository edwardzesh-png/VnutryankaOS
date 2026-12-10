package com.example.ui.launcher

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.model.CustomWidget
import com.example.data.model.ThemeCatalog
import com.example.data.model.parseHexColor
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors

@Composable
fun WorkshopWidgetSyncBar(
    isLocalPreview: Boolean,
    widgetCount: Int,
    cornerDp: Int,
    onAddQuickWidget: () -> Unit,
    onOpenWidgetsStudio: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(cornerDp.coerceAtLeast(14).dp),
        accentColor = atelier.accent,
        modifier = modifier
            .fillMaxWidth()
            .testTag("workshop_widget_sync_bar"),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f).clickable {
                    if (isLocalPreview) onSwitchToGoogleSignIn() else onOpenWidgetsStudio()
                }
            ) {
                Icon(
                    imageVector = if (isLocalPreview) Icons.Default.CloudOff else Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = if (isLocalPreview) atelier.secondaryAccent else atelier.primary,
                    modifier = Modifier.size(18.dp)
                )
                Column {
                    Text(
                        text = if (isLocalPreview) {
                            "Виджеты мастерской ($widgetCount · Локально)"
                        } else {
                            "Firestore Sync ✓ · Виджеты ($widgetCount)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isLocalPreview) {
                            "Нажмите, чтобы войти в Google и синхронизировать"
                        } else {
                            "Данные мастерской обновляются в реальном времени"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    onClick = onOpenWidgetsStudio,
                    shape = RoundedCornerShape(cornerDp.coerceAtLeast(4).dp),
                    color = atelier.background,
                    border = BorderStroke(1.dp, atelier.hairline)
                ) {
                    Box(modifier = Modifier.padding(7.dp)) {
                        Icon(Icons.Default.Extension, contentDescription = "Студия виджетов", tint = atelier.ink, modifier = Modifier.size(16.dp))
                    }
                }
                Surface(
                    onClick = onAddQuickWidget,
                    shape = RoundedCornerShape(cornerDp.coerceAtLeast(4).dp),
                    color = atelier.accent,
                    modifier = Modifier.testTag("home_quick_add_widget_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Добавить виджет", tint = Color.White, modifier = Modifier.size(15.dp))
                        Text("Виджет", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun WorkshopWidgetQuickEditDialog(
    widget: CustomWidget?,
    accentFallback: String,
    isLocalPreview: Boolean,
    onDismiss: () -> Unit,
    onCreateNew: (title: String, type: String, developer: String, accentHex: String, body: String, cols: Int, rows: Int) -> Unit,
    onUpdateExisting: (CustomWidget) -> Unit,
    onDeleteExisting: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val isEdit = widget != null
    var title by remember(widget) { mutableStateOf(widget?.title ?: "Сводка мастерской") }
    var bodyText by remember(widget) {
        mutableStateOf(widget?.bodyText ?: "Запись на сегодня: доделать эскиз, проверить печать и палитру.")
    }
    var widgetType by remember(widget) { mutableStateOf(widget?.widgetType ?: "ATELIER_CARD") }
    var accentHex by remember(widget) { mutableStateOf(widget?.accentHex ?: accentFallback) }
    var spanCols by remember(widget) { mutableIntStateOf(widget?.spanCols ?: 2) }

    val presets = listOf(
        "ATELIER_CARD" to "Карточка",
        "TODO_STAMP" to "Задачи",
        "WEATHER_INK" to "Погода",
        "SYSTEM_MONITOR" to "Система"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = atelier.surface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEdit) "Редактировать виджет" else "Новый виджет мастерской",
                        color = atelier.ink
                    )
                    Text(
                        text = if (isLocalPreview) "Сохранится локально (превью)" else "Синхронизация с Cloud Firestore",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.primary
                    )
                }
                if (widget != null) {
                    IconButton(onClick = {
                        onDeleteExisting(widget.id)
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить виджет", tint = atelier.secondaryAccent)
                    }
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок виджета") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("widget_dialog_title_input")
                )
                OutlinedTextField(
                    value = bodyText,
                    onValueChange = { bodyText = it },
                    label = { Text("Текст / заметка пространства") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth().testTag("widget_dialog_body_input")
                )

                Text("Тип виджета:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { (code, label) ->
                        FilterChip(
                            selected = widgetType == code,
                            onClick = { widgetType = code },
                            label = { Text(label) }
                        )
                    }
                }

                Text("Ширина на столе:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2 to "2 кол.", 4 to "Широкий 4 кол.").forEach { (cols, lbl) ->
                        FilterChip(
                            selected = spanCols == cols,
                            onClick = { spanCols = cols },
                            label = { Text(lbl) }
                        )
                    }
                }

                Text("Акцент карточки:", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ThemeCatalog.accentSwatches) { hex ->
                        val active = accentHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(hex))
                                .border(if (active) 2.5.dp else 1.dp, atelier.ink, CircleShape)
                                .clickable { accentHex = hex }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val safeTitle = title.trim().ifBlank { "Арт-мастерская" }
                    val safeBody = bodyText.trim().ifBlank { "Активные данные мастерской" }
                    if (widget != null) {
                        onUpdateExisting(
                            widget.copy(
                                title = safeTitle,
                                widgetType = widgetType,
                                accentHex = accentHex,
                                bodyText = safeBody,
                                spanCols = spanCols
                            )
                        )
                    } else {
                        onCreateNew(
                            safeTitle,
                            widgetType,
                            "Мастерская Внутрянка",
                            accentHex,
                            safeBody,
                            spanCols,
                            1
                        )
                    }
                    onDismiss()
                },
                modifier = Modifier.testTag("widget_dialog_save_button")
            ) {
                Text(if (isEdit) "Сохранить" else "Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
