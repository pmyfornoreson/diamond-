package com.diamond.island

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import com.diamond.core.ui.PillState
import com.diamond.core.ui.PillStateHolder

class DiamondAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val packageName = event.packageName?.toString()
                if (packageName.isNullOrBlank()) return
                if (packageName == this.packageName) return // skip our own app

                val appName = getAppName(packageName)
                PillStateHolder.update(PillState.AppSwitch(appName, packageName))
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // Optional: detect content changes within the current window
            }
            AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED -> {
                // Optional: detect notification state changes
            }
        }
    }

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    private fun getAppName(packageName: String): String {
        return try {
            val pm = packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: PackageManager.NameNotFoundException) {
            packageName.substringAfterLast('.')
        }
    }
}