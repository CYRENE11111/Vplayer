package com.team.vplayer.data

import android.content.Context
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.prefs.Prefs
import com.team.vplayer.data.repository.VideoRepositoryImpl
import com.team.vplayer.data.scanner.VideoScanner
import com.team.vplayer.data.db.VideoDatabase

/**
 * 数据层初始化入口。**成员 B 拥有**。
 * 由 A 在 App.onCreate 调用。
 */
object DataManager {

    @Volatile
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        val app = context.applicationContext
        val db = VideoDatabase.get(app)
        val prefs = Prefs(app)
        val scanner = VideoScanner(app)
        ServiceLocator.registerVideoRepository(VideoRepositoryImpl(db, scanner, prefs))
        initialized = true
    }
}