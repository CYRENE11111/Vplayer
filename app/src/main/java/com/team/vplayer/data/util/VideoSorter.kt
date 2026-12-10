package com.team.vplayer.data.util

import com.team.vplayer.data.model.Video

/** 列表排序方式。 */
enum class SortType { NAME, DURATION, SIZE, TIME }

/** 视频列表排序工具。**成员 B 拥有**。 */
object VideoSorter {

    fun sort(list: List<Video>, type: SortType, ascending: Boolean = false): List<Video> {
        val base = when (type) {
            SortType.NAME -> list.sortedBy { it.title.lowercase() }
            SortType.DURATION -> list.sortedBy { it.durationMs }
            SortType.SIZE -> list.sortedBy { it.sizeBytes }
            SortType.TIME -> list.sortedBy { it.addedAt }
        }
        return if (ascending) base else base.reversed()
    }
}