package com.axilane.auto.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axilane.auto.core.ConnectionKind
import com.axilane.auto.core.ReceiverSnapshot
import com.axilane.auto.core.ReceiverState
import com.axilane.auto.ui.component.AxilaneCard
import com.axilane.auto.ui.component.AxilaneMark
import com.axilane.auto.ui.component.FactRow
import com.axilane.auto.ui.component.HairlineProgress
import com.axilane.auto.ui.component.SectionLabel
import com.axilane.auto.ui.component.StatePill
import com.axilane.auto.ui.theme.Axilane
import com.axilane.auto.ui.theme.AxilaneColor
import com.axilane.auto.ui.theme.AxilaneRadius
import com.axilane.auto.ui.theme.AxilaneSpace

/**
 * Home answers three questions in reading order, biggest first:
 * is it connected, what is it doing, and what do I press next.
 */
@Composable
fun HomeScreen(
    snapshot: ReceiverSnapshot,
    onSelect: (ConnectionKind) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = Axilane.palette
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = AxilaneSpace.xl),
        verticalArrangement = Arrangement.spacedBy(AxilaneSpace.lg),
    ) {
        item { Spacer(Modifier.height(AxilaneSpace.lg)) }
        item { Header(snapshot, onOpenSettings) }
        item { LivePanel(snapshot) }
        item { SectionLabel("当前协议 · " + snapshot.protocol.label) }
        item { SectionLabel("连接方式") }
        items(ConnectionKind.entries) { kind ->
            ConnectionRow(
                kind = kind,
                selected = snapshot.active == kind,
                onSelect = { onSelect(kind) },
            )
        }
        item { Spacer(Modifier.height(AxilaneSpace.xxl)) }
    }
}

@Composable
private fun Header(snapshot: ReceiverSnapshot, onOpenSettings: () -> Unit) {
    val palette = Axilane.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AxilaneMark(size = 44.dp, showGround = true)
            Spacer(Modifier.width(AxilaneSpace.md))
            Column {
                Text(
                    "Axilane-Auto",
                    color = palette.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    snapshot.deviceName ?: "车载接收端",
                    color = palette.textMuted,
                    fontSize = 14.sp,
                )
            }
        }
        OutlinedButton(
            onClick = onOpenSettings,
            modifier = Modifier.heightIn(min = 48.dp),
            shape = RoundedCornerShape(AxilaneRadius.chip),
            border = BorderStroke(1.dp, palette.hairline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textSecondary),
        ) { Text("设置", fontSize = 14.sp) }
    }
}

@Composable
private fun LivePanel(snapshot: ReceiverSnapshot) {
    val palette = Axilane.palette
    val (label, color) = when (snapshot.state) {
        ReceiverState.Streaming -> "已连接" to palette.connected
        ReceiverState.Handshaking -> "正在建立连接" to palette.accentSoft
        ReceiverState.Searching -> "正在搜索" to palette.accent
        ReceiverState.Reconnecting -> "正在重新连接" to palette.warning
        ReceiverState.Blocked -> "需要处理" to palette.fault
        ReceiverState.Idle -> "未连接" to palette.textMuted
    }
    AxilaneCard(Modifier.fillMaxWidth()) {
        Column {
            StatePill(label, color)
            Spacer(Modifier.height(AxilaneSpace.lg))
            Text(
                snapshot.message ?: "请选择下方连接方式。",
                color = palette.textPrimary,
                fontSize = 15.sp,
            )
            if (snapshot.state == ReceiverState.Searching ||
                snapshot.state == ReceiverState.Handshaking
            ) {
                Spacer(Modifier.height(AxilaneSpace.md))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .clip(RoundedCornerShape(100))
                        .background(palette.hairline),
                ) {
                    HairlineProgress(Modifier.fillMaxWidth().height(2.dp))
                }
            }
            val facts = buildList {
                snapshot.resolution?.let { add("分辨率" to it) }
                snapshot.fps?.let { add("帧率" to "$it fps") }
                snapshot.codec?.let { add("编码" to it) }
                snapshot.latencyMs?.let { add("延迟" to "$it ms") }
                add("互联协议" to snapshot.protocol.label)
                snapshot.active?.let { add("连接方式" to it.label) }
                addAll(snapshot.facts.map { it.label to it.value })
            }
            if (facts.isNotEmpty()) {
                Spacer(Modifier.height(AxilaneSpace.lg))
                facts.forEachIndexed { index, (k, v) ->
                    if (index > 0) Spacer(Modifier.height(AxilaneSpace.sm))
                    FactRow(k, v)
                }
            }
        }
    }
}

@Composable
private fun ConnectionRow(
    kind: ConnectionKind,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val palette = Axilane.palette
    AxilaneCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(100))
                        .background(if (selected) palette.accent else palette.hairline),
                )
                Spacer(Modifier.width(AxilaneSpace.md))
                Column {
                    Text(
                        kind.label,
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(kind.detail, color = palette.textMuted, fontSize = 14.sp)
                }
            }
            Button(
                onClick = onSelect,
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(AxilaneRadius.chip),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selected) palette.accent else palette.panelRaised,
                    contentColor = if (selected) AxilaneColor.Graphite else palette.textSecondary,
                ),
            ) { Text(if (selected) "已选择" else "选择", fontSize = 14.sp) }
        }
    }
}
