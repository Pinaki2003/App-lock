package com.personal.applock.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.personal.applock.data.PinManager
import com.personal.applock.ui.lock.PinDots
import com.personal.applock.ui.lock.PinKeypad
import com.personal.applock.util.Permissions

private enum class Step { PIN, CONFIRM, PERMISSIONS }

@Composable
fun SetupScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val activity = context as FragmentActivity
    val pinManager = remember { PinManager(context) }

    var step by remember { mutableStateOf(if (pinManager.isPinSet()) Step.PERMISSIONS else Step.PIN) }
    var first by remember { mutableStateOf("") }
    var entry by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme

    when (step) {
        Step.PIN, Step.CONFIRM -> {
            val confirming = step == Step.CONFIRM
            Surface(Modifier.fillMaxSize(), color = colors.surface) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (confirming) "Confirm PIN" else "Create a PIN",
                        fontSize = 24.sp, fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        error ?: "Use 4 to 6 digits",
                        color = if (error != null) colors.error else colors.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                    Spacer(Modifier.height(28.dp))
                    PinDots(length = entry.length, color = colors.primary)
                    Spacer(Modifier.height(40.dp))
                    PinKeypad(
                        onDigit = {
                            error = null
                            if (entry.length < 6) entry += it
                        },
                        onBackspace = { if (entry.isNotEmpty()) entry = entry.dropLast(1) },
                        showFingerprint = false,
                        onFingerprint = {},
                        tint = colors.onSurface
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if (entry.length < 4) { error = "PIN too short"; return@Button }
                            if (!confirming) {
                                first = entry; entry = ""; step = Step.CONFIRM
                            } else {
                                if (entry == first) {
                                    pinManager.setPin(entry)
                                    entry = ""; step = Step.PERMISSIONS
                                } else {
                                    error = "PINs do not match"; entry = ""; step = Step.PIN
                                }
                            }
                        },
                        enabled = entry.length >= 4
                    ) { Text(if (confirming) "Confirm" else "Next") }
                }
            }
        }
        Step.PERMISSIONS -> PermissionsStep(activity, onDone)
    }
}

@Composable
private fun PermissionsStep(activity: FragmentActivity, onDone: () -> Unit) {
    // Re-read permission state every time the screen resumes (user returns from Settings).
    var refresh by remember { mutableStateOf(0) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val acc = remember(refresh) { Permissions.isAccessibilityEnabled(activity) }
    val overlay = remember(refresh) { Permissions.canDrawOverlays(activity) }
    val battery = remember(refresh) { Permissions.isBatteryOptimizationIgnored(activity) }
    val allGranted = acc && overlay

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
        Column(
            Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Permissions", fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                "AppLock needs these to detect and cover locked apps. Everything stays on your phone.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))

            PermRow("Accessibility Service", "Detect which app is open", acc) {
                Permissions.openAccessibilitySettings(activity)
            }
            PermRow("Display over other apps", "Show the lock screen on top", overlay) {
                Permissions.openOverlaySettings(activity)
            }
            PermRow("Ignore battery optimization", "Keep AppLock alive in background", battery) {
                Permissions.requestIgnoreBattery(activity)
            }

            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onDone,
                enabled = allGranted,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (allGranted) "Done" else "Grant required permissions") }
            if (!allGranted) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Accessibility and overlay are required. Battery is recommended.",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PermRow(title: String, subtitle: String, granted: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (granted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (granted) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                Text(subtitle, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (!granted) TextButton(onClick = onClick) { Text("Grant") }
        }
    }
}
