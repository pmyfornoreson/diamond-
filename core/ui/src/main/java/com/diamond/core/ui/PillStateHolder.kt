package com.diamond.core.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PillStateHolder {
    private val _state = MutableStateFlow<PillState>(PillState.Clock(""))
    val state: StateFlow<PillState> = _state.asStateFlow()

    @Volatile
    var lastNotificationTime = 0L

    @Volatile
    var notificationCount = 0

    fun update(s: PillState) {
        if (s is PillState.Notification) {
            lastNotificationTime = System.currentTimeMillis()
            notificationCount = s.count
        }
        _state.value = s
    }

    fun current(): PillState = _state.value
}