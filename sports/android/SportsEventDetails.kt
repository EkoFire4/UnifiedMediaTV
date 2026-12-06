package com.ekofire4.unifiedmediatv.sports

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZoneOffset
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class ConfiguredSportsChannel(val id: String, val name: String)

fun matchedSportsChannels(event: ProviderEvent, guide: List<GuideProgramme>, channels: List<ConfiguredSportsChannel>): List<ConfiguredSportsChannel> {
    val home = event.home?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyList()
    val away = event.away?.trim()?.takeIf { it.isNotEmpty() } ?: return emptyList()
    if (home.equals(away, ignoreCase = true)) return emptyList()
    val configured = channels.associateBy { it.id }
    val fixture = SportsFixture(event.kickoff.atOffset(ZoneOffset.UTC), listOf(home), listOf(away))
    return EventMatcher.match(fixture, guide).mapNotNull { configured[it.channelId] }.distinctBy { it.id }
}

@Composable
fun SportsDashboardFlow(state: SportsDashboardState, guide: List<GuideProgramme>, channels: List<ConfiguredSportsChannel>,
    onChannel: (ConfiguredSportsChannel) -> Unit, modifier: Modifier = Modifier, motionEnabled: Boolean = true) {
    var selected by remember { mutableStateOf<ProviderEvent?>(null) }
    val event = selected
    BackHandler(enabled = event != null) { selected = null }
    if (event == null) {
        SportsDashboardScreen(state, { selected = it }, modifier, motionEnabled)
    } else {
        val matches = remember(event, guide, channels) { matchedSportsChannels(event, guide, channels) }
        LazyColumn(modifier.fillMaxSize().background(Color(0xFF090811)), contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Text("Back to sports", Modifier.clickable { selected = null }.padding(12.dp), color = Color.White) }
            item { Text(event.title, color = Color.White, fontSize = 30.sp) }
            item { Text(event.competition, color = Color(0xFFD8C4FF), fontSize = 20.sp) }
            item { Text(DateTimeFormatter.ofPattern("EEE d MMM · HH:mm").withZone(ZoneId.systemDefault()).format(event.kickoff), color = Color.White) }
            item { Text("Matching channels in your TV guide", color = Color.White, fontSize = 22.sp) }
            if (matches.isEmpty()) item { Text("No confirmed guide match. Check your configured Live TV sources.", color = Color.White) }
            items(matches, key = { it.id }) { channel ->
                Text(channel.name, Modifier.fillMaxWidth().background(Color(0xFF30204B)).clickable { onChannel(channel) }.padding(16.dp), color = Color.White)
            }
        }
    }
}
