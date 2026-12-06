package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun MultiviewScreen(session: MultiSession, onAudio: (Int) -> Unit,
    onExpand: (Int) -> Unit, video: @Composable (String, Boolean) -> Unit,
    modifier: Modifier = Modifier) {
    val tile: @Composable (Int, Modifier) -> Unit = { index, bounds ->
        key(session.channels[index]) {
            var focused by remember { mutableStateOf(false) }
            val audible = session.audioIndex == index
            Column(bounds.background(Color.Black).border(2.dp,
                if (focused || audible) Color(0xFFA78BFA) else Color.DarkGray)) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    video(session.channels[index], audible)
                }
                Row(Modifier.fillMaxWidth().background(Color(0xFF141021)), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (audible) "Audio on" else "Select audio",
                        Modifier.weight(1f).onFocusChanged { focused = it.isFocused }
                            .clickable { onAudio(index) }.padding(12.dp), color = Color.White)
                    Text("Expand", Modifier.clickable { onExpand(index) }.padding(12.dp), color = Color.White)
                }
            }
        }
    }
    Box(modifier.fillMaxSize().background(Color.Black)) {
        when(session.layout) {
            MultiLayout.SINGLE -> tile(0, Modifier.fillMaxSize())
            MultiLayout.DUAL -> Row(Modifier.fillMaxSize()) {
                tile(0, Modifier.weight(1f).fillMaxHeight())
                tile(1, Modifier.weight(1f).fillMaxHeight())
            }
            MultiLayout.TRIPLE -> Row(Modifier.fillMaxSize()) {
                tile(0, Modifier.weight(2f).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    tile(1, Modifier.weight(1f).fillMaxWidth())
                    tile(2, Modifier.weight(1f).fillMaxWidth())
                }
            }
            MultiLayout.QUAD -> Column(Modifier.fillMaxSize()) {
                for (row in 0..1) Row(Modifier.weight(1f).fillMaxWidth()) {
                    tile(row * 2, Modifier.weight(1f).fillMaxHeight())
                    tile(row * 2 + 1, Modifier.weight(1f).fillMaxHeight())
                }
            }
            MultiLayout.PIP -> {
                tile(0, Modifier.fillMaxSize())
                tile(1, Modifier.align(Alignment.TopEnd).fillMaxWidth(0.36f).fillMaxHeight(0.42f))
            }
        }
    }
}
