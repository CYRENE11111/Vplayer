package com.team.vplayer.data.db

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/** Room 迁移占位。**成员 B 拥有**。 */
object Migrations {

    /** 示例：1 → 2 给视频表加索引。数据库当前 version=1，此迁移暂不启用。 */
    @JvmField
    val MIGRATION_1_2: Migration = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS index_videos_addedAt ON videos(addedAt)")
        }
    }
}