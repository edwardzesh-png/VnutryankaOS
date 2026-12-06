package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.LocalCachedSettings
import com.example.data.model.LauncherProfile
import com.example.data.model.StudioDestination
import com.example.ui.theme.DesignDirection
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalDesignThemeConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Core navigation items for the persistent V.nutryanka.oS shell.
 */
enum class ShellNavTab(
    val destination: StudioDestination,
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    DESKTOP(StudioDestination.DESKTOP, "Стол", Icons.Default.Apps, "nav_tab_desktop"),
    HUB(StudioDestination.HUB, "Хаб", Icons.Default.AutoAwesome, "nav_tab_hub"),
    THEMES(StudioDestination.THEMES, "Темы", Icons.Default.Palette, "nav_tab_themes"),
    SYNC(StudioDestination.CLOUD_CHAT, "Облако", Icons.Default.CloudSync, "nav_tab_cloud"),
    SETTINGS(StudioDestination.WIN_SETTINGS, "Параметры", Icons.Default.Settings, "nav_tab_settings");

    companion object {
        fun resolveFromDestination(dest: StudioDestination): ShellNavTab = when (dest) {
            StudioDestination.DESKTOP, StudioDestination.SYSTEM_APPS -> DESKTOP
            StudioDestination.HUB, StudioDestination.ICON_EDITOR, StudioDestination.PHOTO_EDITOR, StudioDestination.WIDGETS_EXTENSIONS -> HUB
            StudioDestination.THEMES, StudioDestination.THEME_EDITOR -> THEMES
            StudioDestination.CLOUD_CHAT -> SYNC
            StudioDestination.WIN_SETTINGS, StudioDestination.GUIDE, StudioDestination.LOCK_SCREENS -> SETTINGS
        }
    }
}

/**
 * Scaffold-based navigation shell providing persistent, consistent bottom or side rail
 * navigation across all app sections. Replaces the former single-screen focus.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VnutryankaNavigationShell(
    currentDestination: StudioDestination,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    isLocalPreview: Boolean,
    undoCount: Int = 0,
    backupsCount: Int = 0,
    onNavigate: (StudioDestination) -> Unit,
    onUndo: () -> Unit = {},
    onToggleDarkMode: () -> Unit = {},
    onCycleDesignDirection: () -> Unit = {},
    onOpenSyncDashboard: () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val designConfig = LocalDesignThemeConfig.current
    val currentTab = remember(currentDestination) { ShellNavTab.resolveFromDestination(currentDestination) }
    val isPrimaryScreen = currentDestination in listOf(
        StudioDestination.DESKTOP,
        StudioDestination.HUB,
        StudioDestination.THEMES,
        StudioDestination.CLOUD_CHAT,
        StudioDestination.WIN_SETTINGS
    )

    val lastSyncFormatted = remember(metro.lastSyncTimestamp) {
        if (metro.lastSyncTimestamp > 0L) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(metro.lastSyncTimestamp))
        } else null
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            // Adaptive Side Rail Layout for Tablets / Foldables / Wide Screens (>= 600.dp)
            Row(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                NavigationRail(
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .testTag("app_navigation_rail"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Style,
                                        contentDescription = "V.nutryanka.oS",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            // Quick 1-tap Direction Switcher Pill
                            Surface(
                                onClick = onCycleDesignDirection,
                                shape = RoundedCornerShape(designConfig.chipRadiusDp.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .padding(horizontal = 6.dp)
                                    .testTag("rail_direction_switcher")
                            ) {
                                Text(
                                    text = designConfig.direction.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                ) {
                    Spacer(Modifier.height(8.dp))
                    ShellNavTab.entries.forEach { tab ->
                        val isSelected = currentTab == tab
                        NavigationRailItem(
                            selected = isSelected,
                            onClick = { onNavigate(tab.destination) },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.title,
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = { Text(tab.title, maxLines = 1) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .testTag(tab.testTag)
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        if (undoCount > 0) {
                            IconButton(
                                onClick = onUndo,
                                modifier = Modifier.size(44.dp).testTag("rail_undo_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Отменить шаг",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = onToggleDarkMode,
                            modifier = Modifier.size(44.dp).testTag("rail_dark_toggle")
                        ) {
                            Icon(
                                imageVector = if (profile.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Тёмная/Светлая тема",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // Sync status dot
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (!isLocalPreview) Color(0xFF10B981) else Color(0xFFF59E0B))
                                .testTag("rail_sync_dot")
                        )
                    }
                }

                // Main body content for wide screen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    content(PaddingValues(0.dp))
                }
            }
        } else {
            // Compact Layout (< 600.dp) with persistent Bottom NavigationBar & Header
            Scaffold(
                modifier = Modifier.fillMaxSize().testTag("app_navigation_scaffold"),
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    ShellUnifiedTopBar(
                        currentDestination = currentDestination,
                        isPrimaryScreen = isPrimaryScreen,
                        direction = designConfig.direction,
                        undoCount = undoCount,
                        isLocalPreview = isLocalPreview,
                        lastSyncTime = lastSyncFormatted,
                        onBack = {
                            when (currentDestination) {
                                StudioDestination.THEME_EDITOR -> onNavigate(StudioDestination.THEMES)
                                StudioDestination.ICON_EDITOR, StudioDestination.PHOTO_EDITOR,
                                StudioDestination.WIDGETS_EXTENSIONS -> onNavigate(StudioDestination.HUB)
                                StudioDestination.LOCK_SCREENS -> onNavigate(StudioDestination.WIN_SETTINGS)
                                StudioDestination.GUIDE -> onNavigate(StudioDestination.WIN_SETTINGS)
                                StudioDestination.SYSTEM_APPS -> onNavigate(StudioDestination.DESKTOP)
                                else -> onNavigate(StudioDestination.DESKTOP)
                            }
                        },
                        onCycleDesignDirection = onCycleDesignDirection,
                        onOpenSyncDashboard = onOpenSyncDashboard,
                        onUndo = onUndo
                    )
                },
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_bottom_navigation_bar"),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        ShellNavTab.entries.forEach { tab ->
                            val isSelected = currentTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { onNavigate(tab.destination) },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title,
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag(tab.testTag)
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    content(PaddingValues(0.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShellUnifiedTopBar(
    currentDestination: StudioDestination,
    isPrimaryScreen: Boolean,
    direction: DesignDirection,
    undoCount: Int,
    isLocalPreview: Boolean,
    lastSyncTime: String?,
    onBack: () -> Unit,
    onCycleDesignDirection: () -> Unit,
    onOpenSyncDashboard: () -> Unit,
    onUndo: () -> Unit
) {
    val title = when (currentDestination) {
        StudioDestination.DESKTOP -> "V.nutryanka.oS"
        StudioDestination.HUB -> "Хаб кастомизации"
        StudioDestination.THEMES -> "30 тем оформления"
        StudioDestination.THEME_EDITOR -> "Редактор темы и виджетов"
        StudioDestination.ICON_EDITOR -> "Редактор иконок"
        StudioDestination.PHOTO_EDITOR -> "Фотостудия"
        StudioDestination.LOCK_SCREENS -> "Экраны блокировки"
        StudioDestination.WIDGETS_EXTENSIONS -> "Виджеты & Модули"
        StudioDestination.CLOUD_CHAT -> "Облако & Чат"
        StudioDestination.GUIDE -> "Интерактивный гид"
        StudioDestination.WIN_SETTINGS -> "Параметры Win"
        StudioDestination.SYSTEM_APPS -> "Системные приложения"
    }

    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth().testTag("shell_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                if (!isPrimaryScreen) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp).testTag("shell_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (undoCount > 0) {
                    Surface(
                        onClick = onUndo,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.height(34.dp).testTag("shell_undo_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Отмена",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$undoCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1-Tap Design Direction Switcher Pill
                Surface(
                    onClick = onCycleDesignDirection,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier.height(34.dp).testTag("shell_direction_switcher")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = direction.title.split(" ").first(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Firestore Cloud Sync Pill
                Surface(
                    onClick = onOpenSyncDashboard,
                    shape = RoundedCornerShape(10.dp),
                    color = if (!isLocalPreview) Color(0xFF10B981).copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        1.dp,
                        if (!isLocalPreview) Color(0xFF10B981).copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier.height(34.dp).testTag("shell_cloud_status_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = if (!isLocalPreview) Icons.Default.CloudDone else Icons.Default.CloudSync,
                            contentDescription = "Статус синхронизации",
                            tint = if (!isLocalPreview) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        if (lastSyncTime != null) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = lastSyncTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (!isLocalPreview) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
