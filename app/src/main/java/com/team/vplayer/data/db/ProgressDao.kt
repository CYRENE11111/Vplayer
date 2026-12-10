package com.team.vplayer.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.team.vplayer.data.model.Progress

/** 播放进度 DAO。**成员 B 拥有**。 */
@Dao
interface ProgressDao {

    @Query("SELECT * FROM progress WHERE videoId = :videoId")
    suspend fun get(videoId: Long): Progress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: Progress)

    @Query("DELETE FROM progress")
    suspend fun clear()
}