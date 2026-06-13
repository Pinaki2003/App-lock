package com.personal.applock.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.personal.applock.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * If "lock new apps" is on, auto-locks a freshly installed package.
 * Registered at runtime (PACKAGE_ADDED needs a data scheme filter).
 */
class PackageAddedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_PACKAGE_ADDED) return
        if (intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) return // update, not new
        val pkg = intent.data?.schemeSpecificPart ?: return
        if (pkg == context.packageName) return

        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(appContext)
                if (repo.lockNewApps.first()) repo.setLocked(pkg, true)
            } finally {
                pending.finish()
            }
        }
    }
}
