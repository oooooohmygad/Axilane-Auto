package com.axilane.auto.core

import com.shilapi.xcertplay.orchestration.CarPlayStatus

/**
 * Maps the third-party protocol stack's status into the Axilane receiver model.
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
        message = "正在准备配件认证",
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
        message = "正在搜索 iPhone",
    )

    is CarPlayStatus.RunningWireless,
    is CarPlayStatus.WirelessActive,
    is CarPlayStatus.WirelessActiveFallback,
    is CarPlayStatus.WaitingForReenumeration,
    is CarPlayStatus.SelectingConfiguration,
    -> previous.copy(
        state = ReceiverState.Handshaking,
        message = "正在建立 CarPlay 链路",
    )

    is CarPlayStatus.OpeningDataPaths,
    is CarPlayStatus.Pairing,
    is CarPlayStatus.ConnectingControl,
    is CarPlayStatus.AttachingNetwork,
    -> previous.copy(
        state = ReceiverState.Handshaking,
        message = "正在建立会话",
    )

    is CarPlayStatus.RunningControl -> previous.copy(
        state = ReceiverState.Streaming,
        message = "已连接",
    )

    is CarPlayStatus.ControlEnded -> previous.copy(
        state = ReceiverState.Reconnecting,
        message = "连接中断，正在重试",
    )

    is CarPlayStatus.Failed -> previous.copy(
        state = ReceiverState.Blocked,
        message = message,
    )
}

/** Hotspot details, surfaced as status facts rather than a separate screen. */
internal fun CarPlayStatus.HotspotReady.toFacts(): List<StatusFact> = listOf(
    StatusFact("热点", ssid),
    StatusFact("频段", "$band · 信道 $channel"),
    StatusFact("地址", address),
)
