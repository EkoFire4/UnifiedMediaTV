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
fun SportsHomeEntry(onNavigate: (String) -> Unit = {}, entertainment: @Composable (String, (@Composable (List<SpotlightItem>) -> Unit)?) -> Unit) {
    var section by remember { mutableStateOf("entertainment") }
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
    val profileModel: com.nuvio.tv.ui.screens.profile.ProfileSelectionViewModel = androidx.hilt.navigation.compose.hiltViewModel()
    val profiles by profileModel.profiles.collectAsState()
    val activeId by profileModel.activeProfileId.collectAsState()
    val avatars by profileModel.avatarCatalog.collectAsState()
    val activeProfile = profiles.firstOrNull { it.id == activeId }
    Row(Modifier.fillMaxSize()) {
        com.ekofire4.unifiedmediatv.interfaceui.VeloraSidebar(
            profileHeader = {
                activeProfile?.let { profile ->
                    Row(Modifier.fillMaxWidth().clickable { onNavigate("profiles") }.padding(4.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        com.nuvio.tv.ui.components.ProfileAvatarCircle(name = profile.name, colorHex = profile.avatarColorHex, size = 32.dp, avatarImageUrl = avatars.firstOrNull { it.id == profile.avatarId }?.imageUrl)
                        if (expanded) { Spacer(Modifier.width(8.dp)); Text(profile.name, maxLines = 1) }
                    }
                }
            },
            items = listOf(
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("entertainment", "Home", "⌂"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("sports", "Sports", "S"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("movies", "Movies", "M"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("series", "Series", "T"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("discover", "Discover", "D"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("library", "Library", "L"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("search", "Search", "⌕"),
                com.ekofire4.unifiedmediatv.interfaceui.VeloraNavItem("settings", "Settings", "⚙"),
            ),
            selectedId = section,
            expanded = expanded, motionEnabled = motion,
            onSelect = { when (it) { "toggle" -> { expanded = !expanded; preferences.edit().putBoolean("sidebar_expanded", expanded).apply() }; "motion" -> { animations = !animations; preferences.edit().putBoolean("animations", animations).apply() }; "sports", "entertainment", "movies", "series" -> section = it; else -> onNavigate(it) } }
        )
        Box(Modifier.weight(1f)) {
            if (section == "sports") RefreshingSportsHome(dashboard, emptyList(), emptyList(), {}, motionEnabled = motion)
            else if (section == "entertainment") {
                entertainment(section) { highlights ->
                    HomeSportsSpotlight(dashboard, motionEnabled = motion, onSports = { section = "sports" }, entertainment = highlights)
                }
            } else entertainment(section, null)
        }
    }
}
