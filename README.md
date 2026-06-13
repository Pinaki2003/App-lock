# AppLock — personal Android app locker

Small offline app. One job: lock the apps you pick behind a PIN / fingerprint.
Kotlin · Jetpack Compose · MVVM · Material 3 (light + dark + dynamic color).

No internet permission. No login. No cloud. No ads. No analytics.

## Build

1. Open the `AppLock/` folder in **Android Studio** (Koala / 2024.1+).
2. Let Gradle sync (it downloads dependencies — needs internet **at build time only**).
3. Run on a device or emulator (minSdk 26 / Android 8.0+, targetSdk 34).

> The shipped project has no `gradlew` binary jar (cannot embed binaries here).
> Android Studio regenerates the wrapper automatically on first sync. If you
> build from CLI, run `gradle wrapper` once first.

## First launch

The setup flow walks you through:
1. Create a 4–6 digit PIN (stored only as a salted PBKDF2 hash in
   EncryptedSharedPreferences — the PIN itself is never saved).
2. Grant **Accessibility Service** (detects the foreground app).
3. Grant **Display over other apps** (shows the lock screen on top).
4. (Recommended) **Ignore battery optimization** so the keep-alive service
   survives aggressive OEM killers.

Fingerprint turns on by default if your device has enrolled biometrics.

## How it works

- `AppLockAccessibilityService` watches `WINDOW_STATE_CHANGED`. When a locked,
  not-yet-unlocked package comes forward it instantly launches `LockActivity`.
- Decisions read an in-memory `LockState` (no disk I/O on the hot path) → fast.
- `LockActivity` is `singleInstance`, `excludeFromRecents`, `noHistory`,
  `FLAG_SECURE`, and eats the Back button (sends you Home instead). It cannot be
  dismissed without a correct PIN or fingerprint.
- `LockForegroundService` is a minimal `specialUse` foreground service that does
  **no polling** — it only keeps the process resident → low battery.
- `BootReceiver` reloads state and restarts the service after reboot.
- `PackageAddedReceiver` auto-locks new installs when that setting is on.

## Settings

- Change PIN
- Fingerprint on/off
- Auto-lock: Immediately · After screen off
- Lock newly installed apps automatically

## Honest limitations / things to test on-device

- Could not be compiled in the authoring environment (no Android SDK there).
  Sync once in Android Studio; fix any minor version nudges Studio suggests.
- Accessibility-based lockers are inherently best-effort: a determined user with
  ADB or in safe mode can disable the service. This is a personal convenience
  lock, not a hardened security boundary.
- OEM skins (MIUI, ColorOS, etc.) may need extra "autostart" allowances beyond
  battery-optimization for the service to survive reboots reliably.
- Lock timing depends on how fast the Accessibility event fires; on most devices
  the cover appears within a frame or two of the app opening.
