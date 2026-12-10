package com.team.vplayer.data.util

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** Flow 小工具。**成员 B 拥有**。 */
fun <T> Flow<T>.dropFirst(): Flow<T> = flow {
    var skipped = false
    this@dropFirst.collect { value ->
        if (skipped) emit(value) else skipped = true
    }
}