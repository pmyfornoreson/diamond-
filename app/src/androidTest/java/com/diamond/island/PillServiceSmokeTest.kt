package com.diamond.island

import com.diamond.feature.pill.PillOverlayService
import org.junit.Assert.assertNotNull
import org.junit.Test

class PillServiceSmokeTest {
    @Test
    fun serviceClassLoads() {
        assertNotNull(PillOverlayService::class.java)
    }
}