package com.team.vplayer.player.core

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.team.vplayer.data.model.Video
import com.team.vplayer.player.pip.PipManager
import com.team.vplayer.player.subtitle.SubtitleManager
import com.team.vplayer.player.subtitle.SubtitleTrackSelector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * 播放内核单例。**成员 C 拥有**。
 *
 * 封装 ExoPlayer：队列、连播、倍速、进度、定时关闭、字幕、PIP/悬浮。
 */
object PlayerManager : PlaybackController {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var appContext: Context? = null
    private var player: ExoPlayer? = null
    private var items: List<Video> = emptyList()
    private var subtitleManager: SubtitleManager? = null
    private var sleepTimer: SleepTimer? = null

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private val progressRunnable = object : Runnable {
        override fun run() {
            val p = player
            if (p != null && p.isPlaying) {
                update {
                    it.copy(
                        positionMs = p.currentPosition.coerceAtLeast(0L),
                        durationMs = p.duration.coerceAtLeast(0L),
                    )
                }
            }
            handler.postDelayed(this, 500L)
        }
    }

    /** 创建/获取 ExoPlayer（由 Service 或界面调用）。 */
    fun ensurePlayer(context: Context): ExoPlayer {
        appContext = context.applicationContext
        subtitleManager = SubtitleManager(context.applicationContext)
        return player ?: ExoPlayer.Builder(context.applicationContext)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .build(),
                /* handleAudioFocus = */ true,
            )
            .build()
            .also { p ->
                player = p
                p.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        update {
                            it.copy(
                                isBuffering = playbackState == Player.STATE_BUFFERING,
                                durationMs = p.duration.coerceAtLeast(0L),
                            )
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        update { it.copy(isPlaying = isPlaying) }
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        update { it.copy(error = PlayerErrorMapper.message(error)) }
                    }
                })
                handler.post(progressRunnable)
            }
    }

    override fun setItems(videos: List<Video>, startIndex: Int) {
        items = videos
        val p = player ?: return
        val safeIndex = startIndex.coerceIn(0, (videos.size - 1).coerceAtLeast(0))
        p.setMediaItems(videos.map { it.toMediaItem() }, safeIndex, 0L)
        p.prepare()
        p.play()
        update {
            it.copy(current = videos.getOrNull(safeIndex), queue = videos, index = safeIndex, isPlaying = true)
        }
    }

    private fun Video.toMediaItem(): MediaItem {
        val subs = subtitleManager?.subtitlesFor(path).orEmpty()
        return MediaItemFactory.build(this, subs)
    }

    override fun play() {
        player?.play()
    }

    override fun pause() {
        player?.pause()
    }

    override fun playPause() {
        val p = player ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    override fun seekTo(positionMs: Long) {
        val target = positionMs.coerceAtLeast(0L)
        player?.seekTo(target)
        update { it.copy(positionMs = target) }
    }

    override fun seekBy(deltaMs: Long) {
        val p = player ?: return
        seekTo(p.currentPosition + deltaMs)
    }

    override fun next() {
        val p = player ?: return
        p.seekToNextMediaItem()
        update { it.copy(index = (it.index + 1).mod(items.size.coerceAtLeast(1))) }
    }

    override fun previous() {
        val p = player ?: return
        p.seekToPreviousMediaItem()
        update { it.copy(index = (it.index - 1).mod(items.size.coerceAtLeast(1))) }
    }

    override fun setSpeed(speed: Float) {
        player?.playbackParameters = PlaybackParameters(speed)
        update { it.copy(speed = speed) }
    }

    override fun setSubtitlesEnabled(enabled: Boolean) {
        SubtitleTrackSelector.select(player, enabled)
    }

    override fun release() {
        handler.removeCallbacks(progressRunnable)
        sleepTimer?.cancel()
        sleepTimer = null
        player?.release()
        player = null
        update { it.copy(sleepTimerRemainingMs = 0L) }
    }

    /** 供界面把 PlayerView 绑到当前播放器。 */
    fun attachTo(playerView: androidx.media3.ui.PlayerView) {
        playerView.player = player
    }

    override fun enterPip(activity: Activity) {
        PipManager.enterPip(activity)
    }

    override fun showFloatingWindow(activity: Activity) {
        PipManager.showFloatingWindow(activity, player)
    }

    /** 定时关闭（分钟），0 表示取消。 */
    fun startSleepTimer(minutes: Int) {
        sleepTimer?.cancel()
        if (minutes <= 0) {
            update { it.copy(sleepTimerRemainingMs = 0L) }
            return
        }
        update { it.copy(sleepTimerRemainingMs = minutes * 60_000L) }
        sleepTimer = SleepTimer(
            onTick = { remaining -> update { it.copy(sleepTimerRemainingMs = remaining) } },
            onFire = { scope.launch { pause() } },
        )
        sleepTimer?.start(minutes, scope)
    }

    fun cancelSleepTimer() {
        sleepTimer?.cancel()
        sleepTimer = null
        update { it.copy(sleepTimerRemainingMs = 0L) }
    }

    private fun update(transform: (PlaybackState) -> PlaybackState) {
        _state.value = transform(_state.value)
    }
}