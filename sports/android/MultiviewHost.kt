package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.runtime.*
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color

@Composable
fun MultiviewHost(
    session: MultiSession,
    onSessionChange: (MultiSession) -> Unit,
    resolveStream: (String) -> String?
) {
    MultiviewScreen(
        session = session,
        onAudio = { onSessionChange(session.selectAudio(it)) },
        onExpand = { onSessionChange(session.expand(it)) },
        video = { channel, audible ->
            val url = resolveStream(channel)
            if (url.isNullOrBlank()) {
                Text("Channel unavailable", color = Color.White)
            } else {
                MultiviewPlaybackTile(channel, url, audible)
            }
        }
    )
}
