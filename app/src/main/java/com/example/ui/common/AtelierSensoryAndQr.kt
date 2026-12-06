package com.example.ui.common

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.example.data.model.HapticProfile
import com.example.ui.theme.LocalAtelierColors
import com.example.util.QrCodeGenerator

/**
 * Hardware rotation/accelerometer parallax listener that drives subtle wallpaper & frosted-glass shift.
 */
@Composable
fun rememberDeviceParallaxOffset(enabled: Boolean): State<Offset> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(enabled, context) {
        if (!enabled) {
            state.value = Offset.Zero
            return@DisposableEffect onDispose { }
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || rotationSensor == null) {
            return@DisposableEffect onDispose { }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val nx = (event.values.getOrNull(0) ?: 0f).coerceIn(-1f, 1f)
                val ny = (event.values.getOrNull(1) ?: 0f).coerceIn(-1f, 1f)
                val target = Offset(
                    x = (state.value.x * 0.72f) + (nx * 18f * 0.28f),
                    y = (state.value.y * 0.72f) + (ny * 18f * 0.28f)
                )
                state.value = target
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
    return state
}

class AtelierFeedbackController(
    private val performTap: () -> Unit,
    private val performConfirm: () -> Unit
) {
    fun tap() = performTap()
    fun confirm() = performConfirm()
}

@Composable
fun rememberAtelierFeedback(
    profileRaw: String,
    soundEnabled: Boolean
): AtelierFeedbackController {
    val view = LocalView.current
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val hapticProfile = HapticProfile.fromRaw(profileRaw)

    return remember(view, audioManager, hapticProfile, soundEnabled) {
        AtelierFeedbackController(
            performTap = {
                when (hapticProfile) {
                    HapticProfile.NONE -> Unit
                    HapticProfile.INK_STAMP -> view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    HapticProfile.LUMIA_GLASS -> view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    HapticProfile.MECHANICAL -> view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                if (soundEnabled) {
                    runCatching { audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 0.45f) }
                }
            },
            performConfirm = {
                when (hapticProfile) {
                    HapticProfile.NONE -> Unit
                    HapticProfile.INK_STAMP -> view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    HapticProfile.LUMIA_GLASS, HapticProfile.MECHANICAL ->
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                }
                if (soundEnabled) {
                    runCatching { audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 0.65f) }
                }
            }
        )
    }
}

@Composable
fun QrCodeMatrixCanvas(
    payload: String,
    darkColor: Color = Color(0xFF141518),
    lightColor: Color = Color.White,
    size: Dp = 180.dp,
    modifier: Modifier = Modifier
) {
    val matrix = remember(payload) { QrCodeGenerator.encode(payload) }
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = lightColor,
        border = BorderStroke(1.dp, darkColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier
                .padding(10.dp)
                .size(size)
                .background(lightColor)
        ) {
            val quiet = 2
            val total = matrix.size + quiet * 2
            val cellW = this.size.width / total
            val cellH = this.size.height / total
            drawRect(color = lightColor, size = this.size)
            for (r in 0 until matrix.size) {
                for (c in 0 until matrix.size) {
                    if (matrix.isDark(r, c)) {
                        drawRect(
                            color = darkColor,
                            topLeft = Offset((c + quiet) * cellW, (r + quiet) * cellH),
                            size = Size(cellW + 0.4f, cellH + 0.4f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VaultUnlockDialog(
    folderName: String,
    expectedPin: String,
    biometricEnabled: Boolean,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val bioReady = remember(context) { BiometricAuthHelper.canUseBiometric(context) }

    var pinDraft by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(folderName, biometricEnabled, bioReady) {
        if (biometricEnabled && bioReady && activity != null) {
            BiometricAuthHelper.launchBiometricPrompt(
                activity = activity,
                title = "Сейф-папка «$folderName»",
                subtitle = "Подтвердите личность для открытия скрытых приложений",
                onSuccess = onUnlocked,
                onError = { err -> errorMsg = err }
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = atelier.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = atelier.primary)
                Text("Сейф-папка «$folderName»", color = atelier.ink)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Папка защищена замком мастерской. Введите 4-значный ПИН-код или приложите отпечаток пальца.",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.78f)
                )
                OutlinedTextField(
                    value = pinDraft,
                    onValueChange = { raw ->
                        pinDraft = raw.filter { it.isDigit() }.take(4)
                        errorMsg = null
                        if (pinDraft.length == 4) {
                            if (pinDraft == expectedPin) {
                                onUnlocked()
                            } else {
                                errorMsg = "Неверный ПИН-код"
                            }
                        }
                    },
                    label = { Text("ПИН-код (4 цифры)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth().testTag("vault_pin_input")
                )
                if (errorMsg != null) {
                    Text(errorMsg!!, style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent)
                }
                if (bioReady && activity != null) {
                    OutlinedButton(
                        onClick = {
                            BiometricAuthHelper.launchBiometricPrompt(
                                activity = activity,
                                title = "Сейф-папка «$folderName»",
                                subtitle = "Разблокировка по биометрии",
                                onSuccess = onUnlocked,
                                onError = { err -> errorMsg = err }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("vault_biometric_button")
                    ) {
                        Icon(Icons.Default.Fingerprint, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Открыть по биометрии")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinDraft == expectedPin) onUnlocked()
                    else errorMsg = "Введите верный 4-значный ПИН"
                },
                modifier = Modifier.testTag("vault_confirm_button")
            ) {
                Text("Открыть")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}
