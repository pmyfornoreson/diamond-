package com.diamond.feature.automation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class AutomationViewModel @Inject constructor() : ViewModel() {
    var rules = mutableStateOf(listOf("Low battery → battery saver", "Night → DND", "Headphones → media pill"))
    var enabled by mutableStateOf(true)
}

@Composable
fun AutomationScreen(vm: AutomationViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Automation", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text("Rules", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        vm.rules.value.forEach { r ->
            Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.06f)).padding(12.dp)) {
                Text(r, color = Color.White, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Enabled: ${if (vm.enabled) "ON" else "OFF"}", color = Color.White, fontSize = 12.sp)
    }
}