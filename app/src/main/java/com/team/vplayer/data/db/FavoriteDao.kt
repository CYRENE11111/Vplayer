package com.team.vplayer.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.team.vplayer.data.model.Favorite
import kotlinx.coroutines.flow.Flow

/** 收藏 DAO。**成员 B 拥有**。 */
@Dao
interface FavoriteDao {

    @Query("SELECT videoId FROM favorites")
    fun observeIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE videoId = :videoId)")
    suspend fun isFavorite(videoId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE videoId = :videoId")
    suspend fun remove(videoId: Long)
}