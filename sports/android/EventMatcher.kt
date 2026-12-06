package com.ekofire4.unifiedmediatv.sports

import java.text.Normalizer
import java.time.Duration
import java.time.OffsetDateTime
import java.util.Locale

data class SportsFixture(val kickoff: OffsetDateTime, val homeAliases: List<String>, val awayAliases: List<String>)
data class GuideProgramme(val channelId: String, val title: String, val start: OffsetDateTime, val end: OffsetDateTime)

object EventMatcher {
    private fun normalize(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFKD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), " ").trim()

    private fun containsTeam(title: String, aliases: List<String>): Boolean {
        val normalizedTitle = " ${normalize(title)} "
        return aliases.map(::normalize).any { it.isNotEmpty() && normalizedTitle.contains(" $it ") }
    }

    fun match(fixture: SportsFixture, programmes: List<GuideProgramme>): List<GuideProgramme> {
        val kickoff = fixture.kickoff.toInstant()
        return programmes.filter {
            val start = it.start.toInstant()
            val end = it.end.toInstant()
            end > start && kickoff >= start.minusSeconds(900) && kickoff < end &&
                containsTeam(it.title, fixture.homeAliases) && containsTeam(it.title, fixture.awayAliases)
        }.sortedBy { Duration.between(kickoff, it.start.toInstant()).abs() }
    }
}
