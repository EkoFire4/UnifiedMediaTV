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
fun SportsHomeEntry(entertainment: @Composable () -> Unit) {
    var sports by remember { mutableStateOf(true) }
    val dashboard = remember {
        SportsDashboard(SportsProviderRegistry(listOf(EspnProvider { url ->
            withContext(Dispatchers.IO) {
                val connection = java.net.URL(url).openConnection() as javax.net.ssl.HttpsURLConnection
                connection.connectTimeout = 8000
                connection.readTimeout = 8000
                try { connection.inputStream.bufferedReader().use { it.readText() } }
                finally { connection.disconnect() }
            }
        })))
    }
    var expanded by remember { mutableStateOf(true) }
    val motion = android.os.Build.VERSION.SDK_INT < 26 || android.animation.ValueAnimator.areAnimatorsEnabled()
    Row(Modifier.fillMaxSize()) {
        com.ekofire4.unifiedmediatv.interfaceui.VeloraSidebar(
            items = listOf(
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("toggle", "Menu", "☰"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("sports", "Sports", "S"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("entertainment", "Entertainment", "E")
            ),
            selectedId = if (sports) "sports" else "entertainment",
            expanded = expanded, motionEnabled = motion,
            onSelect = { when (it) { "toggle" -> expanded = !expanded; "sports" -> sports = true; "entertainment" -> sports = false } }
        )
        Box(Modifier.weight(1f)) {
            if (sports) RefreshingSportsHome(dashboard, emptyList(), emptyList(), {}, motionEnabled = motion)
            else entertainment()
        }
    }
}
