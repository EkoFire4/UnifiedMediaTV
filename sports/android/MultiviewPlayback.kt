package com.ekofire4.unifiedmediatv.playerui

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun MultiviewPlaybackTile(channelId: String, streamUrl: String, audible: Boolean) {
    val context = LocalContext.current
    val player = remember(context, channelId, streamUrl) {
        ExoPlayer.Builder(context).build().apply {
            volume = 0f
            setMediaItem(MediaItem.fromUri(streamUrl))
        }
    }
    DisposableEffect(player) {
        player.prepare()
        player.playWhenReady = true
        onDispose {
            player.volume = 0f
            player.release()
        }
    }
    SideEffect { player.volume = if (audible) 1f else 0f }
    AndroidView(
        factory = { PlayerView(it).apply { useController = false; this.player = player } },
        update = { it.player = player },
        modifier = Modifier.fillMaxSize()
    )
}
