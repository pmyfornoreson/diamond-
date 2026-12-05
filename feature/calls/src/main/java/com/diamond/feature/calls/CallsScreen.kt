package com.diamond.feature.calls

import android.content.Context
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class CallsViewModel @Inject constructor(
    @ApplicationContext private val ctx: Context
) : ViewModel() {
    var caller by mutableStateOf("No call")
    var status by mutableStateOf("Idle")
    var muted by mutableStateOf(false)
    var speaker by mutableStateOf(false)
    var recording by mutableStateOf(false)

    private val tm = ctx.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
    private val listener = object : PhoneStateListener() {
        override fun onCallStateChanged(state: Int, incomingNumber: String?) {
            when (state) {
                TelephonyManager.CALL_STATE_RINGING -> { status = "Incoming"; caller = incomingNumber ?: "Unknown" }
                TelephonyManager.CALL_STATE_OFFHOOK -> { status = "Active" }
                TelephonyManager.CALL_STATE_IDLE -> { status = "Idle"; caller = "No call" }
            }
        }
    }

    fun start() { try { tm.listen(listener, PhoneStateListener.LISTEN_CALL_STATE) } catch (_: SecurityException) {} }
    fun stop() { tm.listen(listener, PhoneStateListener.LISTEN_NONE) }
}

@Composable
fun CallsScreen(vm: CallsViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    LaunchedEffect(Unit) { vm.start() }
    Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Call", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(16.dp))
        Box(Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF7C4DFF)), contentAlignment = Alignment.Center) {
            Text(vm.caller.take(1).uppercase().ifBlank { "?" }, fontSize = 32.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        Text(vm.caller, fontSize = 18.sp, color = Color.White)
        Text(vm.status, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ActionBtn(if (vm.muted) "🔇" else "🎤") { vm.muted = !vm.muted }
            ActionBtn(if (vm.speaker) "🔊" else "📞") { vm.speaker = !vm.speaker }
            ActionBtn(if (vm.recording) "⏹" else "⏺") { vm.recording = !vm.recording }
        }
    }
}

@Composable
private fun ActionBtn(icon: String, onClick: () -> Unit) {
    Box(Modifier.size(56.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(icon, fontSize = 20.sp)
    }
}
