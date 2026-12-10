package com.team.vplayer.common

import android.view.View

/** 小扩展。**成员 A 拥有**。 */
fun View.visibleOrGone(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

fun View.visibleOrInvisible(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.INVISIBLE
}