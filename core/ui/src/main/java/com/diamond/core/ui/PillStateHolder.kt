package com.diamond.core.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object PillStateHolder {
    private val _state = MutableStateFlow<PillState>(PillState.Clock(""))
    val state: StateFlow<PillState> = _state.asStateFlow()

    fun update(s: PillState) {
        _state.value = s
    }

    fun current(): PillState = _state.value
}