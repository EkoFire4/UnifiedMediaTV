package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import org.json.JSONArray

class OpenLigaDbProvider(
    private val getJson: suspend (String) -> String,
    private val leagues: List<String> = listOf("bl1", "bl2", "bl3")
) : SportsProvider {
    override val id = "openligadb"
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        if (sport != "football") return emptyList()
        require(from < until && Duration.between(from, until) <= Duration.ofDays(14))
        val results = mutableListOf<ProviderEvent>()
        for (league in leagues.distinct()) {
            require(league.matches(Regex("[a-zA-Z0-9_-]+")))
            val items = JSONArray(getJson("https://api.openligadb.de/getmatchdata/$league"))
            for (i in 0 until items.length()) {
                val e = items.optJSONObject(i) ?: continue
                val kickoff = runCatching { java.time.OffsetDateTime.parse(e.optString("matchDateTimeUTC")).toInstant() }.getOrNull() ?: continue
                val key = e.optString("matchID")
                val home = e.optJSONObject("team1")?.optString("teamName").orEmpty()
                val away = e.optJSONObject("team2")?.optString("teamName").orEmpty()
                if (key.isBlank() || home.isBlank() || away.isBlank() || kickoff < from || kickoff >= until) continue
                results += ProviderEvent(id, key, sport, e.optString("leagueName"), "$home vs $away", kickoff, home, away)
            }
        }
        return results.distinctBy { it.externalId }.sortedBy { it.kickoff }
    }
}
