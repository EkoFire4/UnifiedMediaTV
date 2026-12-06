package com.ekofire4.unifiedmediatv.playerui

enum class MultiLayout(val slots: Int) { SINGLE(1), DUAL(2), TRIPLE(3), QUAD(4), PIP(2) }

data class MultiSession private constructor(
    val channels: List<String>, val audioIndex: Int, val layout: MultiLayout, val limit: Int
) {
    companion object {
        fun start(channel: String, deviceLimit: Int, providerLimit: Int): MultiSession {
            require(channel.isNotBlank())
            return MultiSession(listOf(channel), 0, MultiLayout.SINGLE,
                minOf(deviceLimit, providerLimit).coerceIn(1, 4))
        }
    }
    fun add(channel: String): MultiSession {
        if (channel.isBlank() || channel in channels || channels.size >= limit) return this
        val updated = channels + channel
        return copy(channels = updated, layout = defaultLayout(updated.size))
    }
    fun remove(index: Int): MultiSession {
        if (index !in channels.indices || channels.size == 1) return this
        val updated = channels.filterIndexed { i, _ -> i != index }
        val audio = when {
            audioIndex == index -> 0
            audioIndex > index -> audioIndex - 1
            else -> audioIndex
        }
        return copy(channels = updated, audioIndex = audio, layout = defaultLayout(updated.size))
    }
    fun selectAudio(index: Int) = if (index in channels.indices) copy(audioIndex = index) else this
    fun selectLayout(value: MultiLayout) = if (value.slots == channels.size) copy(layout = value) else this
    fun expand(index: Int) = if (index in channels.indices)
        copy(channels = listOf(channels[index]), audioIndex = 0, layout = MultiLayout.SINGLE) else this
    private fun defaultLayout(size: Int) = when(size) {
        1 -> MultiLayout.SINGLE
        2 -> MultiLayout.DUAL
        3 -> MultiLayout.TRIPLE
        else -> MultiLayout.QUAD
    }
}
