package com.ekofire4.unifiedmediatv.catalogue

import com.nuvio.tv.domain.model.CatalogRow
import com.nuvio.tv.domain.model.MetaPreview

data class CatalogueProjection(
    val source: CatalogRow,
    val movies: List<MetaPreview>,
    val series: List<MetaPreview>
)

object NuvioCatalogueAdapter {
    fun project(row: CatalogRow): CatalogueProjection {
        val classified = CatalogueClassifier.split(row.items.map { item ->
            CatalogueItem(
                id = item.imdbId?.takeIf { it.isNotBlank() } ?: item.id,
                itemType = item.rawType,
                payload = item
            )
        })
        return CatalogueProjection(
            source = row,
            movies = classified.movies.map { it.payload },
            series = classified.series.map { it.payload }
        )
    }
}
