package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
fun MultiviewPlaybackTile(channelId: String, streamUrl: String, audible: Boolean) {
    val context = LocalContext.current
    val player = remember(context, channelId, streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            setMediaItem(MediaItem.fromUri(streamUrl))
        }
    }
    var state by remember(player) { mutableIntStateOf(Player.STATE_IDLE) }
    var error by remember(player) { mutableStateOf<PlaybackException?>(null) }
    var attempts by remember(player) { mutableIntStateOf(0) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) { state = playbackState }
            override fun onPlayerError(failure: PlaybackException) { error = failure }
        }
        player.addListener(listener)
        player.prepare()
        player.playWhenReady = true
        onDispose {
            player.removeListener(listener)
            player.volume = 0f
            player.release()
        }
    }
    LaunchedEffect(player, error) {
        val failure = error ?: return@LaunchedEffect
        if (attempts >= 3 || failure.errorCode !in setOf(
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT)) return@LaunchedEffect
        delay(2000L shl attempts)
        attempts++
        error = null
        player.prepare()
        player.playWhenReady = true
    }
    SideEffect { player.volume = if (audible) 1f else 0f }
    Box(Modifier.fillMaxSize()) {
        AndroidView(
            factory = { PlayerView(it).apply { useController = false; this.player = player } },
            update = { it.player = player },
            modifier = Modifier.fillMaxSize()
        )
        val message = when {
            error != null -> if (attempts < 3 && error?.errorCode in setOf(
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT)) "Reconnecting…" else "Playback unavailable"
            state == Player.STATE_BUFFERING -> "Buffering…"
            else -> null
        }
        if (message != null) Text(message, Modifier.align(Alignment.Center)
            .background(Color.Black.copy(alpha = 0.8f)).padding(12.dp), color = Color.White)
    }
}
