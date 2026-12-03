package com.axilane.auto.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axilane.auto.ui.theme.Axilane
import com.axilane.auto.ui.theme.AxilaneRadius
import com.axilane.auto.ui.theme.AxilaneSpace

/** Status dot + label. Colour alone never carries the meaning. */
@Composable
fun StatePill(text: String, color: Color, modifier: Modifier = Modifier) {
    val palette = Axilane.palette
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(AxilaneRadius.pill))
            .background(palette.panelRaised)
            .padding(horizontal = AxilaneSpace.md, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(100))
                .background(color),
        )
        Spacer(Modifier.width(AxilaneSpace.sm))
        Text(text, color = palette.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

/** Bordered surface used for every grouped block. */
@Composable
fun AxilaneCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = Axilane.palette
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(AxilaneRadius.card),
        colors = CardDefaults.cardColors(containerColor = palette.panel),
        border = BorderStroke(1.dp, palette.hairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(Modifier.padding(AxilaneSpace.lg)) { content() }
    }
}

/** A label/value pair laid out for a glance, value first in reading order. */
@Composable
fun FactRow(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = Axilane.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, modifier = Modifier.weight(1f), color = palette.textSecondary, fontSize = 14.sp)
        Spacer(Modifier.width(AxilaneSpace.md))
        Text(value, color = palette.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
    }
}

/** Section heading with generous space above and none below. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val palette = Axilane.palette
    Column(modifier) {
        Text(
            text = text,
            color = palette.textSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.sp,
        )
        Spacer(Modifier.height(AxilaneSpace.sm))
    }
}
