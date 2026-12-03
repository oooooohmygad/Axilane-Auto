package com.axilane.auto.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axilane.auto.core.ProjectionProtocol
import com.axilane.auto.core.ConnectionKind
import com.axilane.auto.ui.component.AxilaneMark
import com.axilane.auto.ui.component.AxilaneCard
import com.axilane.auto.ui.component.FactRow
import com.axilane.auto.ui.theme.Axilane
import com.axilane.auto.ui.theme.AxilaneRadius
import com.axilane.auto.ui.theme.AxilaneSpace

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onBack: () -> Unit,
    version: String,
    protocol: ProjectionProtocol,
    transport: ConnectionKind?,
    onSaveConnection: (ProjectionProtocol, ConnectionKind?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = Axilane.palette
    val sections = listOf("连接", "显示", "音频", "导航", "车辆", "诊断", "高级", "关于")
    var selected by rememberSaveable { mutableStateOf(0) }
    var draftProtocol by rememberSaveable(protocol) { mutableStateOf(protocol) }
    var draftTransport by rememberSaveable(transport) { mutableStateOf(transport) }
    val shape = RoundedCornerShape(AxilaneRadius.chip)
    Column(modifier.fillMaxSize().padding(AxilaneSpace.xl),
        verticalArrangement = Arrangement.spacedBy(AxilaneSpace.lg)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AxilaneMark(size = 36.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Axilane-Auto", color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                }
                Text("车机设置", fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp),
                shape = shape, border = BorderStroke(1.dp, palette.hairline),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textPrimary)) { Text("完成") }
        }
        Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AxilaneSpace.lg)) {
            LazyColumn(Modifier.weight(0.22f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections.size) { index ->
                    Button(onClick = { selected = index }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = shape, colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected == index) palette.accent else palette.panel,
                            contentColor = if (selected == index) com.axilane.auto.ui.theme.AxilaneColor.Graphite else palette.textPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(sections[index], fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            LazyColumn(Modifier.weight(0.78f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item { Text(sections[selected] + "设置", fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary) }
                when (selected) {
                    0 -> item {
                        AxilaneCard(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text("互联协议", fontSize = 18.sp, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                ProjectionProtocol.entries.forEach { option ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = draftProtocol == option, onClick = {
                                            if (draftProtocol != option) draftTransport = null
                                            draftProtocol = option
                                        })
                                        Column {
                                            Text(option.label, color = palette.textPrimary, fontSize = 16.sp)
                                            Text(option.detail, color = palette.textSecondary, fontSize = 14.sp)
                                        }
                                    }
                                }
                                HorizontalDivider(color = palette.hairline)
                                if (draftProtocol == ProjectionProtocol.CarPlay) {
                                    FactRow("配件认证", "待接入")
                                    FactRow("无线 CarPlay", "待接入")
                                } else {
                                    FactRow("Axilane Link", "协议开发中")
                                    FactRow("Android 手机端", "待接入")
                                }
                                Text("连接传输方式", fontSize = 18.sp, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                                ConnectionKind.entries.forEach { option ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = draftTransport == option, onClick = { draftTransport = option })
                                        Text(option.label, color = palette.textPrimary, fontSize = 16.sp)
                                    }
                                }
                                Text("当前仅保存配置，尚不建立实际连接。", color = palette.textSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                    1 -> {
                        item {
                            AxilaneCard(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("深色外观", color = palette.textPrimary, fontSize = 18.sp)
                                        Text("夜间使用深色，白天可切换浅色。", color = palette.textSecondary, fontSize = 14.sp)
                                    }
                                    Switch(checked = darkTheme, onCheckedChange = onToggleTheme,
                                        colors = SwitchDefaults.colors(checkedThumbColor = palette.accent, checkedTrackColor = palette.panelRaised))
                                }
                            }
                        }
                        item {
                            AxilaneCard(Modifier.fillMaxWidth()) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    FactRow("显示输出", "跟随车机")
                                    FactRow("视频编码", "H.264 / H.265")
                                    FactRow("默认目标帧率", "30 fps")
                                    Text("以上为设计目标，实际参数以接收会话为准。", fontSize = 14.sp, color = palette.textSecondary)
                                }
                            }
                        }
                    }
                    7 -> item {
                        AxilaneCard(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                FactRow("产品", "Axilane-Auto")
                                FactRow("版本", version)
                                Text("车载互联接收端，非 Apple 认证产品。", color = palette.textSecondary, fontSize = 14.sp)
                            }
                        }
                    }
                    else -> item {
                        AxilaneCard(Modifier.fillMaxWidth()) {
                            Text("此模块尚未接入实际车机服务，暂不提供可操作的设置。", color = palette.textSecondary, fontSize = 16.sp)
                        }
                    }
                }
            }
        }
        Button(onClick = { onSaveConnection(draftProtocol, draftTransport); onBack() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            shape = shape, colors = ButtonDefaults.buttonColors(containerColor = palette.accent,
                contentColor = com.axilane.auto.ui.theme.AxilaneColor.Graphite)) {
            Text("保存并返回", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
