package com.diamond.island

import android.app.Activity
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

@Composable
fun OnboardingScreen() {
    val ctx = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    // force recompose on return from settings
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Setup Diamond", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Grant these permissions so the pill works reliably.", color = Color.Gray, modifier = Modifier.padding(bottom = 16.dp))
        PermRow("Overlay permission", Settings.canDrawOverlays(ctx)) {
            ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")))
        }
        PermRow("Notification access", isNotifListenerEnabled(ctx)) {
            ctx.startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
        }
        val pm = ctx.getSystemService(PowerManager::class.java)
        PermRow("Battery optimization exemption", pm.isIgnoringBatteryOptimizations(ctx.packageName)) {
            try { ctx.startActivity(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${ctx.packageName}"))) }
            catch (e: Exception) { ctx.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PermRow("Usage stats (optional)", isUsageGranted(ctx)) {
                ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
            PermRow("Post notifications", granted) {
                if (ctx is Activity) ActivityCompat.requestPermissions(ctx, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { refresh++ }) { Text("Refresh status") }
    }
}

@Composable
private fun PermRow(label: String, granted: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f))
        Text(if (granted) "Granted" else "Missing", color = if (granted) Color(0xFF66BB6A) else Color(0xFFEF5350), modifier = Modifier.padding(end = 8.dp))
        Button(onClick = onClick, enabled = !granted) { Text(if (granted) "OK" else "Grant") }
    }
}

private fun isNotifListenerEnabled(ctx: Context): Boolean {
    val flat = Settings.Secure.getString(ctx.contentResolver, "enabled_notification_listeners") ?: return false
    return flat.split(":").any { it.startsWith(ctx.packageName) }
}

private fun isUsageGranted(ctx: Context): Boolean {
    val appOps = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), ctx.packageName)
    return mode == AppOpsManager.MODE_ALLOWED
}