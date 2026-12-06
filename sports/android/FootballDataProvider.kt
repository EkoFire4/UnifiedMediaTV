package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import java.time.ZoneOffset
import org.json.JSONObject

class FootballDataProvider(private val getJson: suspend (String) -> String) : SportsProvider {
    override val id = "football-data"
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        if (sport != "football") return emptyList()
        require(from < until && Duration.between(from, until) <= Duration.ofDays(7))
        val start = from.atZone(ZoneOffset.UTC).toLocalDate()
        val end = until.minusNanos(1).atZone(ZoneOffset.UTC).toLocalDate()
        val root = JSONObject(getJson("https://api.football-data.org/v4/matches?dateFrom=$start&dateTo=$end"))
        val items = root.getJSONArray("matches")
        return (0 until items.length()).mapNotNull { i ->
            val e = items.optJSONObject(i) ?: return@mapNotNull null
            val kickoff = runCatching { Instant.parse(e.optString("utcDate")) }.getOrNull() ?: return@mapNotNull null
            val eventId = e.optString("id")
            val home = e.optJSONObject("homeTeam")?.optString("name").orEmpty()
            val away = e.optJSONObject("awayTeam")?.optString("name").orEmpty()
            if (eventId.isBlank() || home.isBlank() || away.isBlank() || kickoff < from || kickoff >= until) return@mapNotNull null
            ProviderEvent(id, eventId, sport, e.optJSONObject("competition")?.optString("name").orEmpty(), "$home vs $away", kickoff, home, away)
        }
    }
}
