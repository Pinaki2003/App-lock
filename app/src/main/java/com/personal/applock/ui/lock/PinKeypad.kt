package com.personal.applock.ui.lock

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PinDots(length: Int, max: Int = 6, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        repeat(max) { i ->
            Surface(
                shape = CircleShape,
                color = if (i < length) color else color.copy(alpha = 0.25f),
                modifier = Modifier.size(16.dp)
            ) {}
        }
    }
}

@Composable
fun PinKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    showFingerprint: Boolean,
    onFingerprint: () -> Unit,
    tint: Color
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { d -> KeyButton(d, tint) { onDigit(d[0]) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            if (showFingerprint) {
                FingerprintKey(tint, onFingerprint)
            } else {
                Spacer(Modifier.size(72.dp))
            }
            KeyButton("0", tint) { onDigit('0') }
            BackspaceKey(tint, onBackspace)
        }
    }
}

@Composable
private fun KeyButton(label: String, tint: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = tint.copy(alpha = 0.10f),
        modifier = Modifier.size(72.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, fontSize = 28.sp, fontWeight = FontWeight.Medium, color = tint)
        }
    }
}

@Composable
private fun BackspaceKey(tint: Color, onClick: () -> Unit) {
    Box(Modifier.size(72.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick, modifier = Modifier.size(72.dp)) {
            Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Delete", tint = tint)
        }
    }
}

@Composable
private fun FingerprintKey(tint: Color, onClick: () -> Unit) {
    Box(Modifier.size(72.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick, modifier = Modifier.size(72.dp)) {
            Icon(Icons.Filled.Fingerprint, contentDescription = "Fingerprint", tint = tint)
        }
    }
}
