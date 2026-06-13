package com.personal.applock.data

import java.util.concurrent.ConcurrentHashMap

/**
 * Process-global in-memory state for FAST locking decisions.
 * AccessibilityService runs on every window change; reading DataStore each time
 * would be too slow, so the locked set + unlocked-session set live here.
 */
object LockState {

    @Volatile var lockedApps: Set<String> = emptySet()
    @Volatile var fingerprintEnabled: Boolean = true
    @Volatile var autoLockMode: AutoLockMode = AutoLockMode.IMMEDIATELY

    /**
     * True while LockActivity is on screen.
     * Prevents the service from seeing our own packageName come to foreground
     * (because LockActivity is showing) and thinking it needs to re-lock us.
     */
    @Volatile var lockScreenShowing: Boolean = false

    // packages currently unlocked for this session
    private val unlocked = ConcurrentHashMap.newKeySet<String>()

    fun isLocked(pkg: String): Boolean = lockedApps.contains(pkg)
    fun isUnlocked(pkg: String): Boolean = unlocked.contains(pkg)
    fun markUnlocked(pkg: String) { unlocked.add(pkg) }
    fun clearUnlocked() { unlocked.clear() }
    fun clearUnlocked(pkg: String) { unlocked.remove(pkg) }
}
