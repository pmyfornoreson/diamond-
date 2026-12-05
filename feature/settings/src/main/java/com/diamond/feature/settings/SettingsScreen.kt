package com.diamond.feature.settings

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import androidx.lifecycle.ViewModel

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {
    var profile by mutableStateOf("Default")
    val profiles = listOf("Default", "Work", "Sleep", "Study")
    var darkMode by mutableStateOf(false)
    var amoled by mutableStateOf(false)
    var pinLength by mutableStateOf(4)
    var language by mutableStateOf("en")
    val languages = listOf("en", "ta", "hi")
}

@Composable
fun SettingsScreen(vm: SettingsViewModel = androidx.hilt.navigation.compose.hiltViewModel()) {
    val ctx = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Settings", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(12.dp))
        Section("Permissions") {
            val overlayGranted = android.provider.Settings.canDrawOverlays(ctx)
            val listenerEnabled = isNotificationListenerEnabled(ctx)
            StatusRow("Overlay permission", overlayGranted) { ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))) }
            StatusRow("Notification access", listenerEnabled) { ctx.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")) }
            SettingRow("Usage stats") { ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
            val batteryIgnored = (ctx.getSystemService(android.os.PowerManager::class.java)).isIgnoringBatteryOptimizations(ctx.packageName)
            StatusRow("Battery optimization", batteryIgnored) {
                try {
                    ctx.startActivity(Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}")))
                } catch (e: Exception) {
                    ctx.startActivity(Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                }
            }
        }
        Section("Profile") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                vm.profiles.forEach { p ->
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(if (vm.profile == p) Color(0xFF7C4DFF) else Color.White.copy(alpha = 0.1f)).clickable { vm.profile = p }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text(p, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
        Section("Appearance") {
            ToggleRow("Dark mode", vm.darkMode) { vm.darkMode = it }
            ToggleRow("AMOLED black", vm.amoled) { vm.amoled = it }
            SettingRow("Language: ${vm.language}") { vm.language = vm.languages[(vm.languages.indexOf(vm.language) + 1) % vm.languages.size] }
            SettingRow("PIN length: ${vm.pinLength}") { vm.pinLength = if (vm.pinLength == 4) 6 else 4 }
        }
        Section("Backup") {
            SettingRow("Export settings") { /* placeholder */ }
            SettingRow("Import settings") { /* placeholder */ }
        }
        Section("Onboarding") {
            SettingRow("Test my pill") {
                val nm = ctx.getSystemService(android.app.NotificationManager::class.java)
                val n = androidx.core.app.NotificationCompat.Builder(ctx, "diamond_test")
                    .setContentTitle("Diamond test")
                    .setContentText("If the pill shows this, notifications are wired.")
                    .setSmallIcon(android.R.drawable.stat_notify_chat)
                    .setAutoCancel(true)
                    .build()
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    nm.createNotificationChannel(android.app.NotificationChannel("diamond_test", "Diamond test", android.app.NotificationManager.IMPORTANCE_DEFAULT))
                }
                nm.notify(42, n)
            }
        }
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF7C4DFF))
        Spacer(Modifier.height(6.dp))
        content()
    }
}

@Composable
private fun StatusRow(label: String, enabled: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.06f)).clickable { onClick() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(if (enabled) "ON" else "OFF", color = if (enabled) Color(0xFF66BB6A) else Color(0xFFEF5350), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
    Spacer(Modifier.height(4.dp))
}

private fun isNotificationListenerEnabled(ctx: android.content.Context): Boolean {
    val flat = android.provider.Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: return false
    return flat.split(":").any { it.startsWith(ctx.packageName) }
}

@Composable
private fun SettingRow(label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.06f)).clickable { onClick() }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 13.sp)
    }
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color.White.copy(alpha = 0.06f)).clickable { onChange(!value) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(if (value) "ON" else "OFF", color = if (value) Color(0xFF66BB6A) else Color.Gray, fontSize = 12.sp)
    }
    Spacer(Modifier.height(4.dp))
}