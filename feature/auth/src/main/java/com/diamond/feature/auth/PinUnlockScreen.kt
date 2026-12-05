package com.diamond.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PinUnlockScreen(onUnlocked: () -> Unit = {}) {
    var pin by remember { mutableStateOf("") }
    val target = 4
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Enter PIN", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(target) { i ->
                Text(if (i < pin.length) "●" else "○", fontSize = 24.sp)
            }
        }
        Spacer(Modifier.height(24.dp))
        (1..9).chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { d ->
                    Button(onClick = {
                        if (pin.length < target) {
                            pin += d.toString()
                            if (pin.length == target) onUnlocked()
                        }
                    }) { Text(d.toString()) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { if (pin.isNotEmpty()) pin = pin.dropLast(1) }) { Text("⌫") }
            Button(onClick = { if (pin.length < target) { pin += "0"; if (pin.length == target) onUnlocked() } }) { Text("0") }
        }
    }
}