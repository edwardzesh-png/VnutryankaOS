package com.example.ui.launcher

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwipeDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.firebase.CloudSyncTelemetry
import com.example.data.local.LocalCachedSettings
import com.example.data.model.CloudBackup
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.DesktopTransitionStyle
import com.example.data.model.FocusProfileMode
import com.example.data.model.GridCatalog
import com.example.data.model.IconShapeOption
import com.example.data.model.IconTintMode
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileStyle
import com.example.data.model.UiState
import com.example.system.SmartProfileEvaluator
import com.example.ui.studio.MetroButtonTooltipBox
import com.example.ui.theme.LocalAtelierColors

@Composable
internal fun QuickSettingsPanel(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    undoCount: Int = 0,
    backupsState: UiState<List<CloudBackup>> = UiState.Success(emptyList()),
    syncTelemetry: CloudSyncTelemetry = CloudSyncTelemetry(),
    customThemesCount: Int = 0,
    foldersCount: Int = 0,
    widgetsCount: Int = 0,
    onCreateBackup: (String) -> Unit = {},
    onRestoreBackup: (CloudBackup) -> Unit = {},
    onDeleteBackup: (String) -> Unit = {},
    onUpdateBackupToggles: (Boolean?, Boolean?, Boolean?, Boolean?, Boolean?) -> Unit = { _, _, _, _, _ -> },
    onRetrySync: () -> Unit = {},
    onUndoCustomization: () -> Unit = {},
    onToggleDarkMode: () -> Unit,
    onToggleMinimalMode: () -> Unit,
    onToggleGpuSaver: () -> Unit,
    onSetAdaptiveRailEnabled: (Boolean) -> Unit = {},
    onSetLetterpressEnabled: (Boolean) -> Unit = {},
    onSetMonetTintEnabled: (Boolean) -> Unit = {},
    onSetReachabilityEnabled: (Boolean) -> Unit = {},
    onSetStampsOverlayEnabled: (Boolean) -> Unit = {},
    onOpenStampEditor: () -> Unit = {},
    onApplyMonetFromWallpaper: () -> Unit = {},
    onSelectGrid: (Int) -> Unit,
    onSelectTransition: (DesktopTransitionStyle) -> Unit,
    onSetDesktopLayout: (DesktopLayoutMode) -> Unit,
    onSetMetroTileStyle: (MetroTileStyle) -> Unit,
    onSetIconShape: (IconShapeOption) -> Unit,
    onSetIconTintMode: (IconTintMode) -> Unit,
    onSetFocusProfileMode: (FocusProfileMode) -> Unit,
    onLockWorkspace: () -> Unit,
    onOpenLockScreens: () -> Unit,
    onOpenHub: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenWinSettings: () -> Unit,
    onAutoGroupCategoryFolders: () -> Unit = {},
    onOpenShareApk: () -> Unit,
    onSwitchToGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val currentFocusMode = FocusProfileMode.fromRaw(metro.focusProfileMode)
    val smartResolution = remember(currentFocusMode, context) {
        SmartProfileEvaluator.evaluate(currentFocusMode, context)
    }
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Быстрая панель V.nutryanka.oS", style = MaterialTheme.typography.headlineMedium, color = atelier.ink, modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (undoCount > 0) {
                        OutlinedButton(
                            onClick = onUndoCustomization,
                            modifier = Modifier.testTag("qs_undo_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Отмена ($undoCount)")
                        }
                    }
                    OutlinedButton(
                        onClick = onLockWorkspace,
                        modifier = Modifier.testTag("qs_lock_overlay_button")
                    ) {
                        Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Блок")
                    }
                }
            }
        }
        item {
            CompactCloudSyncPanel(
                profile = profile,
                metro = metro,
                isLocalPreview = isLocalPreview,
                backupsState = backupsState,
                syncTelemetry = syncTelemetry,
                customThemesCount = customThemesCount,
                foldersCount = foldersCount,
                widgetsCount = widgetsCount,
                onCreateBackup = onCreateBackup,
                onRestoreBackup = onRestoreBackup,
                onDeleteBackup = onDeleteBackup,
                onUpdateBackupToggles = onUpdateBackupToggles,
                onOpenFullBackupSettings = onOpenWinSettings,
                onSwitchToGoogleSignIn = onSwitchToGoogleSignIn,
                onRetrySync = onRetrySync
            )
        }
        item {
            Text(
                text = "Умный фокус (${smartResolution.activeBadge})",
                style = MaterialTheme.typography.titleMedium,
                color = atelier.ink
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FocusProfileMode.entries) { mode ->
                    FilterChip(
                        selected = currentFocusMode == mode,
                        onClick = { onSetFocusProfileMode(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("qs_focus_${mode.name}")
                    )
                }
            }
        }
        item {
            Text("Макет рабочего стола", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DesktopLayoutMode.entries) { mode ->
                    FilterChip(
                        selected = metro.desktopLayout == mode.name,
                        onClick = { onSetDesktopLayout(mode) },
                        label = { Text(mode.label) },
                        modifier = Modifier.testTag("qs_layout_${mode.name}")
                    )
                }
            }
        }
        item {
            Text("Стиль плиток Lumia", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MetroTileStyle.entries) { st ->
                    FilterChip(
                        selected = metro.tileStyle == st.name,
                        onClick = { onSetMetroTileStyle(st) },
                        label = { Text(st.label) }
                    )
                }
            }
        }
        item {
            Text("Форма и цвет иконок", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconShapeOption.entries) { shape ->
                    FilterChip(
                        selected = profile.iconShape == shape.name,
                        onClick = { onSetIconShape(shape) },
                        label = { Text(shape.label) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(IconTintMode.entries) { mode ->
                    FilterChip(
                        selected = metro.iconTintMode == mode.name,
                        onClick = { onSetIconTintMode(mode) },
                        label = { Text(mode.label) }
                    )
                }
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = atelier.accent)
                    Spacer(Modifier.width(10.dp))
                    Text("Тёмный режим", color = atelier.ink)
                }
                Switch(checked = profile.darkMode, onCheckedChange = { onToggleDarkMode() }, modifier = Modifier.testTag("qs_dark_switch"))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = atelier.accent)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Режим минимализма", color = atelier.ink)
                        Text("Скрыть системные подписи и рамки", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                }
                Switch(checked = profile.minimalMode, onCheckedChange = { onToggleMinimalMode() }, modifier = Modifier.testTag("qs_minimal_switch"))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BatterySaver, contentDescription = null, tint = atelier.secondaryAccent)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Энергосбережение GPU", color = atelier.ink)
                        Text("Отключает шейдеры, обои и эффекты", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                    }
                }
                Switch(checked = profile.gpuSaverMode, onCheckedChange = { onToggleGpuSaver() }, modifier = Modifier.testTag("qs_gpu_switch"))
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Гармоничные опции Ателье", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.SwipeDown, contentDescription = null, tint = atelier.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Управление одной рукой", color = atelier.ink)
                    }
                    Switch(checked = metro.reachabilityEnabled, onCheckedChange = onSetReachabilityEnabled, modifier = Modifier.testTag("qs_reachability_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.ViewSidebar, contentDescription = null, tint = atelier.accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Боковая панель (Adaptive Rail)", color = atelier.ink)
                    }
                    Switch(checked = metro.adaptiveRailEnabled, onCheckedChange = onSetAdaptiveRailEnabled, modifier = Modifier.testTag("qs_rail_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = atelier.accent)
                        Spacer(Modifier.width(10.dp))
                        Text("Тиснение бумаги Letterpress", color = atelier.ink)
                    }
                    Switch(checked = metro.letterpressEnabled, onCheckedChange = onSetLetterpressEnabled, modifier = Modifier.testTag("qs_letterpress_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = atelier.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Monet оттенок обоев", color = atelier.ink)
                    }
                    Switch(checked = metro.monetTintEnabled, onCheckedChange = onSetMonetTintEnabled, modifier = Modifier.testTag("qs_monet_switch"))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.Verified, contentDescription = null, tint = atelier.secondaryAccent)
                        Spacer(Modifier.width(10.dp))
                        Text("Штампы мастерской на столе", color = atelier.ink)
                    }
                    Switch(checked = metro.stampsOverlayEnabled, onCheckedChange = onSetStampsOverlayEnabled, modifier = Modifier.testTag("qs_stamps_switch"))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onApplyMonetFromWallpaper, modifier = Modifier.weight(1f).testTag("qs_apply_monet_button")) {
                        Text("Monet из обоев", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(onClick = onOpenStampEditor, modifier = Modifier.weight(1f).testTag("qs_edit_stamps_button")) {
                        Text("Штампы...", maxLines = 1)
                    }
                }
            }
        }
        item {
            Text("5 сеток иконок", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GridCatalog.grids) { grid ->
                    FilterChip(
                        selected = profile.gridIndex == grid.index,
                        onClick = { onSelectGrid(grid.index) },
                        label = { Text(grid.title) }
                    )
                }
            }
        }
        item {
            Text("Анимация переходов между столами", style = MaterialTheme.typography.titleMedium, color = atelier.ink)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DesktopTransitionStyle.entries) { style ->
                    FilterChip(
                        selected = profile.transitionStyle == style.name,
                        onClick = { onSelectTransition(style) },
                        label = { Text(style.label) }
                    )
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetroButtonTooltipBox(
                    tooltipTitle = "Экраны блокировки",
                    tooltipText = "Открывает выбор стиля часов, шрифта и печати на экране блокировки.",
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedButton(onClick = onOpenLockScreens, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Lock, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Блокировка")
                    }
                }
                MetroButtonTooltipBox(
                    tooltipTitle = "Хаб студии",
                    tooltipText = "Переход к плиточному хабу кастомизации иконок, тем, сеток и обоев.",
                    modifier = Modifier.weight(1f)
                ) {
                    Button(onClick = onOpenHub, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Default.Settings, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Хаб студии")
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onOpenWinSettings,
                    modifier = Modifier.weight(1f).testTag("qs_win_settings_button")
                ) {
                    Text("Параметры Win", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.weight(1f).testTag("qs_guide_button")
                ) {
                    Icon(Icons.Default.HelpOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Гид", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onAutoGroupCategoryFolders,
                modifier = Modifier.fillMaxWidth().testTag("qs_auto_categorize_folders_button")
            ) {
                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Авто-папки по категориям (Firestore)")
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onOpenShareApk,
                modifier = Modifier.fillMaxWidth().testTag("qs_share_friend_button")
            ) {
                Text("Понравилось приложение? Посоветуй другу! 😀")
            }
        }
        item {
            if (isLocalPreview) {
                Button(
                    onClick = onSwitchToGoogleSignIn,
                    modifier = Modifier.fillMaxWidth().testTag("qs_google_signin_button")
                ) {
                    Text("Войти через Google (для облака и чата)")
                }
            } else {
                TextButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Logout, contentDescription = null, tint = atelier.secondaryAccent)
                    Spacer(Modifier.width(8.dp))
                    Text("Выйти из аккаунта Google", color = atelier.secondaryAccent)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
