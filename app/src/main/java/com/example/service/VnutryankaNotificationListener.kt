package com.example.service

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.system.MediaSessionBridge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CommEventKind(val label: String) {
    CALL("Звонок"),
    MESSAGE("Сообщение"),
    SYSTEM("Уведомление")
}

data class SystemCommNotification(
    val id: String,
    val packageName: String,
    val sender: String,
    val body: String,
    val timeLabel: String,
    val kind: CommEventKind
)

class VnutryankaNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
        MediaSessionBridge.attach(applicationContext)
        refreshActiveList()
    }

    override fun onListenerDisconnected() {
        _isConnected.value = false
        MediaSessionBridge.detach(applicationContext)
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        MediaSessionBridge.attach(applicationContext)
        refreshActiveList()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActiveList()
    }

    private fun refreshActiveList() {
        val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
        val active = runCatching { activeNotifications.orEmpty().toList() }.getOrDefault(emptyList())
        val items = active.mapNotNull { sbn ->
            val notif = sbn.notification ?: return@mapNotNull null
            val extras = notif.extras
            val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            if (title.isBlank() && text.isBlank()) return@mapNotNull null

            val cat = notif.category.orEmpty()
            if (cat == Notification.CATEGORY_TRANSPORT) {
                MediaSessionBridge.refreshFallbackFromNotification(
                    title = title,
                    artist = text,
                    packageName = sbn.packageName,
                    isOngoing = sbn.isOngoing
                )
            }
            val pkgLower = sbn.packageName.lowercase()
            val kind = when {
                cat == Notification.CATEGORY_CALL ||
                    pkgLower.contains("dialer") ||
                    pkgLower.contains("telecom") ||
                    pkgLower.contains("phone") -> CommEventKind.CALL
                cat == Notification.CATEGORY_MESSAGE ||
                    pkgLower.contains("messaging") ||
                    pkgLower.contains("mms") ||
                    pkgLower.contains("sms") ||
                    pkgLower.contains("whatsapp") ||
                    pkgLower.contains("telegram") -> CommEventKind.MESSAGE
                else -> CommEventKind.SYSTEM
            }

            SystemCommNotification(
                id = sbn.key,
                packageName = sbn.packageName,
                sender = title.ifBlank { sbn.packageName.substringAfterLast('.') },
                body = text.ifBlank { kind.label },
                timeLabel = formatter.format(Date(sbn.postTime)),
                kind = kind
            )
        }.take(30)

        _commEvents.value = items
    }

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _commEvents = MutableStateFlow<List<SystemCommNotification>>(emptyList())
        val commEvents: StateFlow<List<SystemCommNotification>> = _commEvents.asStateFlow()

        fun clearCommEvents() {
            _commEvents.value = emptyList()
        }
    }
}
