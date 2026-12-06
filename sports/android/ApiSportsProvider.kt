package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import java.time.ZoneOffset
import org.json.JSONObject

class ApiSportsProvider(private val getJson: suspend (String) -> String) : SportsProvider {
    override val id = "api-sports"
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        if (sport != "football") return emptyList()
        require(from < until && Duration.between(from, until) <= Duration.ofDays(7))
        val start = from.atZone(ZoneOffset.UTC).toLocalDate()
        val end = until.minusNanos(1).atZone(ZoneOffset.UTC).toLocalDate()
        val root = JSONObject(getJson("https://v3.football.api-sports.io/fixtures?from=$start&to=$end&timezone=UTC"))
        require((root.optJSONObject("errors")?.length() ?: 0) == 0)
        val items = root.optJSONArray("response") ?: return emptyList()
        return (0 until items.length()).mapNotNull { i ->
            val e = items.optJSONObject(i) ?: return@mapNotNull null
            val fixture = e.optJSONObject("fixture") ?: return@mapNotNull null
            val kickoff = runCatching { java.time.OffsetDateTime.parse(fixture.optString("date")).toInstant() }.getOrNull() ?: return@mapNotNull null
            val eventId = fixture.optString("id")
            val teams = e.optJSONObject("teams") ?: return@mapNotNull null
            val home = teams.optJSONObject("home")?.optString("name").orEmpty()
            val away = teams.optJSONObject("away")?.optString("name").orEmpty()
            if (eventId.isBlank() || home.isBlank() || away.isBlank() || kickoff < from || kickoff >= until) return@mapNotNull null
            ProviderEvent(id, eventId, sport, e.optJSONObject("league")?.optString("name").orEmpty(), "$home vs $away", kickoff, home, away)
        }
    }
}
