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

/** 手机互联协议，与网络传输方式独立。 */
enum class ProjectionProtocol(val label: String, val detail: String) {
    CarPlay("CarPlay", "Apple 手机原生互联"),
    AxilaneLink("Axilane Link", "Android 手机自研互联"),
}

/** 传输方式；是否可用由具体协议实现及设备能力决定。 */
enum class ConnectionKind(val label: String, val detail: String) {
    WifiDirect("Wi-Fi 直连", "无需路由器，手机与车机直接连接"),
    CarHotspot("车机热点", "手机加入车机内置热点"),
    SameLan("同一局域网", "手机与车机接入同一网络"),
    Usb("USB 有线", "通过数据线连接车机"),
}

/** One row of the status strip. */
data class StatusFact(val label: String, val value: String)

/** Immutable snapshot the UI renders. No Compose state leaks into the model. */
data class ReceiverSnapshot(
    val state: ReceiverState = ReceiverState.Idle,
    val active: ConnectionKind? = null,
    val protocol: ProjectionProtocol = ProjectionProtocol.CarPlay,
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
