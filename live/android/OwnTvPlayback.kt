package com.ekofire4.unifiedmediatv.live

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.koin.core.Koin
import tv.own.owntv.player.EnginePair
import tv.own.owntv.player.LivePreviewEngine
import tv.own.owntv.player.LiveTuneController
import tv.own.owntv.player.OwnTVPlayer
import tv.own.owntv.player.PlayerDiagnostics

/**
 * Builds OwnTV's playback stack by hand (player-core ships no Koin module), mirroring the constructor
 * calls in OwnTV's own EngineBindings.kt: the mpv-backed OwnTVPlayer, one ExoPlayer live engine, and
 * the LiveTuneController that runs the ExoPlayer/mpv fallback ladder, watchdogs and Stalker URL minting.
 * Everything must be created and used on the main thread.
 */
class OwnTvPlayback private constructor(
    val player: OwnTVPlayer,
    val exo: LivePreviewEngine,
    val tune: LiveTuneController,
    private val scope: CoroutineScope,
) {
    fun release() {
        runCatching { tune.stop() }
        runCatching { exo.release() }
        runCatching { player.release() }
        scope.cancel()
    }

    companion object {
        fun create(context: Context, koin: Koin): OwnTvPlayback {
            val app = context.applicationContext
            val diagnostics = PlayerDiagnostics().also { it.start() }
            val player = OwnTVPlayer(
                context = app,
                settings = koin.get(),
                connectivity = koin.get(),
                streamingHttp = koin.get(),
                diagnostics = diagnostics,
                proxyHolder = koin.get(),
                vodEngineStore = koin.get(),
                localeStore = koin.get(),
                playbackPrefs = koin.get(),
                originalLanguage = koin.get(),
            )
            val exo = LivePreviewEngine(
                context = app,
                streamingHttp = koin.get(),
                diagnostics = diagnostics,
                settings = koin.get(),
                connectivity = koin.get(),
                playbackPrefs = koin.get(),
            )
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
            val host = LiveTuneController.CoreHost(
                context = app,
                settings = koin.get(),
                sourceDao = koin.get(),
                resolver = koin.get(),
                forceMpvStore = koin.get(),
            )
            return OwnTvPlayback(player, exo, LiveTuneController(scope, EnginePair(exo, player), host), scope)
        }
    }
}
