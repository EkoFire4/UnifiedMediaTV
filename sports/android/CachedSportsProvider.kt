package com.ekofire4.unifiedmediatv.sports

import java.time.Instant
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class CachedSportsProvider(
    private val upstream: SportsProvider,
    private val elapsedMillis: () -> Long = { android.os.SystemClock.elapsedRealtime() },
    private val ttlMillis: Long = 300_000L,
    private val maxEntries: Int = 32
) : SportsProvider {
    override val id: String get() = upstream.id
    private data class Key(val sport: String, val from: Instant, val until: Instant)
    private data class Entry(val stored: Long, val events: List<ProviderEvent>)
    private val lock = Mutex()
    private val cache = LinkedHashMap<Key, Entry>(16, 0.75f, true)
    init { require(ttlMillis > 0 && maxEntries > 0) }
    override suspend fun events(sport: String, from: Instant, until: Instant): List<ProviderEvent> = lock.withLock {
        val key = Key(sport, from, until)
        val now = elapsedMillis()
        val previous = cache[key]
        if (previous != null && now - previous.stored in 0 until ttlMillis) return@withLock previous.events.toList()
        val fresh = upstream.events(sport, from, until).toList()
        cache[key] = Entry(elapsedMillis(), fresh)
        while (cache.size > maxEntries) cache.remove(cache.keys.first())
        fresh.toList()
    }
    suspend fun invalidate() = lock.withLock { cache.clear() }
}
