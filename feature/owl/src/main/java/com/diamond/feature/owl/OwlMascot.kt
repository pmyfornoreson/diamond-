package com.diamond.feature.owl

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

@HiltViewModel
class OwlViewModel @Inject constructor() : ViewModel() {
    var batteryLow by mutableStateOf(false)
    var night by mutableStateOf(false)
    var expanded by mutableStateOf(false)
    var newNotification by mutableStateOf(false)
}

@Composable
fun OwlMascot(vm: OwlViewModel = androidx.hilt.navigation.compose.hiltViewModel(), modifier: Modifier = Modifier) {
    val inf = rememberInfiniteTransition(label = "blink")
    val blink by inf.animateFloat(1f, 0.1f, infiniteRepeatable(tween(200), RepeatMode.Reverse), label = "b")
    val sleepy = vm.batteryLow
    Box(modifier.size(80.dp)) {
        Canvas(Modifier.size(80.dp)) {
            val w = size.width; val h = size.height
            // head
            drawCircle(Color(0xFF7C4DFF), radius = w * 0.4f, center = Offset(w/2, h*0.45f))
            // eyes
            val eyeOpen = if (vm.expanded) 1f else if (sleepy) 0.3f else blink
            drawCircle(Color.White, radius = w*0.12f*eyeOpen, center = Offset(w*0.35f, h*0.4f))
            drawCircle(Color.White, radius = w*0.12f*eyeOpen, center = Offset(w*0.65f, h*0.4f))
            drawCircle(Color.Black, radius = w*0.06f*eyeOpen, center = Offset(w*0.35f, h*0.4f))
            drawCircle(Color.Black, radius = w*0.06f*eyeOpen, center = Offset(w*0.65f, h*0.4f))
            // beak
            drawCircle(Color(0xFFFFB300), radius = w*0.06f, center = Offset(w/2, h*0.55f))
            // wings when expanded
            if (vm.expanded) {
                drawArc(Color(0xFF5E35B1), 180f, 180f, false, Offset(w*0.05f, h*0.3f), androidx.compose.ui.geometry.Size(w*0.3f, h*0.4f), style = Stroke(4f))
                drawArc(Color(0xFF5E35B1), 0f, 180f, false, Offset(w*0.65f, h*0.3f), androidx.compose.ui.geometry.Size(w*0.3f, h*0.4f), style = Stroke(4f))
            }
        }
    }
}
