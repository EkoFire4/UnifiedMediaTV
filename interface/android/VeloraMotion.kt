package com.ekofire4.unifiedmediatv.interfaceui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/** Focus motion without layout remeasurement; disabled mode snaps immediately. */
@Composable
fun Modifier.veloraFocusMotion(focused: Boolean, enabled: Boolean): Modifier {
    val target = if (focused && enabled) 1.045f else 1f
    val scale by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(if (enabled) 140 else 0),
        label = "Velora focus"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@Composable
fun veloraRevealAlpha(visible: Boolean, enabled: Boolean): Float {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(if (enabled) 180 else 0),
        label = "Velora reveal"
    )
    return alpha
}
