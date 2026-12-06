package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import kotlinx.coroutines.CancellationException

data class ProviderEvent(
    val provider: String,
    val externalId: String,
    val sport: String,
    val competition: String,
    val title: String,
    val kickoff: Instant,
    val home: String? = null,
    val away: String? = null,
    val artworkUrl: String? = null
)

interface SportsProvider {
    val id: String
    suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent>
}

data class ProviderBatch(val events: List<ProviderEvent>, val unavailable: Set<String>)

class SportsProviderRegistry(private val providers: List<SportsProvider>) {
    suspend fun load(sport: String, from: Instant, until: Instant): ProviderBatch {
        require(from < until)
        val events = mutableListOf<ProviderEvent>()
        val unavailable = mutableSetOf<String>()
        for (provider in providers) {
            try {
                events += provider.events(sport, from, until).filter {
                    it.provider == provider.id && it.kickoff >= from && it.kickoff < until
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (failure: Exception) {
                unavailable += provider.id
            }
        }
        return ProviderBatch(events.distinctBy { it.provider to it.externalId }.sortedBy { it.kickoff }, unavailable)
    }
}
