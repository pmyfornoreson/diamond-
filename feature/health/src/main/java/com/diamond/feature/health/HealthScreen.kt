package com.diamond.feature.health

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class HealthViewModel @Inject constructor() : ViewModel() {
    var water by mutableStateOf(0)
    var waterGoal by mutableStateOf(8)
    var steps by mutableStateOf(0)
    var reminder by mutableStateOf(true)
}

@Composable
fun HealthScreen(vm: HealthViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Health", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("💧 Water ${vm.water}/${vm.waterGoal}", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF2196F3)).clickable { vm.water++ }, contentAlignment = Alignment.Center) { Text("+", color = Color.White) }
        }
        Spacer(Modifier.height(8.dp))
        Text("Steps: ${vm.steps}", color = Color.White, fontSize = 14.sp)
        Text("Reminders: ${if (vm.reminder) "ON" else "OFF"}", color = Color.White, fontSize = 12.sp)
    }
}
