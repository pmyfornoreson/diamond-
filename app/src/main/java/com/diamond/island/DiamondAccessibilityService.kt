package com.diamond.island

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class DiamondAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Detect window changes, media, calls, etc.
        // This allows the Dynamic Island to react to app switches and system events
    }

    override fun onInterrupt() {}

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Configure the service
    }
}