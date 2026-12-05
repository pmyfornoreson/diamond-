package com.diamond.island

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun HomeScreen(nav: NavController) {
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Diamond Dynamic Island", modifier = Modifier.padding(16.dp))
        Text("Pill is running as overlay. Test states below.", modifier = Modifier.padding(8.dp))
        Button(onClick = { /* demo */ }) { Text("Open Settings") }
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