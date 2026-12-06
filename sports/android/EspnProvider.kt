package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.Duration
import org.json.JSONObject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.sync.withPermit

class EspnProvider(private val getJson: suspend (String) -> String) : SportsProvider {
    override val id = "espn"
    private fun image(value: String?): String? = value?.takeIf { it.startsWith("https://") }
    private val routes = mapOf(
        "football" to "soccer/eng.1",
        "basketball" to "basketball/nba",
        "american_football" to "football/nfl",
        "baseball" to "baseball/mlb",
        "ice_hockey" to "hockey/nhl",
        "mma" to "mma/ufc"
    )
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> {
        require(from < until && Duration.between(from, until) <= Duration.ofDays(14))
        val selectedRoutes = if (sport == "football") listOf("soccer/eng.1", "soccer/esp.1", "soccer/ger.1", "soccer/ita.1", "soccer/fra.1", "soccer/uefa.champions") else listOf(routes[sport] ?: return emptyList())
        return kotlinx.coroutines.supervisorScope {
            val limit = kotlinx.coroutines.sync.Semaphore(3)
            val results = selectedRoutes.map { route -> async {
                limit.withPermit {
                    try { loadRoute(sport, route, from, until) }
                    catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
                    catch (failure: Exception) { null }
                }
            } }.awaitAll()
            check(results.any { it != null }) { "All ESPN competition requests failed" }
            results.filterNotNull().flatten().distinctBy { it.externalId }
        }
    }
    private suspend fun loadRoute(sport: String, route: String, from: Instant, until: Instant): List<ProviderEvent> {
        val fmt = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC)
        val dates = fmt.format(from) + "-" + fmt.format(until)
        val root = JSONObject(getJson("https://site.api.espn.com/apis/site/v2/sports/$route/scoreboard?dates=$dates&limit=100"))
        val league = root.optJSONArray("leagues")?.optJSONObject(0)?.optString("name").orEmpty()
        val leagueLogo = image(root.optJSONArray("leagues")?.optJSONObject(0)?.optJSONArray("logos")?.optJSONObject(0)?.optString("href"))
        val items = root.optJSONArray("events") ?: return emptyList()
        return (0 until items.length()).mapNotNull { index ->
            val item = items.optJSONObject(index) ?: return@mapNotNull null
            val eventId = item.optString("id")
            val title = item.optString("name")
            val kickoff = runCatching { Instant.parse(item.optString("date")) }.getOrNull() ?: return@mapNotNull null
            if (eventId.isBlank() || title.isBlank() || kickoff < from || kickoff >= until) return@mapNotNull null
            val teams = item.optJSONArray("competitions")?.optJSONObject(0)?.optJSONArray("competitors")
            var home: String? = null
            var away: String? = null
            var homeCrest: String? = null
            var awayCrest: String? = null
            if (teams != null) for (i in 0 until teams.length()) {
                val team = teams.optJSONObject(i) ?: continue
                val name = team.optJSONObject("team")?.optString("displayName")?.takeIf { it.isNotBlank() }
                val crest = image(team.optJSONObject("team")?.optString("logo"))
                when (team.optString("homeAway")) {
                    "home" -> { home = name; homeCrest = crest }
                    "away" -> { away = name; awayCrest = crest }
                }
            }
            val type = item.optJSONObject("status")?.optJSONObject("type")
            val statusName = type?.optString("name").orEmpty()
            val status = when {
                statusName.contains("POSTPONED") -> EventStatus.POSTPONED
                statusName.contains("CANCEL") -> EventStatus.CANCELLED
                type?.optBoolean("completed") == true -> EventStatus.COMPLETED
                type?.optString("state") == "in" -> EventStatus.LIVE
                type?.optString("state") == "pre" -> EventStatus.UPCOMING
                else -> EventStatus.UNKNOWN
            }
            ProviderEvent(id, eventId, sport, league, title, kickoff, home, away, homeCrestUrl = homeCrest, awayCrestUrl = awayCrest, competitionLogoUrl = leagueLogo, status = status)
        }
    }
}
