package com.ekofire4.unifiedmediatv.sports

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay

data class SpotlightItem(val title: String, val subtitle: String, val artwork: String?, val label: String, val onOpen: () -> Unit)

@Composable
fun HomeSportsSpotlight(dashboard: SportsDashboard, motionEnabled: Boolean, onSports: () -> Unit, entertainment: List<SpotlightItem> = emptyList(), trailerBusy: Boolean = false, rotationEnabled: Boolean = true) {
    val feed = remember(dashboard) { dashboard.observe() }
    val state by feed.collectAsState(initial = null)
    val events = remember(state, entertainment, onSports) {
        val sports = state?.featured.orEmpty().map { event ->
            SpotlightItem(event.title, event.competition, event.artworkUrl,
                if (event.status == EventStatus.LIVE) "LIVE • Sports" else "Upcoming sports", onSports)
        }
        val live = sports.filter { it.label.startsWith("LIVE") }
        val upcoming = sports.filterNot { it.label.startsWith("LIVE") }
        live + entertainment.take(6) + upcoming
    }
    val identities = events.map { listOf(it.title, it.subtitle, it.artwork, it.label) }
    var index by remember(identities) { mutableStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(identities, focused, motionEnabled, trailerBusy, rotationEnabled) {
        if (motionEnabled && rotationEnabled && !trailerBusy && !focused && events.size > 1) {
            while (true) {
                delay(8000)
                index = (index + 1) % events.size
            }
        }
    }
    if (events.isEmpty()) return
    Button(onClick = { events[index].onOpen() }, modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.hasFocus }) {
        Crossfade(targetState = identities[index], animationSpec = tween(if (motionEnabled) 350 else 0), label = "Sports spotlight") { identity ->
            val event = events.firstOrNull { listOf(it.title, it.subtitle, it.artwork, it.label) == identity } ?: events[index]
            Box(Modifier.fillMaxWidth().height(150.dp).background(Color(0xFF211633))) {
                AsyncImage(model = event.artwork, contentDescription = null,
                    contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().background(Color(0xCC100D20)).padding(12.dp)) {
                    Text(event.label, color = Color(0xFFC5A5FF))
                    Text(event.title, color = Color.White, maxLines = 1)
                    Text(event.subtitle, color = Color.White, maxLines = 1)
                }
            }
        }
    }
}
