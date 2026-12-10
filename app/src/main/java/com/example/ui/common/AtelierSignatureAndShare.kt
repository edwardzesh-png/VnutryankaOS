package com.example.ui.common

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors
import java.io.File
import java.util.Locale

tailrec fun Context.findFragmentActivity(): FragmentActivity? = when (this) {
    is FragmentActivity -> this
    is ContextWrapper -> baseContext.findFragmentActivity()
    else -> null
}

/**
 * Exact 2-line attribution block requested by the author:
 * Line 1: Идея и концепция: Ирвин Эрвестский
 * Line 2: Внутрянка WorkShop est.2026
 */
@Composable
fun VnutryankaAuthorSignature(
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = "Идея и концепция: Ирвин Эрвестский",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = color,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Внутрянка WorkShop est.2026",
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 0.84f),
            textAlign = TextAlign.Center
        )
    }
}

object BiometricAuthHelper {
    private val authenticators =
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK

    fun canAuthenticateStatus(context: Context): Int {
        return runCatching {
            BiometricManager.from(context).canAuthenticate(authenticators)
        }.getOrDefault(BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE)
    }

    fun canUseBiometric(context: Context): Boolean {
        return canAuthenticateStatus(context) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun isActivityReadyForPrompt(activity: FragmentActivity): Boolean {
        if (activity.isFinishing || activity.isDestroyed) return false
        return activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
    }

    fun availabilityHint(context: Context): String {
        return when (canAuthenticateStatus(context)) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Датчик биометрии готов к работе"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "На устройстве не добавлен отпечаток или лицо в настройках Android"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "На этом устройстве нет сканера биометрии"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "Датчик биометрии временно недоступен"
            BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> "Требуется обновление безопасности датчика"
            else -> "Биометрия недоступна на текущем устройстве"
        }
    }

    fun launchBiometricPrompt(
        activity: FragmentActivity,
        title: String = "Вход в V.nutryanka.oS",
        subtitle: String = "Подтвердите личность отпечатком или лицом",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ): BiometricPrompt? {
        if (activity.isFinishing || activity.isDestroyed) return null
        if (!canUseBiometric(activity)) {
            onError(availabilityHint(activity))
            return null
        }
        return runCatching {
            val executor = ContextCompat.getMainExecutor(activity)
            val prompt = BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        onSuccess()
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        when (errorCode) {
                            BiometricPrompt.ERROR_USER_CANCELED,
                            BiometricPrompt.ERROR_NEGATIVE_BUTTON,
                            BiometricPrompt.ERROR_CANCELED -> Unit
                            BiometricPrompt.ERROR_LOCKOUT,
                            BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                                onError("Биометрия временно заблокирована системой. Введите ПИН-код.")
                            }
                            else -> onError(errString.toString().ifBlank { "Ошибка биометрии ($errorCode)" })
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        onError("Биометрия не распознана, попробуйте ещё раз")
                    }
                }
            )
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle(title)
                .setSubtitle(subtitle)
                .setNegativeButtonText("Ввести ПИН-код")
                .setAllowedAuthenticators(authenticators)
                .build()
            prompt.authenticate(info)
            prompt
        }.getOrElse { err ->
            onError(err.localizedMessage ?: "Не удалось открыть биометрию")
            null
        }
    }
}

data class ApkPackageInfo(
    val fileName: String,
    val versionName: String,
    val sizeLabel: String,
    val sourceAvailable: Boolean
)

object ApkShareHelper {
    fun readCurrentApkInfo(context: Context): ApkPackageInfo {
        val pkgInfo = runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0)
        }.getOrNull()
        val versionName = pkgInfo?.versionName ?: "1.0"
        val sourcePath = context.applicationInfo.sourceDir
        val sourceFile = sourcePath?.let(::File)
        val sizeBytes = if (sourceFile != null && sourceFile.exists()) sourceFile.length() else 0L
        val sizeLabel = if (sizeBytes > 0L) {
            String.format(Locale.US, "%.1f МБ", sizeBytes / (1024f * 1024f))
        } else {
            "Актуальная сборка"
        }
        val safeVer = versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        return ApkPackageInfo(
            fileName = "V.nutryanka.oS_v$safeVer.apk",
            versionName = versionName,
            sizeLabel = sizeLabel,
            sourceAvailable = sourceFile != null && sourceFile.exists()
        )
    }

    fun prepareShareableApkUri(context: Context): Result<Uri> = runCatching {
        val info = readCurrentApkInfo(context)
        val sourcePath = context.applicationInfo.sourceDir
            ?: error("Путь к APK текущего приложения не найден")
        val sourceFile = File(sourcePath)
        require(sourceFile.exists()) { "APK файл недоступен для чтения" }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val destFile = File(exportDir, info.fileName)
        sourceFile.inputStream().use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", destFile)
    }

    fun sendApkByEmail(
        context: Context,
        recipientEmail: String,
        greetingText: String
    ): Result<String> = runCatching {
        val uri = prepareShareableApkUri(context).getOrThrow()
        val info = readCurrentApkInfo(context)
        val body = buildString {
            append(greetingText.ifBlank { "Понравилось приложение? Посоветуй другу! 😀 Лови актуальный APK лаунчера V.nutryanka.oS." })
            append("\n\n—\nСборка: ${info.fileName} (${info.sizeLabel})\n${Build.MODEL}")
        }
        val emailIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_EMAIL, arrayOf(recipientEmail.trim()))
            putExtra(Intent.EXTRA_SUBJECT, "V.nutryanka.oS v${info.versionName} — актуальный APK")
            putExtra(Intent.EXTRA_TEXT, body)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(emailIntent, "Отправить APK на $recipientEmail").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        "APK ${info.fileName} подготовлен для отправки на $recipientEmail"
    }

    fun shareApkViaChooser(
        context: Context,
        greetingText: String
    ): Result<String> = runCatching {
        val uri = prepareShareableApkUri(context).getOrThrow()
        val info = readCurrentApkInfo(context)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_SUBJECT, "V.nutryanka.oS v${info.versionName}")
            putExtra(
                Intent.EXTRA_TEXT,
                greetingText.ifBlank { "Понравилось приложение? Посоветуй другу! 😀" }
            )
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Поделиться APK (${info.fileName})").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        "Открыто меню «Поделиться в...» с файлом ${info.fileName}"
    }
}

@Composable
fun ShareApkDialog(
    onDismiss: () -> Unit,
    onStatusMessage: (String) -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val apkInfo = remember(context) { ApkShareHelper.readCurrentApkInfo(context) }

    var email by remember { mutableStateOf("") }
    var greeting by remember {
        mutableStateOf("Понравилось приложение? Посоветуй другу! 😀 Лови актуальный APK V.nutryanka.oS!")
    }
    var localError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(26.dp),
            isDark = atelier.isDark,
            accentColor = LiquidGlassDefaults.SignatureCobalt,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt)
                    Text(
                        text = "Понравилось приложение? Посоветуй другу! 😀",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
                }

                LiquidGlassSurface(
                    tier = LiquidGlassTier.CARD,
                    shape = RoundedCornerShape(14.dp),
                    isDark = atelier.isDark,
                    accentColor = LiquidGlassDefaults.SignatureCobalt,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(LiquidGlassDefaults.SignatureCobalt, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Android, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(apkInfo.fileName, style = MaterialTheme.typography.labelLarge, color = atelier.ink, fontWeight = FontWeight.Bold)
                            Text(
                                "Версия ${apkInfo.versionName} · ${apkInfo.sizeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = atelier.ink.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        localError = null
                    },
                    label = { Text("E-mail друга (необязательно для «Поделиться в...»)") },
                    placeholder = { Text("friend@example.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("share_apk_email_input")
                )

                OutlinedTextField(
                    value = greeting,
                    onValueChange = { greeting = it },
                    label = { Text("Приветственный текст") },
                    minLines = 3,
                    maxLines = 4,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("share_apk_greeting_input")
                )

                localError?.let { err ->
                    Text(err, style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent)
                }

                LiquidGlassPillButton(
                    text = "Отправить APK на e-mail",
                    icon = Icons.Default.Email,
                    primary = true,
                    height = 50.dp,
                    onClick = {
                        val trimmed = email.trim()
                        if (trimmed.isEmpty() || !trimmed.contains("@")) {
                            localError = "Введите корректный e-mail или нажмите «Поделиться в...»"
                            return@LiquidGlassPillButton
                        }
                        ApkShareHelper.sendApkByEmail(context, trimmed, greeting)
                            .onSuccess { msg ->
                                onStatusMessage(msg)
                                onDismiss()
                            }
                            .onFailure { err ->
                                localError = err.localizedMessage ?: "Не удалось подготовить письмо с APK"
                            }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("share_apk_send_email_button")
                )

                LiquidGlassPillButton(
                    text = "Поделиться в...",
                    icon = Icons.Default.Share,
                    primary = false,
                    height = 48.dp,
                    onClick = {
                        ApkShareHelper.shareApkViaChooser(context, greeting)
                            .onSuccess { msg ->
                                onStatusMessage(msg)
                                onDismiss()
                            }
                            .onFailure { err ->
                                localError = err.localizedMessage ?: "Не удалось открыть меню отправки"
                            }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("share_apk_chooser_button")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Закрыть") }
                }
            }
        }
    }
}

@Composable
fun SecurityOnboardingDialog(
    currentBiometricEnabled: Boolean,
    onSaveCustomPin: (String) -> Unit,
    onToggleBiometric: (Boolean) -> Unit,
    onKeepDefault: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val bioReady = remember(context) { BiometricAuthHelper.canUseBiometric(context) }

    var newPin by remember { mutableStateOf("") }
    var enableBio by remember { mutableStateOf(currentBiometricEnabled || bioReady) }
    var pinError by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onKeepDefault) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(26.dp),
            isDark = atelier.isDark,
            accentColor = LiquidGlassDefaults.SignatureCobalt,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt)
                    Text(
                        text = "Защита и быстрый вход",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = atelier.ink
                    )
                }

                Text(
                    "Стартовый ПИН-код — 1111. Хотите заменить его на свой 4-значный ПИН или включить вход по биометрии?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = atelier.ink.copy(alpha = 0.85f)
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { raw ->
                        newPin = raw.filter { it.isDigit() }.take(4)
                        pinError = null
                    },
                    label = { Text("Новый 4-значный ПИН (необязательно)") },
                    placeholder = { Text("Например, 2580") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_custom_pin_input")
                )

                LiquidGlassSurface(
                    tier = LiquidGlassTier.CARD,
                    shape = RoundedCornerShape(14.dp),
                    isDark = atelier.isDark,
                    accentColor = LiquidGlassDefaults.SignatureCobalt,
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = LiquidGlassDefaults.SignatureCobalt)
                            Column {
                                Text("Вход по биометрии", style = MaterialTheme.typography.labelLarge, color = atelier.ink)
                                Text(
                                    BiometricAuthHelper.availabilityHint(context),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atelier.ink.copy(alpha = 0.68f)
                                )
                            }
                        }
                        Switch(
                            checked = enableBio,
                            onCheckedChange = { enableBio = it },
                            modifier = Modifier.testTag("onboarding_biometric_switch")
                        )
                    }
                }

                pinError?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = atelier.secondaryAccent)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onKeepDefault,
                        modifier = Modifier.testTag("onboarding_keep_default_button")
                    ) {
                        Text("Оставить 1111")
                    }
                    LiquidGlassPillButton(
                        text = "Сохранить",
                        primary = true,
                        height = 48.dp,
                        onClick = {
                            if (newPin.isNotEmpty() && newPin.length < 4) {
                                pinError = "Введите все 4 цифры или оставьте поле пустым"
                                return@LiquidGlassPillButton
                            }
                            if (newPin.length == 4) {
                                onSaveCustomPin(newPin)
                            }
                            onToggleBiometric(enableBio)
                        },
                        modifier = Modifier.weight(1f).testTag("onboarding_save_security_button")
                    )
                }
            }
        }
    }
}
