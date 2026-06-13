package com.personal.applock

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.personal.applock.data.AutoLockMode
import com.personal.applock.data.LockState
import com.personal.applock.data.SettingsRepository
import com.personal.applock.service.LockForegroundService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class AppLockApplication : Application() {

    lateinit var settings: SettingsRepository
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        settings = SettingsRepository(this)

        // Keep in-memory LockState synced with persisted settings.
        settings.lockedApps.onEach { LockState.lockedApps = it }.launchIn(scope)
        settings.fingerprintEnabled.onEach { LockState.fingerprintEnabled = it }.launchIn(scope)
        settings.autoLockMode.onEach { LockState.autoLockMode = it }.launchIn(scope)

        // Re-lock everything when the screen turns off (covers AFTER_SCREEN_OFF mode,
        // and is harmless in IMMEDIATELY mode).
        registerReceiver(object : BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                if (i?.action == Intent.ACTION_SCREEN_OFF) {
                    LockState.clearUnlocked()
                }
            }
        }, IntentFilter(Intent.ACTION_SCREEN_OFF))

        // Auto-lock newly installed apps when enabled.
        registerReceiver(
            com.personal.applock.service.PackageAddedReceiver(),
            IntentFilter(Intent.ACTION_PACKAGE_ADDED).apply { addDataScheme("package") }
        )

        scope.launch { LockForegroundService.start(this@AppLockApplication) }
    }
}
