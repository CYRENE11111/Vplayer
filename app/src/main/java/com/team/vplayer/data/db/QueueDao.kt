package com.team.vplayer.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.team.vplayer.data.model.QueueItem
import kotlinx.coroutines.flow.Flow

/** 播放队列 DAO。**成员 B 拥有**。 */
@Dao
interface QueueDao {

    @Query("SELECT * FROM queue ORDER BY orderIndex ASC")
    fun observeAll(): Flow<List<QueueItem>>

    @Query("SELECT * FROM queue ORDER BY orderIndex ASC")
    suspend fun getAll(): List<QueueItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<QueueItem>)

    @Query("DELETE FROM queue")
    suspend fun clear()
}