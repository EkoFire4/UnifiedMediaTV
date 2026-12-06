package com.ekofire4.unifiedmediatv.catalogue

fun main() {
    val items = listOf(
        CatalogueItem("tt1", "movie", "first"),
        CatalogueItem("tt1", "MOVIE", "duplicate"),
        CatalogueItem("tt1", "series", "different type"),
        CatalogueItem("tt2", null, "metadata fallback", "series"),
        CatalogueItem("tt3", "movie", "conflict", "series"),
        CatalogueItem("tt4", "tv", "live", "movie"),
        CatalogueItem("tt5", null, "unknown"),
        CatalogueItem("custom", "movie", "provider A"),
        CatalogueItem("custom", "movie", "provider B"),
        CatalogueItem("tt6", "mixed", "resolved", "movie")
    )
    val result = CatalogueClassifier.split(items)
    check(result.movies.map { it.payload } == listOf("first", "provider A", "provider B", "resolved"))
    check(result.series.map { it.payload } == listOf("different type", "metadata fallback"))
    check(result.discover == items)
    check(CatalogueClassifier.split(emptyList<CatalogueItem<String>>()).movies.isEmpty())
    println("Catalogue classification tests passed")
}
