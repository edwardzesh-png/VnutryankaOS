package com.example.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.local.LocalCachedSettings
import com.example.data.model.LauncherProfile
import com.example.data.model.StudioDestination
import com.example.ui.theme.DesignDirection
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassFloatingNavBar
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LiquidNavItem
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.LocalDesignThemeConfig
import com.example.ui.theme.VnutryankaFrostedBackdrop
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
 * Liquid Glass persistent Navigation Shell providing a floating optical bottom nav bar
 * (spring-sliding indicator) on phones and a frosted NavigationRail on tablets/foldables,
 * rendered over the unified VnutryankaFrostedBackdrop.
 */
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
    val isDark = atelier.isDark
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

    val isAcrylic = designConfig.direction == DesignDirection.WINDOWS_11_ACRYLIC
    val glassAccent = if (isAcrylic) {
        if (isDark) Color(0xFF60CDFF) else Color(0xFF0078D4)
    } else {
        LiquidGlassDefaults.SignatureCobalt
    }

    VnutryankaFrostedBackdrop(
        isDark = isDark,
        accentColor = glassAccent,
        showWatermarkLogo = true,
        isAcrylic = isAcrylic
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 600.dp

            if (isWide) {
                Row(modifier = Modifier.fillMaxSize()) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.FLOATING,
                        shape = RoundedCornerShape(topEnd = 26.dp, bottomEnd = 26.dp),
                        isDark = isDark,
                        accentColor = glassAccent,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        NavigationRail(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .testTag("app_navigation_rail"),
                            containerColor = Color.Transparent,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            header = {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(vertical = 12.dp)
                                ) {
                                    LiquidGlassSurface(
                                        tier = LiquidGlassTier.ELEVATED,
                                        shape = CircleShape,
                                        isDark = isDark,
                                        accentColor = glassAccent,
                                        highlighted = true,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Style,
                                                contentDescription = "V.nutryanka.oS",
                                                tint = if (isDark) Color(0xFF93C5FD) else glassAccent,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = onCycleDesignDirection,
                                        shape = RoundedCornerShape(designConfig.chipRadiusDp.dp),
                                        color = glassAccent.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, glassAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp)
                                            .testTag("rail_direction_switcher")
                                    ) {
                                        Text(
                                            text = designConfig.direction.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDark) Color(0xFF93C5FD) else glassAccent,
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
                                            modifier = Modifier.size(22.dp)
                                        )
                                    },
                                    label = { Text(tab.title, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = if (isDark) Color.White else glassAccent,
                                        selectedTextColor = if (isDark) Color(0xFF93C5FD) else glassAccent,
                                        indicatorColor = glassAccent.copy(alpha = 0.22f),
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
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 16.dp)
                            ) {
                                if (undoCount > 0) {
                                    IconButton(
                                        onClick = onUndo,
                                        modifier = Modifier.size(48.dp).testTag("rail_undo_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Undo,
                                            contentDescription = "Отменить шаг",
                                            tint = glassAccent
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onToggleDarkMode,
                                    modifier = Modifier.size(48.dp).testTag("rail_dark_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (profile.darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                        contentDescription = "Тёмная/Светлая тема",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (!isLocalPreview) Color(0xFF10B981) else Color(0xFFF59E0B))
                                        .testTag("rail_sync_dot")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .then(
                                if (currentDestination != StudioDestination.DESKTOP) {
                                    Modifier.statusBarsPadding().navigationBarsPadding()
                                } else Modifier
                            )
                    ) {
                        content(PaddingValues(0.dp))
                    }
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize().testTag("app_navigation_scaffold"),
                    containerColor = Color.Transparent,
                    topBar = {
                        ShellUnifiedTopBar(
                            currentDestination = currentDestination,
                            isPrimaryScreen = isPrimaryScreen,
                            direction = designConfig.direction,
                            undoCount = undoCount,
                            isLocalPreview = isLocalPreview,
                            lastSyncTime = lastSyncFormatted,
                            isDark = isDark,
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
                        LiquidGlassFloatingNavBar(
                            items = ShellNavTab.entries.map { tab ->
                                LiquidNavItem(
                                    title = tab.title,
                                    icon = tab.icon,
                                    testTag = tab.testTag,
                                    selected = currentTab == tab,
                                    onClick = { onNavigate(tab.destination) }
                                )
                            },
                            isDark = isDark,
                            accentColor = glassAccent
                        )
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
}

@Composable
private fun ShellUnifiedTopBar(
    currentDestination: StudioDestination,
    isPrimaryScreen: Boolean,
    direction: DesignDirection,
    undoCount: Int,
    isLocalPreview: Boolean,
    lastSyncTime: String?,
    isDark: Boolean,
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

    val primaryText = if (isDark) Color(0xFFF3F6FA) else Color(0xFF0F172A)
    val accent = LiquidGlassDefaults.SignatureCobalt

    LiquidGlassSurface(
        tier = LiquidGlassTier.FLOATING,
        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
        isDark = isDark,
        accentColor = accent,
        modifier = Modifier.fillMaxWidth().testTag("shell_top_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                if (!isPrimaryScreen) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        size = 40.dp,
                        isDark = isDark,
                        accentColor = accent,
                        modifier = Modifier.testTag("shell_back_button")
                    )
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (undoCount > 0) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.CARD,
                        shape = CircleShape,
                        isDark = isDark,
                        accentColor = accent,
                        highlighted = true,
                        onClick = onUndo,
                        modifier = Modifier.heightIn(min = 36.dp).testTag("shell_undo_chip"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Отмена",
                                tint = if (isDark) Color(0xFF93C5FD) else accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "$undoCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = primaryText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // 1-Tap Design Direction Switcher Glass Pill
                LiquidGlassSurface(
                    tier = LiquidGlassTier.CARD,
                    shape = CircleShape,
                    isDark = isDark,
                    accentColor = accent,
                    onClick = onCycleDesignDirection,
                    modifier = Modifier.heightIn(min = 36.dp).testTag("shell_direction_switcher"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFF93C5FD) else accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = direction.title.split(" ").first(),
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Firestore Cloud Sync Pill
                val syncColor = if (!isLocalPreview) Color(0xFF10B981) else Color(0xFFF59E0B)
                LiquidGlassSurface(
                    tier = LiquidGlassTier.CARD,
                    shape = CircleShape,
                    isDark = isDark,
                    accentColor = syncColor,
                    highlighted = !isLocalPreview,
                    onClick = onOpenSyncDashboard,
                    modifier = Modifier.heightIn(min = 36.dp).testTag("shell_cloud_status_pill"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (!isLocalPreview) Icons.Default.CloudDone else Icons.Default.CloudSync,
                            contentDescription = "Статус синхронизации",
                            tint = syncColor,
                            modifier = Modifier.size(16.dp)
                        )
                        if (lastSyncTime != null) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = lastSyncTime,
                                style = MaterialTheme.typography.labelSmall,
                                color = syncColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}
