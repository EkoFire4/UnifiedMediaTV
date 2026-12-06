package com.ekofire4.unifiedmediatv.interfaceui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/** Presentation only: the host controls readiness and never waits for this animation. */
@Composable
fun VeloraSplash(motionEnabled: Boolean, modifier: Modifier = Modifier) {
    val reveal = remember { Animatable(if (motionEnabled) 0f else 1f) }
    LaunchedEffect(motionEnabled) {
        if (motionEnabled) reveal.animateTo(1f, tween(1100))
        else reveal.snapTo(1f)
    }
    Box(modifier.fillMaxSize().background(Color(0xFF090811)), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(128.dp).graphicsLayer {
            alpha = reveal.value
            scaleX = 0.85f + 0.15f * reveal.value
            scaleY = scaleX
        }) {
            fun polygon(points: List<Offset>): Path = Path().apply {
                moveTo(points[0].x * size.width, points[0].y * size.height)
                points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                close()
            }
            drawPath(polygon(listOf(Offset(.05f,.12f),Offset(.25f,.12f),Offset(.5f,.65f),Offset(.75f,.12f),Offset(.95f,.12f),Offset(.5f,.95f))), Color(0xFF9254F5))
            drawPath(polygon(listOf(Offset(.39f,.12f),Offset(.61f,.12f),Offset(.5f,.35f))), Color(0xFFE2C4FF))
        }
        Spacer(Modifier.height(20.dp))
        Text("Velora", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.graphicsLayer { alpha = reveal.value })
        Spacer(Modifier.height(8.dp))
        Text("Sports · Entertainment · Live TV", color = Color(0xFFC5B7DE), fontSize = 14.sp, modifier = Modifier.graphicsLayer { alpha = reveal.value })
        }
    }
}
