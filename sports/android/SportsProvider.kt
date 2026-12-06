package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withTimeoutOrNull

enum class EventStatus { UNKNOWN, UPCOMING, LIVE, COMPLETED, POSTPONED, CANCELLED }

data class ProviderEvent(
    val provider: String,
    val externalId: String,
    val sport: String,
    val competition: String,
    val title: String,
    val kickoff: Instant,
    val home: String? = null,
    val away: String? = null,
    val artworkUrl: String? = null,
    val homeCrestUrl: String? = null,
    val awayCrestUrl: String? = null,
    val competitionLogoUrl: String? = null,
    val status: EventStatus = EventStatus.UNKNOWN
)

interface SportsProvider {
    val id: String
    suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent>
}

data class ProviderBatch(val events: List<ProviderEvent>, val unavailable: Set<String>)

class SportsProviderRegistry(providers: List<SportsProvider>) {
    private val providers = providers.map { CachedSportsProvider(it) }
    suspend fun load(sport: String, from: Instant, until: Instant): ProviderBatch {
        require(from < until)
        return supervisorScope {
            val batches = providers.map { provider ->
                async {
                    try {
                        val events = withTimeoutOrNull(25_000L) {
                            provider.events(sport, from, until).filter {
                                it.provider == provider.id && it.sport == sport &&
                                    it.kickoff >= from && it.kickoff < until
                            }
                        }
                        ProviderBatch(events.orEmpty(), if (events == null) setOf(provider.id) else emptySet())
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (failure: Exception) {
                        ProviderBatch(emptyList(), setOf(provider.id))
                    }
                }
            }.awaitAll()
            ProviderBatch(
                EventEnrichment.merge(batches.flatMap { it.events }),
                batches.flatMap { it.unavailable }.toSet()
            )
        }
    }
}
