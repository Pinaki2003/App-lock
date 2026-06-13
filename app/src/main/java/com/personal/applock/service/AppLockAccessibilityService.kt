package com.personal.applock.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.personal.applock.data.AutoLockMode
import com.personal.applock.data.LockState
import com.personal.applock.ui.lock.LockActivity

class AppLockAccessibilityService : AccessibilityService() {

    private var lastForeground: String? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        LockForegroundService.start(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        event ?: return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return

        // Always ignore system UI.
        if (pkg == "com.android.systemui") return
        if (pkg == "android") return

        // If OUR lock screen is currently visible, ignore all events — including
        // our own package coming "forward" because the lock activity is on top.
        if (LockState.lockScreenShowing) return

        if (pkg == lastForeground) return

        val previous = lastForeground
        lastForeground = pkg

        // Re-arm the app the user just LEFT.
        if (LockState.autoLockMode == AutoLockMode.IMMEDIATELY && previous != null) {
            LockState.clearUnlocked(previous)
        }

        // Gate: locked + not yet unlocked this session → show lock screen.
        if (LockState.isLocked(pkg) && !LockState.isUnlocked(pkg)) {
            launchLock(pkg)
        }
    }

    private fun launchLock(pkg: String) {
        val intent = Intent(this, LockActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            )
            putExtra(LockActivity.EXTRA_PACKAGE, pkg)
        }
        startActivity(intent)
    }

    override fun onInterrupt() { /* no-op */ }
}
