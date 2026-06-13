package com.personal.applock.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.applock.data.AutoLockMode
import com.personal.applock.data.PinManager
import com.personal.applock.ui.lock.PinDots
import com.personal.applock.ui.lock.PinKeypad
import com.personal.applock.util.Biometric

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit, vm: SettingsViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current
    val activity = context as FragmentActivity
    var showChangePin by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {

            ListItem(
                headlineContent = { Text("Change PIN") },
                supportingContent = { Text("Set a new unlock PIN") },
                modifier = Modifier.clickable { showChangePin = true }
            )
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Fingerprint unlock") },
                supportingContent = { Text("Use biometrics to unlock apps") },
                trailingContent = {
                    Switch(
                        checked = state.fingerprintEnabled,
                        onCheckedChange = { want ->
                            if (want && !Biometric.isAvailable(activity)) {
                                // no hardware/enrollment; keep off
                                vm.setFingerprint(false)
                            } else vm.setFingerprint(want)
                        }
                    )
                }
            )
            HorizontalDivider()

            Text(
                "Auto lock",
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
            )
            AutoLockMode.entries.forEach { mode ->
                Row(
                    Modifier.fillMaxWidth()
                        .selectable(
                            selected = state.autoLockMode == mode,
                            onClick = { vm.setAutoLock(mode) }
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = state.autoLockMode == mode,
                        onClick = { vm.setAutoLock(mode) }
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        when (mode) {
                            AutoLockMode.IMMEDIATELY -> "Immediately"
                            AutoLockMode.AFTER_SCREEN_OFF -> "After screen off"
                        }
                    )
                }
            }
            HorizontalDivider()

            ListItem(
                headlineContent = { Text("Lock new apps automatically") },
                supportingContent = { Text("Newly installed apps start locked") },
                trailingContent = {
                    Switch(
                        checked = state.lockNewApps,
                        onCheckedChange = { vm.setLockNewApps(it) }
                    )
                }
            )
        }
    }

    if (showChangePin) {
        ChangePinDialog(
            onDismiss = { showChangePin = false },
            onSave = { newPin ->
                PinManager(context).setPin(newPin)
                showChangePin = false
            }
        )
    }
}

@Composable
private fun ChangePinDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var entry by remember { mutableStateOf("") }
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { if (entry.length >= 4) onSave(entry) }, enabled = entry.length >= 4) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("New PIN") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Enter 4 to 6 digits", fontSize = 13.sp, color = colors.onSurfaceVariant)
                Spacer(Modifier.height(16.dp))
                PinDots(length = entry.length, color = colors.primary)
                Spacer(Modifier.height(24.dp))
                PinKeypad(
                    onDigit = { if (entry.length < 6) entry += it },
                    onBackspace = { if (entry.isNotEmpty()) entry = entry.dropLast(1) },
                    showFingerprint = false,
                    onFingerprint = {},
                    tint = colors.onSurface
                )
            }
        }
    )
}
