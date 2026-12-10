package com.example.ui.launcher

import androidx.compose.runtime.Composable
import com.example.data.local.LocalCachedSettings
import com.example.data.model.LauncherProfile

/**
 * Interactive full-screen Lock Overlay rendered when locking the launcher,
 * delegating directly to the unified LiquidGlassLockScreen implementation.
 */
@Composable
fun ActiveWorkshopLockOverlay(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onUnlock: () -> Unit,
    onOpenLockStudio: () -> Unit
) {
    LiquidGlassLockScreen(
        profile = profile,
        metro = metro,
        onUnlock = onUnlock,
        onOpenLockStudio = onOpenLockStudio
    )
}
