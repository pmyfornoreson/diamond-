package com.diamond.island

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.diamond.feature.pill.PillOverlayService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {
            context.startForegroundService(Intent(context, PillOverlayService::class.java))
        }
    }
}