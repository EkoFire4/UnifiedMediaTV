package com.ekofire4.unifiedmediatv.sports

import java.time.Duration
import java.text.Normalizer
import java.util.Locale

object EventEnrichment {
    private fun key(value: String?): String = Normalizer.normalize(value.orEmpty(), Normalizer.Form.NFKD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), " ").trim()

    // Explicit, competition-scoped aliases only; never fuzzy-match unrelated clubs.
    private val competitions = mapOf(
        "english premier league" to "england premier league",
        "premier league" to "england premier league",
        "eng 1" to "england premier league",
        "german bundesliga" to "germany bundesliga",
        "bundesliga" to "germany bundesliga",
        "uefa champions league" to "uefa champions league"
    )
    private val englishTeams = mapOf(
        "man utd" to "manchester united",
        "man united" to "manchester united",
        "man city" to "manchester city",
        "spurs" to "tottenham hotspur",
        "tottenham" to "tottenham hotspur",
        "wolves" to "wolverhampton wanderers",
        "newcastle" to "newcastle united",
        "brighton" to "brighton and hove albion",
        "brighton hove albion" to "brighton and hove albion"
    )
    private fun competition(e: ProviderEvent): String {
        val raw = key(e.competition)
        return if (key(e.sport) == "football") competitions[raw] ?: raw else raw
    }
    private fun team(value: String?, competition: String): String {
        val raw = key(value)
        return if (competition == "england premier league") englishTeams[raw] ?: raw else raw
    }

    private fun compatible(a: ProviderEvent, b: ProviderEvent): Boolean {
        if (a.provider == b.provider || key(a.sport) != key(b.sport)) return false
        val league = competition(a)
        if (league.isEmpty() || league != competition(b)) return false
        if (Duration.between(a.kickoff, b.kickoff).abs() > Duration.ofMinutes(10)) return false
        val home = team(a.home, league)
        val away = team(a.away, league)
        return home.isNotEmpty() && away.isNotEmpty() && home == team(b.home, league) && away == team(b.away, league)
    }

    fun merge(events: List<ProviderEvent>): List<ProviderEvent> {
        val unique = events.distinctBy { it.provider to it.externalId }
        val primary = unique.filter { it.provider == "espn" }
        val secondary = unique.filter { it.provider != "espn" }
        val consumed = mutableSetOf<Pair<String, String>>()
        val enriched = primary.map { event ->
            val matches = secondary.filter { candidate ->
                compatible(event, candidate) && primary.count { compatible(it, candidate) } == 1
            }.groupBy { it.provider }.values.filter { it.size == 1 }.flatten()
            matches.forEach { consumed += it.provider to it.externalId }
            val artworkSources = matches.sortedWith(compareBy<ProviderEvent> { if (it.provider == "thesportsdb") 0 else 1 }.thenBy { it.provider })
            fun safeUrl(url: String?): String? = url?.takeIf { it.startsWith("https://") && it.length > 8 }
            event.copy(
                artworkUrl = safeUrl(event.artworkUrl) ?: artworkSources.firstNotNullOfOrNull { safeUrl(it.artworkUrl) },
                homeCrestUrl = safeUrl(event.homeCrestUrl) ?: artworkSources.firstNotNullOfOrNull { safeUrl(it.homeCrestUrl) },
                awayCrestUrl = safeUrl(event.awayCrestUrl) ?: artworkSources.firstNotNullOfOrNull { safeUrl(it.awayCrestUrl) },
                competitionLogoUrl = safeUrl(event.competitionLogoUrl) ?: artworkSources.firstNotNullOfOrNull { safeUrl(it.competitionLogoUrl) }
            )
        }
        return (enriched + secondary.filter { (it.provider to it.externalId) !in consumed }).sortedBy { it.kickoff }
    }
}
