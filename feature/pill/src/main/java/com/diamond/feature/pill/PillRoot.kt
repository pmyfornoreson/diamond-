package com.diamond.feature.pill

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diamond.core.ui.PillState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun PillRoot(state: StateFlow<PillState>, onStateChange: (PillState) -> Unit) {
    val s by state.collectAsState()
    AnimatedContent(
        targetState = s,
        transitionSpec = {
            (scaleIn(spring(stiffness = Spring.StiffnessMedium)) + fadeIn()) togetherWith
                (scaleOut(spring(stiffness = Spring.StiffnessMedium)) + fadeOut())
        },
        label = "pill"
    ) { st ->
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF1C1C1E))
                .clickable { onStateChange(PillState.Expanded) }
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            when (st) {
                is PillState.Clock -> Text(st.time, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                is PillState.AppSwitch -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📱", fontSize = 14.sp)
                    Text(st.appName, color = Color.White, fontSize = 13.sp, maxLines = 1)
                }
                is PillState.Idle -> Text("•", color = Color.White, fontSize = 14.sp)
                is PillState.Charging -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(if (st.fast) "⚡" else "🔋", fontSize = 14.sp)
                    Text("${st.percent}%", color = chargeColor(st.percent), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (st.percent >= 100) Text("Full 🔋", color = Color(0xFF66BB6A), fontSize = 12.sp)
                }
                is PillState.Music -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🎵", fontSize = 14.sp)
                    Text(st.title, color = Color.White, fontSize = 13.sp, maxLines = 1)
                    Text(if (st.playing) "⏸" else "▶", color = Color.White, fontSize = 14.sp)
                }
                is PillState.Call -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📞", fontSize = 14.sp)
                    Text(st.name, color = Color.White, fontSize = 13.sp)
                    Text(formatTime(st.durationSec), color = Color(0xFFEF5350), fontSize = 12.sp)
                    Text(if (st.muted) "🔇" else "🔊", fontSize = 14.sp)
                }
                is PillState.Timer -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("⏱", fontSize = 14.sp)
                    Text(formatTime(st.remainingSec), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                is PillState.Notification -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("🔔", fontSize = 14.sp)
                    Text(st.app, color = Color(0xFF7C4DFF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(st.title, color = Color.White, fontSize = 13.sp, maxLines = 1)
                    if (st.count > 1) Text("+${st.count - 1}", color = Color.Gray, fontSize = 11.sp)
                }
                is PillState.Navigation -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("➡", fontSize = 14.sp)
                    Text(st.instruction, color = Color.White, fontSize = 13.sp)
                    Text(st.distance, color = Color(0xFFFFB300), fontSize = 12.sp)
                }
                is PillState.Recording -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(Color.Red))
                    Text("REC ${formatTime(st.durationSec)}", color = Color.White, fontSize = 12.sp)
                }
                is PillState.Hotspot -> Row { Text("📡 Hotspot ${st.devices}", color = Color.White, fontSize = 12.sp) }
                is PillState.Flashlight -> Row { Text(if (st.on) "🔦 ON" else "🔦 OFF", color = Color.White, fontSize = 12.sp) }
                is PillState.Vpn -> Row { Text(if (st.connected) "🛡 VPN" else "VPN off", color = Color.White, fontSize = 12.sp) }
                is PillState.Delivery -> Row { Text("📦 ${st.status} · ${st.eta}", color = Color.White, fontSize = 12.sp) }
                is PillState.Score -> Row { Text("🏆 ${st.match} ${st.score}", color = Color.White, fontSize = 12.sp) }
                PillState.Expanded -> Text("Diamond ✨", color = Color.White, fontSize = 13.sp)
            }
        }
    }
}

private fun chargeColor(p: Int): Color = when {
    p < 20 -> Color(0xFFEF5350)
    p < 50 -> Color(0xFFFFB300)
    else -> Color(0xFF66BB6A)
}

private fun formatTime(sec: Int): String {
    val m = sec / 60; val s = sec % 60
    return "%d:%02d".format(m, s)
}