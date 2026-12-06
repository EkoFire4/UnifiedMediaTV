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
    private val sports = listOf("football", "mma", "boxing", "motorsport", "basketball", "cricket", "american_football", "baseball", "ice_hockey")
    fun observe(): kotlinx.coroutines.flow.Flow<SportsDashboardState> = kotlinx.coroutines.flow.flow {
        while (true) {
            val now = Instant.now()
            val bucket = Instant.ofEpochSecond(now.epochSecond / 300 * 300)
            emit(load(bucket))
            kotlinx.coroutines.delay(300_000)
        }
    }

    suspend fun load(now: Instant): SportsDashboardState = coroutineScope {
        val limit = Semaphore(3)
        val until = now.plus(Duration.ofDays(7))
        val batches = sports.map { sport ->
            async { limit.withPermit {
                val future = registry.load(sport, now, until)
                val recent = registry.load(sport, now.minus(Duration.ofHours(12)), now)
                ProviderBatch(future.events + recent.events.filter { it.status == EventStatus.LIVE }, future.unavailable + recent.unavailable)
            } }
        }.awaitAll()
        val events = batches.flatMap { it.events }.distinctBy { Triple(it.provider, it.sport, it.externalId) }.sortedBy { it.kickoff }
        val live = events.filter { it.status == EventStatus.LIVE }
        val upcoming = events.filter { it.kickoff >= now && (it.status == EventStatus.UPCOMING || it.status == EventStatus.UNKNOWN) }
        val featured = (live + upcoming.filter { it.kickoff < now.plus(Duration.ofHours(24)) })
            .sortedWith(compareBy<ProviderEvent> { it.status != EventStatus.LIVE }.thenBy { it.artworkUrl == null }.thenBy { it.kickoff }).take(8)
        val sections = sports.filterNot { it == "mma" || it == "boxing" }.mapNotNull { sport ->
            val fixtures = upcoming.filter { it.sport == sport }.take(30)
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
        val fights = (live + upcoming).filter { it.sport == "mma" || it.sport == "boxing" }.take(30)
        val major = (live + upcoming).filter { event ->
            val league = event.competition.lowercase(java.util.Locale.ROOT)
            event.sport == "mma" || event.sport == "boxing" ||
                league.contains("champions league") || league.contains("world cup") ||
                league.contains("formula 1") || league.contains("super bowl")
        }.take(20)
        val highlights = buildList {
            if (live.isNotEmpty()) add(SportsDashboardSection("live", "Live Now", live.take(30)))
            if (major.isNotEmpty()) add(SportsDashboardSection("major", "Major Events", major))
            if (fights.isNotEmpty()) add(SportsDashboardSection("fights", "Fight Night", fights))
        }
        SportsDashboardState(featured, highlights + sections, batches.flatMap { it.unavailable }.toSet())
    }
}
