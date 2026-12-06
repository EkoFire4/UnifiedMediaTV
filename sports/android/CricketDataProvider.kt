package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import org.json.JSONObject

// Transport supplies the API credential securely; never log authenticated URLs.
class CricketDataProvider(private val getJson: suspend (String) -> String) : SportsProvider {
    override val id = "cricketdata"
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        if (sport != "cricket") return emptyList()
        require(from < until && Duration.between(from, until) <= Duration.ofDays(14))
        val result = mutableListOf<ProviderEvent>()
        for (page in 0 until 5) {
            val root = JSONObject(getJson("https://api.cricapi.com/v1/matches?offset=${page * 25}"))
            require(root.optString("status") == "success") { "CricketData request unsuccessful" }
            val items = root.getJSONArray("data")
            for (i in 0 until items.length()) {
                val e = items.optJSONObject(i) ?: continue
                val raw = e.optString("dateTimeGMT")
                val kickoff = runCatching { java.time.LocalDateTime.parse(raw).toInstant(java.time.ZoneOffset.UTC) }.getOrElse {
                    runCatching { Instant.parse(raw) }.getOrNull()
                } ?: continue
                val key = e.optString("id")
                val title = e.optString("name")
                if (key.isBlank() || title.isBlank() || kickoff < from || kickoff >= until) continue
                val teams = e.optJSONArray("teams")
                result += ProviderEvent(id, key, sport, e.optString("matchType"), title, kickoff, teams?.optString(0), teams?.optString(1))
            }
            if (items.length() < 25) break
        }
        return result.distinctBy { it.externalId }.sortedBy { it.kickoff }
    }
}
