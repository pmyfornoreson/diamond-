package com.diamond.feature.controlpanel

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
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
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

import android.content.Context
import android.media.AudioManager
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext

@HiltViewModel
class ControlPanelViewModel @Inject constructor(
    @ApplicationContext private val ctx: Context
) : ViewModel() {
    var brightness by mutableStateOf(0.7f)
    var volume by mutableStateOf(0.5f)
    private val audioManager = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    init {
        brightness = try { Settings.System.getInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f } catch (_: Exception) { 0.7f }
        volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    }
    fun updateBrightness(v: Float) {
        brightness = v
        try { Settings.System.putInt(ctx.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (v * 255).toInt()) } catch (_: Exception) {}
    }
    fun updateVolume(v: Float) {
        volume = v
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (v * audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)).toInt(), 0)
    }
    var wifi by mutableStateOf(true)
    var bluetooth by mutableStateOf(true)
    var flashlight by mutableStateOf(false)
    var flashlightLevel by mutableStateOf(1)
    var dnd by mutableStateOf(false)
    var screenRecord by mutableStateOf(false)
    var rotationLock by mutableStateOf(false)
    var batterySaver by mutableStateOf(false)
    val tiles = listOf("Calculator", "Timer", "Camera", "QR", "Alarm", "Note")

    fun toggle(tile: String) { /* placeholder */ }
}

@Composable
fun ControlPanel(vm: ControlPanelViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Control Center", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // vertical brightness
            VerticalSlider("☀", vm.brightness) { vm.updateBrightness(it) }
            VerticalSlider("🔊", vm.volume) { vm.updateVolume(it) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tile("Wi-Fi", vm.wifi) { vm.wifi = !vm.wifi }
                    Tile("Bluetooth", vm.bluetooth) { vm.bluetooth = !vm.bluetooth }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tile("Flashlight", vm.flashlight) { vm.flashlight = !vm.flashlight }
                    Tile("DND", vm.dnd) { vm.dnd = !vm.dnd }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tile("Record", vm.screenRecord) { vm.screenRecord = !vm.screenRecord }
                    Tile("Rotation", vm.rotationLock) { vm.rotationLock = !vm.rotationLock }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Tile("Battery Saver", vm.batterySaver) { vm.batterySaver = !vm.batterySaver }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Shortcuts", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            vm.tiles.forEach { t ->
                Box(Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.1f)).clickable { }, contentAlignment = Alignment.Center) {
                    Text(t.take(3), fontSize = 11.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Music", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        Box(Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
            Text("🎵 Now Playing", color = Color.White)
        }
    }
}

@Composable
private fun VerticalSlider(icon: String, value: Float, onChange: (Float) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 18.sp)
        Box(Modifier.width(40.dp).height(160.dp).clip(RoundedCornerShape(20.dp)).background(Color.White.copy(alpha = 0.1f)), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.fillMaxWidth().height((160 * value).dp).background(Color(0xFF7C4DFF)))
        }
        Spacer(Modifier.height(4.dp))
        Text("${(value * 100).toInt()}%", fontSize = 10.sp, color = Color.White)
    }
}

@Composable
private fun Tile(label: String, on: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
            .background(if (on) Color(0xFF7C4DFF).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(if (on) "●" else "○", fontSize = 14.sp, color = if (on) Color(0xFF7C4DFF) else Color.White)
            Text(label, fontSize = 9.sp, color = Color.White)
        }
    }
}