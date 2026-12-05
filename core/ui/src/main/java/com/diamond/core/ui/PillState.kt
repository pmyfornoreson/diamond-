package com.diamond.core.ui

import androidx.compose.runtime.Immutable

sealed interface PillState {
    data class Clock(val time: String) : PillState
    data class Notification(val app: String, val title: String, val text: String, val count: Int) : PillState
    data object Expanded : PillState
    data class Media(val title: String, val artist: String, val playing: Boolean) : PillState
    data class Call(val caller: String, val status: String) : PillState
}

@Immutable
data class PillContent(val state: PillState, val expanded: Boolean = false)