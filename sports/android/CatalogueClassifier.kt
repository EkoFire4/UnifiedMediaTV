package com.ekofire4.unifiedmediatv.catalogue

import java.util.Locale

enum class CatalogueKind { MOVIE, SERIES, UNKNOWN }

data class CatalogueItem<T>(
    val id: String,
    val itemType: String?,
    val payload: T,
    val trustedMetadataType: String? = null
)

data class ClassifiedCatalogue<T>(
    val movies: List<CatalogueItem<T>>,
    val series: List<CatalogueItem<T>>,
    val discover: List<CatalogueItem<T>>
)

object CatalogueClassifier {
    private fun kind(type: String?): CatalogueKind = when (type?.trim()?.lowercase(Locale.ROOT)) {
        "movie" -> CatalogueKind.MOVIE
        "series" -> CatalogueKind.SERIES
        else -> CatalogueKind.UNKNOWN
    }

    fun classify(item: CatalogueItem<*>): CatalogueKind {
        val explicit = kind(item.itemType)
        val trusted = kind(item.trustedMetadataType)
        if (explicit != CatalogueKind.UNKNOWN && trusted != CatalogueKind.UNKNOWN && explicit != trusted)
            return CatalogueKind.UNKNOWN
        return if (explicit != CatalogueKind.UNKNOWN) explicit
        else if (item.itemType.isNullOrBlank() || item.itemType.equals("mixed", true)) trusted
        else CatalogueKind.UNKNOWN
    }

    // Only deduplicate canonical IMDb identifiers within the same media type.
    // Preserve original catalogue entries and provider-specific playback context.
    fun <T> split(items: List<CatalogueItem<T>>): ClassifiedCatalogue<T> {
        val movies = mutableListOf<CatalogueItem<T>>()
        val series = mutableListOf<CatalogueItem<T>>()
        val seen = mutableSetOf<Pair<CatalogueKind, String>>()
        for (item in items) {
            val type = classify(item)
            if (type == CatalogueKind.UNKNOWN) continue
            val canonical = item.id.trim().lowercase(Locale.ROOT)
            if (canonical.matches(Regex("tt[0-9]+")) && !seen.add(type to canonical)) continue
            when (type) {
                CatalogueKind.MOVIE -> movies.add(item)
                CatalogueKind.SERIES -> series.add(item)
                CatalogueKind.UNKNOWN -> Unit
            }
        }
        return ClassifiedCatalogue(movies.toList(), series.toList(), items.toList())
    }
}
