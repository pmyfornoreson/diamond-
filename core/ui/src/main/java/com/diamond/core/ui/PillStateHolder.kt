package com.diamond.core.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PillStateHolder {
    private val _state = MutableStateFlow<PillState>(PillState.Clock(""))
    val state: StateFlow<PillState> = _state.asStateFlow()

    @Volatile
    private var lastAppSwitchTime = 0L

    fun update(s: PillState) {
        if (s is PillState.AppSwitch) {
            lastAppSwitchTime = System.currentTimeMillis()
        }
        _state.value = s
    }

    fun shouldShowClock(): Boolean {
        return System.currentTimeMillis() - lastAppSwitchTime > 5000
    }

    fun current(): PillState = _state.value
}