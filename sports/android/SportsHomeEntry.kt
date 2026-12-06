package com.ekofire4.unifiedmediatv.sports

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.foundation.clickable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SportsHomeEntry(onNavigate: (String) -> Unit = {}, entertainment: @Composable (String) -> Unit) {
    var section by remember { mutableStateOf("sports") }
    val dashboard = remember {
        val transport: suspend (String) -> String = { url ->
            withContext(Dispatchers.IO) {
                val connection = java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                try { connection.inputStream.bufferedReader().use { it.readText() } }
                finally { connection.disconnect() }
            }
        }
        SportsDashboard(SportsProviderRegistry(listOf(EspnProvider(transport), OpenLigaDbProvider(transport), OpenF1Provider(transport))))
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("velora_interface", android.content.Context.MODE_PRIVATE) }
    var expanded by remember { mutableStateOf(preferences.getBoolean("sidebar_expanded", true)) }
    var animations by remember { mutableStateOf(preferences.getBoolean("animations", true)) }
    val motion = animations && (android.os.Build.VERSION.SDK_INT < 26 || android.animation.ValueAnimator.areAnimatorsEnabled())
    Row(Modifier.fillMaxSize()) {
        com.ekofire4.unifiedmediatv.interfaceui.VeloraSidebar(
            items = listOf(
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("toggle", "Menu", "☰"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("sports", "Sports", "S"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("entertainment", "Entertainment", "E"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("movies", "Movies", "M"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("series", "Series", "T"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("discover", "Discover", "D"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("library", "Library", "L"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("search", "Search", "⌕"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("settings", "Settings", "⚙"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("trailers", "Trailer settings", "▶"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("motion", if (animations) "Motion on" else "Motion off", "M")
            ),
            selectedId = section,
            expanded = expanded, motionEnabled = motion,
            onSelect = { when (it) { "toggle" -> { expanded = !expanded; preferences.edit().putBoolean("sidebar_expanded", expanded).apply() }; "motion" -> { animations = !animations; preferences.edit().putBoolean("animations", animations).apply() }; "sports", "entertainment", "movies", "series" -> section = it; else -> onNavigate(it) } }
        )
        Box(Modifier.weight(1f)) {
            if (section == "sports") RefreshingSportsHome(dashboard, emptyList(), emptyList(), {}, motionEnabled = motion)
            else entertainment(section)
        }
    }
}
