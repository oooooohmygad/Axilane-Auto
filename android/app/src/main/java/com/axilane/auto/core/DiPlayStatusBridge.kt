package com.axilane.auto.core

import com.shilapi.xcertplay.orchestration.CarPlayStatus

/**
 * Maps the DiPlay protocol stack's status into the Axilane receiver model.
 *
 * The stack reports 30+ fine-grained phases; the driver only needs six. This mapping is
 * the single place those two vocabularies meet, so a stack change never leaks into a
 * screen and a screen change never rewrites the stack.
 */
internal fun CarPlayStatus.toSnapshot(previous: ReceiverSnapshot): ReceiverSnapshot = when (this) {
    is CarPlayStatus.DiscoveringMfi,
    is CarPlayStatus.WaitingForMfi,
    is CarPlayStatus.RequestingMfiPermission,
    is CarPlayStatus.MfiReady,
    -> previous.copy(
        state = ReceiverState.Searching,
        message = "Pairing with the accessory identity",
    )

    is CarPlayStatus.StartingHotspot,
    is CarPlayStatus.HotspotReady,
    is CarPlayStatus.WaitingForPairedIphone,
    is CarPlayStatus.ConnectingBluetooth,
    is CarPlayStatus.DiscoveringIphone,
    is CarPlayStatus.WaitingForIphone,
    is CarPlayStatus.IphoneNotListed,
    is CarPlayStatus.RequestingIphonePermission,
    -> previous.copy(
        state = ReceiverState.Searching,
        message = "Looking for the iPhone",
    )

    is CarPlayStatus.RunningWireless,
    is CarPlayStatus.WirelessActive,
    is CarPlayStatus.WirelessActiveFallback,
    is CarPlayStatus.WaitingForReenumeration,
    is CarPlayStatus.SelectingConfiguration,
    -> previous.copy(
        state = ReceiverState.Handshaking,
        message = "Opening the CarPlay link",
    )

    is CarPlayStatus.OpeningDataPaths,
    is CarPlayStatus.Pairing,
    is CarPlayStatus.ConnectingControl,
    is CarPlayStatus.AttachingNetwork,
    -> previous.copy(
        state = ReceiverState.Handshaking,
        message = "Establishing the session",
    )

    is CarPlayStatus.RunningControl -> previous.copy(
        state = ReceiverState.Streaming,
        message = "Connected",
    )

    is CarPlayStatus.ControlEnded -> previous.copy(
        state = ReceiverState.Reconnecting,
        message = "Link ended, retrying",
    )

    is CarPlayStatus.Failed -> previous.copy(
        state = ReceiverState.Blocked,
        message = message,
    )
}

/** Hotspot details, surfaced as status facts rather than a separate screen. */
internal fun CarPlayStatus.HotspotReady.toFacts(): List<StatusFact> = listOf(
    StatusFact("Hotspot", ssid),
    StatusFact("Band", "$band · channel $channel"),
    StatusFact("Address", address),
)
