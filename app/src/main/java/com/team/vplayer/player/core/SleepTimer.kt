package com.team.vplayer.player.core

import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** 定时关闭。**成员 C 拥有**。 */
class SleepTimer(
    /** 每秒回报一次剩余毫秒数，最后会回报 0。 */
    private val onTick: (remainingMs: Long) -> Unit,
    /** 到时回调（由调用方暂停播放）。 */
    private val onFire: () -> Unit,
) {

    private var job: Job? = null

    fun start(minutes: Int, scope: CoroutineScope) {
        cancel()
        if (minutes <= 0) return
        val endAt = SystemClock.elapsedRealtime() + minutes * 60_000L
        job = scope.launch {
            while (isActive) {
                val remaining = endAt - SystemClock.elapsedRealtime()
                if (remaining <= 0L) {
                    onTick(0L)
                    onFire()
                    break
                }
                onTick(remaining)
                delay(1_000L)
            }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}