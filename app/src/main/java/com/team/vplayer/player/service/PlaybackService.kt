package com.team.vplayer.player.service

import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.team.vplayer.player.core.PlayerManager

/**
 * 后台播放服务。**成员 C 拥有**。
 * 持有 ExoPlayer 与 MediaSession，提供通知栏控制。
 */
class PlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = PlayerManager.ensurePlayer(this)
        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onDestroy() {
        mediaSession?.release()
        mediaSession = null
        PlayerManager.release()
        super.onDestroy()
    }
}