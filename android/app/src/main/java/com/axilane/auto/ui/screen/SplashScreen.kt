package com.axilane.auto.ui.screen

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import android.provider.Settings
import com.axilane.auto.ui.component.SplashContent
import com.axilane.auto.ui.theme.AxilaneColor
import com.axilane.auto.ui.theme.AxilaneMotion
import kotlinx.coroutines.delay

/**
 * Cold-start sequence: Trace · Converge · Reveal · Hand off.
 *
 * Runs once per process start. It is deliberately short and never blocks: the caller
 * mounts Home underneath, so the splash only covers the first frames while the
 * receiver state settles.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reveal = remember { Animatable(0f) }
    val alpha = remember { Animatable(1f) }
    val context = LocalContext.current
    val reduceMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE, 1f,
        ) == 0f
    }

    LaunchedEffect(Unit) {
        val started = SystemClock.uptimeMillis()
        if (reduceMotion) {
            // Static lockup held briefly, no choreography.
            reveal.snapTo(1f)
            delay(400L)
        } else {
            reveal.animateTo(1f, tween(AxilaneMotion.splashReveal, easing = FastOutSlowInEasing))
            delay(AxilaneMotion.splashHold.toLong())
        }
        if (reduceMotion) alpha.snapTo(0f) else alpha.animateTo(0f, tween(AxilaneMotion.splashFade))
        // Guarantee the minimum on-screen time even on a fast device.
        val elapsed = SystemClock.uptimeMillis() - started
        val floor = if (reduceMotion) 400L else 900L
        if (elapsed < floor) delay(floor - elapsed)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AxilaneColor.Graphite)
            .graphicsLayer { this.alpha = alpha.value },
    ) {
        SplashContent(reveal = reveal.value, alpha = alpha.value)
    }
}
