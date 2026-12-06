package com.example.ui.launcher

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.local.LocalCachedSettings
import com.example.data.model.LauncherProfile
import com.example.data.model.LockScreenCatalog
import com.example.service.VnutryankaNotificationListener
import com.example.system.MediaSessionBridge
import com.example.ui.common.BiometricAuthHelper
import com.example.ui.common.VnutryankaAuthorSignature
import com.example.ui.theme.LocalAtelierColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Interactive full-screen Lock Overlay rendered when locking the launcher, honoring
 * the user's selected lockScreenIndex (0..4), live notifications, media session, and PIN/biometric gate.
 */
@Composable
fun ActiveWorkshopLockOverlay(
    profile: LauncherProfile,
    metro: LocalCachedSettings,
    onUnlock: () -> Unit,
    onOpenLockStudio: () -> Unit
) {
    BackHandler { /* Stay locked until explicit unlock */ }

    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val bioReady = remember(context) { BiometricAuthHelper.canUseBiometric(context) }

    val media by MediaSessionBridge.mediaState.collectAsStateWithLifecycle()
    val events by VnutryankaNotificationListener.commEvents.collectAsStateWithLifecycle()
    val lockSpec = LockScreenCatalog.styles.getOrElse(profile.lockScreenIndex) { LockScreenCatalog.styles.first() }

    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }
    val dateStr = remember { SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(Date()) }

    var showPinPrompt by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    val stampRotation = if (profile.gpuSaverMode) {
        0f
    } else {
        val inf = rememberInfiniteTransition(label = "lock_stamp")
        val deg by inf.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing), RepeatMode.Restart),
            label = "deg"
        )
        deg
    }

    val backdropBrush = when (profile.lockScreenIndex) {
        1 -> Brush.verticalGradient(listOf(Color(0xFF0E1015), atelier.primary.copy(alpha = 0.55f), Color(0xFF0B0C10)))
        2 -> Brush.verticalGradient(listOf(atelier.background, atelier.surface, atelier.background))
        3 -> Brush.verticalGradient(listOf(atelier.primary.copy(alpha = 0.9f), atelier.background))
        4 -> Brush.linearGradient(listOf(atelier.surface, atelier.accent.copy(alpha = 0.3f), atelier.background))
        else -> Brush.verticalGradient(listOf(atelier.background, atelier.surface.copy(alpha = 0.95f)))
    }
    val lockTextColor = if (profile.lockScreenIndex == 1 || profile.lockScreenIndex == 3) Color.White else atelier.ink

    fun requestUnlock() {
        if (metro.biometricEnabled && bioReady && activity != null) {
            BiometricAuthHelper.launchBiometricPrompt(
                activity = activity,
                title = "Разблокировка V.nutryanka.oS",
                subtitle = "Подтвердите отпечаток пальца или лицо",
                onSuccess = onUnlock,
                onError = { showPinPrompt = true }
            )
        } else if (metro.customPinCode != "1111") {
            showPinPrompt = true
        } else {
            onUnlock()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                var dy = 0f
                detectVerticalDragGestures(
                    onDragStart = { dy = 0f },
                    onVerticalDrag = { _, delta -> dy += delta },
                    onDragEnd = {
                        if (dy < -110f) requestUnlock()
                    }
                )
            }
            .testTag("active_lock_overlay")
    ) {
        if (profile.lockScreenIndex == 1) {
            Image(
                painter = painterResource(id = R.drawable.img_vnutryanka_spotlight),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.32f)
            )
        }

        Image(
            painter = painterResource(id = R.drawable.img_vnutryanka_stamp_alpha),
            contentDescription = null,
            colorFilter = ColorFilter.tint(lockTextColor.copy(alpha = 0.12f)),
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.Center)
                .rotate(stampRotation)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = lockSpec.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = lockTextColor.copy(alpha = 0.72f)
                    )
                    Text(
                        text = "V.nutryanka.oS",
                        style = MaterialTheme.typography.labelSmall,
                        color = lockTextColor.copy(alpha = 0.55f)
                    )
                }
                OutlinedButton(
                    onClick = onOpenLockStudio,
                    border = BorderStroke(1.dp, lockTextColor.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("lock_overlay_customize_btn")
                ) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = lockTextColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Настроить", color = lockTextColor, style = MaterialTheme.typography.labelSmall)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (profile.lockScreenIndex == 4) Alignment.Start else Alignment.CenterHorizontally
            ) {
                Text(
                    text = timeStr,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Light,
                    color = lockTextColor
                )
                Text(
                    text = dateStr.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.titleMedium,
                    color = lockTextColor.copy(alpha = 0.82f)
                )
                Spacer(Modifier.height(18.dp))

                if (media.hasSession || profile.lockScreenIndex == 3) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = atelier.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, atelier.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.GraphicEq, contentDescription = null, tint = atelier.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(media.title, style = MaterialTheme.typography.labelLarge, color = atelier.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(media.artist, style = MaterialTheme.typography.labelSmall, color = atelier.ink.copy(alpha = 0.7f), maxLines = 1)
                            }
                            IconButton(onClick = { MediaSessionBridge.togglePlayPause() }) {
                                Icon(if (media.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Пауза", tint = atelier.primary)
                            }
                            IconButton(onClick = { MediaSessionBridge.skipNext() }) {
                                Icon(Icons.Default.SkipNext, contentDescription = "Далее", tint = atelier.ink)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }

                if (events.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = atelier.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, atelier.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = atelier.accent, modifier = Modifier.size(16.dp))
                                Text("Лента событий (${events.size})", style = MaterialTheme.typography.labelMedium, color = atelier.ink, fontWeight = FontWeight.Bold)
                            }
                            events.take(2).forEach { ev ->
                                Text(
                                    text = "${ev.sender}: ${ev.body}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (showPinPrompt) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = atelier.surface,
                        border = BorderStroke(1.dp, atelier.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Введите ПИН-код мастерской", style = MaterialTheme.typography.titleSmall, color = atelier.ink)
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { raw ->
                                    pinInput = raw.filter { it.isDigit() }.take(4)
                                    pinError = null
                                    if (pinInput.length == 4) {
                                        if (pinInput == metro.customPinCode) onUnlock()
                                        else pinError = "Неверный ПИН"
                                    }
                                },
                                label = { Text("ПИН (4 цифры)") },
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                modifier = Modifier.fillMaxWidth().testTag("lock_overlay_pin_input")
                            )
                            if (pinError != null) {
                                Text(pinError!!, style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (bioReady && activity != null) {
                                    OutlinedButton(
                                        onClick = {
                                            BiometricAuthHelper.launchBiometricPrompt(
                                                activity = activity,
                                                title = "Разблокировка V.nutryanka.oS",
                                                subtitle = "Биометрия",
                                                onSuccess = onUnlock,
                                                onError = { pinError = it }
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Fingerprint, contentDescription = null)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Биометрия")
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (pinInput == metro.customPinCode) onUnlock()
                                        else pinError = "Неверный ПИН"
                                    },
                                    modifier = Modifier.weight(1f).testTag("lock_overlay_pin_submit")
                                ) {
                                    Text("Войти")
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        onClick = { requestUnlock() },
                        shape = CircleShape,
                        color = atelier.primary,
                        modifier = Modifier.testTag("lock_overlay_unlock_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.LockOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("Свайп вверх или нажать для входа", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                VnutryankaAuthorSignature(color = lockTextColor)
            }
        }
    }
}
