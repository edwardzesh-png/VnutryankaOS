package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileSize
import com.example.data.model.MetroTileStyle
import com.example.data.model.StudioDestination
import com.example.ui.launcher.LiveTileAndIconPreviewCard
import com.example.ui.launcher.MetroOptionTileChip
import com.example.ui.launcher.VisualIconFilterRow
import com.example.ui.launcher.VisualIconShapeRow
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveMetroTileVisual
import com.example.ui.theme.LocalAtelierColors

@Composable
fun InteractiveLauncherGuideScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onBack: () -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val cornerDp = metro.tileCornerDp
    val chapters = remember {
        listOf(
            "1. Плитки Lumia",
            "2. Иконки и темы",
            "3. Вложенные папки",
            "4. Тренажёр жестов",
            "5. Блок, фото, виджеты",
            "6. Облако и ПИН 1111"
        )
    }
    var activeChapter by remember { mutableIntStateOf(0) }
    val completedChapters = remember { mutableStateListOf(0) }

    fun selectChapter(idx: Int) {
        activeChapter = idx
        if (idx !in completedChapters) completedChapters.add(idx)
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
                .testTag("interactive_guide_screen")
        ) {
            // Header with Tooltips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetroButtonTooltipBox(
                    tooltipTitle = "Вернуться назад",
                    tooltipText = "Закрывает руководство и возвращает обратно в Хаб студии"
                ) {
                    Surface(
                        onClick = onBack,
                        shape = RoundedCornerShape(cornerDp.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.ink),
                        modifier = Modifier.size(48.dp).testTag("guide_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = atelier.ink)
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("интерактивный гид", style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                    Text(
                        text = "Изучено глав: ${completedChapters.size} из ${chapters.size} · пробуйте элементы прямо здесь",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.accent
                    )
                }
            }

            // Progress Bar
            LinearProgressIndicator(
                progress = { completedChapters.size.toFloat() / chapters.size.toFloat() },
                color = atelier.accent,
                trackColor = atelier.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(5.dp)
            )

            Spacer(Modifier.height(8.dp))

            // Metro Pivot Chapter Strip
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(chapters) { idx, title ->
                    val done = idx in completedChapters
                    MetroOptionTileChip(
                        selected = activeChapter == idx,
                        label = if (done) "✓ $title" else title,
                        cornerDp = cornerDp,
                        onClick = { selectChapter(idx) },
                        modifier = Modifier.testTag("guide_chapter_$idx")
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeChapter) {
                    0 -> item {
                        GuideTilesSandboxChapter(
                            metro = metro,
                            onApplyStyleToLauncher = onSetMetroTileStyle,
                            onNextChapter = { selectChapter(1) }
                        )
                    }
                    1 -> item {
                        GuideIconsAndThemesChapter(
                            profile = profile,
                            metro = metro,
                            onSetIconShape = onSetIconShape,
                            onSetIconTintMode = onSetIconTintMode,
                            onOpenThemes = { onNavigate(StudioDestination.THEMES) },
                            onNextChapter = { selectChapter(2) }
                        )
                    }
                    2 -> item {
                        GuideNestedFoldersChapter(
                            cornerDp = cornerDp,
                            onNextChapter = { selectChapter(3) }
                        )
                    }
                    3 -> item {
                        GuideGestureTrainerChapter(
                            profile = profile,
                            cornerDp = cornerDp,
                            onNextChapter = { selectChapter(4) }
                        )
                    }
                    4 -> item {
                        GuideStudiosChapter(
                            cornerDp = cornerDp,
                            onNavigate = onNavigate,
                            onNextChapter = { selectChapter(5) }
                        )
                    }
                    else -> item {
                        GuideCloudAndChecklistChapter(
                            chapters = chapters,
                            completedChapters = completedChapters,
                            cornerDp = cornerDp,
                            onToggleCheck = { idx ->
                                if (idx in completedChapters) completedChapters.remove(idx)
                                else completedChapters.add(idx)
                            },
                            onOpenCloud = { onNavigate(StudioDestination.CLOUD_CHAT) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideTilesSandboxChapter(
    metro: LocalCachedSettings,
    onApplyStyleToLauncher: (MetroTileStyle) -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var demoSize by remember { mutableStateOf(MetroTileSize.MEDIUM) }
    var demoStyle by remember { mutableStateOf(MetroTileStyle.fromRaw(metro.tileStyle)) }
    val visual = resolveMetroTileVisual(demoStyle, atelier.accent, isPrimaryAccent = true)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Живые плитки и два режима стола", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "На главном экране доступны 2 макета: мозаика плиток Nokia Lumia и классическая сетка Material. Удерживайте любую плитку на столе, чтобы изменить её размер или стиль.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.8f)
        )

        Surface(
            shape = RoundedCornerShape(metro.tileCornerDp.dp),
            color = atelier.surface,
            border = BorderStroke(1.dp, atelier.hairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Песочница: попробуйте изменить размер и покрытие", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                val demoWidthFrac = when (demoSize) {
                    MetroTileSize.SMALL -> 0.34f
                    MetroTileSize.WIDE_STRIP -> 0.68f
                    MetroTileSize.MEDIUM -> 0.56f
                    MetroTileSize.WIDE -> 1f
                }
                val demoHeight = if (demoSize == MetroTileSize.MEDIUM || demoSize == MetroTileSize.WIDE) 118.dp else 72.dp
                Surface(
                    shape = RoundedCornerShape(metro.tileCornerDp.dp),
                    color = Color.Transparent,
                    border = visual.border,
                    modifier = Modifier
                        .fillMaxWidth(demoWidthFrac)
                        .height(demoHeight)
                        .clip(RoundedCornerShape(metro.tileCornerDp.dp))
                        .background(visual.brush)
                        .testTag("guide_sandbox_tile")
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = visual.foreground, modifier = Modifier.size(22.dp))
                        Text("${demoSize.label} · ${demoStyle.label}", style = MaterialTheme.typography.labelSmall, color = visual.foreground, fontWeight = FontWeight.Bold)
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(MetroTileSize.entries) { _, sz ->
                        MetroOptionTileChip(
                            selected = demoSize == sz,
                            label = sz.label,
                            cornerDp = metro.tileCornerDp,
                            onClick = { demoSize = sz }
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(MetroTileStyle.entries) { _, st ->
                        MetroOptionTileChip(
                            selected = demoStyle == st,
                            label = st.label,
                            cornerDp = metro.tileCornerDp,
                            onClick = { demoStyle = st }
                        )
                    }
                }

                MetroButtonTooltipBox(
                    tooltipTitle = "Применить стиль",
                    tooltipText = "Сразу включает выбранное покрытие плиток на вашем рабочем столе"
                ) {
                    OutlinedButton(
                        onClick = { onApplyStyleToLauncher(demoStyle) },
                        shape = RoundedCornerShape(metro.tileCornerDp.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Применить «${demoStyle.label}» к моему столу")
                    }
                }
            }
        }

        GuideNextButton("Дальше: иконки и 30 тем →", metro.tileCornerDp, onNextChapter)
    }
}

@Composable
private fun GuideIconsAndThemesChapter(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onOpenThemes: () -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val shape = IconShapeOption.fromRaw(profile.iconShape)
    val tint = IconTintMode.fromRaw(metro.iconTintMode)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Форма значков, фильтры и 30 тем", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Все изменения ниже сразу применяются к вашему рабочему столу. Вы можете выбрать любую из 5 форм и 4 фильтров иконок.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.8f)
        )
        LiveTileAndIconPreviewCard(
            tileTitle = "образец значка",
            tileStyle = MetroTileStyle.fromRaw(metro.tileStyle),
            tileCornerDp = metro.tileCornerDp,
            iconShape = shape,
            iconTintMode = tint,
            iconScale = metro.iconScale
        )
        VisualIconShapeRow(selectedShape = shape, tileCornerDp = metro.tileCornerDp, onSelectShape = onSetIconShape)
        VisualIconFilterRow(selectedMode = tint, iconShape = shape, tileCornerDp = metro.tileCornerDp, onSelectMode = onSetIconTintMode)

        OutlinedButton(
            onClick = onOpenThemes,
            shape = RoundedCornerShape(metro.tileCornerDp.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Palette, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Открыть каталог из 30 тем")
        }

        GuideNextButton("Дальше: папка в папке →", metro.tileCornerDp, onNextChapter)
    }
}

@Composable
private fun GuideNestedFoldersChapter(
    cornerDp: Int,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var level by remember { mutableIntStateOf(0) } // 0 = root, 1 = inside Мастерская, 2 = inside Инструменты

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Папки и вложенность «папка в папке»", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Вы можете положить одну папку внутрь другой на любую глубину. При создании или редактировании папки выберите «Добавить вложенную папку» или перетащите/отметьте нужную папку.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.8f)
        )

        Surface(
            shape = RoundedCornerShape(cornerDp.dp),
            color = atelier.surface,
            border = BorderStroke(1.2.dp, atelier.accent),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = when (level) {
                        0 -> "Интерактивный макет: нажмите на папку «Мастерская»"
                        1 -> "Внутри «Мастерской» — нажмите на вложенную папку «Инструменты»"
                        else -> "Внутри «Мастерская → Инструменты»"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.accent,
                    fontWeight = FontWeight.Bold
                )

                AnimatedContent(targetState = level, label = "guide_folder_level") { currentLevel ->
                    when (currentLevel) {
                        0 -> Surface(
                            onClick = { level = 1 },
                            shape = RoundedCornerShape(cornerDp.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(116.dp)
                                .clip(RoundedCornerShape(cornerDp.dp))
                                .background(lumiaGradientBrush(atelier.accent))
                                .testTag("guide_demo_folder_root")
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                Text("Мастерская (1п)", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        1 -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                onClick = { level = 2 },
                                shape = RoundedCornerShape(cornerDp.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(116.dp)
                                    .clip(RoundedCornerShape(cornerDp.dp))
                                    .background(lumiaGradientBrush(atelier.secondaryAccent))
                                    .testTag("guide_demo_folder_sub")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(10.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                                    Text("Инструменты", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(onClick = { level = 0 }, shape = RoundedCornerShape(cornerDp.dp)) {
                                Text("← Наверх")
                            }
                        }
                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✓ Вы открыли вложенную папку второго уровня!", color = atelier.ink, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { level = 1 }, shape = RoundedCornerShape(cornerDp.dp)) {
                                Text("← Назад в Мастерскую")
                            }
                        }
                    }
                }
            }
        }

        GuideNextButton("Дальше: тренажёр жестов →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideGestureTrainerChapter(
    profile: LauncherProfile,
    cornerDp: Int,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var detectedGesture by remember { mutableStateOf("Свайпните вверх/вниз или тапните дважды по полю ниже") }

    fun describeBinding(slotKey: String): String = when (profile.gestures[slotKey]) {
        "DRAWER" -> "Список всех приложений"
        "QUICK_SETTINGS" -> "Быстрая панель настроек"
        "LOCK_SCREEN" -> "Экран блокировки"
        "CUSTOMIZATION_HUB" -> "Хаб студии"
        "VOICE_COMMAND" -> "Голосовое управление"
        "PHOTO_EDITOR" -> "Фотостудия"
        "MINIMAL_MODE" -> "Режим минимализма"
        else -> "Быстрое действие"
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Тренажёр жестов управления", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "На главном экране работают 5 жестов. Попробуйте свайпнуть вверх, вниз или сделать двойной тап прямо в квадрате ниже:",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.8f)
        )

        var dragSum = remember { 0f }
        Surface(
            shape = RoundedCornerShape(cornerDp.dp),
            color = Color.Transparent,
            border = BorderStroke(1.5.dp, atelier.accent),
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(cornerDp.dp))
                .background(lumiaGradientBrush(atelier.accent))
                .pointerInput(profile.gestures) {
                    detectTapGestures(
                        onDoubleTap = {
                            detectedGesture = "Двойной тап -> откроет: ${describeBinding("doubleTap")}"
                        }
                    )
                }
                .pointerInput(profile.gestures) {
                    detectVerticalDragGestures(
                        onDragStart = { dragSum = 0f },
                        onDragEnd = {
                            if (dragSum < -60f) {
                                detectedGesture = "Свайп вверх -> откроет: ${describeBinding("swipeUp")}"
                            } else if (dragSum > 60f) {
                                detectedGesture = "Свайп вниз -> откроет: ${describeBinding("swipeDown")}"
                            }
                        },
                        onVerticalDrag = { _, delta -> dragSum += delta }
                    )
                }
                .testTag("guide_gesture_pad")
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Gesture, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    text = detectedGesture,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        GuideNextButton("Дальше: студии (блок, фото, виджеты) →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideStudiosChapter(
    cornerDp: Int,
    onNavigate: (StudioDestination) -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Три творческие студии", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Нажмите на любую плитку, чтобы сразу перейти в нужную студию:",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.8f)
        )

        val items = listOf(
            Triple(Icons.Default.Lock, "Экраны блокировки (5 стилей)", StudioDestination.LOCK_SCREENS) to
                "Печать Внутрянки, Нуар, Строка, Живой плеер и Асимметричные карточки уведомлений.",
            Triple(Icons.Default.PhotoFilter, "Фотостудия и свои обои", StudioDestination.PHOTO_EDITOR) to
                "Загрузите фото, добавьте штамп, тонировку, маску, 7 фильтров и поставьте на обои стола.",
            Triple(Icons.Default.Extension, "Виджеты и модули", StudioDestination.WIDGETS_EXTENSIONS) to
                "Живые карточки с заметками, погодой, контролем системы и подключаемыми модулями."
        )
        items.forEach { (meta, desc) ->
            val (icon, title, dest) = meta
            Surface(
                onClick = { onNavigate(dest) },
                shape = RoundedCornerShape(cornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(cornerDp.dp))
                            .background(lumiaGradientBrush(atelier.accent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.74f))
                    }
                }
            }
        }

        GuideNextButton("Дальше: облако, ПИН 1111 и чек-лист →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideCloudAndChecklistChapter(
    chapters: List<String>,
    completedChapters: List<Int>,
    cornerDp: Int,
    onToggleCheck: (Int) -> Unit,
    onOpenCloud: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Облако, быстрый вход 1111 и чат", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "• ПИН 1111 открывает лаунчер сразу без ожидания, сохраняя все настройки локально.\n" +
                "• Вход через Google синхронизирует 30 тем, папки, виджеты и копии между телефонами.\n" +
                "• В разделе «Облако и чат» создавайте комнаты и отправляйте ссылки вида vnutryanka://chat/КОД.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
        )

        OutlinedButton(
            onClick = onOpenCloud,
            shape = RoundedCornerShape(cornerDp.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.CloudSync, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Открыть Облако и Чат")
        }

        Text("Чек-лист освоения лаунчера", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
        chapters.forEachIndexed { idx, name ->
            val checked = idx in completedChapters
            Surface(
                onClick = { onToggleCheck(idx) },
                shape = RoundedCornerShape(cornerDp.dp),
                color = if (checked) atelier.accent.copy(alpha = 0.14f) else atelier.surface,
                border = BorderStroke(1.dp, if (checked) atelier.accent else atelier.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(
                        imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (checked) atelier.accent else atelier.ink.copy(alpha = 0.45f)
                    )
                    Text(name, style = MaterialTheme.typography.bodyMedium, color = atelier.ink)
                }
            }
        }
    }
}

@Composable
private fun GuideNextButton(
    label: String,
    cornerDp: Int,
    onClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(cornerDp.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerDp.dp))
            .background(lumiaGradientBrush(atelier.accent))
    ) {
        Box(modifier = Modifier.padding(vertical = 13.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}
