package com.axilane.auto.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axilane.auto.ui.component.AxilaneCard
import com.axilane.auto.ui.component.FactRow
import com.axilane.auto.ui.component.SectionLabel
import com.axilane.auto.ui.theme.Axilane
import com.axilane.auto.ui.theme.AxilaneRadius
import com.axilane.auto.ui.theme.AxilaneSpace

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onBack: () -> Unit,
    version: String,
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
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Settings", color = palette.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(AxilaneRadius.chip),
                    border = BorderStroke(1.dp, palette.hairline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.textSecondary),
                ) { Text("Done", fontSize = 14.sp) }
            }
        }
        item { SectionLabel("Appearance") }
        item {
            AxilaneCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Dark panel", color = palette.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "Matches the dashboard at night. Turn off for daylight use.",
                            color = palette.textMuted, fontSize = 13.sp,
                        )
                    }
                    Spacer(Modifier.width(AxilaneSpace.md))
                    Switch(
                        checked = darkTheme,
                        onCheckedChange = onToggleTheme,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.accent,
                            checkedTrackColor = palette.panelRaised,
                        ),
                    )
                }
            }
        }
        item { SectionLabel("Display") }
        item {
            AxilaneCard(Modifier.fillMaxWidth()) {
                Column {
                    FactRow("Output", "Follows the head unit")
                    Spacer(Modifier.height(AxilaneSpace.sm))
                    FactRow("Codec", "H.264 · H.265 when supported")
                    Spacer(Modifier.height(AxilaneSpace.sm))
                    FactRow("Frame rate", "30 fps default")
                    Spacer(Modifier.height(AxilaneSpace.md))
                    Text(
                        "A display change reconnects CarPlay. Pick a lower resolution first if the picture stutters.",
                        color = palette.textMuted, fontSize = 13.sp,
                    )
                }
            }
        }
        item { SectionLabel("About") }
        item {
            AxilaneCard(Modifier.fillMaxWidth()) {
                Column {
                    FactRow("Version", version)
                    Spacer(Modifier.height(AxilaneSpace.sm))
                    FactRow("Product", "Axilane Auto")
                    Spacer(Modifier.height(AxilaneSpace.md))
                    Text(
                        "Runs on the head unit and receives CarPlay from the phone. Not an Apple-certified product.",
                        color = palette.textMuted, fontSize = 13.sp,
                    )
                }
            }
        }
        item { Spacer(Modifier.height(AxilaneSpace.xxl)) }
    }
}
