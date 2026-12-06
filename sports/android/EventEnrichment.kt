package com.ekofire4.unifiedmediatv.sports

import java.time.Duration
import java.text.Normalizer
import java.util.Locale

object EventEnrichment {
    private fun key(value: String?): String = Normalizer.normalize(value.orEmpty(), Normalizer.Form.NFKD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), " ").trim()

    private fun compatible(a: ProviderEvent, b: ProviderEvent): Boolean {
        if (a.provider == b.provider || key(a.sport) != key(b.sport)) return false
        if (key(a.competition).isEmpty() || key(a.competition) != key(b.competition)) return false
        if (Duration.between(a.kickoff, b.kickoff).abs() > Duration.ofMinutes(10)) return false
        val home = key(a.home)
        val away = key(a.away)
        return home.isNotEmpty() && away.isNotEmpty() && home == key(b.home) && away == key(b.away)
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
            event.copy(artworkUrl = event.artworkUrl ?: matches.sortedBy { if (it.provider == "thesportsdb") 0 else 1 }
                .firstNotNullOfOrNull { it.artworkUrl })
        }
        return (enriched + secondary.filter { (it.provider to it.externalId) !in consumed }).sortedBy { it.kickoff }
    }
}
