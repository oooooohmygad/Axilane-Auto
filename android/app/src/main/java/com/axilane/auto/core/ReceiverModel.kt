package com.axilane.auto.core

/**
 * What the receiver is doing right now.
 *
 * The car screen has one job: tell the driver whether the phone's picture is on the
 * panel, and if not, what to do next. States are ordered by what the user can act on.
 */
enum class ReceiverState {
    /** Nothing configured yet — first run. */
    Idle,

    /** Looking for the phone or the head unit network. */
    Searching,

    /** Transport established, waiting for CarPlay session setup. */
    Handshaking,

    /** CarPlay is up and streaming. */
    Streaming,

    /** Was streaming, link dropped, retrying. */
    Reconnecting,

    /** Cannot proceed without the driver changing something. */
    Blocked,
}

/** Connection backends this build can drive. */
enum class ConnectionKind(val label: String, val detail: String) {
    WifiDirect("Wi-Fi Direct", "Direct link, no router needed"),
    CarHotspot("Car hotspot", "Join the head unit's own hotspot"),
    SameLan("Same LAN", "Car and phone share one router"),
    Usb("USB", "Data cable to the head unit"),
    CarLife("CarLife", "OPPO/OnePlus car link protocol"),
}

/** One row of the status strip. */
data class StatusFact(val label: String, val value: String)

/** Immutable snapshot the UI renders. No Compose state leaks into the model. */
data class ReceiverSnapshot(
    val state: ReceiverState = ReceiverState.Idle,
    val active: ConnectionKind? = null,
    val deviceName: String? = null,
    val resolution: String? = null,
    val fps: Int? = null,
    val codec: String? = null,
    val latencyMs: Int? = null,
    val message: String? = null,
    val facts: List<StatusFact> = emptyList(),
) {
    val isLive: Boolean get() = state == ReceiverState.Streaming
    val needsAction: Boolean
        get() = state == ReceiverState.Blocked || state == ReceiverState.Idle
}
