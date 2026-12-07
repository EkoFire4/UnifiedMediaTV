package com.ekofire4.unifiedmediatv.live

/**
 * Pure Live TV logic for Velora: no Android, Room or OwnTV types, so it is unit-tested with kotlinc in CI.
 * The Compose screen maps OwnTV Core entities onto these plain types.
 */

enum class SourceKind { M3U, XTREAM, STALKER }

data class SourceInput(
    val kind: SourceKind,
    val name: String = "",
    val url: String = "",
    val username: String = "",
    val password: String = "",
    val mac: String = "",
)

sealed interface SourceCheck {
    data object Valid : SourceCheck
    data class Invalid(val field: String, val reason: String) : SourceCheck
}

private val MAC_RE = Regex("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$")

/** Validates user input before any network call. Never logs or echoes secrets. */
fun validateSource(input: SourceInput): SourceCheck {
    val url = input.url.trim()
    val lower = url.lowercase()
    if (url.isEmpty()) return SourceCheck.Invalid("url", "Enter a URL")
    if (!(lower.startsWith("http://") || lower.startsWith("https://"))) {
        return SourceCheck.Invalid("url", "URL must start with http:// or https://")
    }
    if (url.any { it.isWhitespace() }) return SourceCheck.Invalid("url", "URL must not contain spaces")
    return when (input.kind) {
        SourceKind.M3U -> SourceCheck.Valid
        SourceKind.XTREAM -> when {
            input.username.isBlank() -> SourceCheck.Invalid("username", "Enter a username")
            input.password.isEmpty() -> SourceCheck.Invalid("password", "Enter a password")
            else -> SourceCheck.Valid
        }
        SourceKind.STALKER ->
            if (MAC_RE.matches(input.mac.trim())) SourceCheck.Valid
            else SourceCheck.Invalid("mac", "MAC must look like 00:1A:79:AB:CD:EF")
    }
}

/**
 * Removes credentials from a URL or log line so it is safe to show or log: userinfo, the Xtream
 * username/password query values and path segments, tokens, and MAC addresses.
 */
fun redactSecrets(text: String): String {
    var s = text
    s = Regex("(?i)(https?://)[^/@\\s]+@").replace(s) { "${it.groupValues[1]}***@" }
    s = Regex("(?i)([?&](?:username|user|password|pass|pwd|token|key|mac|api_key)=)[^&\\s]*")
        .replace(s) { "${it.groupValues[1]}***" }
    s = Regex("(?i)/(live|movie|series)/[^/\\s]+/[^/\\s]+/").replace(s) { "/${it.groupValues[1]}/***/***/" }
    s = Regex("(?i)\\b([0-9a-f]{2}:){5}[0-9a-f]{2}\\b").replace(s, "**:**:**:**:**:**")
    return s
}

data class ChannelRow(
    val id: Long,
    val name: String,
    val group: String,
    val number: Int? = null,
    val favourite: Boolean = false,
    val lastWatchedMs: Long? = null,
    val hasCatchup: Boolean = false,
)

sealed interface ChannelFilter {
    data object All : ChannelFilter
    data object Favourites : ChannelFilter
    data object Recents : ChannelFilter
    data object Catchup : ChannelFilter
    data class Group(val name: String) : ChannelFilter
}

private fun String.norm(): String =
    java.text.Normalizer.normalize(this, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").lowercase().trim()

/** Applies filter then search. Recents are newest first; favourites, groups and All keep source order. */
fun applyFilter(rows: List<ChannelRow>, filter: ChannelFilter, query: String = ""): List<ChannelRow> {
    val base = when (filter) {
        ChannelFilter.All -> rows
        ChannelFilter.Favourites -> rows.filter { it.favourite }
        ChannelFilter.Recents -> rows.filter { it.lastWatchedMs != null }.sortedByDescending { it.lastWatchedMs }
        ChannelFilter.Catchup -> rows.filter { it.hasCatchup }
        is ChannelFilter.Group -> rows.filter { it.group == filter.name }
    }
    val q = query.norm()
    if (q.isEmpty()) return base
    val asNumber = q.toIntOrNull()
    return base.filter { it.name.norm().contains(q) || (asNumber != null && it.number == asNumber) }
}

/** Group names in first-seen order with counts; blank groups are shown as "Uncategorised". */
fun groupsOf(rows: List<ChannelRow>): List<Pair<String, Int>> {
    val counts = LinkedHashMap<String, Int>()
    for (r in rows) {
        val g = r.group.trim().ifEmpty { "Uncategorised" }
        counts[g] = (counts[g] ?: 0) + 1
    }
    return counts.map { it.key to it.value }
}

/** Next/previous channel for D-pad zapping, wrapping at both ends. */
fun zap(list: List<ChannelRow>, currentId: Long, delta: Int): ChannelRow? {
    if (list.isEmpty()) return null
    val i = list.indexOfFirst { it.id == currentId }
    if (i < 0) return list.first()
    return list[((i + delta) % list.size + list.size) % list.size]
}

/** Now/next progress 0..1 for the programme at [nowMs]; null if the times are invalid. */
fun programmeProgress(startMs: Long, stopMs: Long, nowMs: Long): Float? {
    if (stopMs <= startMs) return null
    return ((nowMs - startMs).toFloat() / (stopMs - startMs)).coerceIn(0f, 1f)
}
