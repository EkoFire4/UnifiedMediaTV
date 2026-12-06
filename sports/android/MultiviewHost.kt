package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color

@Composable
fun MultiviewHost(
    session: MultiSession,
    onSessionChange: (MultiSession) -> Unit,
    resolveStream: (String) -> String?,
    onRequestChannel: (() -> Unit)? = null,
    channels: List<MultiviewChannelChoice> = emptyList(),
    providerLimit: Int? = null,
    validatedDeviceLimit: Int = 2
) {
    var pickerOpen by remember { mutableStateOf(false) }
    if (pickerOpen) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { pickerOpen = false },
            confirmButton = {},
            text = { MultiviewChannelPicker(session, channels, providerLimit,
                onSessionChange, { pickerOpen = false }, validatedDeviceLimit) }
        )
    }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            if (onRequestChannel != null || channels.isNotEmpty()) TextButton(onClick = { if (onRequestChannel != null) onRequestChannel() else pickerOpen = true }, enabled = session.channels.size < session.limit) { Text("Add channel") }
            MultiLayout.entries.filter { it.slots == session.channels.size }.forEach { layout ->
                TextButton(onClick = { onSessionChange(session.selectLayout(layout)) }, enabled = layout != session.layout) { Text(layout.name) }
            }
            TextButton(onClick = { onSessionChange(session.remove(session.audioIndex)) }, enabled = session.channels.size > 1) { Text("Remove audio-selected tile") }
        }
    MultiviewScreen(
        modifier = Modifier.weight(1f),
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
}
