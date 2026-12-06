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
    Column(Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.padding(12.dp)) {
            Text("Sports", Modifier.clickable { sports = true }.padding(12.dp))
            Text("Entertainment", Modifier.clickable { sports = false }.padding(12.dp))
        }
        Box(Modifier.weight(1f)) {
            if (sports) RefreshingSportsHome(dashboard, emptyList(), emptyList(), {})
            else entertainment()
        }
    }
}
