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
import java.util.Locale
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
    var competition by remember { mutableStateOf<Pair<String, String>?>(null) }
    val event = selected
    val hub = competition
    BackHandler(enabled = event != null || hub != null) { if (event != null) selected = null else competition = null }
    if (event == null) {
        val groups = (state.featured + state.sections.flatMap { it.events }).distinctBy { Triple(it.provider, it.sport, it.externalId) }.groupBy { it.sport to it.competition.trim().lowercase(Locale.ROOT) }.filterKeys { it.second.isNotEmpty() }
        Column(modifier.fillMaxSize().background(Color(0xFF090811))) {
            if (hub == null) {
                androidx.compose.foundation.lazy.LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(groups.keys.sortedWith(compareBy<Pair<String, String>> { it.first }.thenBy { it.second })) { key ->
                        val fixtures = groups.getValue(key)
                        val logo = fixtures.firstNotNullOfOrNull { it.competitionLogoUrl?.takeIf { url -> url.startsWith("https://") } }
                        Row(Modifier.background(Color(0xFF30204B)).clickable { competition = key }.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            if (logo != null) coil3.compose.AsyncImage(model = logo, contentDescription = null, modifier = Modifier.size(36.dp))
                            Text(fixtures.first().competition, color = Color.White)
                        }
                    }
                }
                SportsDashboardScreen(state, { selected = it }, Modifier.weight(1f), motionEnabled)
            } else {
                Text("All competitions", Modifier.clickable { competition = null }.padding(16.dp), color = Color.White)
                val fixtures = groups[hub].orEmpty().sortedBy { it.kickoff }
                val filtered = SportsDashboardState(emptyList(), listOf(SportsDashboardSection("competition", fixtures.firstOrNull()?.competition ?: hub.second, fixtures)), state.unavailableProviders)
                SportsDashboardScreen(filtered, { selected = it }, Modifier.weight(1f), motionEnabled)
            }
        }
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

@Composable
fun RefreshingSportsHome(dashboard: SportsDashboard, guide: List<GuideProgramme>,
    channels: List<ConfiguredSportsChannel>, onChannel: (ConfiguredSportsChannel) -> Unit,
    modifier: Modifier = Modifier, motionEnabled: Boolean = true) {
    val updates = remember(dashboard) { dashboard.observe() }
    val state by updates.collectAsState(initial = null as SportsDashboardState?)
    val current = state
    if (current == null) {
        Box(modifier.fillMaxSize().background(Color(0xFF090811)), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Text("Loading sports fixtures…", color = Color.White)
        }
    } else {
        SportsDashboardFlow(current, guide, channels, onChannel, modifier, motionEnabled)
    }
}
