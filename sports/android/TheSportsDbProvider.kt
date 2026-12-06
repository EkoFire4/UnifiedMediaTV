package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.ZoneOffset
import java.time.Duration
import java.time.LocalDateTime
import org.json.JSONObject

class TheSportsDbProvider(
    private val apiKey: String,
    private val getJson: suspend (String) -> String
) : SportsProvider {
    override val id = "thesportsdb"
    private val sports = mapOf("football" to "Soccer", "basketball" to "Basketball", "mma" to "Fighting", "boxing" to "Fighting", "motorsport" to "Motorsport", "cricket" to "Cricket", "ice_hockey" to "Ice Hockey")
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        require(from < until && Duration.between(from, until) <= Duration.ofDays(7))
        require(apiKey.matches(Regex("[A-Za-z0-9_-]+")))
        val category = sports[sport] ?: return emptyList()
        val result = mutableListOf<ProviderEvent>()
        var day = from.atZone(ZoneOffset.UTC).toLocalDate()
        val last = until.minusNanos(1).atZone(ZoneOffset.UTC).toLocalDate()
        while (!day.isAfter(last)) {
            val encoded = java.net.URLEncoder.encode(category, "UTF-8")
            val root = JSONObject(getJson("https://www.thesportsdb.com/api/v1/json/$apiKey/eventsday.php?d=$day&s=$encoded"))
            val events = root.optJSONArray("events")
            if (events != null) for (i in 0 until events.length()) {
                val e = events.optJSONObject(i) ?: continue
                val eventId = e.optString("idEvent")
                val title = e.optString("strEvent")
                if (sport == "boxing" || sport == "mma") {
                    val label = (e.optString("strLeague") + " " + title).lowercase(java.util.Locale.ROOT)
                    val boxing = Regex("\\bboxing\\b|\\bwbc\\b|\\bwba\\b|\\bwbo\\b|\\bibf\\b").containsMatchIn(label)
                    val mma = Regex("\\bmma\\b|\\bufc\\b|\\bbellator\\b|\\bpfl\\b").containsMatchIn(label)
                    if (sport == "boxing" && (!boxing || mma)) continue
                    if (sport == "mma" && (!mma || boxing)) continue
                }
                val timestamp = e.optString("strTimestamp")
                val kickoff = runCatching { Instant.parse(timestamp) }.getOrNull()
                    ?: runCatching { LocalDateTime.parse(timestamp).toInstant(ZoneOffset.UTC) }.getOrNull()
                    ?: continue
                if (eventId.isBlank() || title.isBlank() || kickoff < from || kickoff >= until) continue
                fun field(key: String): String? = if (e.isNull(key)) null else e.optString(key).takeIf { it.isNotBlank() }
                val artwork = listOf("strThumb", "strPoster", "strFanart").firstNotNullOfOrNull { field(it)?.takeIf { url -> url.startsWith("https://") } }
                result += ProviderEvent(id, eventId, sport, e.optString("strLeague"), title, kickoff, field("strHomeTeam"), field("strAwayTeam"), artwork)
            }
            day = day.plusDays(1)
        }
        return result.distinctBy { it.externalId }.sortedBy { it.kickoff }
    }
}
