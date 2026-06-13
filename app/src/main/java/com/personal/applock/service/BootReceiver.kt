package com.personal.applock.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.personal.applock.data.LockState
import com.personal.applock.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * On boot: clear any unlocked sessions, reload locked set into LockState,
 * and start the keep-alive foreground service. AccessibilityService is
 * restarted automatically by the system once the user enabled it.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_LOCKED_BOOT_COMPLETED) return

        val appContext = context.applicationContext
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repo = SettingsRepository(appContext)
                LockState.lockedApps = repo.lockedApps.first()
                LockState.fingerprintEnabled = repo.fingerprintEnabled.first()
                LockState.autoLockMode = repo.autoLockMode.first()
                LockState.clearUnlocked()
                LockForegroundService.start(appContext)
            } finally {
                pending.finish()
            }
        }
    }
}
