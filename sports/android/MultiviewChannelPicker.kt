package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class MultiviewChannelChoice(val id: String, val name: String)

@Composable
fun MultiviewChannelPicker(
    session: MultiSession,
    channels: List<MultiviewChannelChoice>,
    providerLimit: Int?,
    onSessionChange: (MultiSession) -> Unit,
    onDismiss: () -> Unit,
    validatedDeviceLimit: Int = 2
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var rejected by remember { mutableStateOf(false) }
    val results = remember(channels, query, session.channels) {
        channels.asSequence().filter { it.id.isNotBlank() && it.id !in session.channels }
            .filter { it.name.contains(query.trim(), ignoreCase = true) }
            .distinctBy { it.id }.take(100).toList()
    }
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Row {
            Text("Add channel", Modifier.weight(1f))
            TextButton(onClick = onDismiss) { Text("Close") }
        }
        OutlinedTextField(value = query, onValueChange = { query = it; rejected = false },
            label = { Text("Search channels") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (rejected) Text("Device or provider connection limit reached")
        if (results.isEmpty()) Text("No matching channels")
        LazyColumn(Modifier.heightIn(max = 360.dp)) {
            items(results, key = { it.id }) { channel ->
                TextButton(onClick = {
                    val updated = MultiviewAdmission.add(context, session, channel.id,
                        providerLimit, validatedDeviceLimit = validatedDeviceLimit)
                    if (updated == session) rejected = true
                    else { onSessionChange(updated); onDismiss() }
                }, modifier = Modifier.fillMaxWidth()) { Text(channel.name) }
            }
        }
    }
}
