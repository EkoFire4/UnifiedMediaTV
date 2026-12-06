package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import java.time.Duration
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class SportsDashboardSection(val id: String, val title: String, val events: List<ProviderEvent>)
data class SportsDashboardState(
    val featured: List<ProviderEvent>,
    val sections: List<SportsDashboardSection>,
    val unavailableProviders: Set<String>
)

class SportsDashboard(private val registry: SportsProviderRegistry) {
    private val sports = listOf("football", "mma", "motorsport", "basketball", "cricket", "american_football", "baseball", "ice_hockey")
    suspend fun load(now: Instant): SportsDashboardState = coroutineScope {
        val limit = Semaphore(3)
        val until = now.plus(Duration.ofDays(7))
        val batches = sports.map { sport ->
            async { limit.withPermit { registry.load(sport, now, until) } }
        }.awaitAll()
        val events = batches.flatMap { it.events }.distinctBy { Triple(it.provider, it.sport, it.externalId) }.sortedBy { it.kickoff }
        val featured = events.filter { it.kickoff < now.plus(Duration.ofHours(24)) }
            .sortedWith(compareBy<ProviderEvent> { it.artworkUrl == null }.thenBy { it.kickoff }).take(8)
        val sections = sports.mapNotNull { sport ->
            val fixtures = events.filter { it.sport == sport }.take(30)
            if (fixtures.isEmpty()) null else SportsDashboardSection(
                sport,
                when (sport) {
                    "mma" -> "Fight Night"
                    "motorsport" -> "Motorsport"
                    "american_football" -> "American Football"
                    "ice_hockey" -> "Ice Hockey"
                    else -> sport.replaceFirstChar { it.uppercase() }
                },
                fixtures
            )
        }
        SportsDashboardState(featured, sections, batches.flatMap { it.unavailable }.toSet())
    }
}
