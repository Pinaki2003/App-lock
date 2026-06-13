package com.personal.applock.data

enum class AutoLockMode {
    IMMEDIATELY,   // re-lock every time app comes to foreground
    AFTER_SCREEN_OFF  // stay unlocked until screen turns off
}
