package com.personal.applock.ui.lock

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.fragment.app.FragmentActivity
import com.personal.applock.MainActivity
import com.personal.applock.data.LockState
import com.personal.applock.data.PinManager
import com.personal.applock.ui.theme.AppLockTheme
import com.personal.applock.util.Biometric

class LockActivity : FragmentActivity() {

    private lateinit var pinManager: PinManager
    private var lockedPackage: String = ""
    private var lockingSelf: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pinManager = PinManager(this)
        lockedPackage = intent.getStringExtra(EXTRA_PACKAGE) ?: ""
        lockingSelf = lockedPackage == packageName

        // Tell the service our lock screen is now on top — stops it acting on
        // our own packageName events while lock UI is visible.
        LockState.lockScreenShowing = true

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
        }
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { goHome() }
        })

        setContent {
            AppLockTheme {
                LockScreen(
                    pkg = lockedPackage,
                    fingerprintEnabled = LockState.fingerprintEnabled,
                    onVerify = { pin -> pinManager.verifyPin(pin) },
                    onUnlocked = { unlockAndFinish() },
                    onRequestFingerprint = { promptFingerprint() }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        LockState.lockScreenShowing = false
    }

    private fun promptFingerprint() {
        if (!LockState.fingerprintEnabled) return
        if (!Biometric.isAvailable(this)) return
        Biometric.prompt(
            activity = this,
            title = "Unlock",
            subtitle = appLabel(this, lockedPackage),
            onSuccess = { unlockAndFinish() },
            onFail = { }
        )
    }

    private fun unlockAndFinish() {
        LockState.markUnlocked(lockedPackage)
        LockState.lockScreenShowing = false
        if (lockingSelf) {
            // AppLock itself was locked — open its main screen after unlock.
            startActivity(Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            })
        }
        finish()
        overridePendingTransition(0, 0)
    }

    private fun goHome() {
        LockState.lockScreenShowing = false
        startActivity(Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        })
        finish()
        overridePendingTransition(0, 0)
    }

    override fun onResume() {
        super.onResume()
        if (LockState.isUnlocked(lockedPackage)) {
            LockState.lockScreenShowing = false
            if (lockingSelf) {
                startActivity(Intent(this, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                })
            }
            finish()
            overridePendingTransition(0, 0)
        }
    }

    companion object {
        const val EXTRA_PACKAGE = "extra_package"

        fun appLabel(context: Context, pkg: String): String = try {
            context.packageManager
                .getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0))
                .toString()
        } catch (e: PackageManager.NameNotFoundException) { pkg }
    }
}

@Composable
private fun LockScreen(
    pkg: String,
    fingerprintEnabled: Boolean,
    onVerify: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onRequestFingerprint: () -> Unit
) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme

    val label = remember(pkg) { LockActivity.appLabel(context, pkg) }
    val iconBitmap = remember(pkg) {
        runCatching {
            context.packageManager.getApplicationIcon(pkg).toBitmap(144, 144).asImageBitmap()
        }.getOrNull()
    }

    LaunchedEffect(Unit) { if (fingerprintEnabled) onRequestFingerprint() }

    fun submit() {
        if (onVerify(entered)) onUnlocked()
        else { error = true; entered = "" }
    }

    Surface(color = colors.surface, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            iconBitmap?.let {
                Image(bitmap = it, contentDescription = null, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(16.dp))
            }
            Text(label, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            Spacer(Modifier.height(8.dp))
            Text(
                if (error) "Wrong PIN — try again" else "Enter PIN to unlock",
                color = if (error) colors.error else colors.onSurfaceVariant,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
            PinDots(length = entered.length, color = colors.primary)
            Spacer(Modifier.height(40.dp))
            PinKeypad(
                onDigit = { c ->
                    error = false
                    if (entered.length < 6) {
                        entered += c
                        if (entered.length == 6) submit()
                    }
                },
                onBackspace = { if (entered.isNotEmpty()) entered = entered.dropLast(1) },
                showFingerprint = fingerprintEnabled,
                onFingerprint = onRequestFingerprint,
                tint = colors.onSurface
            )
            Spacer(Modifier.height(20.dp))
            TextButton(onClick = ::submit, enabled = entered.length >= 4) {
                Text("Unlock")
            }
        }
    }
}
