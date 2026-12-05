package com.diamond.island

import com.diamond.feature.notifications.DiamondNotificationListener
import org.junit.Assert.assertNotNull
import org.junit.Test

class NotificationListenerSmokeTest {
    @Test
    fun listenerClassLoads() {
        assertNotNull(DiamondNotificationListener::class.java)
    }
}