package com.axilane.auto.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds the receiver state for the UI.
 *
 * Deliberately small: this stage ships the presentation layer and the connection
 * contract. A transport implementation publishes into [update] without the UI
 * needing to know which backend produced the change.
 */
class ReceiverController {
    private val _state = MutableStateFlow(ReceiverSnapshot())
    val state: StateFlow<ReceiverSnapshot> = _state.asStateFlow()

    fun update(transform: (ReceiverSnapshot) -> ReceiverSnapshot) {
        _state.update(transform)
    }

    /** Called when the driver picks a backend on Home. */
    fun select(kind: ConnectionKind) {
        _state.update {
            it.copy(
                active = kind,
                state = ReceiverState.Searching,
                message = "Looking for a device over ${kind.label}",
            )
        }
    }

    /** Non-fatal note for the status strip. */
    fun note(text: String) {
        _state.update { it.copy(message = text) }
    }

    fun reset() {
        _state.value = ReceiverSnapshot()
    }
}
