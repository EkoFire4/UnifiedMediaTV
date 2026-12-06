package com.ekofire4.unifiedmediatv.sports

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun SportsDashboardScreen(state: SportsDashboardState, onEvent: (ProviderEvent) -> Unit, modifier: Modifier = Modifier, motionEnabled: Boolean = true) {
    LazyColumn(modifier = modifier.fillMaxSize().background(Color(0xFF090811)),
        contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        if (state.featured.isNotEmpty()) {
            item { Text("Featured events", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold) }
            item { FixtureRow(state.featured, true, onEvent, motionEnabled) }
        }
        items(state.sections, key = { it.id }) { section ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(section.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                FixtureRow(section.events, false, onEvent, motionEnabled)
            }
        }
        if (state.sections.isEmpty() && state.featured.isEmpty()) {
            item { Text("No upcoming fixtures available", color = Color.White) }
        }
        if (state.unavailableProviders.isNotEmpty()) {
            item { Text("Some sports sources are temporarily unavailable", color = Color(0xFFB9B3C8)) }
        }
    }
}

@Composable
private fun FixtureRow(events: List<ProviderEvent>, featured: Boolean, onEvent: (ProviderEvent) -> Unit, motionEnabled: Boolean) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(events, key = { "${it.provider}:${it.sport}:${it.externalId}" }) { event ->
            var focused by remember { mutableStateOf(false) }
            val shape = RoundedCornerShape(16.dp)
            val time = remember(event.kickoff) {
                DateTimeFormatter.ofPattern("EEE d MMM · HH:mm").withZone(ZoneId.systemDefault()).format(event.kickoff)
            }
            val scale by animateFloatAsState(if (focused && motionEnabled) 1.035f else 1f, tween(if (motionEnabled) 140 else 0), label = "fixtureFocus")
            Box(
                modifier = Modifier.width(if (featured) 340.dp else 240.dp)
                    .height(if (featured) 180.dp else 144.dp)
                    .onFocusChanged { focused = it.isFocused }
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(shape).background(Color(0xFF211A32))
                    .border(if (focused) 2.dp else 0.dp, if (focused) Color(0xFFB58AFF) else Color.Transparent, shape)
                    .clickable { onEvent(event) }
            ) {
                event.artworkUrl?.takeIf { it.startsWith("https://") }?.let {
                    AsyncImage(model = it, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
                }
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0xB0090811), Color(0xF0090811)))))
                Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOfNotNull(event.homeCrestUrl, event.awayCrestUrl, event.competitionLogoUrl).filter { it.startsWith("https://") }.forEach {
                        AsyncImage(model = it, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(30.dp))
                    }
                }
                Text(event.competition, color = Color(0xFFD8C4FF), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(event.title, color = Color.White, fontSize = if (featured) 23.sp else 18.sp,
                    fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (event.status == EventStatus.LIVE) LiveIndicator(motionEnabled) else Text(time, color = Color(0xFFE1D9EF), fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
private fun LiveIndicator(motionEnabled: Boolean) {
    var bright by remember { mutableStateOf(true) }
    LaunchedEffect(motionEnabled) {
        bright = true
        if (motionEnabled) {
            while (true) {
                kotlinx.coroutines.delay(800)
                bright = !bright
            }
        }
    }
    val alpha by animateFloatAsState(if (bright) 1f else 0.45f, tween(if (motionEnabled) 650 else 0), label = "livePulse")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).graphicsLayer { this.alpha = alpha }.background(Color(0xFFFF5252), androidx.compose.foundation.shape.CircleShape))
        Text("LIVE", color = Color(0xFFFF7777), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
