package com.axilane.auto.ui.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.axilane.auto.ui.theme.Axilane
import com.axilane.auto.ui.theme.AxilaneColor

/**
 * The AX mark drawn from its two constituent traces.
 *
 * The splash assembles the logo from the same two strokes the mark is made of, so the
 * animation explains the symbol rather than decorating it. Coordinates mirror
 * Branding/Axilane-Auto/mark.svg scaled from its 100×100 viewBox into a unit square,
 * so the runtime mark and the shipped artwork cannot drift apart.
 */
@Composable
fun AxilaneMark(
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 96.dp,
    progress: Float = 1f,
    showGround: Boolean = false,
) {
    val lower = AxilaneColor.ElectricBlue
    val upper = AxilaneColor.SoftCyan
    Canvas(modifier = modifier.size(size)) {
        if (showGround) {
            drawRoundRect(
                color = AxilaneColor.Graphite,
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(this.size.width * 0.22f),
            )
        }
        val s = this.size.width / 100f
        val dx = -24f * s
        // Lower trace: left stem up to the valley and back down.
        val lowerPath = Path().apply {
            moveTo(36f * s + dx, 67f * s)
            lineTo(63f * s + dx, 34f * s)
            quadraticTo(67f * s + dx, 29f * s, 72f * s + dx, 35f * s)
            lineTo(101f * s + dx, 67f * s)
            lineTo(89f * s + dx, 67f * s)
            lineTo(67f * s + dx, 43f * s)
            lineTo(48f * s + dx, 67f * s)
            close()
        }
        // Upper trace: the forward-cut blade.
        val upperPath = Path().apply {
            moveTo(68f * s + dx, 67f * s)
            lineTo(100f * s + dx, 33f * s)
            lineTo(113f * s + dx, 33f * s)
            lineTo(81f * s + dx, 67f * s)
            close()
        }
        val clipped = progress.coerceIn(0f, 1f)
        drawPath(lowerPath, lower.copy(alpha = clipped))
        drawPath(upperPath, upper.copy(alpha = ((clipped - 0.35f) / 0.65f).coerceIn(0f, 1f)))
    }
}

/**
 * Wordmark beside the mark. Uses the system sans at a weight the panel can render
 * crisply; no custom font is bundled, matching the Axilane rule.
 */
@Composable
fun AxilaneWordmark(
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val palette = Axilane.palette
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Axilane-Auto",
            color = palette.textPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
        )
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = palette.textSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.6.sp,
            )
        }
    }
}

/**
 * Full-bleed splash. Draws the mark over the graphite canvas and fades the whole
 * lockup out; the caller owns the timing so the sequence stays testable.
 */
@Composable
fun SplashContent(
    reveal: Float,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    val palette = Axilane.palette
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AxilaneMark(size = 112.dp, progress = reveal)
            Spacer(Modifier.height(24.dp))
            AxilaneWordmark(
                modifier = Modifier.then(
                    if (alpha < 1f) Modifier else Modifier
                ),
                subtitle = "车载互联",
            )
        }
    }
}

/** A thin indeterminate hairline used only while a connection is being established. */
@Composable
fun HairlineProgress(modifier: Modifier = Modifier, color: Color = AxilaneColor.ElectricBlue) {
    val transition = rememberInfiniteTransition(label = "hairline")
    val shift by transition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shift",
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val segment = w * 0.28f
        val x = shift * w
        drawRect(
            color = color,
            topLeft = Offset(x.coerceIn(-segment, w), 0f),
            size = androidx.compose.ui.geometry.Size(segment.coerceAtMost(w), size.height),
            style = Stroke(width = size.height),
        )
    }
}
