package com.team.vplayer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 收藏记录。**成员 B 拥有**。 */
@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val videoId: Long,
)