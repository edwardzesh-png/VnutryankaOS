package com.example.system

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent

/**
 * Manages a real Android AppWidgetHost so users can bind third-party system widgets
 * (weather, calendar, notes, music) and render them inside styled V.nutryanka frames.
 */
object LauncherAppWidgetManager {
    private const val HOST_ID = 1024

    @Volatile
    private var appWidgetHost: AppWidgetHost? = null

    private fun host(context: Context): AppWidgetHost {
        return appWidgetHost ?: synchronized(this) {
            appWidgetHost ?: AppWidgetHost(context.applicationContext, HOST_ID).also {
                appWidgetHost = it
            }
        }
    }

    fun startListening(context: Context) {
        runCatching { host(context).startListening() }
    }

    fun stopListening(context: Context) {
        runCatching { host(context).stopListening() }
    }

    fun allocateWidgetId(context: Context): Int = host(context).allocateAppWidgetId()

    fun deleteWidgetId(context: Context, appWidgetId: Int) {
        runCatching { host(context).deleteAppWidgetId(appWidgetId) }
    }

    fun buildPickIntent(appWidgetId: Int): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_PICK).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }

    fun getAppWidgetInfo(context: Context, appWidgetId: Int): AppWidgetProviderInfo? =
        runCatching { AppWidgetManager.getInstance(context.applicationContext).getAppWidgetInfo(appWidgetId) }
            .getOrNull()

    fun getConfigureIntent(context: Context, appWidgetId: Int): Intent? {
        val info = getAppWidgetInfo(context, appWidgetId) ?: return null
        val cfg = info.configure ?: return null
        return Intent(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE).apply {
            component = cfg
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
    }

    fun bindProviderIfAllowed(
        context: Context,
        appWidgetId: Int,
        provider: AppWidgetProviderInfo
    ): Boolean {
        val mgr = AppWidgetManager.getInstance(context.applicationContext)
        return runCatching {
            mgr.bindAppWidgetIdIfAllowed(appWidgetId, provider.provider)
        }.getOrDefault(false)
    }

    fun buildBindPermissionIntent(appWidgetId: Int, provider: AppWidgetProviderInfo): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider.provider)
        }

    fun createHostView(context: Context, appWidgetId: Int): AppWidgetHostView? {
        val info = getAppWidgetInfo(context, appWidgetId) ?: return null
        return runCatching {
            host(context).createView(context.applicationContext, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        }.getOrNull()
    }
}
