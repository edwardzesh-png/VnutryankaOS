package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoFilter
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.DesktopLayoutMode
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
import com.example.ui.theme.DesignDirection
import com.example.ui.theme.DesignSystem
import com.example.ui.theme.GoogleFontFamilies
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalDesignThemeConfig
import com.example.ui.theme.StudioStyleId

@Composable
fun InteractiveLauncherGuideScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onBack: () -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSelectDesignDirection: (StudioStyleId) -> Unit = {},
    onSelectDesktopLayout: (DesktopLayoutMode) -> Unit = {},
    onSelectFontKey: (String) -> Unit = {}
) {
    BackHandler { onBack() }

    val atelier = LocalAtelierColors.current
    val designConfig = LocalDesignThemeConfig.current
    val cornerDp = designConfig.cardRadiusDp.coerceAtLeast(metro.tileCornerDp).coerceAtLeast(4)
    val chapters = remember {
        listOf(
            "1. Навигация и 5 стилей",
            "2. Плитки и 3 макета",
            "3. Редактор темы и виджетов",
            "4. Авто-папки и вложенность",
            "5. Жесты и команды",
            "6. Студии: Фото, Блок, Виджеты",
            "7. Облако, бэкапы и ПИН 1111"
        )
    }
    var activeChapter by remember { mutableIntStateOf(0) }
    val completedChapters = remember { mutableStateListOf(0) }

    fun selectChapter(idx: Int) {
        activeChapter = idx
        if (idx !in completedChapters) completedChapters.add(idx)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("interactive_guide_screen")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header with Tooltips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetroButtonTooltipBox(
                    tooltipTitle = "Вернуться назад",
                    tooltipText = "Закрывает руководство и возвращает обратно в Хаб или Параметры"
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        modifier = Modifier.testTag("guide_back_button")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("интерактивный гид", style = MaterialTheme.typography.headlineSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Изучено глав: ${completedChapters.size} из ${chapters.size} · актуально для версии 2.0",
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
                    .clip(RoundedCornerShape(3.dp))
            )

            Spacer(Modifier.height(10.dp))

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
                        cornerDp = designConfig.chipRadiusDp,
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
                        GuideDesignSystemAndNavigationChapter(
                            activeDirection = designConfig.direction,
                            isDark = profile.darkMode,
                            cornerDp = cornerDp,
                            onApplyDirection = onSelectDesignDirection,
                            onNextChapter = { selectChapter(1) }
                        )
                    }
                    1 -> item {
                        GuideTilesAndLayoutsChapter(
                            metro = metro,
                            onSelectLayout = onSelectDesktopLayout,
                            onApplyStyleToLauncher = onSetMetroTileStyle,
                            onNextChapter = { selectChapter(2) }
                        )
                    }
                    2 -> item {
                        GuideThemeAndWidgetsEditorChapter(
                            profile = profile,
                            metro = metro,
                            onSetIconShape = onSetIconShape,
                            onSetIconTintMode = onSetIconTintMode,
                            onSelectFontKey = onSelectFontKey,
                            onOpenThemeAndWidgetsEditor = { onNavigate(StudioDestination.THEME_EDITOR) },
                            onOpenThemes = { onNavigate(StudioDestination.THEMES) },
                            onNextChapter = { selectChapter(3) }
                        )
                    }
                    3 -> item {
                        GuideFoldersAndCategorizationChapter(
                            cornerDp = cornerDp,
                            onOpenDesktop = { onNavigate(StudioDestination.DESKTOP) },
                            onNextChapter = { selectChapter(4) }
                        )
                    }
                    4 -> item {
                        GuideGestureTrainerChapter(
                            profile = profile,
                            cornerDp = cornerDp,
                            onOpenSystemApps = { onNavigate(StudioDestination.SYSTEM_APPS) },
                            onNextChapter = { selectChapter(5) }
                        )
                    }
                    5 -> item {
                        GuideStudiosChapter(
                            cornerDp = cornerDp,
                            onNavigate = onNavigate,
                            onNextChapter = { selectChapter(6) }
                        )
                    }
                    else -> item {
                        GuideCloudAndChecklistChapter(
                            chapters = chapters,
                            completedChapters = completedChapters,
                            metro = metro,
                            cornerDp = cornerDp,
                            onToggleCheck = { idx ->
                                if (idx in completedChapters) completedChapters.remove(idx)
                                else completedChapters.add(idx)
                            },
                            onOpenSyncDashboard = { onNavigate(StudioDestination.WIN_SETTINGS) },
                            onOpenCloud = { onNavigate(StudioDestination.CLOUD_CHAT) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GuideDesignSystemAndNavigationChapter(
    activeDirection: DesignDirection,
    isDark: Boolean,
    cornerDp: Int,
    onApplyDirection: (StudioStyleId) -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var previewDirection by remember(activeDirection) { mutableStateOf(activeDirection) }
    val previewScheme = remember(previewDirection, isDark) {
        DesignSystem.colorSchemeFor(previewDirection, isDark)
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Адаптивная навигация и 5 дизайн-систем", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Во всём приложении работает единый каркас навигации: нижняя панель (NavigationBar) на смартфоне и боковой рельс (NavigationRail) на широких экранах с 5 разделами: Стол, Хаб, Темы, Облако и Параметры.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
        )

        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.ViewSidebar, contentDescription = null, tint = atelier.accent)
                    Text(
                        "Попробуйте 5 направлений DesignSystem:",
                        style = MaterialTheme.typography.titleSmall,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DesignDirection.entries) { dir ->
                        val selected = previewDirection == dir
                        MetroOptionTileChip(
                            selected = selected,
                            label = "${dir.title} · ${dir.badge}",
                            cornerDp = dir.chipRadiusDp,
                            onClick = { previewDirection = dir },
                            modifier = Modifier.testTag("guide_direction_${dir.id}")
                        )
                    }
                }

                // Live Preview card styled in previewDirection
                Surface(
                    shape = RoundedCornerShape(previewDirection.cardRadiusDp.dp),
                    color = previewScheme.surface,
                    border = BorderStroke(previewDirection.borderWidthDp.dp, previewScheme.outline),
                    shadowElevation = previewDirection.elevationDp.dp,
                    modifier = Modifier.fillMaxWidth().testTag("guide_direction_preview_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = previewDirection.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = previewScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(previewDirection.chipRadiusDp.dp),
                                color = previewScheme.primaryContainer
                            ) {
                                Text(
                                    text = "Углы ${previewDirection.cardRadiusDp}dp · Контур ${previewDirection.borderWidthDp}dp",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = previewScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = previewDirection.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = previewScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(previewScheme.primary))
                            Box(Modifier.size(22.dp).clip(CircleShape).background(previewScheme.secondary))
                            Box(Modifier.size(22.dp).clip(CircleShape).background(previewScheme.tertiary))
                            Box(
                                Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(previewScheme.background)
                                    .border(1.dp, previewScheme.outline, CircleShape)
                            )
                        }
                    }
                }

                LiquidGlassPillButton(
                    text = "Применить направление «${previewDirection.title}»",
                    icon = Icons.Default.Style,
                    primary = true,
                    height = 50.dp,
                    onClick = { onApplyDirection(previewDirection.toStudioStyleId()) },
                    modifier = Modifier.fillMaxWidth().testTag("guide_apply_direction_btn")
                )
            }
        }

        GuideNextButton("Дальше: живые плитки и 3 макета →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideTilesAndLayoutsChapter(
    metro: LocalCachedSettings,
    onSelectLayout: (DesktopLayoutMode) -> Unit,
    onApplyStyleToLauncher: (MetroTileStyle) -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val activeLayout = DesktopLayoutMode.fromRaw(metro.desktopLayout)
    var demoSize by remember { mutableStateOf(MetroTileSize.MEDIUM) }
    var demoStyle by remember { mutableStateOf(MetroTileStyle.fromRaw(metro.tileStyle)) }
    val visual = resolveMetroTileVisual(demoStyle, atelier.accent, isPrimaryAccent = true)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Три макета стола и живые плитки", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Главный экран поддерживает 3 режима работы:\n" +
                "• Плитки Lumia — живая мозаика с переворотом и 3D-параллаксом.\n" +
                "• Экран Material — классическая сетка приложений, поиск и док.\n" +
                "• Рабочий стол Win — панель задач внизу, меню «Пуск» и системные ярлыки.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
        )

        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Переключение макета рабочего стола:", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DesktopLayoutMode.entries) { mode ->
                        MetroOptionTileChip(
                            selected = activeLayout == mode,
                            label = mode.label,
                            cornerDp = metro.tileCornerDp.coerceAtLeast(6),
                            onClick = { onSelectLayout(mode) },
                            modifier = Modifier.testTag("guide_layout_${mode.name.lowercase()}")
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))
                Text("Песочница: размер и покрытие плитки Lumia", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                val demoWidthFrac = when (demoSize) {
                    MetroTileSize.SMALL -> 0.34f
                    MetroTileSize.WIDE_STRIP -> 0.68f
                    MetroTileSize.MEDIUM -> 0.56f
                    MetroTileSize.WIDE -> 1f
                    MetroTileSize.LARGE -> 1f
                }
                val demoHeight = when (demoSize) {
                    MetroTileSize.LARGE -> 178.dp
                    MetroTileSize.MEDIUM, MetroTileSize.WIDE -> 118.dp
                    else -> 72.dp
                }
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
                    LiquidGlassPillButton(
                        text = "Применить «${demoStyle.label}» к моему столу",
                        primary = false,
                        height = 48.dp,
                        onClick = { onApplyStyleToLauncher(demoStyle) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        GuideNextButton("Дальше: редактор темы и виджетов →", metro.tileCornerDp.coerceAtLeast(6), onNextChapter)
    }
}

@Composable
private fun GuideThemeAndWidgetsEditorChapter(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSelectFontKey: (String) -> Unit,
    onOpenThemeAndWidgetsEditor: () -> Unit,
    onOpenThemes: () -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val shape = IconShapeOption.fromRaw(metro.iconShape.ifBlank { profile.iconShape })
    val tint = IconTintMode.fromRaw(metro.iconTintMode)
    val activeFontKey = metro.fontFamilyKey.ifBlank { profile.fontStyle.ifBlank { "Space Grotesk" } }
    val fontChoices = remember {
        listOf(
            "Space Grotesk",
            "Plus Jakarta Sans",
            "JetBrains Mono",
            "Playfair Display",
            "Cormorant Garamond",
            "Bebas Neue"
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Редактор темы, шрифтов, иконок и виджетов", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Новый объединённый редактор позволяет на лету менять цвета с проверкой контраста WCAG AA, выбирать один из 6 шрифтов Google Fonts, настраивать подложку/форму икон-паков и геометрию виджетов. Все параметры сохраняются в локальный DataStore.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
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

        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Быстрый выбор шрифта (Google Fonts):", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(fontChoices) { fontKey ->
                        val selected = activeFontKey == fontKey
                        LiquidGlassSurface(
                            tier = if (selected) LiquidGlassTier.ELEVATED else LiquidGlassTier.SUBTLE,
                            shape = RoundedCornerShape(12.dp),
                            highlighted = selected,
                            onClick = { onSelectFontKey(fontKey) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("guide_font_${fontKey.lowercase().replace(" ", "_")}"),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = fontKey,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = GoogleFontFamilies.byKey(fontKey),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = atelier.ink
                                )
                            }
                        }
                    }
                }
            }
        }

        LiquidGlassPillButton(
            text = "Открыть Редактор темы и виджетов",
            icon = Icons.Default.ColorLens,
            primary = true,
            height = 50.dp,
            onClick = onOpenThemeAndWidgetsEditor,
            modifier = Modifier.fillMaxWidth().testTag("guide_open_theme_widgets_editor")
        )

        LiquidGlassPillButton(
            text = "Открыть каталог из 30 готовых тем",
            icon = Icons.Default.Palette,
            primary = false,
            height = 48.dp,
            onClick = onOpenThemes,
            modifier = Modifier.fillMaxWidth()
        )

        GuideNextButton("Дальше: авто-папки и вложенность →", metro.tileCornerDp.coerceAtLeast(8), onNextChapter)
    }
}

@Composable
private fun GuideFoldersAndCategorizationChapter(
    cornerDp: Int,
    onOpenDesktop: () -> Unit,
    onNextChapter: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var level by remember { mutableIntStateOf(0) } // 0 = root, 1 = inside Мастерская, 2 = inside Инструменты

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Авто-категоризация и вложенность папок", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "1. Авто-папки с Firestore: лаунчер автоматически анализирует метаданные установленных приложений и раскладывает их по категориям Social, Games, Productivity, Media и Utilities.\n" +
                "2. «Папка в папке»: любую папку можно вложить внутрь другой на произвольную глубину или запереть в скрытом сейфе под ПИН-кодом.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
        )

        LiquidGlassSurface(
            tier = LiquidGlassTier.CARD,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Category, contentDescription = null, tint = atelier.accent)
                    Text("Автоматические группы метаданных:", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Social", "Games", "Productivity", "Media", "Utilities")) { cat ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = atelier.primary.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        LiquidGlassSurface(
            tier = LiquidGlassTier.ELEVATED,
            shape = RoundedCornerShape(18.dp),
            highlighted = true,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            OutlinedButton(onClick = { level = 0 }, shape = RoundedCornerShape(cornerDp.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("← Наверх")
                            }
                        }
                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("✓ Вы открыли вложенную папку второго уровня!", color = atelier.ink, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { level = 1 }, shape = RoundedCornerShape(cornerDp.dp), modifier = Modifier.heightIn(min = 48.dp)) {
                                Text("← Назад в Мастерскую")
                            }
                        }
                    }
                }
            }
        }

        LiquidGlassPillButton(
            text = "Посмотреть папки на Рабочем столе",
            primary = false,
            height = 48.dp,
            onClick = onOpenDesktop,
            modifier = Modifier.fillMaxWidth()
        )

        GuideNextButton("Дальше: жесты и быстрые команды →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideGestureTrainerChapter(
    profile: LauncherProfile,
    cornerDp: Int,
    onOpenSystemApps: () -> Unit,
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
        Text("Жесты, быстрые команды и системный стиль", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "На рабочем столе работают 5 жестов, встроенный калькулятор в поиске («= 245 * 18»), быстрые команды («позвони Тамара», «тёмная тема», «открыть настройки») и системные экраны (Звонки, Сообщения, Проводник, Галерея) в вашей выбранной палитре.",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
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

        LiquidGlassPillButton(
            text = "Открыть Звонки / Сообщения / Проводник",
            icon = Icons.Default.Call,
            primary = false,
            height = 48.dp,
            onClick = onOpenSystemApps,
            modifier = Modifier.fillMaxWidth()
        )

        GuideNextButton("Дальше: все творческие студии →", cornerDp, onNextChapter)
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
        Text("Творческие студии и редакторы", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "Нажмите на любую плитку, чтобы сразу перейти к нужному инструменту:",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.82f)
        )

        val items = listOf(
            Triple(Icons.Default.ColorLens, "Редактор темы и виджетов (DataStore)", StudioDestination.THEME_EDITOR) to
                "Палитра с проверкой контрастности WCAG AA, 6 шрифтов Google Fonts, икон-паки и настройка геометрии виджетов.",
            Triple(Icons.Default.Extension, "Виджеты и модули (Firestore + AppWidgets)", StudioDestination.WIDGETS_EXTENSIONS) to
                "Живые карточки (заметки, монитор системы, погода, список дел) с синхронизацией в Firestore и системные Android-виджеты.",
            Triple(Icons.Default.PhotoFilter, "Фотостудия и свои обои", StudioDestination.PHOTO_EDITOR) to
                "Загрузите фото, добавьте штамп, тонировку, маску, 7 фильтров и поставьте на обои рабочего стола.",
            Triple(Icons.Default.Lock, "Экраны блокировки (5 стилей)", StudioDestination.LOCK_SCREENS) to
                "Печать Внутрянки, Нуар, Строка, Живой плеер и Асимметричные карточки уведомлений.",
            Triple(Icons.Default.Call, "Системные приложения в стиле темы", StudioDestination.SYSTEM_APPS) to
                "Единое визуальное оформление для Звонков, Сообщений, Проводника и Галереи."
        )
        items.forEach { (meta, desc) ->
            val (icon, title, dest) = meta
            Surface(
                onClick = { onNavigate(dest) },
                shape = RoundedCornerShape(cornerDp.dp),
                color = atelier.surface,
                border = BorderStroke(1.dp, atelier.hairline),
                modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(cornerDp.dp))
                            .background(lumiaGradientBrush(atelier.accent)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = Color.White)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.74f), maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        GuideNextButton("Дальше: облако, бэкапы и чек-лист →", cornerDp, onNextChapter)
    }
}

@Composable
private fun GuideCloudAndChecklistChapter(
    chapters: List<String>,
    completedChapters: List<Int>,
    metro: LocalCachedSettings,
    cornerDp: Int,
    onToggleCheck: (Int) -> Unit,
    onOpenSyncDashboard: () -> Unit,
    onOpenCloud: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val activeFont = metro.fontFamilyKey.ifBlank { "Space Grotesk" }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Облачный дашборд, бэкапы и ПИН 1111", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
        Text(
            "• Дашборд облачной синхронизации (в разделе «Параметры → Копии»): 5 независимых тумблеров автобэкапа (автоматически, темы, макет стола, папки, только по Wi-Fi) и живая история снимков в Firebase Firestore.\n" +
                "• ПИН 1111 (или биометрия) открывает лаунчер мгновенно; текущие настройки шрифта («$activeFont») и цветов всегда хранятся в локальном DataStore.\n" +
                "• Вход через Google синхронизирует темы, виджеты, категории папок и совместные комнаты вида vnutryanka://chat/КОД.\n" +
                "• Поделиться приложением можно с готовым приглашением «Понравилось приложение? Посоветуй другу! 😀».",
            style = MaterialTheme.typography.bodyMedium,
            color = atelier.ink.copy(alpha = 0.84f)
        )

        LiquidGlassPillButton(
            text = "Открыть Дашборд синхронизации",
            icon = Icons.Default.Backup,
            primary = true,
            height = 50.dp,
            onClick = onOpenSyncDashboard,
            modifier = Modifier.fillMaxWidth().testTag("guide_open_sync_dashboard_btn")
        )

        LiquidGlassPillButton(
            text = "Открыть Облако и Чат",
            icon = Icons.Default.CloudSync,
            primary = false,
            height = 48.dp,
            onClick = onOpenCloud,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Чек-лист освоения лаунчера (${completedChapters.size}/${chapters.size})", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
        chapters.forEachIndexed { idx, name ->
            val checked = idx in completedChapters
            LiquidGlassSurface(
                tier = if (checked) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
                shape = RoundedCornerShape(16.dp),
                highlighted = checked,
                onClick = { onToggleCheck(idx) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("guide_checklist_$idx"),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = if (checked) "Изучено" else "Не изучено",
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
    LiquidGlassPillButton(
        text = label,
        primary = true,
        height = 50.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    )
}
