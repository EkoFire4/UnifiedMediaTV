package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import org.json.JSONArray

class OpenF1Provider(private val getJson: suspend (String) -> String) : SportsProvider {
    override val id = "openf1"
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        if (sport != "motorsport" && sport != "formula1") return emptyList()
        require(from < until && Duration.between(from, until) <= Duration.ofDays(14))
        val start = java.net.URLEncoder.encode(from.toString(), "UTF-8")
        val end = java.net.URLEncoder.encode(until.toString(), "UTF-8")
        val items = JSONArray(getJson("https://api.openf1.org/v1/sessions?date_start%3E=$start&date_start%3C=$end"))
        return (0 until items.length()).mapNotNull { i ->
            val e = items.optJSONObject(i) ?: return@mapNotNull null
            val kickoff = runCatching { java.time.OffsetDateTime.parse(e.optString("date_start")).toInstant() }.getOrNull() ?: return@mapNotNull null
            val key = e.optString("session_key")
            val session = e.optString("session_name")
            val location = e.optString("location")
            if (key.isBlank() || session.isBlank() || kickoff < from || kickoff >= until) return@mapNotNull null
            ProviderEvent(id, key, sport, "Formula 1", listOf(location, session).filter { it.isNotBlank() }.joinToString(" · "), kickoff)
        }.distinctBy { it.externalId }
    }
}
