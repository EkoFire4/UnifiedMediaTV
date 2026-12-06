package com.ekofire4.unifiedmediatv.playerui

import android.app.ActivityManager
import android.content.Context
import android.media.MediaCodecList

object MultiviewCapacity {
    fun recommendedLimit(context: Context, providerLimit: Int?, mime: String = "video/avc",
        validatedDeviceLimit: Int = 2): Int {
        val manager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return 1
        val memory = ActivityManager.MemoryInfo()
        manager.getMemoryInfo(memory)
        if (manager.isLowRamDevice || memory.lowMemory || memory.availMem < 384L * 1024 * 1024) return 1
        val decoderLimit = runCatching {
            MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
                .filter { !it.isEncoder && it.supportedTypes.any { type -> type.equals(mime, true) } }
                .maxOfOrNull { it.getCapabilitiesForType(mime).maxSupportedInstances } ?: 1
        }.getOrDefault(1)
        val memoryLimit = when {
            memory.availMem >= 1536L * 1024 * 1024 -> 4
            memory.availMem >= 1024L * 1024 * 1024 -> 3
            else -> 2
        }
        return minOf(providerLimit ?: 1, validatedDeviceLimit, decoderLimit, memoryLimit).coerceIn(1, 4)
    }
}
