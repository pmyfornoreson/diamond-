package com.diamond.feature.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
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
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

data class DiamondThemeOption(val name: String, val primary: Color, val bg: Color)

val themeOptions = listOf(
    DiamondThemeOption("Default", Color(0xFF7C4DFF), Color(0xFF1C1C1E)),
    DiamondThemeOption("AMOLED", Color(0xFFBB86FC), Color(0xFF000000)),
    DiamondThemeOption("Neon", Color(0xFF00E5FF), Color(0xFF0A0A0F)),
    DiamondThemeOption("Glass", Color(0xFFFFFFFF), Color(0x33FFFFFF)),
    DiamondThemeOption("Gold", Color(0xFFFFD700), Color(0xFF1A1400)),
    DiamondThemeOption("Rose", Color(0xFFFF4081), Color(0xFF1A0A14))
)

val pillShapes = listOf("Round", "Notch", "Squircle")

@HiltViewModel
class ThemesViewModel @Inject constructor() : ViewModel() {
    var selectedTheme by mutableStateOf(0)
    var selectedShape by mutableStateOf(0)
    var glowEnabled by mutableStateOf(true)
    var shadowStrength by mutableStateOf(0.5f)
}

@Composable
fun ThemePicker(vm: ThemesViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Themes", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            themeOptions.forEachIndexed { i, t ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape).background(t.bg)
                            .border(if (vm.selectedTheme == i) 2.dp else 0.dp, Color.White, CircleShape)
                            .clickable { vm.selectedTheme = i },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(t.primary))
                    }
                    Text(t.name, fontSize = 10.sp, color = Color.White)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Pill shape", fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pillShapes.forEachIndexed { i, s ->
                Box(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(if (vm.selectedShape == i) Color(0xFF7C4DFF) else Color.White.copy(alpha = 0.1f)).clickable { vm.selectedShape = i }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(s, color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Siri-glow border: ${if (vm.glowEnabled) "ON" else "OFF"}", color = Color.White, fontSize = 12.sp)
        Text("Shadow strength: ${(vm.shadowStrength * 100).toInt()}%", color = Color.White, fontSize = 12.sp)
    }
}