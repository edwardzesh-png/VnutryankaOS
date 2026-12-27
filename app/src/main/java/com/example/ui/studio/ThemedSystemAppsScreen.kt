package com.example.ui.studio

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCachedSettings
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.IconShapeOption
import com.example.data.model.LauncherProfile
import com.example.data.model.MetroTileStyle
import com.example.data.model.SystemAppTab
import com.example.service.CommEventKind
import com.example.service.SystemCommNotification
import com.example.service.VnutryankaAccessibilityService
import com.example.service.VnutryankaNotificationListener
import com.example.system.SystemIntegrationHelper
import com.example.ui.launcher.lumiaGradientBrush
import com.example.ui.launcher.resolveComposeIconShape
import com.example.ui.launcher.resolveMetroTileVisual
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassIconBadge
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import java.io.File
import java.io.FileOutputStream

private data class WorkspaceFileEntry(
    val name: String,
    val path: String,
    val sizeKb: Long,
    val isImage: Boolean,
    val group: String
)

private data class SafTreeEntry(
    val name: String,
    val mimeType: String,
    val uri: Uri
)

@Composable
fun ThemedSystemAppsScreen(
    initialTab: SystemAppTab,
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onBack: () -> Unit,
    onApplyWallpaperPath: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val layoutMode = DesktopLayoutMode.fromRaw(metro.desktopLayout)
    val tileStyle = MetroTileStyle.fromRaw(metro.tileStyle)
    val iconShape = IconShapeOption.fromRaw(profile.iconShape)
    val cornerDp = when (layoutMode) {
        DesktopLayoutMode.LUMIA_TILES -> metro.tileCornerDp.coerceAtLeast(2)
        DesktopLayoutMode.WIN_DESKTOP -> 6
        DesktopLayoutMode.WIN11_PHONE -> 14
        DesktopLayoutMode.MATERIAL_SCREEN -> 18
    }

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showActiveCallOverlay by remember { mutableStateOf(false) }
    var activeCallNumber by remember { mutableStateOf("+7 900 123-45-67") }

    var integrationStatus by remember { mutableStateOf(SystemIntegrationHelper.inspect(context)) }
    val accessibilityConnected by VnutryankaAccessibilityService.isConnected.collectAsStateWithLifecycle()
    val notificationsConnected by VnutryankaNotificationListener.isConnected.collectAsStateWithLifecycle()
    val liveCommEvents by VnutryankaNotificationListener.commEvents.collectAsStateWithLifecycle()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                integrationStatus = SystemIntegrationHelper.inspect(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler {
        if (showActiveCallOverlay) showActiveCallOverlay = false
        else onBack()
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        integrationStatus = SystemIntegrationHelper.inspect(context)
    }

    Scaffold(
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .testTag("themed_system_apps_screen")
        ) {
            // Header styled by chosen DesktopLayoutMode (Lumia / Win / Material) with animated gradient sweep
            val targetTabAccent = when (activeTab) {
                SystemAppTab.DIALER -> atelier.primary
                SystemAppTab.MESSAGES -> atelier.accent
                SystemAppTab.EXPLORER -> atelier.secondaryAccent
                SystemAppTab.GALLERY -> atelier.primary.copy(red = (atelier.primary.red + 0.15f).coerceAtMost(1f))
            }
            val animatedTabColor by animateColorAsState(
                targetValue = targetTabAccent,
                animationSpec = tween(420),
                label = "sys_header_color"
            )

            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(20.dp),
                accentColor = animatedTabColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassIconBadge(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        onClick = onBack,
                        accentColor = animatedTabColor,
                        modifier = Modifier.testTag("system_apps_back")
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (layoutMode == DesktopLayoutMode.LUMIA_TILES) "оболочка системы" else "Системные приложения в стиле темы",
                            style = MaterialTheme.typography.titleLarge,
                            color = atelier.ink,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Стиль: ${layoutMode.label} · Форма: ${iconShape.label}",
                            style = MaterialTheme.typography.labelSmall,
                            color = atelier.primary
                        )
                    }
                }
            }

            // Tab Switcher adapting dynamically to Liquid Glass chips
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SystemAppTab.entries) { tab ->
                    val selected = activeTab == tab
                    LiquidGlassChip(
                        label = if (layoutMode == DesktopLayoutMode.LUMIA_TILES) tab.label.lowercase() else tab.label,
                        selected = selected,
                        icon = when (tab) {
                            SystemAppTab.DIALER -> Icons.Default.Call
                            SystemAppTab.MESSAGES -> Icons.AutoMirrored.Filled.Message
                            SystemAppTab.EXPLORER -> Icons.Default.FolderOpen
                            SystemAppTab.GALLERY -> Icons.Default.PhotoLibrary
                        },
                        onClick = { activeTab = tab },
                        modifier = Modifier.testTag("sys_tab_${tab.name}")
                    )
                }
            }

            // Quick System Role Status Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SystemRolePill(
                    icon = Icons.Default.Home,
                    label = if (integrationStatus.isDefaultHome) "Дом ✓" else "Дом",
                    active = integrationStatus.isDefaultHome,
                    cornerDp = cornerDp,
                    onClick = {
                        runCatching {
                            roleLauncher.launch(SystemIntegrationHelper.buildDefaultLauncherIntent(context))
                        }.onFailure {
                            SystemIntegrationHelper.openHomeSettingsFallback(context)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                SystemRolePill(
                    icon = Icons.Default.AccessibilityNew,
                    label = if (integrationStatus.isAccessibilityEnabled || accessibilityConnected) "Спец. возм. ✓" else "Спец. возм.",
                    active = integrationStatus.isAccessibilityEnabled || accessibilityConnected,
                    cornerDp = cornerDp,
                    onClick = { SystemIntegrationHelper.openAccessibilitySettings(context) },
                    modifier = Modifier.weight(1f)
                )
                SystemRolePill(
                    icon = Icons.Default.NotificationsActive,
                    label = if (integrationStatus.isNotificationListenerEnabled || notificationsConnected) "СМС/Звонки ✓" else "СМС/Звонки",
                    active = integrationStatus.isNotificationListenerEnabled || notificationsConnected,
                    cornerDp = cornerDp,
                    onClick = { SystemIntegrationHelper.openNotificationListenerSettings(context) },
                    modifier = Modifier.weight(1f)
                )
            }

            // Active System App Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    SystemAppTab.DIALER -> ThemedDialerPane(
                        layoutMode = layoutMode,
                        tileStyle = tileStyle,
                        iconShape = iconShape,
                        cornerDp = cornerDp,
                        callEvents = liveCommEvents.filter { it.kind == CommEventKind.CALL },
                        accessibilityConnected = accessibilityConnected || integrationStatus.isAccessibilityEnabled,
                        onPreviewCallScreen = { number ->
                            activeCallNumber = number.ifBlank { "+7 900 123-45-67" }
                            showActiveCallOverlay = true
                        },
                        onLaunchRealDialer = { number ->
                            val intent = Intent(Intent.ACTION_DIAL, "tel:${Uri.encode(number)}".toUri())
                            runCatching { context.startActivity(intent) }
                                .onFailure { onNotify("Системная звонилка недоступна") }
                        }
                    )

                    SystemAppTab.MESSAGES -> ThemedMessagesPane(
                        layoutMode = layoutMode,
                        cornerDp = cornerDp,
                        listenerConnected = notificationsConnected || integrationStatus.isNotificationListenerEnabled,
                        events = liveCommEvents,
                        onOpenListenerSettings = { SystemIntegrationHelper.openNotificationListenerSettings(context) },
                        onSendSmsIntent = { phone, body ->
                            val intent = Intent(Intent.ACTION_SENDTO, "smsto:${Uri.encode(phone)}".toUri()).apply {
                                putExtra("sms_body", body)
                            }
                            runCatching { context.startActivity(intent) }
                                .onFailure { onNotify("Не найдено приложение для отправки СМС") }
                        }
                    )

                    SystemAppTab.EXPLORER -> ThemedExplorerPane(
                        context = context,
                        layoutMode = layoutMode,
                        cornerDp = cornerDp,
                        onApplyWallpaperPath = onApplyWallpaperPath,
                        onNotify = onNotify
                    )

                    SystemAppTab.GALLERY -> ThemedGalleryPane(
                        context = context,
                        layoutMode = layoutMode,
                        iconShape = iconShape,
                        cornerDp = cornerDp,
                        onApplyWallpaperPath = onApplyWallpaperPath,
                        onNotify = onNotify
                    )
                }

                if (showActiveCallOverlay) {
                    ThemedActiveCallOverlay(
                        phoneNumber = activeCallNumber,
                        layoutMode = layoutMode,
                        iconShape = iconShape,
                        cornerDp = cornerDp,
                        onLaunchRealDialer = {
                            val intent = Intent(Intent.ACTION_DIAL, "tel:${Uri.encode(activeCallNumber)}".toUri())
                            runCatching { context.startActivity(intent) }
                        },
                        onHangUp = { showActiveCallOverlay = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun SystemRolePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    cornerDp: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = if (active) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
        shape = RoundedCornerShape(14.dp),
        highlighted = active,
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (active) atelier.primary else atelier.ink, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) atelier.primary else atelier.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ThemedDialerPane(
    layoutMode: DesktopLayoutMode,
    tileStyle: MetroTileStyle,
    iconShape: IconShapeOption,
    cornerDp: Int,
    callEvents: List<SystemCommNotification>,
    accessibilityConnected: Boolean,
    onPreviewCallScreen: (String) -> Unit,
    onLaunchRealDialer: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var dialNumber by remember { mutableStateOf("") }
    val keys = listOf(
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        "*", "0", "#"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("themed_dialer_pane"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Number display card
        item {
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = dialNumber.ifBlank { "Введите номер..." },
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Light,
                        color = if (dialNumber.isBlank()) atelier.ink.copy(alpha = 0.45f) else atelier.ink,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (dialNumber.isNotEmpty()) {
                        IconButton(onClick = { dialNumber = dialNumber.dropLast(1) }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Стереть", tint = atelier.ink)
                        }
                    }
                }
            }
        }

        // Dialpad grid with Liquid Glass buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                keys.chunked(3).forEach { rowKeys ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowKeys.forEach { digit ->
                            val shape = when (layoutMode) {
                                DesktopLayoutMode.MATERIAL_SCREEN -> resolveComposeIconShape(iconShape)
                                else -> RoundedCornerShape(16.dp)
                            }
                            LiquidGlassSurface(
                                tier = LiquidGlassTier.CARD,
                                shape = shape,
                                onClick = { if (dialNumber.length < 18) dialNumber += digit },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp)
                                    .testTag("dialpad_key_$digit")
                            ) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = digit,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = atelier.ink
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons: Real Dialer + Themed Call UI Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LiquidGlassPillButton(
                    text = "Вызов",
                    icon = Icons.Default.Call,
                    primary = true,
                    height = 50.dp,
                    onClick = { onLaunchRealDialer(dialNumber) },
                    modifier = Modifier.weight(1f).testTag("dialer_real_call_button")
                )
                LiquidGlassPillButton(
                    text = "Экран звонка",
                    icon = Icons.Default.PhoneInTalk,
                    primary = false,
                    height = 50.dp,
                    onClick = { onPreviewCallScreen(dialNumber) },
                    modifier = Modifier.weight(1f).testTag("dialer_preview_call_ui")
                )
            }
        }

        if (accessibilityConnected) {
            item {
                Surface(
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.surface,
                    border = BorderStroke(1.dp, atelier.hairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        OutlinedButton(onClick = {
                            VnutryankaAccessibilityService.triggerGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)
                        }) { Text("Домой") }
                        OutlinedButton(onClick = {
                            VnutryankaAccessibilityService.triggerGlobalAction(AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS)
                        }) { Text("Шторка") }
                        OutlinedButton(onClick = {
                            VnutryankaAccessibilityService.triggerGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS)
                        }) { Text("Недавние") }
                    }
                }
            }
        }

        if (callEvents.isNotEmpty()) {
            item {
                Text("Журнал активных звонков (из уведомлений)", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
            }
            items(callEvents, key = { it.id }) { ev ->
                CommEventCard(event = ev, cornerDp = cornerDp, onClick = { onPreviewCallScreen(ev.sender) })
            }
        }
    }
}

@Composable
private fun ThemedActiveCallOverlay(
    phoneNumber: String,
    layoutMode: DesktopLayoutMode,
    iconShape: IconShapeOption,
    cornerDp: Int,
    onLaunchRealDialer: () -> Unit,
    onHangUp: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(atelier.background.copy(alpha = 0.96f))
            .padding(24.dp)
            .testTag("themed_active_call_overlay")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "ЭКРАН ЗВОНКА · ${layoutMode.label.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = atelier.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(resolveComposeIconShape(iconShape))
                        .background(lumiaGradientBrush(atelier.primary))
                        .border(2.dp, atelier.accent, resolveComposeIconShape(iconShape)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PhoneInTalk, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
                }
                Spacer(Modifier.height(16.dp))
                Text(phoneNumber, style = MaterialTheme.typography.headlineMedium, color = atelier.ink)
                Text("Оформление синхронизировано с вашей темой", style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.7f))
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(
                        selected = muted,
                        onClick = { muted = !muted },
                        leadingIcon = { Icon(Icons.Default.MicOff, contentDescription = null) },
                        label = { Text(if (muted) "Микрофон выкл" else "Без звука") }
                    )
                    FilterChip(
                        selected = speaker,
                        onClick = { speaker = !speaker },
                        leadingIcon = { Icon(Icons.Default.VolumeUp, contentDescription = null) },
                        label = { Text("Громкая") }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onLaunchRealDialer,
                        shape = RoundedCornerShape(cornerDp.dp),
                        modifier = Modifier.weight(1f).height(52.dp)
                    ) {
                        Text("В телефон")
                    }
                    Button(
                        onClick = onHangUp,
                        shape = RoundedCornerShape(cornerDp.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = atelier.secondaryAccent),
                        modifier = Modifier.weight(1f).height(52.dp).testTag("call_overlay_hangup")
                    ) {
                        Icon(Icons.Default.CallEnd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Завершить")
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemedMessagesPane(
    layoutMode: DesktopLayoutMode,
    cornerDp: Int,
    listenerConnected: Boolean,
    events: List<SystemCommNotification>,
    onOpenListenerSettings: () -> Unit,
    onSendSmsIntent: (phone: String, body: String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var recipient by remember { mutableStateOf("") }
    var smsBody by remember { mutableStateOf("") }
    var showOnlyMessages by remember { mutableStateOf(false) }

    val filtered = remember(events, showOnlyMessages) {
        if (showOnlyMessages) events.filter { it.kind == CommEventKind.MESSAGE || it.kind == CommEventKind.CALL }
        else events
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("themed_messages_pane"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!listenerConnected) {
            item {
                Surface(
                    shape = RoundedCornerShape(cornerDp.dp),
                    color = atelier.accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, atelier.accent),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Включите доступ к уведомлениям", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                        Text(
                            "Тогда входящие СМС, мессенджеры и звонки будут автоматически отображаться здесь в стиле ${layoutMode.label}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = atelier.ink.copy(alpha = 0.78f)
                        )
                        Button(onClick = onOpenListenerSettings, shape = RoundedCornerShape(cornerDp.dp)) {
                            Text("Разрешить доступ к уведомлениям")
                        }
                    }
                }
            }
        }

        // Quick SMS Composer
        item {
            LiquidGlassSurface(
                tier = LiquidGlassTier.CARD,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Быстрое сообщение (СМС)", style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = recipient,
                        onValueChange = { recipient = it },
                        label = { Text("Номер получателя") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = smsBody,
                        onValueChange = { smsBody = it },
                        label = { Text("Текст сообщения") },
                        maxLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    LiquidGlassPillButton(
                        text = "Отправить через приложение СМС",
                        icon = Icons.AutoMirrored.Filled.Send,
                        primary = true,
                        height = 48.dp,
                        onClick = { onSendSmsIntent(recipient, smsBody) },
                        modifier = Modifier.fillMaxWidth()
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
                Text("Лента событий (${filtered.size})", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                LiquidGlassChip(
                    label = "Только звонки и чаты",
                    selected = showOnlyMessages,
                    onClick = { showOnlyMessages = !showOnlyMessages }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "Пока нет активных уведомлений о сообщениях или звонках.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.65f)
                )
            }
        } else {
            items(filtered, key = { it.id }) { ev ->
                CommEventCard(
                    event = ev,
                    cornerDp = cornerDp,
                    onClick = {
                        if (ev.sender.any { it.isDigit() }) recipient = ev.sender
                    }
                )
            }
        }
    }
}

@Composable
private fun CommEventCard(
    event: SystemCommNotification,
    cornerDp: Int,
    onClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(16.dp),
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(event.sender, style = MaterialTheme.typography.titleSmall, color = atelier.ink, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${event.kind.label} · ${event.timeLabel}", style = MaterialTheme.typography.labelSmall, color = atelier.primary)
            }
            Text(event.body, style = MaterialTheme.typography.bodySmall, color = atelier.ink.copy(alpha = 0.8f), maxLines = 3)
        }
    }
}

@Composable
private fun ThemedExplorerPane(
    context: Context,
    layoutMode: DesktopLayoutMode,
    cornerDp: Int,
    onApplyWallpaperPath: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var refreshTick by remember { mutableStateOf(0) }
    var safTreeLabel by remember { mutableStateOf<String?>(null) }
    var safEntries by remember { mutableStateOf<List<SafTreeEntry>>(emptyList()) }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            safTreeLabel = treeUri.lastPathSegment ?: "Выбранная папка"
            safEntries = querySafTreeChildren(context, treeUri)
        }
    }

    val workspaceFiles = remember(refreshTick) { loadWorkspaceFiles(context) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("themed_explorer_pane"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Проводник (${layoutMode.label})",
                        style = MaterialTheme.typography.titleMedium,
                        color = atelier.ink,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Файлы мастерской и папки устройства (через SAF)", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.68f))
                }
                LiquidGlassPillButton(
                    text = "Папка",
                    icon = Icons.Default.Folder,
                    primary = true,
                    height = 48.dp,
                    onClick = { folderPicker.launch(null) },
                    modifier = Modifier.width(126.dp).testTag("explorer_pick_folder_button")
                )
            }
        }

        if (safTreeLabel != null) {
            item {
                Text("Папка устройства: $safTreeLabel (${safEntries.size})", style = MaterialTheme.typography.titleSmall, color = atelier.primary)
            }
            items(safEntries, key = { it.uri.toString() }) { item ->
                LiquidGlassSurface(
                    tier = LiquidGlassTier.CARD,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (item.mimeType == DocumentsContract.Document.MIME_TYPE_DIR) Icons.Default.Folder else Icons.Default.Image,
                            contentDescription = null,
                            tint = atelier.accent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.bodyMedium, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.mimeType, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.6f), maxLines = 1)
                        }
                    }
                }
            }
            item { HorizontalDivider(color = atelier.hairline) }
        }

        item {
            Text("Проекты, иконки и экспорты мастерской (${workspaceFiles.size})", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
        }

        if (workspaceFiles.isEmpty()) {
            item {
                Text(
                    "Внутренние папки пусты. Сохраните рисунок в Фотостудии или значок в Редакторе иконок.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.68f)
                )
            }
        } else {
            items(workspaceFiles, key = { it.path }) { entry ->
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
                        Icon(
                            imageVector = if (entry.isImage) Icons.Default.Image else Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = atelier.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${entry.group} · ${entry.sizeKb} КБ", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.65f))
                        }
                        if (entry.isImage) {
                            LiquidGlassPillButton(
                                text = "Обои",
                                primary = false,
                                height = 48.dp,
                                onClick = { onApplyWallpaperPath(entry.path) },
                                modifier = Modifier.width(98.dp)
                            )
                        }
                        LiquidGlassIconBadge(
                            icon = Icons.Default.Delete,
                            contentDescription = "Удалить",
                            onClick = {
                                if (File(entry.path).delete()) {
                                    refreshTick++
                                    onNotify("Файл «${entry.name}» удалён")
                                }
                            },
                            size = 48.dp,
                            accentColor = atelier.secondaryAccent
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemedGalleryPane(
    context: Context,
    layoutMode: DesktopLayoutMode,
    iconShape: IconShapeOption,
    cornerDp: Int,
    onApplyWallpaperPath: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    var importedPath by remember { mutableStateOf<String?>(null) }
    var selectedImagePath by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val saved = copyUriToGalleryCache(context, uri)
            if (saved != null) {
                importedPath = saved
                selectedImagePath = saved
                onNotify("Изображение открыто в галерее в стиле ${layoutMode.label}")
            }
        }
    }

    val images = remember(importedPath) {
        loadWorkspaceFiles(context).filter { it.isImage }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .testTag("themed_gallery_pane"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Галерея (${layoutMode.label})", style = MaterialTheme.typography.titleMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                Text("Снимки Фотостудии и фото из устройства", style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.68f))
            }
            LiquidGlassPillButton(
                text = "Фото",
                icon = Icons.Default.PhotoLibrary,
                primary = true,
                height = 48.dp,
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                modifier = Modifier.width(120.dp).testTag("gallery_pick_photo_button")
            )
        }

        val activePath = selectedImagePath ?: images.firstOrNull()?.path
        if (activePath != null) {
            val bmp = remember(activePath) {
                runCatching { BitmapFactory.decodeFile(activePath)?.asImageBitmap() }.getOrNull()
            }
            if (bmp != null) {
                LiquidGlassSurface(
                    tier = LiquidGlassTier.ELEVATED,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Выбранное фото",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(File(activePath).name, style = MaterialTheme.typography.labelLarge, color = atelier.ink, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.width(8.dp))
                            LiquidGlassPillButton(
                                text = "На обои",
                                icon = Icons.Default.Wallpaper,
                                primary = true,
                                height = 48.dp,
                                onClick = { onApplyWallpaperPath(activePath) },
                                modifier = Modifier.width(138.dp)
                            )
                        }
                    }
                }
            }
        }

        if (images.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "Нажмите «Фото» справа вверху, чтобы открыть фото из телефона, или сохраните холст в Фотостудии.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.68f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(images, key = { it.path }) { img ->
                    val thumb = remember(img.path) {
                        runCatching { BitmapFactory.decodeFile(img.path)?.asImageBitmap() }.getOrNull()
                    }
                    Surface(
                        onClick = { selectedImagePath = img.path },
                        shape = resolveComposeIconShape(iconShape),
                        color = atelier.surface,
                        border = BorderStroke(if (activePath == img.path) 2.dp else 1.dp, if (activePath == img.path) atelier.primary else atelier.hairline),
                        modifier = Modifier.height(92.dp)
                    ) {
                        if (thumb != null) {
                            Image(
                                bitmap = thumb,
                                contentDescription = img.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun loadWorkspaceFiles(context: Context): List<WorkspaceFileEntry> {
    val dirs = listOf(
        "Проекты фото" to File(context.filesDir, "projects"),
        "Иконки" to File(context.filesDir, "custom_icons"),
        "Экспорты" to File(context.cacheDir, "exports"),
        "Галерея" to File(context.cacheDir, "gallery_imports")
    )
    return dirs.flatMap { (group, dir) ->
        dir.listFiles().orEmpty()
            .filter { it.isFile }
            .map { f ->
                val ext = f.extension.lowercase()
                WorkspaceFileEntry(
                    name = f.name,
                    path = f.absolutePath,
                    sizeKb = (f.length() / 1024L).coerceAtLeast(1L),
                    isImage = ext in setOf("png", "jpg", "jpeg", "webp"),
                    group = group
                )
            }
    }.sortedByDescending { File(it.path).lastModified() }
}

private fun querySafTreeChildren(context: Context, treeUri: Uri): List<SafTreeEntry> {
    return runCatching {
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        val result = mutableListOf<SafTreeEntry>()
        context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
            val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
            while (cursor.moveToNext() && result.size < 40) {
                val id = if (idIdx >= 0) cursor.getString(idIdx) else continue
                val name = if (nameIdx >= 0) cursor.getString(nameIdx) else "Файл"
                val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else ""
                val childUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                result.add(SafTreeEntry(name = name, mimeType = mime, uri = childUri))
            }
        }
        result
    }.getOrDefault(emptyList())
}

private fun copyUriToGalleryCache(context: Context, uri: Uri): String? {
    return runCatching {
        val dir = File(context.cacheDir, "gallery_imports").apply { mkdirs() }
        val outFile = File(dir, "gallery_${System.currentTimeMillis()}.png")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        outFile.absolutePath
    }.getOrNull()
}
