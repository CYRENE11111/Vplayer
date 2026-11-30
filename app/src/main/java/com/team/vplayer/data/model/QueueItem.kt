package com.team.vplayer.data.model

import androidx.room.Entity

/** 播放队列持久化。**成员 B 拥有**。 */
@Entity(tableName = "queue", primaryKeys = ["videoId"])
data class QueueItem(
    val videoId: Long,
    val orderIndex: Int,
)