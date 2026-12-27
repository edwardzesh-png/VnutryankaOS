package com.example.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.LocalCachedSettings
import com.example.data.model.LauncherProfile
import com.example.data.model.LockScreenCatalog
import com.example.service.VnutryankaNotificationListener
import com.example.system.MediaSessionBridge
import com.example.ui.common.BiometricAuthHelper
import com.example.ui.common.VnutryankaAuthorSignature
import com.example.ui.common.findFragmentActivity
import com.example.util.PinSecurityManager
import com.example.ui.theme.LiquidGlassChip
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import com.example.ui.theme.VnutryankaFrostedBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Liquid Glass PIN + Crash-Proof Biometrics Lock Screen.
 * Supports startup session lock gate (`lockOnLaunchEnabled`) and interactive desktop locking,
 * featuring 4 optical PIN dots with horizontal shake animation on error, spring glass keypad,
 * live clock/media/notifications telemetry, and lifecycle-safe BiometricPrompt handling.
 */
@Composable
fun LiquidGlassLockScreen(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onUnlock: () -> Unit,
    onOpenLockStudio: (() -> Unit)? = null,
    onRecordPinFailure: () -> Unit = {},
    onResetPinFailures: () -> Unit = {}
) {
    BackHandler { /* Keep screen locked until valid PIN or biometrics */ }

    val atelier = LocalAtelierColors.current
    val isDark = atelier.isDark
    val context = LocalContext.current
    val activity = remember(context) { context.findFragmentActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val media by MediaSessionBridge.mediaState.collectAsStateWithLifecycle()
    val events by VnutryankaNotificationListener.commEvents.collectAsStateWithLifecycle()
    val lockSpec = LockScreenCatalog.styles.getOrElse(profile.lockScreenIndex) { LockScreenCatalog.styles.first() }

    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateStr = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()) }

    var pinDigits by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var bioAvailable by remember { mutableStateOf(BiometricAuthHelper.canUseBiometric(context)) }
    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var autoBioTriggered by remember(metro.biometricEnabled) { mutableStateOf(false) }
    var activePrompt by remember { mutableStateOf<BiometricPrompt?>(null) }
    var shakeTrigger by remember { mutableIntStateOf(0) }
    val shakeOffset = remember { Animatable(0f) }

    var failedAttempts by remember(metro.pinFailedAttempts) { mutableIntStateOf(metro.pinFailedAttempts) }
    var lockoutUntilMs by remember(metro.pinLockoutUntilMs) { androidx.compose.runtime.mutableLongStateOf(metro.pinLockoutUntilMs) }
    var nowMs by remember { androidx.compose.runtime.mutableLongStateOf(System.currentTimeMillis()) }

    val lockoutState = PinSecurityManager.LockoutState(failedAttempts, lockoutUntilMs)
    val isLockedOut = lockoutState.isLockedOut(nowMs)
    val lockoutSeconds = lockoutState.remainingSeconds(nowMs)

    LaunchedEffect(lockoutUntilMs) {
        while (lockoutUntilMs > System.currentTimeMillis()) {
            nowMs = System.currentTimeMillis()
            delay(500L)
        }
        nowMs = System.currentTimeMillis()
        if (lockoutUntilMs in 1L..nowMs) {
            lockoutUntilMs = 0L
            failedAttempts = 0
            errorMessage = null
        }
    }

    val expectedPin = metro.customPinCode.ifBlank { PinSecurityManager.DEFAULT_PIN }
    val isDefaultPin = remember(expectedPin) { PinSecurityManager.isDefaultPin(expectedPin) }
    val primaryText = if (isDark) Color(0xFFF3F6FA) else Color(0xFF0F172A)
    val mutedText = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    // Lifecycle & hardware availability refresh on ON_RESUME
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    isResumed = true
                    bioAvailable = BiometricAuthHelper.canUseBiometric(context)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isResumed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (activity?.isChangingConfigurations == false) {
                runCatching { activePrompt?.cancelAuthentication() }
            }
            activePrompt = null
        }
    }

    // Horizontal shake feedback when an invalid 4-digit PIN is entered
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-18f) at 60
                    18f at 120
                    (-14f) at 180
                    14f at 240
                    (-7f) at 300
                    0f at 360
                }
            )
        }
    }

    fun triggerBiometricPrompt(explicitClick: Boolean = false) {
        val host = activity ?: run {
            if (explicitClick) errorMessage = "Недоступен экранный контекст для биометрии"
            return
        }
        if (!BiometricAuthHelper.isActivityReadyForPrompt(host)) {
            return
        }
        if (!bioAvailable) {
            if (explicitClick) {
                errorMessage = BiometricAuthHelper.availabilityHint(context)
            }
            return
        }
        activePrompt = BiometricAuthHelper.launchBiometricPrompt(
            activity = host,
            title = "Разблокировка V.nutryanka.oS",
            subtitle = "Подтвердите отпечаток пальца или лицо",
            onSuccess = {
                activePrompt = null
                onUnlock()
            },
            onError = { msg ->
                errorMessage = msg
            }
        )
    }

    // Auto-launch biometric prompt strictly when RESUMED & hardware ready (prevents crashes on cold start)
    LaunchedEffect(metro.biometricEnabled, bioAvailable, isResumed) {
        if (metro.biometricEnabled && bioAvailable && isResumed && !autoBioTriggered) {
            delay(180L)
            if (isResumed) {
                autoBioTriggered = true
                triggerBiometricPrompt(explicitClick = false)
            }
        }
    }

    fun appendPinDigit(digit: String) {
        val currentNow = System.currentTimeMillis()
        nowMs = currentNow
        if (PinSecurityManager.LockoutState(failedAttempts, lockoutUntilMs).isLockedOut(currentNow)) {
            shakeTrigger++
            return
        }
        if (pinDigits.length >= 4) return
        val next = pinDigits + digit
        pinDigits = next
        errorMessage = null
        if (next.length == 4) {
            if (PinSecurityManager.verifyPin(next, expectedPin)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                failedAttempts = 0
                lockoutUntilMs = 0L
                onResetPinFailures()
                onUnlock()
            } else {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                shakeTrigger++
                val nextLock = PinSecurityManager.recordFailure(failedAttempts, lockoutUntilMs, currentNow)
                failedAttempts = nextLock.failedAttempts
                lockoutUntilMs = nextLock.lockoutUntilMs
                onRecordPinFailure()
                errorMessage = if (nextLock.isLockedOut(currentNow)) {
                    "Слишком много попыток. Пауза ${nextLock.remainingSeconds(currentNow)} сек."
                } else {
                    val left = nextLock.remainingAttempts()
                    if (isDefaultPin) {
                        "Неверный ПИН (осталось попыток: $left). Стартовый: 1111"
                    } else {
                        "Неверный ПИН. Осталось попыток: $left"
                    }
                }
                scope.launch {
                    delay(220L)
                    pinDigits = ""
                }
            }
        }
    }

    VnutryankaFrostedBackdrop(
        isDark = isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        showWatermarkLogo = true,
        modifier = Modifier.testTag("active_lock_overlay")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = lockSpec.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    )
                    Text(
                        text = "V.nutryanka.oS · Защита мастерской",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isDark) Color(0xFF93C5FD) else LiquidGlassDefaults.SignatureCobalt
                    )
                }
                if (onOpenLockStudio != null) {
                    LiquidGlassChip(
                        label = "Стиль",
                        icon = Icons.Rounded.Tune,
                        selected = false,
                        onClick = onOpenLockStudio,
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        modifier = Modifier.testTag("lock_overlay_customize_btn")
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Clock, Media & Notifications
            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = timeStr,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Light,
                    color = primaryText
                )
                Text(
                    text = dateStr.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    color = mutedText
                )

                if (media.hasSession) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.CARD,
                        shape = RoundedCornerShape(18.dp),
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(media.title, style = MaterialTheme.typography.labelLarge, color = primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(media.artist, style = MaterialTheme.typography.labelSmall, color = mutedText, maxLines = 1)
                            }
                            IconButton(
                                onClick = { MediaSessionBridge.togglePlayPause() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Пауза", tint = LiquidGlassDefaults.SignatureCobalt)
                            }
                            IconButton(
                                onClick = { MediaSessionBridge.skipNext() },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Далее", tint = primaryText)
                            }
                        }
                    }
                }

                if (events.isNotEmpty()) {
                    LiquidGlassSurface(
                        tier = LiquidGlassTier.CARD,
                        shape = RoundedCornerShape(16.dp),
                        isDark = isDark,
                        accentColor = LiquidGlassDefaults.SignatureCobalt,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Notifications, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt, modifier = Modifier.size(16.dp))
                                Text("События (${events.size})", style = MaterialTheme.typography.labelMedium, color = primaryText, fontWeight = FontWeight.Bold)
                            }
                            events.take(2).forEach { ev ->
                                Text(
                                    text = "${ev.sender}: ${ev.body}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Elevated Frosted PIN + Biometrics Console
            LiquidGlassSurface(
                tier = LiquidGlassTier.ELEVATED,
                shape = RoundedCornerShape(28.dp),
                isDark = isDark,
                accentColor = LiquidGlassDefaults.SignatureCobalt,
                modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = LiquidGlassDefaults.SignatureCobalt,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (isDefaultPin) "Введите ПИН (стартовый: 1111)" else "Введите ПИН-код",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = primaryText
                        )
                    }

                    // 4 PIN Dots with Horizontal Shake Animation
                    Row(
                        modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) { idx ->
                            val filled = idx < pinDigits.length
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (filled) LiquidGlassDefaults.SignatureCobalt
                                        else Color.Transparent
                                    )
                                    .border(
                                        BorderStroke(
                                            1.6.dp,
                                            if (filled) LiquidGlassDefaults.SignatureCobalt
                                            else primaryText.copy(alpha = 0.45f)
                                        ),
                                        CircleShape
                                    )
                            )
                        }
                    }

                    if (isLockedOut) {
                        Text(
                            text = "Блокировка ввода: ${lockoutSeconds} сек.",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("pin_lockout_banner")
                        )
                    } else if (errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Circular Glass Keypad
                    val rows = listOf(
                        listOf("1", "2", "3"),
                        listOf("4", "5", "6"),
                        listOf("7", "8", "9")
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        rows.forEach { row ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                row.forEach { digit ->
                                    LiquidGlassKeypadDigit(
                                        label = digit,
                                        tag = "pin_key_$digit",
                                        isDark = isDark,
                                        enabled = !isLockedOut,
                                        onClick = { appendPinDigit(digit) }
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Biometric button
                            LiquidGlassKeypadAction(
                                icon = Icons.Rounded.Fingerprint,
                                contentDescription = "Разблокировать по биометрии",
                                tag = "pin_biometric_button",
                                isDark = isDark,
                                highlighted = bioAvailable && metro.biometricEnabled,
                                onClick = { triggerBiometricPrompt(explicitClick = true) }
                            )

                            LiquidGlassKeypadDigit(
                                label = "0",
                                tag = "pin_key_0",
                                isDark = isDark,
                                enabled = !isLockedOut,
                                onClick = { appendPinDigit("0") }
                            )

                            // Backspace button
                            LiquidGlassKeypadAction(
                                icon = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Стереть цифру",
                                tag = "pin_backspace_button",
                                isDark = isDark,
                                highlighted = false,
                                onClick = {
                                    if (pinDigits.isNotEmpty()) pinDigits = pinDigits.dropLast(1)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            VnutryankaAuthorSignature(color = primaryText.copy(alpha = 0.72f))
        }
    }
}

@Composable
private fun LiquidGlassKeypadDigit(
    label: String,
    tag: String,
    isDark: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pin_digit_scale"
    )
    LiquidGlassSurface(
        tier = if (pressed && enabled) LiquidGlassTier.ELEVATED else LiquidGlassTier.CARD,
        shape = CircleShape,
        isDark = isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        highlighted = pressed && enabled,
        modifier = Modifier
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.42f
            }
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(tag)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color(0xFFF3F6FA) else Color(0xFF0F172A)
            )
        }
    }
}

@Composable
private fun LiquidGlassKeypadAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tag: String,
    isDark: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "pin_action_scale"
    )
    LiquidGlassSurface(
        tier = LiquidGlassTier.SUBTLE,
        shape = CircleShape,
        isDark = isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        highlighted = highlighted,
        modifier = Modifier
            .size(64.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
            .testTag(tag)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) {
                    if (isDark) Color(0xFF93C5FD) else LiquidGlassDefaults.SignatureCobalt
                } else {
                    if (isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)
                },
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
