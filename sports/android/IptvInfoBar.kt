package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.tv.material3.Button
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

data class ProgrammeInfo(val title: String, val startMs: Long, val endMs: Long)
data class ChannelInfo(val number: String, val name: String, val now: ProgrammeInfo?, val next: ProgrammeInfo?, val streamDetails: String = "")

@Composable
fun IptvInfoBar(info: ChannelInfo, revealToken: Long, timeoutSeconds: Int = 5, modifier: Modifier = Modifier, actions: Map<String, () -> Unit> = emptyMap()) {
    var visible by remember { mutableStateOf(true) }
    var clock by remember { mutableStateOf(System.currentTimeMillis()) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(info.number, info.name, revealToken, timeoutSeconds, focused) {
        visible = true
        if (focused) return@LaunchedEffect
        delay(timeoutSeconds.coerceIn(2, 30) * 1000L)
        visible = false
    }
    LaunchedEffect(visible) {
        while (visible) {
            clock = System.currentTimeMillis()
            delay(1000)
        }
    }
    if (!visible) return
    val p = info.now
    val progress = if (p != null && p.endMs > p.startMs)
        ((clock - p.startMs).toDouble() / (p.endMs - p.startMs)).coerceIn(0.0, 1.0).toFloat() else 0f
    Column(modifier.fillMaxWidth().background(Color(0xEE141021)).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(info.number, color = Color(0xFFC4A5FF))
            Spacer(Modifier.width(16.dp))
            Text(info.name, color = Color.White, modifier = Modifier.weight(1f))
            Text(info.streamDetails, color = Color.LightGray)
        }
        Spacer(Modifier.height(12.dp))
        Row {
            Column(Modifier.weight(1f)) {
                Text("NOW", color = Color(0xFFC4A5FF))
                Text(p?.title ?: "Programme information unavailable", color = Color.White)
                Box(Modifier.fillMaxWidth().height(4.dp).background(Color.DarkGray)) {
                    Box(Modifier.fillMaxWidth(progress).fillMaxHeight().background(Color(0xFFA78BFA)))
                }
            }
            Spacer(Modifier.width(24.dp))
            Column(Modifier.weight(1f)) {
                Text("NEXT", color = Color(0xFFC4A5FF))
                Text(info.next?.title ?: "Programme information unavailable", color = Color.White)
            }
        }
        if (actions.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.onFocusChanged { focused = it.hasFocus }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Channels", "EPG", "Multiview", "Audio", "Subtitles", "Settings").forEach { label ->
                    actions[label]?.let { action ->
                        Button(onClick = action) { Text(label) }
                    }
                }
            }
        }
    }
}
