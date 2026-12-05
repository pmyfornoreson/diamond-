package com.diamond.feature.productivity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class ProductivityViewModel @Inject constructor() : ViewModel() {
    var pomodoroMin by mutableStateOf(25)
    var clipboard by mutableStateOf("")
    var tasks by mutableStateOf(listOf("Reply emails", "Review PR"))
}

@Composable
fun ProductivityScreen(vm: ProductivityViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Productivity", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Text("Pomodoro: ${vm.pomodoroMin} min", color = Color.White, fontSize = 14.sp)
        Text("Clipboard: ${vm.clipboard}", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Text("Tasks", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        vm.tasks.forEach { t ->
            Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.06f)).padding(12.dp)) {
                Text(t, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}