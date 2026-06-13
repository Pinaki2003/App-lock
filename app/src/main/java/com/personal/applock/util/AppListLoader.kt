package com.personal.applock.util

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager

data class AppInfo(
    val packageName: String,
    val label: String,
    val icon: android.graphics.drawable.Drawable,
    val isSelf: Boolean = false   // true when this is the AppLock app itself
)

object AppListLoader {

    /** All launchable user-visible apps including AppLock itself, sorted by name. */
    fun loadApps(context: Context): List<AppInfo> {
        val pm = context.packageManager
        val launcherIntent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
            addCategory(android.content.Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(launcherIntent, 0)
        val seen = HashSet<String>()
        val out = ArrayList<AppInfo>()
        for (ri in resolved) {
            val pkg = ri.activityInfo.packageName
            if (!seen.add(pkg)) continue
            val label = ri.loadLabel(pm).toString()
            val icon = ri.loadIcon(pm)
            out.add(AppInfo(pkg, label, icon, isSelf = pkg == context.packageName))
        }
        return out.sortedBy { it.label.lowercase() }
    }

    fun isSystem(ai: ApplicationInfo): Boolean =
        (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0
}
