package com.ekofire4.unifiedmediatv.live

import android.content.Context
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.dsl.koinApplication
import tv.own.owntv.core.database.dao.ChannelDao
import tv.own.owntv.core.database.dao.SourceDao
import tv.own.owntv.core.di.coreModule
import tv.own.owntv.core.di.dataModule
import tv.own.owntv.core.di.databaseModule
import tv.own.owntv.core.setup.SourceImporter
import tv.own.owntv.core.settings.SettingsRepository

/**
 * OwnTV Core is built on Koin; Velora (NuvioTV) is built on Hilt. To keep them from interfering, OwnTV
 * runs in its OWN Koin container (koinApplication, not startKoin), so nothing is registered globally
 * and Hilt is untouched.
 *
 * Startup failure is returned, not thrown, so the Live TV screen can show it instead of crashing the app.
 */
object OwnTvRuntime {
    @Volatile private var koin: Koin? = null
    @Volatile private var failure: Throwable? = null

    fun start(context: Context): Result<Koin> {
        koin?.let { return Result.success(it) }
        failure?.let { return Result.failure(it) }
        return synchronized(this) {
            koin?.let { return@synchronized Result.success(it) }
            runCatching {
                koinApplication {
                    androidContext(context.applicationContext)
                    modules(coreModule, databaseModule, dataModule)
                }.koin
            }.onSuccess { koin = it }.onFailure { failure = it }
        }
    }

    /** One-line failure text safe to display: class name and message with secrets redacted. */
    fun describeFailure(t: Throwable): String =
        redactSecrets("${t.javaClass.simpleName}: ${t.message.orEmpty()}").take(300)

    fun channels(k: Koin): ChannelDao = k.get()
    fun sources(k: Koin): SourceDao = k.get()
    fun settings(k: Koin): SettingsRepository = k.get()
    fun importer(k: Koin): SourceImporter = k.get()
}
