package com.diamond.island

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun HomeScreen(nav: NavController) {
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Diamond", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        Text("Dynamic Island — Home", fontSize = 14.sp, color = Color.Gray, modifier = Modifier.padding(bottom = 24.dp))
        Text("The pill overlay is running. It shows the current time and notifications at the top of your screen.", modifier = Modifier.padding(bottom = 16.dp))
        Button(onClick = { nav.navigate("settings") }) { Text("Open Settings") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { nav.navigate("onboarding") }) { Text("Setup permissions") }
        Spacer(Modifier.height(16.dp))
        Text("Quick Actions", fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { nav.navigate("control") }) { Text("Control") }
            Button(onClick = { nav.navigate("media") }) { Text("Media") }
            Button(onClick = { nav.navigate("lock") }) { Text("Lock") }
        }
    }
}

@Composable
fun SettingsScreen() {
    Text("Settings — permissions, themes, profiles", modifier = Modifier.padding(16.dp))
}

@Composable
fun UnlockScreen() {
    Text("PIN Unlock", modifier = Modifier.padding(16.dp))
}