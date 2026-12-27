package com.example.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CloudBackup
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.DesktopTransitionStyle
import com.example.data.model.FocusProfileMode
import com.example.data.model.GridCatalog
import com.example.data.model.HapticProfile
import com.example.data.model.IconShapeOption
import com.example.data.model.LauncherProfile
import com.example.data.model.StudioDestination
import com.example.data.model.TaskbarAlignment
import com.example.data.model.ThemeCatalog
import com.example.data.model.UiState
import com.example.data.model.parseHexColor
import kotlin.math.roundToInt
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.system.SmartProfileEvaluator
import com.example.system.SystemIntegrationHelper
import com.example.ui.common.BiometricAuthHelper
import com.example.ui.common.ShareApkDialog
import com.example.ui.common.VnutryankaAuthorSignature
import com.example.ui.common.findFragmentActivity
import com.example.ui.theme.LiquidGlassActionCard
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassSwitchCard
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors

private enum class WinSettingsCategory(
    val title: String,
    val icon: ImageVector,
    val badgeColor: Color
) {
    PERSONALIZATION("Персонализация", Icons.Default.Brush, Color(0xFFD97706)),
    SECURITY("Безопасность", Icons.Default.Security, Color(0xFF64748B)),
    SYSTEM_WIDGET("Системный виджет", Icons.Default.Settings, Color(0xFF2563EB)),
    APPS("Приложения", Icons.Default.Apps, Color(0xFF3B82F6)),
    ADVANCED("Расширенные функции", Icons.Default.Tune, Color(0xFF0EA5E9)),
    GENERAL("Общие", Icons.Default.Settings, Color(0xFFF59E0B)),
    BACKUP("Резервное копирование & восстановление", Icons.Default.CloudSync, Color(0xFF0284C7)),
    ABOUT("О системе", Icons.Default.Info, Color(0xFF10B981))
}

@Composable
fun WinSettingsScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    onBack: () -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSelectGrid: (Int) -> Unit,
    onSelectTransition: (DesktopTransitionStyle) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleMinimalMode: () -> Unit,
    onToggleGpuSaver: () -> Unit,
    onSetTaskbarColorHex: (String) -> Unit,
    onSetHideTaskbarIcons: (Boolean) -> Unit,
    onSetEnableStartMenu: (Boolean) -> Unit,
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit = {},
    onSetTaskbarAcrylicEnabled: (Boolean) -> Unit = {},
    onSetTaskbarOpacity: (Float) -> Unit = {},
    onSetTaskbarCompact: (Boolean) -> Unit = {},
    onSetTaskbarShowLabels: (Boolean) -> Unit = {},
    onSetMotionEffectEnabled: (Boolean) -> Unit,
    onSetLiveTileFlipEnabled: (Boolean) -> Unit = {},
    onSetParallaxEnabled: (Boolean) -> Unit = {},
    onSetHapticProfile: (HapticProfile) -> Unit = {},
    onSetUiSoundEnabled: (Boolean) -> Unit = {},
    onSetFocusProfileMode: (FocusProfileMode) -> Unit = {},
    undoCount: Int = 0,
    onUndoCustomization: () -> Unit = {},
    onSetAdaptiveRailEnabled: (Boolean) -> Unit = {},
    onSetLetterpressEnabled: (Boolean) -> Unit = {},
    onSetMonetTintEnabled: (Boolean) -> Unit = {},
    onSetReachabilityEnabled: (Boolean) -> Unit = {},
    onSetStampsOverlayEnabled: (Boolean) -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onSetCustomPinCode: (String) -> Unit,
    onSetBiometricEnabled: (Boolean) -> Unit,
    onSetLockOnLaunchEnabled: (Boolean) -> Unit = {},
    onSwitchToGoogleSignIn: () -> Unit,
    onNotify: (String) -> Unit,
    backupsState: UiState<List<CloudBackup>> = UiState.Success(emptyList()),
    onCreateBackup: (String) -> Unit = {},
    onRestoreBackup: (CloudBackup) -> Unit = {},
    onDeleteBackup: (String) -> Unit = {},
    onUpdateBackupToggles: (
        autoBackup: Boolean?,
        backupThemes: Boolean?,
        backupLayout: Boolean?,
        backupFolders: Boolean?,
        wifiOnly: Boolean?
    ) -> Unit = { _, _, _, _, _ -> },
    particleConfig: com.example.ui.wallpaper.ParticleWallpaperConfig = metro.toParticleWallpaperConfig(),
    hasCustomPhotoWallpaper: Boolean = false,
    onSelectParticlePreset: (com.example.ui.wallpaper.ParticleWallpaperPreset) -> Unit = {},
    onPreviewParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onCommitParticleConfig: (com.example.ui.wallpaper.ParticleWallpaperConfig) -> Unit = {},
    onResetParticleConfig: () -> Unit = {},
    onClearCustomPhotoWallpaper: () -> Unit = {}
) {
    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val glassAccent = LiquidGlassDefaults.SignatureCobalt
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedCategory by remember { mutableStateOf(WinSettingsCategory.PERSONALIZATION) }
    var searchQuery by remember { mutableStateOf("") }
    var showShareApkDialog by remember { mutableStateOf(false) }

    var sysStatus by remember { mutableStateOf(SystemIntegrationHelper.inspect(context)) }
    var bioReady by remember { mutableStateOf(BiometricAuthHelper.canUseBiometric(context)) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sysStatus = SystemIntegrationHelper.inspect(context)
                bioReady = BiometricAuthHelper.canUseBiometric(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        sysStatus = SystemIntegrationHelper.inspect(context)
    }

    var pinDraft by remember(metro.customPinCode) { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }

    BackHandler {
        if (showShareApkDialog) showShareApkDialog = false
        else onBack()
    }

    val filteredCategories = remember(searchQuery) {
        if (searchQuery.isBlank()) WinSettingsCategory.entries
        else WinSettingsCategory.entries.filter {
            it.title.contains(searchQuery, ignoreCase = true)
        }.ifEmpty { WinSettingsCategory.entries }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("win_settings_screen")
        ) {
            val isWide = maxWidth >= 600.dp
            val sidebarWidth = if (isWide) 230.dp else 148.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Floating Liquid Glass Header
                LiquidGlassSurface(
                    tier = LiquidGlassTier.FLOATING,
                    shape = RoundedCornerShape(22.dp),
                    isDark = isDark,
                    accentColor = glassAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MetroButtonTooltipBox("Назад", "Вернуться на рабочий стол") {
                                LiquidGlassIconBadge(
                                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Назад",
                                    onClick = onBack,
                                    highlighted = true,
                                    size = 44.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    isDark = isDark,
                                    accentColor = glassAccent,
                                    modifier = Modifier.testTag("win_settings_back")
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text("Параметры", style = MaterialTheme.typography.titleLarge, color = atelier.ink)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (undoCount > 0) {
                                MetroButtonTooltipBox("Отмена ($undoCount)", "Откатить последнее изменение оформления") {
                                    LiquidGlassIconBadge(
                                        icon = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = "Отмена",
                                        onClick = onUndoCustomization,
                                        highlighted = true,
                                        size = 42.dp,
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.testTag("win_settings_undo_button")
                                    )
                                }
                            }
                            MetroButtonTooltipBox("Гид", "Открыть интерактивное руководство") {
                                LiquidGlassIconBadge(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = "Гид",
                                    onClick = { onNavigate(StudioDestination.GUIDE) },
                                    size = 42.dp,
                                    isDark = isDark,
                                    accentColor = glassAccent
                                )
                            }
                            MetroButtonTooltipBox("Десктоп Win", "Переключиться на рабочий стол Win") {
                                LiquidGlassIconBadge(
                                    icon = Icons.Default.Refresh,
                                    contentDescription = "Режим Win",
                                    onClick = { onSetDesktopLayout(DesktopLayoutMode.WIN_DESKTOP) },
                                    size = 42.dp,
                                    isDark = isDark,
                                    accentColor = glassAccent
                                )
                            }
                            MetroButtonTooltipBox("Посоветуй другу! 😀", "Понравилось приложение? Посоветуй другу! 😀") {
                                LiquidGlassIconBadge(
                                    icon = Icons.Default.Favorite,
                                    contentDescription = "Поделиться APK",
                                    onClick = { showShareApkDialog = true },
                                    highlighted = true,
                                    size = 42.dp,
                                    isDark = isDark,
                                    accentColor = glassAccent,
                                    modifier = Modifier.testTag("win_settings_header_share")
                                )
                            }
                            MetroButtonTooltipBox("Хаб плиток", "Открыть плиточный хаб студии") {
                                LiquidGlassIconBadge(
                                    icon = Icons.Default.Palette,
                                    contentDescription = "Хаб",
                                    onClick = { onNavigate(StudioDestination.HUB) },
                                    size = 42.dp,
                                    isDark = isDark,
                                    accentColor = glassAccent
                                )
                            }
                        }
                    }
                }

                // Compact Two-Pane Body (Left Glass Rail + Right Settings Cards)
                Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.SUBTLE,
                        shape = RoundedCornerShape(topEnd = 20.dp, bottomEnd = 20.dp),
                        isDark = isDark,
                        accentColor = glassAccent,
                        modifier = Modifier
                            .width(sidebarWidth)
                            .fillMaxHeight()
                            .padding(start = 6.dp, bottom = 6.dp),
                        contentPadding = PaddingValues(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Найти", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall) },
                                trailingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("win_settings_search")
                            )

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                items(filteredCategories, key = { it.name }) { cat ->
                                    val selected = selectedCategory == cat
                                    LiquidGlassSurface(
                                        tier = if (selected) LiquidGlassTier.CARD else LiquidGlassTier.SUBTLE,
                                        shape = RoundedCornerShape(14.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        highlighted = selected,
                                        onClick = { selectedCategory = cat },
                                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("win_cat_${cat.name}"),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = cat.icon,
                                                contentDescription = null,
                                                tint = if (selected) cat.badgeColor else atelier.ink.copy(alpha = 0.7f),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = cat.title,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = atelier.ink,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Right Settings Cards Pane
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = selectedCategory.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = atelier.ink,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        when (selectedCategory) {
                            WinSettingsCategory.PERSONALIZATION -> {
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Wallpaper,
                                        title = "Обои",
                                        subtitle = "Открыть фотостудию и живые подложки",
                                        onClick = { onNavigate(StudioDestination.PHOTO_EDITOR) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Brush,
                                        title = "Тема / Набор значков",
                                        subtitle = "${ThemeCatalog.byId(profile.activeThemeId).name} · ${IconShapeOption.fromRaw(profile.iconShape).label}",
                                        onClick = { onNavigate(StudioDestination.THEMES) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.ColorLens,
                                        title = "Редактор цветов темы (DataStore)",
                                        subtitle = "Глобальный выбор Primary & Accent цветов лаунчера",
                                        onClick = { onNavigate(StudioDestination.THEME_EDITOR) }
                                    )
                                }
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.ColorLens, contentDescription = null, tint = glassAccent)
                                                Text("Цвет панели задач", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            }
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                item {
                                                    LiquidGlassChip(
                                                        label = "Авто",
                                                        selected = metro.taskbarColorHex.isBlank(),
                                                        onClick = { onSetTaskbarColorHex("") },
                                                        isDark = isDark,
                                                        accentColor = glassAccent
                                                    )
                                                }
                                                items(listOf("#141518", "#2B3440", "#A6262E", "#EAE5DB", "#1E3A5F")) { hex ->
                                                    val c = parseHexColor(hex)
                                                    val active = metro.taskbarColorHex.equals(hex, ignoreCase = true)
                                                    Box(
                                                        modifier = Modifier
                                                            .size(38.dp)
                                                            .clip(CircleShape)
                                                            .background(c)
                                                            .border(if (active) 2.5.dp else 1.dp, if (active) glassAccent else atelier.hairline, CircleShape)
                                                            .clickable { onSetTaskbarColorHex(hex) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.GridView, contentDescription = null, tint = glassAccent)
                                                Text("Столбцы рабочего стола", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            }
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(GridCatalog.grids) { grid ->
                                                    LiquidGlassChip(
                                                        label = grid.title,
                                                        selected = profile.gridIndex == grid.index,
                                                        onClick = { onSelectGrid(grid.index) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.GridView,
                                        title = "Меню «Пуск» Win Desktop",
                                        subtitle = "Открывать меню приложений по кнопке Пуск",
                                        checked = metro.enableStartMenu,
                                        tag = "win_setting_start_menu",
                                        onCheckedChange = onSetEnableStartMenu
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.VisibilityOff,
                                        title = "Скрыть значки панели задач",
                                        subtitle = "Оставить только кнопку Пуск, часы и уведомления",
                                        checked = metro.hideTaskbarIcons,
                                        tag = "win_setting_hide_taskbar_icons",
                                        onCheckedChange = onSetHideTaskbarIcons
                                    )
                                }
                                item {
                                    var taskbarOpacityDraft by remember(metro.taskbarOpacity) {
                                        mutableFloatStateOf(metro.taskbarOpacity.coerceIn(0.20f, 0.95f))
                                    }
                                    val activeAlign = TaskbarAlignment.fromRaw(metro.taskbarAlignment)
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth().testTag("win_setting_acrylic_taskbar_card"),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.Tune, contentDescription = null, tint = glassAccent)
                                                Text("Акриловая панель задач (Win11 / WinPhone)", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                TaskbarAlignment.entries.forEach { align ->
                                                    LiquidGlassChip(
                                                        label = align.label,
                                                        selected = activeAlign == align,
                                                        onClick = { onSetTaskbarAlignment(align) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent,
                                                        modifier = Modifier.heightIn(min = 48.dp).testTag("win_setting_taskbar_align_${align.name.lowercase()}")
                                                    )
                                                }
                                            }
                                            Column {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("Плотность панели", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                                    Text(
                                                        "${(taskbarOpacityDraft * 100f).roundToInt()}%",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = glassAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Slider(
                                                    value = taskbarOpacityDraft,
                                                    onValueChange = { taskbarOpacityDraft = it },
                                                    onValueChangeFinished = { onSetTaskbarOpacity(taskbarOpacityDraft) },
                                                    valueRange = 0.20f..0.95f,
                                                    colors = SliderDefaults.colors(thumbColor = glassAccent, activeTrackColor = glassAccent),
                                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("win_setting_taskbar_opacity_slider")
                                                )
                                            }
                                        }
                                    }
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.AutoAwesome,
                                        title = "Акриловое стекло на панели задач",
                                        subtitle = "Полупрозрачный градиент и верхний световой блик",
                                        checked = metro.taskbarAcrylicEnabled,
                                        tag = "win_setting_taskbar_acrylic",
                                        onCheckedChange = onSetTaskbarAcrylicEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Apps,
                                        title = "Компактная панель задач",
                                        subtitle = "Уменьшает высоту панели задач (54 dp вместо 60–66 dp)",
                                        checked = metro.taskbarCompact,
                                        tag = "win_setting_taskbar_compact",
                                        onCheckedChange = onSetTaskbarCompact
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Tune,
                                        title = "Подписи значков панели задач",
                                        subtitle = "Показывать короткие имена под кнопками в обычной высоте",
                                        checked = metro.taskbarShowLabels,
                                        tag = "win_setting_taskbar_labels",
                                        onCheckedChange = onSetTaskbarShowLabels
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.AutoAwesome,
                                        title = "Включить эффект движения",
                                        subtitle = "Плавные переходы окон, меню Пуск и календаря",
                                        checked = metro.motionEffectEnabled,
                                        tag = "win_setting_motion",
                                        onCheckedChange = onSetMotionEffectEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Flip,
                                        title = "Живой 3D-переворот плиток",
                                        subtitle = "Плитки Lumia показывают обратную грань с чатами, часами и статусом",
                                        checked = metro.liveTileFlipEnabled,
                                        tag = "win_setting_live_flip",
                                        onCheckedChange = onSetLiveTileFlipEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Wallpaper,
                                        title = "Параллакс гироскопа",
                                        subtitle = "Сдвиг обоев и перелив матового стекла при наклоне телефона",
                                        checked = metro.parallaxEnabled,
                                        tag = "win_setting_parallax",
                                        onCheckedChange = onSetParallaxEnabled
                                    )
                                }
                                item {
                                    com.example.ui.wallpaper.ParticleWallpaperSettingsCard(
                                        config = particleConfig,
                                        gpuSaverMode = profile.gpuSaverMode,
                                        hasCustomPhotoWallpaper = hasCustomPhotoWallpaper,
                                        onSelectPreset = onSelectParticlePreset,
                                        onPreviewConfig = onPreviewParticleConfig,
                                        onCommitConfig = onCommitParticleConfig,
                                        onResetConfig = onResetParticleConfig,
                                        onClearCustomPhoto = onClearCustomPhotoWallpaper
                                    )
                                }
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.Vibration, contentDescription = null, tint = glassAccent)
                                                Column {
                                                    Text("Тактильный профиль", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                                    Text("Характер виброотклика при нажатии на плитки и папки", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.68f))
                                                }
                                            }
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(HapticProfile.entries) { hp ->
                                                    LiquidGlassChip(
                                                        label = hp.label,
                                                        selected = metro.hapticProfile == hp.name,
                                                        onClick = { onSetHapticProfile(hp) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent,
                                                        modifier = Modifier.testTag("win_setting_haptic_${hp.name}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                                        title = "Системные звуки клика",
                                        subtitle = "Мягкий акустический щелчок при открытии плиток и папок",
                                        checked = metro.uiSoundEnabled,
                                        tag = "win_setting_ui_sound",
                                        onCheckedChange = onSetUiSoundEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.AutoAwesome,
                                        title = "Тиснение бумаги Letterpress",
                                        subtitle = "Объёмная печатная фаска на плитках, папках и карточках",
                                        checked = metro.letterpressEnabled,
                                        tag = "win_setting_letterpress",
                                        onCheckedChange = onSetLetterpressEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.ColorLens,
                                        title = "Тональный оттенок обоев Monet",
                                        subtitle = "Автоматическая тонировка рамок и градиентов под ваши обои",
                                        checked = metro.monetTintEnabled,
                                        tag = "win_setting_monet_tint",
                                        onCheckedChange = onSetMonetTintEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Verified,
                                        title = "Штампы Ателье на рабочем столе",
                                        subtitle = "Печатные пометки и штампы мастерской поверх полотна",
                                        checked = metro.stampsOverlayEnabled,
                                        tag = "win_setting_stamps",
                                        onCheckedChange = onSetStampsOverlayEnabled
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Wallpaper,
                                        title = "Извлечь цвета Monet из обоев",
                                        subtitle = "Мгновенно обновить Primary и Accent из текущего фона",
                                        onClick = onApplyMonetFromWallpaper
                                    )
                                }
                            }

                            WinSettingsCategory.SECURITY -> {
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Lock,
                                        title = "Блокировка при входе",
                                        subtitle = "Запрашивать ПИН-код или биометрию при запуске лаунчера",
                                        checked = metro.lockOnLaunchEnabled,
                                        tag = "win_setting_lock_on_launch_switch",
                                        onCheckedChange = onSetLockOnLaunchEnabled
                                    )
                                }

                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.Fingerprint,
                                        title = "Разблокировка биометрией",
                                        subtitle = BiometricAuthHelper.availabilityHint(context),
                                        checked = metro.biometricEnabled,
                                        tag = "win_setting_biometric_switch",
                                        onCheckedChange = { wantEnable ->
                                            val activity = context.findFragmentActivity()
                                            if (wantEnable && activity != null && bioReady) {
                                                BiometricAuthHelper.launchBiometricPrompt(
                                                    activity = activity,
                                                    title = "Проверка биометрии",
                                                    subtitle = "Подтвердите отпечаток или лицо для активации",
                                                    onSuccess = { onSetBiometricEnabled(true) },
                                                    onError = { msg -> onNotify(msg) }
                                                )
                                            } else if (wantEnable && !bioReady) {
                                                onNotify(BiometricAuthHelper.availabilityHint(context))
                                            } else {
                                                onSetBiometricEnabled(wantEnable)
                                            }
                                        }
                                    )
                                }

                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Default.Lock, contentDescription = null, tint = glassAccent)
                                                Column {
                                                    Text("ПИН-код защиты", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                                    Text(
                                                        text = if (com.example.util.PinSecurityManager.isDefaultPin(metro.customPinCode)) "Сейчас: стартовый 1111" else "Сейчас: установлен личный 4-значный ПИН",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = atelier.ink.copy(alpha = 0.7f)
                                                    )
                                                }
                                            }

                                            OutlinedTextField(
                                                value = pinDraft,
                                                onValueChange = { raw ->
                                                    pinDraft = raw.filter { it.isDigit() }.take(4)
                                                    pinFeedback = null
                                                },
                                                label = { Text("Новый 4-значный ПИН") },
                                                placeholder = { Text("Например, 2580") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                                singleLine = true,
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.fillMaxWidth().testTag("win_settings_pin_input")
                                            )

                                            pinFeedback?.let {
                                                Text(it, style = MaterialTheme.typography.labelSmall, color = glassAccent)
                                            }

                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                LiquidGlassPillButton(
                                                    text = "Сменить ПИН",
                                                    primary = true,
                                                    height = 48.dp,
                                                    accentColor = glassAccent,
                                                    isDark = isDark,
                                                    onClick = {
                                                        if (pinDraft.length != 4) {
                                                            pinFeedback = "Введите ровно 4 цифры"
                                                        } else {
                                                            onSetCustomPinCode(pinDraft)
                                                            pinDraft = ""
                                                            pinFeedback = "ПИН-код обновлён"
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f).testTag("win_settings_save_pin")
                                                )
                                                OutlinedButton(
                                                    onClick = {
                                                        onSetCustomPinCode("1111")
                                                        pinDraft = ""
                                                        pinFeedback = "Возвращён стартовый ПИН 1111"
                                                    },
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text("Сброс 1111")
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Lock,
                                        title = "Сейф-папки (${metro.lockedFolderIds.size})",
                                        subtitle = "Папки под ПИН-кодом и биометрией автоматически запираются при блокировке экрана",
                                        onClick = { onBack() }
                                    )
                                }

                                if (isLocalPreview) {
                                    item {
                                        OfflineModeStatusCard(
                                            isDark = isDark,
                                            accentColor = glassAccent,
                                            onSwitchToGoogleSignIn = onSwitchToGoogleSignIn
                                        )
                                    }
                                }
                            }

                            WinSettingsCategory.SYSTEM_WIDGET -> {
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.BatterySaver,
                                        title = "Энергосбережение GPU",
                                        subtitle = "Отключает тяжёлые эффекты и анимации для экономии батареи",
                                        checked = profile.gpuSaverMode,
                                        tag = "win_setting_gpu",
                                        onCheckedChange = { onToggleGpuSaver() }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Extension,
                                        title = "Виджеты сторонних разработчиков",
                                        subtitle = "Добавить системные и пользовательские карточки на стол",
                                        onClick = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Lock,
                                        title = "Экраны блокировки",
                                        subtitle = "Выбрать стиль часов, плеера и уведомлений",
                                        onClick = { onNavigate(StudioDestination.LOCK_SCREENS) }
                                    )
                                }
                            }

                            WinSettingsCategory.APPS -> {
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Форма значков", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(IconShapeOption.entries) { shape ->
                                                    LiquidGlassChip(
                                                        label = shape.label,
                                                        selected = profile.iconShape == shape.name,
                                                        onClick = { onSetIconShape(shape) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Star,
                                        title = "Редактор иконок (паки и значки)",
                                        subtitle = "Подложки, рамки, тени, бейджи и индивидуальные иконки",
                                        onClick = { onNavigate(StudioDestination.ICON_EDITOR) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.PhoneAndroid,
                                        title = "Системные приложения в стиле темы",
                                        subtitle = "Звонки, Сообщения, Проводник и Галерея под вашу тему",
                                        onClick = { onNavigate(StudioDestination.SYSTEM_APPS) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.AutoAwesome,
                                        title = "Плиточный Хаб кастомизации",
                                        subtitle = "Наглядно настроить фильтры, масштаб и стиль плиток",
                                        onClick = { onNavigate(StudioDestination.HUB) }
                                    )
                                }
                            }

                            WinSettingsCategory.ADVANCED -> {
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Home,
                                        title = if (sysStatus.isDefaultHome) "Главный экран Android ✓" else "Закрепить как главный экран",
                                        subtitle = if (sysStatus.isDefaultHome) "V.nutryanka.oS уже выбран лаунчером по умолчанию" else "Назначить V.nutryanka.oS рабочим столом устройства",
                                        onClick = {
                                            runCatching {
                                                roleLauncher.launch(SystemIntegrationHelper.buildDefaultLauncherIntent(context))
                                            }.onFailure {
                                                SystemIntegrationHelper.openHomeSettingsFallback(context)
                                            }
                                        }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.AccessibilityNew,
                                        title = if (sysStatus.isAccessibilityEnabled) "Специальные возможности ✓" else "Включить Специальные возможности",
                                        subtitle = "Жесты «Домой», «Назад» и шторка уведомлений без чтения контента",
                                        onClick = { SystemIntegrationHelper.openAccessibilitySettings(context) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.NotificationsActive,
                                        title = if (sysStatus.isNotificationListenerEnabled) "Доступ к уведомлениям ✓" else "Включить события Звонков и СМС",
                                        subtitle = "Показывает входящие звонки и сообщения в оформлении темы",
                                        onClick = { SystemIntegrationHelper.openNotificationListenerSettings(context) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.AutoMirrored.Filled.MenuBook,
                                        title = "Интерактивное руководство",
                                        subtitle = "7 глав: 5 стилей, редактор тем и виджетов, авто-папки и облако",
                                        onClick = { onNavigate(StudioDestination.GUIDE) }
                                    )
                                }
                                item {
                                    WinSettingActionCard(
                                        icon = Icons.Default.Extension,
                                        title = "Расширения и модули",
                                        subtitle = "Управление декларативными модулями лаунчера",
                                        onClick = { onNavigate(StudioDestination.WIDGETS_EXTENSIONS) }
                                    )
                                }
                            }

                            WinSettingsCategory.GENERAL -> {
                                if (isLocalPreview) {
                                    item {
                                        OfflineModeStatusCard(
                                            isDark = isDark,
                                            accentColor = glassAccent,
                                            onSwitchToGoogleSignIn = onSwitchToGoogleSignIn
                                        )
                                    }
                                }
                                item {
                                    val focusMode = FocusProfileMode.fromRaw(metro.focusProfileMode)
                                    val smartStatus = remember(focusMode, context) {
                                        SmartProfileEvaluator.evaluate(focusMode, context)
                                    }
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Icon(Icons.Default.Wifi, contentDescription = null, tint = glassAccent)
                                                Column {
                                                    Text("Умный профиль времени и Wi-Fi", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                                    Text(
                                                        text = "${smartStatus.activeBadge} · Wi-Fi: ${if (smartStatus.isWifiConnected) "подключён" else "нет"}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = glassAccent
                                                    )
                                                }
                                            }
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(FocusProfileMode.entries) { mode ->
                                                    LiquidGlassChip(
                                                        label = mode.label,
                                                        selected = focusMode == mode,
                                                        onClick = { onSetFocusProfileMode(mode) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent,
                                                        modifier = Modifier.testTag("win_setting_focus_${mode.name}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Режим рабочего стола", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(DesktopLayoutMode.entries) { mode ->
                                                    LiquidGlassChip(
                                                        label = mode.label,
                                                        selected = metro.desktopLayout == mode.name,
                                                        onClick = { onSetDesktopLayout(mode) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.DarkMode,
                                        title = "Тёмный режим",
                                        subtitle = "Переключить светлую печать на тёмное полотно",
                                        checked = profile.darkMode,
                                        tag = "win_setting_dark",
                                        onCheckedChange = { onToggleDarkMode() }
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.VisibilityOff,
                                        title = "Режим минимализма",
                                        subtitle = "Скрыть лишние системные подписи и рамки",
                                        checked = profile.minimalMode,
                                        tag = "win_setting_minimal",
                                        onCheckedChange = { onToggleMinimalMode() }
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.ViewSidebar,
                                        title = "Адаптивная боковая панель",
                                        subtitle = "Закреплённый рельс с быстрыми действиями (всегда или на широком экране)",
                                        checked = metro.adaptiveRailEnabled,
                                        tag = "win_setting_adaptive_rail",
                                        onCheckedChange = onSetAdaptiveRailEnabled
                                    )
                                }
                                item {
                                    WinSettingSwitchCard(
                                        icon = Icons.Default.SwipeDown,
                                        title = "Управление одной рукой",
                                        subtitle = "Сдвигает сетку стола вниз на 170 dp для лёгкого доступа большим пальцем",
                                        checked = metro.reachabilityEnabled,
                                        tag = "win_setting_reachability",
                                        onCheckedChange = onSetReachabilityEnabled
                                    )
                                }
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.CARD,
                                        shape = RoundedCornerShape(18.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(14.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("Анимация переходов", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                items(DesktopTransitionStyle.entries) { st ->
                                                    LiquidGlassChip(
                                                        label = st.label,
                                                        selected = profile.transitionStyle == st.name,
                                                        onClick = { onSelectTransition(st) },
                                                        isDark = isDark,
                                                        accentColor = glassAccent
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    ShareFriendActionCard(onClick = { showShareApkDialog = true })
                                }
                            }

                            WinSettingsCategory.BACKUP -> {
                                item {
                                    CloudSyncDashboardContent(
                                        profile = profile,
                                        metro = metro,
                                        isLocalPreview = isLocalPreview,
                                        backupsState = backupsState,
                                        onCreateBackup = onCreateBackup,
                                        onRestoreBackup = onRestoreBackup,
                                        onDeleteBackup = onDeleteBackup,
                                        onUpdateBackupToggles = onUpdateBackupToggles,
                                        onOpenCloudChat = { onNavigate(StudioDestination.CLOUD_CHAT) },
                                        onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                                        onNotify = onNotify
                                    )
                                }
                                item {
                                    ShareFriendActionCard(onClick = { showShareApkDialog = true })
                                }
                            }

                            WinSettingsCategory.ABOUT -> {
                                item {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.ELEVATED,
                                        shape = RoundedCornerShape(22.dp),
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        highlighted = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        contentPadding = PaddingValues(18.dp)
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("V.nutryanka.oS", style = MaterialTheme.typography.headlineSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Живой авторский Android-лаунчер с плитками Lumia, темами и студией кастомизации.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = atelier.ink.copy(alpha = 0.78f)
                                            )
                                            VnutryankaAuthorSignature(color = atelier.ink.copy(alpha = 0.85f))
                                        }
                                    }
                                }
                                item {
                                    ShareFriendActionCard(onClick = { showShareApkDialog = true })
                                }
                            }
                        }

                        // Compact Signature Footer always accessible at the bottom of settings pane
                        item {
                            Spacer(Modifier.height(6.dp))
                            VnutryankaAuthorSignature(
                                color = atelier.ink.copy(alpha = 0.65f),
                                modifier = Modifier.padding(vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showShareApkDialog) {
        ShareApkDialog(
            onDismiss = { showShareApkDialog = false },
            onStatusMessage = onNotify
        )
    }
}

@Composable
private fun OfflineModeStatusCard(
    isDark: Boolean,
    accentColor: Color,
    onSwitchToGoogleSignIn: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(20.dp),
        isDark = isDark,
        accentColor = accentColor,
        highlighted = true,
        modifier = Modifier.fillMaxWidth().testTag("settings_offline_banner"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null, tint = accentColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Локальный режим (без аккаунта)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
                    Text(
                        text = "Темы, макеты и настройки сохраняются локально на устройстве. Войдите через Google для облачной синхронизации.",
                        style = MaterialTheme.typography.labelSmall,
                        color = atelier.ink.copy(alpha = 0.75f)
                    )
                }
            }
            LiquidGlassPillButton(
                text = "Войти через Google (включить облако)",
                icon = Icons.AutoMirrored.Rounded.Login,
                primary = true,
                height = 48.dp,
                accentColor = accentColor,
                isDark = isDark,
                onClick = onSwitchToGoogleSignIn,
                modifier = Modifier.fillMaxWidth().testTag("settings_offline_google_signin_btn")
            )
        }
    }
}

@Composable
private fun WinSettingActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    LiquidGlassActionCard(
        icon = icon,
        title = title,
        subtitle = subtitle,
        onClick = onClick
    )
}

@Composable
private fun WinSettingSwitchCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    LiquidGlassSwitchCard(
        icon = icon,
        title = title,
        subtitle = subtitle,
        checked = checked,
        onCheckedChange = onCheckedChange,
        switchTag = tag
    )
}

@Composable
private fun ShareFriendActionCard(onClick: () -> Unit) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.ELEVATED,
        shape = RoundedCornerShape(18.dp),
        isDark = atelier.isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        highlighted = true,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().testTag("win_settings_share_friend_button"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(Icons.Default.Share, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Понравилось приложение? Посоветуй другу! 😀", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                Text("Открыть форму отправки актуального APK по e-mail или в...", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.78f))
            }
        }
    }
}
