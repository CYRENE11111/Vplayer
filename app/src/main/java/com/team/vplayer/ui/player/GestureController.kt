package com.team.vplayer.ui.player

import android.app.Activity
import android.media.AudioManager
import android.view.GestureDetector
import android.view.MotionEvent
import com.team.vplayer.common.ServiceLocator
import kotlin.math.abs

/**
 * 播放页手势：
 * - 单击：显隐控制条
 * - 双击：播放/暂停
 * - 横向滑动：快进/快退
 * - 左半屏纵向滑动：亮度
 * - 右半屏纵向滑动：音量
 *
 * **成员 A 拥有**。
 */
class GestureController(
    private val activity: Activity,
    private val onSingleTap: () -> Unit,
) {

    private enum class Mode { NONE, SEEK, BRIGHTNESS, VOLUME }

    private var mode = Mode.NONE
    private var downX = 0f
    private var downY = 0f
    private var lastY = 0f
    private var seekStartMs = 0L

    private val detector = GestureDetector(
        activity,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                onSingleTap()
                return true
            }

            override fun onDoubleTap(e: MotionEvent): Boolean {
                ServiceLocator.playback.playPause()
                return true
            }
        },
    )

    fun onTouch(event: MotionEvent): Boolean {
        detector.onTouchEvent(event)
        val metrics = activity.resources.displayMetrics

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                lastY = event.y
                mode = Mode.NONE
                seekStartMs = ServiceLocator.playback.state.value.positionMs
            }

            MotionEvent.ACTION_MOVE -> {
                val dx = event.x - downX
                val dy = event.y - downY

                if (mode == Mode.NONE && (abs(dx) > 80 || abs(dy) > 80)) {
                    mode = when {
                        abs(dx) > abs(dy) -> Mode.SEEK
                        event.x < metrics.widthPixels / 2f -> Mode.BRIGHTNESS
                        else -> Mode.VOLUME
                    }
                }

                when (mode) {
                    Mode.SEEK -> {
                        val target = (seekStartMs + dx * 400f).toLong().coerceAtLeast(0L)
                        ServiceLocator.playback.seekTo(target)
                    }

                    Mode.BRIGHTNESS -> {
                        adjustBrightness((lastY - event.y) / metrics.heightPixels)
                        lastY = event.y
                    }

                    Mode.VOLUME -> {
                        adjustVolume((lastY - event.y) / metrics.heightPixels)
                        lastY = event.y
                    }

                    Mode.NONE -> Unit
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> mode = Mode.NONE
        }
        return true
    }

    private fun adjustBrightness(delta: Float) {
        val attrs = activity.window.attributes
        val current = if (attrs.screenBrightness < 0f) 0.5f else attrs.screenBrightness
        attrs.screenBrightness = (current + delta).coerceIn(0.01f, 1f)
        activity.window.attributes = attrs
    }

    private fun adjustVolume(delta: Float) {
        val am = activity.getSystemService(Activity.AUDIO_SERVICE) as AudioManager
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val next = (current + (delta * max).toInt()).coerceIn(0, max)
        am.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
    }
}