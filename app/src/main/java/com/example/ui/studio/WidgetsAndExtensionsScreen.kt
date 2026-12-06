package com.example.ui.studio

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomWidget
import com.example.data.model.LauncherExtension
import com.example.data.model.SystemWidgetSummary
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.parseHexColor
import com.example.system.LauncherAppWidgetManager
import com.example.ui.launcher.EmbeddedSystemAppWidgetCard
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.widgetTypeShortRu
import com.example.ui.theme.LocalAtelierColors

private data class WidgetTypeSpec(
    val code: String,
    val label: String,
    val explanation: String,
    val sampleBody: String
)

@Composable
fun WidgetsAndExtensionsScreen(
    widgetsState: UiState<List<CustomWidget>>,
    extensionsState: UiState<List<LauncherExtension>>,
    systemWidgets: List<SystemWidgetSummary>,
    boundAppWidgetIds: List<Int> = emptyList(),
    onBack: () -> Unit,
    onAddCustomWidget: (title: String, type: String, dev: String, accentHex: String, body: String, cols: Int, rows: Int) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onBindAppWidget: (Int) -> Unit = {},
    onRemoveBoundAppWidget: (Int) -> Unit = {},
    onInstallOrToggleExtension: (LauncherExtension) -> Unit
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    var tab by remember { mutableIntStateOf(0) }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.ink),
                    modifier = Modifier.size(42.dp).testTag("widgets_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("виджеты и модули", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                    Text(
                        "Живые информационные плитки и дополнительные возможности рабочего стола",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                }
            }

            // Metro Pivot Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                listOf(
                    0 to "виджеты",
                    1 to "модули"
                ).forEach { (idx, title) ->
                    val active = tab == idx
                    Column(modifier = Modifier.clickable { tab = idx }) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = if (active) atelier.ink else atelier.ink.copy(alpha = 0.35f)
                        )
                        if (active) {
                            Spacer(Modifier.height(2.dp))
                            Box(Modifier.width(44.dp).height(3.dp).background(atelier.accent))
                        }
                    }
                }
            }

            if (tab == 0) {
                WidgetsBuilderTab(
                    widgetsState = widgetsState,
                    systemWidgets = systemWidgets,
                    boundAppWidgetIds = boundAppWidgetIds,
                    onAddWidget = onAddCustomWidget,
                    onDeleteWidget = onDeleteWidget,
                    onBindAppWidget = onBindAppWidget,
                    onRemoveBoundAppWidget = onRemoveBoundAppWidget
                )
            } else {
                ExtensionsTab(
                    extensionsState = extensionsState,
                    onInstallOrToggle = onInstallOrToggleExtension
                )
            }
        }
    }
}

@Composable
private fun WidgetsBuilderTab(
    widgetsState: UiState<List<CustomWidget>>,
    systemWidgets: List<SystemWidgetSummary>,
    boundAppWidgetIds: List<Int>,
    onAddWidget: (String, String, String, String, String, Int, Int) -> Unit,
    onDeleteWidget: (String) -> Unit,
    onBindAppWidget: (Int) -> Unit,
    onRemoveBoundAppWidget: (Int) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    var pendingAllocatedId by remember { mutableStateOf<Int?>(null) }

    val configureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = pendingAllocatedId
        pendingAllocatedId = null
        if (id != null && result.resultCode == Activity.RESULT_OK) {
            onBindAppWidget(id)
        } else if (id != null) {
            LauncherAppWidgetManager.deleteWidgetId(context, id)
        }
    }

    val pickOrBindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val id = result.data?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, -1)
            ?.takeIf { it > 0 } ?: pendingAllocatedId
        if (result.resultCode == Activity.RESULT_OK && id != null) {
            val cfgIntent = LauncherAppWidgetManager.getConfigureIntent(context, id)
            if (cfgIntent != null) {
                pendingAllocatedId = id
                configureLauncher.launch(cfgIntent)
            } else {
                pendingAllocatedId = null
                onBindAppWidget(id)
            }
        } else {
            if (id != null) LauncherAppWidgetManager.deleteWidgetId(context, id)
            pendingAllocatedId = null
        }
    }
    val widgetTypes = remember {
        listOf(
            WidgetTypeSpec(
                code = "ATELIER_CARD",
                label = "Карточка мастерской",
                explanation = "Текстовая заметка, напоминание или девиз дня на живой плитке",
                sampleBody = "Фокус дня: чистый рабочий стол и минимум отвлечений."
            ),
            WidgetTypeSpec(
                code = "SYSTEM_MONITOR",
                label = "Монитор системы",
                explanation = "Показывает заряд, активность энерго-эко и статус памяти устройства",
                sampleBody = "Заряд 84% · Нагрузка GPU: низкая · Свободно 42 ГБ"
            ),
            WidgetTypeSpec(
                code = "WEATHER_INK",
                label = "Погода чернилами",
                explanation = "Краткая погодная сводка на плитке без лишнего визуального шума",
                sampleBody = "+14°C · Переменная облачность · Ветер 3 м/с"
            ),
            WidgetTypeSpec(
                code = "TODO_STAMP",
                label = "Список дел",
                explanation = "Короткий список текущих задач прямо на стартовой мозаике",
                sampleBody = "1. Проверить макет  2. Сделать копию в облако"
            )
        )
    }

    var title by remember { mutableStateOf("Пульс мастерской") }
    var devName by remember { mutableStateOf("Мастерская Внутрянка") }
    var bodyText by remember { mutableStateOf(widgetTypes.first().sampleBody) }
    var selectedSpec by remember { mutableStateOf(widgetTypes.first()) }
    var accentHex by remember { mutableStateOf("#2B3440") }
    var spanCols by remember { mutableIntStateOf(2) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // LIVE WIDGET PREVIEW
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Пример виджета на рабочем столе (живой предпросмотр)", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                Text(
                    "Так карточка будет выглядеть среди ваших плиток после добавления (ширина ${spanCols} из 4 колонок)",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.68f)
                )
                val previewAccent = parseHexColor(accentHex, atelier.accent)
                val widthFraction = when (spanCols) {
                    4 -> 1f
                    3 -> 0.85f
                    else -> 0.68f
                }
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, previewAccent),
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .height(112.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Brush.linearGradient(listOf(atelier.surface, atelier.background)))
                        .testTag("live_widget_preview")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = title.ifBlank { "Без названия" },
                                style = MaterialTheme.typography.titleSmall,
                                color = atelier.ink,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = widgetTypeShortRu(selectedSpec.code),
                                style = MaterialTheme.typography.labelSmall,
                                color = previewAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = bodyText.ifBlank { "Введите текст виджета ниже..." },
                            style = MaterialTheme.typography.bodySmall,
                            color = atelier.ink.copy(alpha = 0.84f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${devName.ifBlank { "Автор" }} · ${spanCols}×1",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.ink.copy(alpha = 0.58f)
                        )
                    }
                }
            }
        }

        // BUILDER
        item {
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Конструктор плитки-виджета", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                    Text(
                        "Создайте свою живую карточку для рабочего стола или выберите готовый системный виджет Android ниже",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Заголовок виджета") },
                        singleLine = true,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = devName,
                        onValueChange = { devName = it },
                        label = { Text("Источник или автор (необязательно)") },
                        singleLine = true,
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bodyText,
                        onValueChange = { bodyText = it },
                        label = { Text("Текст внутри виджета") },
                        shape = RoundedCornerShape(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Тип виджета", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(widgetTypes) { spec ->
                            MetroOptionTileChip(
                                selected = selectedSpec.code == spec.code,
                                label = spec.label,
                                cornerDp = 2,
                                onClick = {
                                    selectedSpec = spec
                                    if (bodyText.isBlank() || widgetTypes.any { it.sampleBody == bodyText }) {
                                        bodyText = spec.sampleBody
                                    }
                                }
                            )
                        }
                    }
                    Text(
                        text = selectedSpec.explanation,
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.accent
                    )

                    Text("Ширина на сетке Lumia и цвет рамки", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(2, 3, 4).forEach { cols ->
                            MetroOptionTileChip(
                                selected = spanCols == cols,
                                label = "${cols}×1",
                                cornerDp = 2,
                                onClick = { spanCols = cols }
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ThemeCatalog.accentSwatches.take(6)) { hex ->
                            val selected = accentHex.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(lumiaGradientBrush(parseHexColor(hex)))
                                    .border(if (selected) 2.5.dp else 1.dp, atelier.ink, RoundedCornerShape(2.dp))
                                    .clickable { accentHex = hex }
                            )
                        }
                    }

                    Surface(
                        onClick = { onAddWidget(title, selectedSpec.code, devName, accentHex, bodyText, spanCols, 1) },
                        shape = RoundedCornerShape(2.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(2.dp))
                            .background(lumiaGradientBrush(atelier.accent))
                            .testTag("add_widget_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("Добавить виджет на рабочий стол", color = Color.White, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        // ACTIVE WIDGETS WITH VISUAL MINI-CARDS
        if (widgetsState is UiState.Success && widgetsState.data.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Активные виджеты на вашем столе (${widgetsState.data.size})", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                    Text(
                        "Эти плитки уже показываются в вашей стартовой мозаике — их можно удалить в любой момент",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                }
            }
            items(widgetsState.data, key = { it.id }) { widget ->
                val accent = parseHexColor(widget.accentHex, atelier.accent)
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, accent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(2.dp))
                        .background(Brush.linearGradient(listOf(atelier.surface, atelier.background)))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Live Mini-Tile Thumbnail
                            Box(
                                modifier = Modifier
                                    .size(width = 52.dp, height = 52.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(lumiaGradientBrush(accent))
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Widgets, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${widget.title} (${widget.spanCols}×${widget.spanRows})", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                Text(widget.bodyText, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.78f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${widgetTypeShortRu(widget.widgetType)} · ${widget.developerName}", style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                        }
                        IconButton(onClick = { onDeleteWidget(widget.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = atelier.secondaryAccent)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = atelier.surface,
                border = BorderStroke(1.2.dp, atelier.primary),
                modifier = Modifier.fillMaxWidth().testTag("appwidget_host_section")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Хост системных виджетов Android (AppWidgetHost)",
                        style = MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Выбирайте настоящие виджеты погоды, календаря, заметок и плееров прямо на рабочий стол V.nutryanka.oS.",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.72f)
                    )
                    OutlinedButton(
                        shape = RoundedCornerShape(8.dp),
                        onClick = {
                            val newId = LauncherAppWidgetManager.allocateWidgetId(context)
                            pendingAllocatedId = newId
                            runCatching {
                                pickOrBindLauncher.launch(LauncherAppWidgetManager.buildPickIntent(newId))
                            }.onFailure {
                                LauncherAppWidgetManager.deleteWidgetId(context, newId)
                                pendingAllocatedId = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("pick_system_appwidget_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Выбрать системный виджет Android")
                    }
                }
            }
        }

        if (boundAppWidgetIds.isNotEmpty()) {
            items(boundAppWidgetIds, key = { "bound_sys_$it" }) { appWidgetId ->
                EmbeddedSystemAppWidgetCard(
                    appWidgetId = appWidgetId,
                    cornerDp = 8,
                    onRemove = {
                        LauncherAppWidgetManager.deleteWidgetId(context, appWidgetId)
                        onRemoveBoundAppWidget(appWidgetId)
                    }
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Каталог провайдеров Android (${systemWidgets.size})", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                Text(
                    "Нажмите «На стол» для привязки живого AppWidgetHost или карточки-связки",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.68f)
                )
            }
        }
        items(systemWidgets.take(12)) { sys ->
            Surface(
                shape = RoundedCornerShape(2.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sys.label, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                        Text("${sys.packageName} · ${sys.minWidthDp}×${sys.minHeightDp}dp", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                    OutlinedButton(
                        shape = RoundedCornerShape(2.dp),
                        onClick = {
                            val newId = LauncherAppWidgetManager.allocateWidgetId(context)
                            if (LauncherAppWidgetManager.bindProviderIfAllowed(context, newId, sys.providerInfo)) {
                                val cfg = LauncherAppWidgetManager.getConfigureIntent(context, newId)
                                if (cfg != null) {
                                    pendingAllocatedId = newId
                                    configureLauncher.launch(cfg)
                                } else {
                                    onBindAppWidget(newId)
                                }
                            } else {
                                pendingAllocatedId = newId
                                runCatching {
                                    pickOrBindLauncher.launch(LauncherAppWidgetManager.buildBindPermissionIntent(newId, sys.providerInfo))
                                }.onFailure {
                                    LauncherAppWidgetManager.deleteWidgetId(context, newId)
                                    pendingAllocatedId = null
                                    onAddWidget(sys.label, "ANDROID_BRIDGE", sys.packageName, "#A6262E", "Системный виджет: ${sys.label}", 2, 1)
                                }
                            }
                        }
                    ) {
                        Text("На стол")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExtensionsTab(
    extensionsState: UiState<List<LauncherExtension>>,
    onInstallOrToggle: (LauncherExtension) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val catalogExtensions = remember {
        listOf(
            LauncherExtension(name = "Полутоновые фильтры чернил", category = "FILTER_PACK", version = "1.2.0", author = "Мастерская Внутрянка", enabled = true),
            LauncherExtension(name = "Жесты Про: быстрые макросы", category = "GESTURE_MACRO", version = "2.0.1", author = "Ателье Ядро", enabled = true),
            LauncherExtension(name = "Кроссплатформенные иконки", category = "THEME_PACK", version = "1.4.0", author = "Сообщество", enabled = false),
            LauncherExtension(name = "Интерактивные карточки блокировки", category = "LOCKSCREEN_PLUGIN", version = "1.1.0", author = "Мастерская Внутрянка", enabled = true)
        )
    }
    var customExtName by remember { mutableStateOf("") }
    var expandedKey by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Модули и плагины лаунчера", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                Text(
                    "Безопасные настройки-расширения: добавляют новые фильтры, жесты и карточки. Нажмите на любой модуль ниже, чтобы посмотреть пример его работы.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.74f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = customExtName,
                    onValueChange = { customExtName = it },
                    label = { Text("Добавить свой модуль (название)") },
                    singleLine = true,
                    shape = RoundedCornerShape(2.dp),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = {
                        if (customExtName.isNotBlank()) {
                            onInstallOrToggle(
                                LauncherExtension(
                                    name = customExtName,
                                    category = "COMMUNITY_PACK",
                                    version = "1.0.0",
                                    author = "Пользователь",
                                    enabled = true
                                )
                            )
                            customExtName = ""
                        }
                    },
                    shape = RoundedCornerShape(2.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .height(52.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(lumiaGradientBrush(atelier.accent))
                ) {
                    Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        Text("Добавить", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        if (extensionsState is UiState.Success && extensionsState.data.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Установленные у вас (${extensionsState.data.size})", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                    Text(
                        "Переключатель справа включает или отключает модуль; нажатие на карточку открывает наглядный пример",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.68f)
                    )
                }
            }
            items(extensionsState.data, key = { it.id }) { ext ->
                val rowKey = "inst_${ext.id}"
                ExtensionCardWithExample(
                    ext = ext,
                    buttonLabel = null,
                    isExpanded = expandedKey == rowKey,
                    onToggleExpand = { expandedKey = if (expandedKey == rowKey) null else rowKey },
                    onAction = { onInstallOrToggle(ext) }
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Каталог готовых модулей мастерской", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                Text(
                    "Нажмите на строку для подробного примера или кнопку «Добавить» для установки в ваш профиль",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.ink.copy(alpha = 0.68f)
                )
            }
        }
        items(catalogExtensions) { preset ->
            val rowKey = "cat_${preset.name}"
            ExtensionCardWithExample(
                ext = preset,
                buttonLabel = "Добавить",
                isExpanded = expandedKey == rowKey,
                onToggleExpand = { expandedKey = if (expandedKey == rowKey) null else rowKey },
                onAction = { onInstallOrToggle(preset) }
            )
        }
    }
}

@Composable
private fun ExtensionCardWithExample(
    ext: LauncherExtension,
    buttonLabel: String?,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onAction: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val (categoryRu, explanation, demoBadges) = remember(ext.category, ext.name) {
        when (ext.category) {
            "FILTER_PACK" -> Triple(
                "Фильтры и графика",
                "Добавляет зерно бумаги, контраст чернил и мягкие блики на фото и обои стола.",
                listOf("Зерно +18%", "Контраст печати", "Виньетка")
            )
            "GESTURE_MACRO" -> Triple(
                "Жесты и сценарии",
                "Позволяет запускать сразу два действия по одному жесту (например, свернуть панели + открыть фотостудию).",
                listOf("Свайп -> Фото", "Щипок -> Хаб")
            )
            "THEME_PACK" -> Triple(
                "Пакет оформления",
                "Приводит значки сторонних приложений к единой форме и цвету темы на всех экранах.",
                listOf("Штамп", "Дуотон", "Синхронизация")
            )
            "LOCKSCREEN_PLUGIN" -> Triple(
                "Экран блокировки",
                "Добавляет живой музыкальный плеер, счётчик энергорежима и быстрый ответ на экран блокировки.",
                listOf("Плеер", "Ответы", "Статус Эко")
            )
            else -> Triple(
                "Пользовательский модуль",
                "Подключает ваш собственный набор параметров и сохранённых пресетов в лаунчере.",
                listOf("Активен", "В профиле")
            )
        }
    }

    Surface(
        shape = RoundedCornerShape(2.dp),
        color = atelier.surface,
        border = BorderStroke(1.dp, if (isExpanded) atelier.accent else atelier.hairline),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(lumiaGradientBrush(if (ext.enabled) atelier.accent else atelier.ink.copy(alpha = 0.4f))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Extension, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ext.name, style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                        Text(
                            "$categoryRu · v${ext.version} · ${ext.author}",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.accent
                        )
                    }
                }
                if (buttonLabel != null) {
                    OutlinedButton(onClick = onAction, shape = RoundedCornerShape(2.dp)) { Text(buttonLabel) }
                } else {
                    Switch(checked = ext.enabled, onCheckedChange = { onAction() })
                }
            }

            Text(
                text = explanation,
                style = MaterialTheme.typography.labelSmall,
                color = atelier.ink.copy(alpha = 0.78f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = atelier.accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isExpanded) "Скрыть живой пример" else "Нажмите, чтобы увидеть пример работы",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Surface(
                    shape = RoundedCornerShape(2.dp),
                    color = atelier.background,
                    border = BorderStroke(1.dp, atelier.accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                if (ext.enabled) Icons.Default.CheckCircle else Icons.Default.Info,
                                contentDescription = null,
                                tint = atelier.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (ext.enabled) "Состояние: активно — эффект применён" else "Состояние: отключено — нажмите переключатель",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(demoBadges) { badge ->
                                Surface(
                                    shape = RoundedCornerShape(2.dp),
                                    color = if (ext.enabled) atelier.accent.copy(alpha = 0.16f) else atelier.surface,
                                    border = BorderStroke(1.dp, atelier.hairline)
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = atelier.ink,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
