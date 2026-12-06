package com.example.data.local

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import com.example.data.model.InstalledApp
import com.example.data.model.SystemWidgetSummary
import com.example.util.AppMetadataCategorizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeviceAppsRepository(private val context: Context) {

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
        resolveInfos
            .asSequence()
            .filter { it.activityInfo.packageName != context.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val appInfo = info.activityInfo.applicationInfo
                val appLabel = info.loadLabel(pm).toString()
                val androidCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    appInfo.category
                } else {
                    ApplicationInfo.CATEGORY_UNDEFINED
                }
                val classification = AppMetadataCategorizer.classifyFromAndroidMeta(
                    androidCategoryInt = androidCategory,
                    appFlags = appInfo.flags,
                    packageName = info.activityInfo.packageName,
                    label = appLabel
                )
                InstalledApp(
                    label = appLabel,
                    packageName = info.activityInfo.packageName,
                    icon = runCatching { info.loadIcon(pm) }.getOrNull(),
                    category = classification.category,
                    categorySource = classification.source
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    fun launchApp(packageName: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    suspend fun loadSystemWidgetProviders(): List<SystemWidgetSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val manager = AppWidgetManager.getInstance(context)
            val pm = context.packageManager
            manager.installedProviders.map { info ->
                SystemWidgetSummary(
                    label = info.loadLabel(pm),
                    packageName = info.provider.packageName,
                    minWidthDp = info.minWidth,
                    minHeightDp = info.minHeight,
                    providerInfo = info
                )
            }.sortedBy { it.label.lowercase() }
        }.getOrDefault(emptyList())
    }
}
