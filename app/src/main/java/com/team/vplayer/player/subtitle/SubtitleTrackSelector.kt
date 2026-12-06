package com.team.vplayer.player.subtitle

import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

/** 字幕轨开关。**成员 C 拥有**。 */
object SubtitleTrackSelector {

    /**
     * @param player 播放器
     * @param enable true 开启字幕，false 关闭
     */
    @UnstableApi
    fun select(player: Player?, enable: Boolean) {
        val p = player ?: return
        p.trackSelectionParameters = p.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enable)
            .build()
    }
}