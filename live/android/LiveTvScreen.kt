package com.ekofire4.unifiedmediatv.live

import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tv.own.owntv.core.database.entity.ChannelEntity
import tv.own.owntv.core.sync.SyncScopeChoice

/**
 * Live TV entry for Velora. First slice: add an M3U / Xtream / Stalker source through OwnTV Core's own
 * importer and list the resulting channels with the pure filter/search logic. Playback is wired next.
 * Credentials are held only in local state and handed to OwnTV Core; they are never logged.
 */
@Composable
fun LiveTvScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val runtime = remember { OwnTvRuntime.start(context) }
    val koin = runtime.getOrNull()
    var playing by remember { mutableStateOf<ChannelEntity?>(null) }
    val playback = remember(koin) { koin?.let { runCatching { OwnTvPlayback.create(context, it) }.getOrNull() } }
    DisposableEffect(playback) { onDispose { playback?.release() } }

    var channels by remember { mutableStateOf<List<ChannelEntity>>(emptyList()) }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var kind by remember { mutableStateOf(SourceKind.M3U) }
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var mac by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf<ChannelFilter>(ChannelFilter.All) }

    suspend fun reload() {
        val k = koin ?: return
        val ids = withContext(Dispatchers.IO) { OwnTvRuntime.sources(k).getAllOnce().map { it.id } }
        channels = if (ids.isEmpty()) emptyList()
        else withContext(Dispatchers.IO) { OwnTvRuntime.channels(k).allForSources(ids, 5000) }
    }
    LaunchedEffect(koin) { runCatching { reload() } }

    val current = playing
    if (current != null && playback != null) {
        BackHandler { playback.tune.stop(); playing = null }
        val onExo by playback.tune.liveOnExo.collectAsState()
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AndroidView(modifier = Modifier.fillMaxSize(), factory = { ctx ->
                SurfaceView(ctx).apply {
                    visibility = if (onExo) android.view.View.VISIBLE else android.view.View.INVISIBLE
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(h: SurfaceHolder) { playback.exo.setSurface(h.surface) }
                        override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) {}
                        override fun surfaceDestroyed(h: SurfaceHolder) { playback.exo.detachSurface(h.surface) }
                    })
                }
            }, update = { it.visibility = if (onExo) android.view.View.VISIBLE else android.view.View.INVISIBLE })
            AndroidView(modifier = Modifier.fillMaxSize(), factory = { ctx ->
                SurfaceView(ctx).apply {
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(h: SurfaceHolder) { playback.player.attachSurface(h.surface) }
                        override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hh: Int) { playback.player.setSurfaceSize(w, hh) }
                        override fun surfaceDestroyed(h: SurfaceHolder) { playback.player.detachSurface(h.surface) }
                    })
                }
            }, update = { it.visibility = if (onExo) android.view.View.INVISIBLE else android.view.View.VISIBLE })
            Text(current.name, color = Color.White, modifier = Modifier.padding(24.dp))
        }
        LaunchedEffect(current.id) { playback.tune.tune(current) }
        return
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp)) {
        Text("Live TV", style = MaterialTheme.typography.headlineMedium)
        if (koin == null) {
            Text("Live TV could not start: " + OwnTvRuntime.describeFailure(runtime.exceptionOrNull()!!))
            return@Column
        }
        if (channels.isEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SourceKind.values().forEach { k ->
                    Button(onClick = { kind = k }) { Text(if (k == kind) "● $k" else "$k") }
                }
            }
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
            OutlinedTextField(url, { url = it }, label = { Text("URL / portal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (kind == SourceKind.XTREAM) {
                OutlinedTextField(user, { user = it }, label = { Text("Username") }, singleLine = true)
                OutlinedTextField(pass, { pass = it }, label = { Text("Password") }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions.Default)
            }
            if (kind == SourceKind.STALKER) {
                OutlinedTextField(mac, { mac = it }, label = { Text("MAC address") }, singleLine = true)
            }
            Button(enabled = !busy, onClick = {
                val input = SourceInput(kind, name.ifBlank { "My source" }, url, user, pass, mac)
                when (val check = validateSource(input)) {
                    is SourceCheck.Invalid -> status = check.reason
                    SourceCheck.Valid -> scope.launch {
                        busy = true; status = "Adding source…"
                        val result = runCatching {
                            val imp = OwnTvRuntime.importer(koin)
                            imp.createProfile("Default", 0, false, null)
                            when (kind) {
                                SourceKind.M3U -> imp.m3u(input.name, input.url.trim())
                                SourceKind.XTREAM -> imp.xtream(input.name, input.url.trim(), input.username.trim(), input.password,
                                    live = SyncScopeChoice.Now, movies = SyncScopeChoice.Off, series = SyncScopeChoice.Off)
                                SourceKind.STALKER -> imp.stalker(input.name, input.url.trim(), input.mac.trim(),
                                    live = SyncScopeChoice.Now, movies = SyncScopeChoice.Off)
                            }
                            imp.finish()
                            reload()
                        }
                        status = result.exceptionOrNull()?.let { OwnTvRuntime.describeFailure(it) } ?: ""
                        pass = ""
                        busy = false
                    }
                }
            }) { Text("Add source") }
            if (status.isNotEmpty()) Text(status)
            return@Column
        }

        val rows = remember(channels) {
            channels.map { ChannelRow(it.id, it.name, it.categoryId?.toString().orEmpty(), it.number, hasCatchup = it.catchup) }
        }
        OutlinedTextField(query, { query = it }, label = { Text("Search channels") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { filter = ChannelFilter.All }) { Text("All") }
            Button(onClick = { filter = ChannelFilter.Catchup }) { Text("Catch-up") }
        }
        val shown = applyFilter(rows, filter, query)
        val byId = remember(channels) { channels.associateBy { it.id } }
        LazyColumn(Modifier.fillMaxSize()) {
            items(shown, key = { it.id }) { row ->
                Text(
                    (row.number?.let { "$it  " } ?: "") + row.name,
                    modifier = Modifier.fillMaxWidth().clickable { byId[row.id]?.let { playing = it } }.padding(12.dp),
                    color = Color.Unspecified,
                )
            }
        }
    }
}
