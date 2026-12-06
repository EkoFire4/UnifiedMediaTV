package com.ekofire4.unifiedmediatv.playerui

import tv.own.owntv.core.database.entity.ChannelEntity
import tv.own.owntv.core.database.entity.EpgProgrammeEntity
import tv.own.owntv.core.live.GuideSlot

/** Consume already resolved and shifted guide slots; never query the entire guide. */
object OwnTvInfoAdapter {
    private fun EpgProgrammeEntity.toInfo(): ProgrammeInfo? =
        if (stopMs > startMs) ProgrammeInfo(title, startMs, stopMs) else null

    fun channelInfo(channel: ChannelEntity, slot: GuideSlot?, streamDetails: String = ""): ChannelInfo =
        ChannelInfo(
            number = channel.number?.toString().orEmpty(),
            name = channel.name,
            now = slot?.now?.toInfo(),
            next = slot?.next?.toInfo(),
            streamDetails = streamDetails,
        )
}
