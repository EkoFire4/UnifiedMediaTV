package com.ekofire4.unifiedmediatv.entertainment

enum class EpisodeBadge { NONE, RESUME, NEW_EPISODE, UPCOMING }

/** Airing metadata is not a guarantee that a playable stream exists. */
object EpisodeBadgePolicy {
    fun resolve(watched: Boolean, inProgress: Boolean, isNextUp: Boolean,
        hasAired: Boolean?, notificationsEnabled: Boolean): EpisodeBadge {
        if (watched) return EpisodeBadge.NONE
        if (inProgress) return EpisodeBadge.RESUME
        if (!isNextUp || !notificationsEnabled) return EpisodeBadge.NONE
        return when (hasAired) {
            true -> EpisodeBadge.NEW_EPISODE
            false -> EpisodeBadge.UPCOMING
            null -> EpisodeBadge.NONE
        }
    }
}
