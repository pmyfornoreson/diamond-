package com.diamond.feature.lockscreen

import android.content.Context
import android.os.BatteryManager
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import androidx.lifecycle.ViewModel

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class LockScreenViewModel @Inject constructor(
    @ApplicationContext private val ctx: Context
) : ViewModel() {
    var time by mutableStateOf("")
    var date by mutableStateOf("")
    var battery by mutableStateOf(100)
    var charging by mutableStateOf(false)
    var steps by mutableStateOf(0)
    var nextAlarm by mutableStateOf("07:00")
    val quotes = listOf(
        "Small steps every day.",
        "Stay curious, stay kind.",
        "Owls see what others miss."
    )
    var quoteIndex by mutableStateOf(0)

    fun update(ctx: Context) {
        val now = Date()
        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        date = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(now)
        val bm = ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        battery = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        charging = bm.isCharging
        quoteIndex = (now.time / 86400000).toInt() % quotes.size
    }
}

@Composable
fun LockScreen(vm: LockScreenViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(Unit) {
        while (true) { vm.update(ctx); delay(1000) }
    }
    androidx.compose.runtime.DisposableEffect(ctx) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) { vm.steps = e.values[0].toInt() }
            override fun onAccuracyChanged(s: Sensor?, a: Int) {}
        }
        if (sensor != null) sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    val inf = rememberInfiniteTransition(label = "breath")
    val alpha by inf.animateFloat(0.6f, 1f, infiniteRepeatable(tween(2000), RepeatMode.Reverse), label = "a")
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0D0D1A), Color(0xFF1C1C2E)))),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(vm.time, fontSize = 72.sp, fontWeight = FontWeight.Thin, color = Color.White.copy(alpha = alpha), fontFamily = FontFamily.SansSerif)
            Text(vm.date, fontSize = 16.sp, color = Color.White.copy(alpha = 0.7f))
            Spacer(Modifier.height(24.dp))
            // widget row
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                WidgetChip("🔋", "${vm.battery}%${if (vm.charging) " ⚡" else ""}")
                WidgetChip("🌤", "24°")
                WidgetChip("📅", "2 events")
            }
            Spacer(Modifier.height(32.dp))
            Text("\"${vm.quotes[vm.quoteIndex]}\"", fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Light)
            Spacer(Modifier.height(16.dp))
            Text("Next alarm ${vm.nextAlarm}", fontSize = 12.sp, color = Color(0xFFFFB300))
            Text("Steps ${vm.steps}", fontSize = 12.sp, color = Color(0xFF66BB6A))
            Spacer(Modifier.height(40.dp))
            Text("Swipe up to unlock", fontSize = 12.sp, color = Color.White.copy(alpha = 0.5f))
        }
        // corner buttons
        Box(Modifier.align(Alignment.BottomStart).padding(24.dp).size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Text("🔦", fontSize = 20.sp)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(24.dp).size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
            Text("📷", fontSize = 20.sp)
        }
        // charging ring around clock (subtle) when charging
        if (vm.charging) {
            Box(Modifier.align(Alignment.TopCenter).padding(top = 120.dp).size(8.dp).clip(CircleShape).background(Color(0xFF66BB6A)))
        }
    }
}

@Composable
private fun WidgetChip(icon: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 18.sp)
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
    }
}