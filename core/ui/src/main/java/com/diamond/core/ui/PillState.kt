package com.diamond.core.ui

import androidx.compose.runtime.Immutable

sealed interface PillState {
    data class Clock(val time: String) : PillState
    data class Notification(val app: String, val title: String, val text: String, val count: Int) : PillState
    data object Expanded : PillState
}

@Immutable
data class PillContent(val state: PillState, val expanded: Boolean = false)