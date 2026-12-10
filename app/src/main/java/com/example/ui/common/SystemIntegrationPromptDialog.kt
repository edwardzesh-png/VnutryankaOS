package com.example.ui.common

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.system.SystemIntegrationHelper
import com.example.ui.theme.LiquidGlassDefaults
import com.example.ui.theme.LiquidGlassPillButton
import com.example.ui.theme.LiquidGlassSurface
import com.example.ui.theme.LiquidGlassTier
import com.example.ui.theme.LocalAtelierColors

@Composable
fun SystemIntegrationPromptDialog(
    onDismiss: () -> Unit,
    onOpenSystemApps: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var status by remember { mutableStateOf(SystemIntegrationHelper.inspect(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = SystemIntegrationHelper.inspect(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        status = SystemIntegrationHelper.inspect(context)
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            tier = LiquidGlassTier.FLOATING,
            shape = RoundedCornerShape(26.dp),
            isDark = atelier.isDark,
            accentColor = LiquidGlassDefaults.SignatureCobalt,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Закрепить V.nutryanka.oS как главный экран",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = atelier.ink
                )
                Text(
                    text = "Чтобы лаунчер работал как основной рабочий стол, выполнял жесты навигации и отображал звонки и сообщения в вашем стиле темы, включите нужные системные роли:",
                    style = MaterialTheme.typography.bodySmall,
                    color = atelier.ink.copy(alpha = 0.8f)
                )

                IntegrationStepCard(
                    icon = Icons.Default.Home,
                    title = "Главный экран (Home Launcher)",
                    subtitle = "Закрепляет V.nutryanka.oS при нажатии кнопки «Домой»",
                    enabled = status.isDefaultHome,
                    buttonText = "Назначить",
                    tag = "prompt_set_default_home",
                    onClick = {
                        runCatching {
                            roleLauncher.launch(SystemIntegrationHelper.buildDefaultLauncherIntent(context))
                        }.onFailure {
                            SystemIntegrationHelper.openHomeSettingsFallback(context)
                        }
                    }
                )

                IntegrationStepCard(
                    icon = Icons.Default.AccessibilityNew,
                    title = "Специальные возможности",
                    subtitle = "Жесты «Домой», «Назад» и шторка (без чтения контента)",
                    enabled = status.isAccessibilityEnabled,
                    buttonText = "Открыть",
                    tag = "prompt_open_accessibility",
                    onClick = { SystemIntegrationHelper.openAccessibilitySettings(context) }
                )

                IntegrationStepCard(
                    icon = Icons.Default.NotificationsActive,
                    title = "Доступ к уведомлениям",
                    subtitle = "Показывает входящие звонки и СМС в стиле вашей темы",
                    enabled = status.isNotificationListenerEnabled,
                    buttonText = "Разрешить",
                    tag = "prompt_open_notifications",
                    onClick = { SystemIntegrationHelper.openNotificationListenerSettings(context) }
                )

                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("prompt_dismiss_system")
                    ) {
                        Text("Позже")
                    }
                    LiquidGlassPillButton(
                        text = "Открыть Звонки/Файлы",
                        primary = true,
                        height = 48.dp,
                        onClick = {
                            onDismiss()
                            onOpenSystemApps()
                        },
                        modifier = Modifier.weight(1f).testTag("prompt_open_system_apps")
                    )
                }
            }
        }
    }
}

@Composable
private fun IntegrationStepCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean,
    buttonText: String,
    tag: String,
    onClick: () -> Unit
) {
    val atelier = LocalAtelierColors.current
    LiquidGlassSurface(
        tier = LiquidGlassTier.CARD,
        shape = RoundedCornerShape(14.dp),
        isDark = atelier.isDark,
        accentColor = LiquidGlassDefaults.SignatureCobalt,
        highlighted = enabled,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (enabled) Icons.Default.CheckCircle else icon,
                contentDescription = null,
                tint = if (enabled) LiquidGlassDefaults.SignatureCobalt else atelier.accent,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = atelier.ink,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (enabled) "Активно и подключено" else subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) LiquidGlassDefaults.SignatureCobalt else atelier.ink.copy(alpha = 0.72f)
                )
            }
            if (!enabled) {
                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.height(40.dp).testTag(tag)
                ) {
                    Text(buttonText, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
