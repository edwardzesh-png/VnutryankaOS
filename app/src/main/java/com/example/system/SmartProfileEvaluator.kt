package com.example.system

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.model.DesktopLayoutMode
import com.example.data.model.FocusProfileMode
import java.util.Calendar

data class SmartProfileResolution(
    val activeBadge: String,
    val suggestedDarkMode: Boolean?,
    val suggestedMinimalMode: Boolean?,
    val suggestedGpuSaver: Boolean?,
    val suggestedLayout: DesktopLayoutMode?,
    val isWifiConnected: Boolean,
    val isEveningHour: Boolean
)

/**
 * Resolves smart profile rules using local clock + ConnectivityManager Wi-Fi capability
 * without requiring any location permissions.
 */
object SmartProfileEvaluator {

    fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
    }

    fun evaluate(
        mode: FocusProfileMode,
        context: Context,
        hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): SmartProfileResolution {
        val wifi = isWifiConnected(context)
        val evening = hourOfDay >= 19 || hourOfDay < 7

        return when (mode) {
            FocusProfileMode.MANUAL -> SmartProfileResolution(
                activeBadge = "Ручной",
                suggestedDarkMode = null,
                suggestedMinimalMode = null,
                suggestedGpuSaver = null,
                suggestedLayout = null,
                isWifiConnected = wifi,
                isEveningHour = evening
            )
            FocusProfileMode.SMART_TIME -> if (evening) {
                SmartProfileResolution(
                    activeBadge = "Вечер · Темно + Lumia",
                    suggestedDarkMode = true,
                    suggestedMinimalMode = false,
                    suggestedGpuSaver = null,
                    suggestedLayout = DesktopLayoutMode.LUMIA_TILES,
                    isWifiConnected = wifi,
                    isEveningHour = true
                )
            } else {
                SmartProfileResolution(
                    activeBadge = "День · Мастерская",
                    suggestedDarkMode = false,
                    suggestedMinimalMode = false,
                    suggestedGpuSaver = null,
                    suggestedLayout = null,
                    isWifiConnected = wifi,
                    isEveningHour = false
                )
            }
            FocusProfileMode.WORKSHOP_WIFI -> if (wifi) {
                SmartProfileResolution(
                    activeBadge = "Wi-Fi Мастерская · Win Стол",
                    suggestedDarkMode = null,
                    suggestedMinimalMode = false,
                    suggestedGpuSaver = false,
                    suggestedLayout = DesktopLayoutMode.WIN_DESKTOP,
                    isWifiConnected = true,
                    isEveningHour = evening
                )
            } else {
                SmartProfileResolution(
                    activeBadge = "В пути · Lumia",
                    suggestedDarkMode = null,
                    suggestedMinimalMode = null,
                    suggestedGpuSaver = null,
                    suggestedLayout = DesktopLayoutMode.LUMIA_TILES,
                    isWifiConnected = false,
                    isEveningHour = evening
                )
            }
            FocusProfileMode.NIGHT_FOCUS -> SmartProfileResolution(
                activeBadge = "Ночной фокус · Эко",
                suggestedDarkMode = true,
                suggestedMinimalMode = true,
                suggestedGpuSaver = true,
                suggestedLayout = DesktopLayoutMode.LUMIA_TILES,
                isWifiConnected = wifi,
                isEveningHour = evening
            )
        }
    }
}
