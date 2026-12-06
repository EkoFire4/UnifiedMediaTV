package com.ekofire4.unifiedmediatv.playerui

import android.content.Context

object MultiviewAdmission {
    fun start(context: Context, channel: String, providerLimit: Int?,
        mime: String = "video/avc", validatedDeviceLimit: Int = 2): MultiSession {
        val capacity = MultiviewCapacity.recommendedLimit(context, providerLimit, mime, validatedDeviceLimit)
        return MultiSession.start(channel, capacity, providerLimit ?: 1)
    }

    fun add(context: Context, session: MultiSession, channel: String,
        providerLimit: Int?, mime: String = "video/avc", validatedDeviceLimit: Int = 2): MultiSession {
        val capacity = MultiviewCapacity.recommendedLimit(context, providerLimit, mime, validatedDeviceLimit)
        if (session.channels.size >= capacity) return session
        return session.add(channel)
    }
}
