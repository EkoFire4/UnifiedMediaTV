package com.ekofire4.unifiedmediatv.catalogue

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.tv.material3.Button
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import com.nuvio.tv.domain.model.CatalogRow

@Composable
fun EntertainmentCatalogueView(rows: List<CatalogRow>, movies: Boolean,
    onDetail: (String, String, String) -> Unit,
    onSeeAll: (String, String, String) -> Unit) {
    val projected = remember(rows, movies) {
        rows.map { NuvioCatalogueAdapter.project(it) }
            .filter { if (movies) it.movies.isNotEmpty() else it.series.isNotEmpty() }
    }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(if (movies) "Movies" else "Series") }
        if (projected.isEmpty()) item { Text("No matching titles in loaded catalogues") }
        items(projected) { row ->
            Text(row.source.catalogName)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(if (movies) row.movies else row.series) { item ->
                    Button(onClick = { onDetail(item.id, item.apiType, item.sourceAddonBaseUrl?.takeIf { it.isNotBlank() } ?: row.source.addonBaseUrl) }) {
                        Column(Modifier.width(120.dp)) {
                            AsyncImage(model = item.poster, contentDescription = null, modifier = Modifier.fillMaxWidth().height(160.dp))
                            Text(item.name, maxLines = 2)
                        }
                    }
                }
            }
        }
    }
}
