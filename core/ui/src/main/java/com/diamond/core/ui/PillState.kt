package com.diamond.core.ui

import androidx.compose.runtime.Immutable

sealed interface PillState {
    data class Clock(val time: String) : PillState
    data class AppSwitch(val appName: String, val packageName: String) : PillState
    data object Idle : PillState
    data class Charging(val percent: Int, val fast: Boolean) : PillState
    data class Music(val title: String, val artist: String, val playing: Boolean, val progress: Float) : PillState
    data class Call(val name: String, val durationSec: Int, val muted: Boolean) : PillState
    data class Timer(val label: String, val remainingSec: Int, val running: Boolean) : PillState
    data class Notification(val app: String, val title: String, val text: String, val count: Int) : PillState
    data class Navigation(val instruction: String, val distance: String) : PillState
    data class Recording(val durationSec: Int) : PillState
    data class Hotspot(val devices: Int) : PillState
    data class Flashlight(val on: Boolean) : PillState
    data class Vpn(val connected: Boolean) : PillState
    data class Delivery(val status: String, val eta: String) : PillState
    data class Score(val match: String, val score: String) : PillState
    data object Expanded : PillState
}

@Immutable
data class PillContent(val state: PillState, val expanded: Boolean = false)