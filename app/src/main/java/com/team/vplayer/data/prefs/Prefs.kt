package com.team.vplayer.data.prefs

import android.content.Context
import com.team.vplayer.data.util.SortType

/**
 * SharedPreferences 封装。**成员 B 拥有**。
 * 存播放器偏好，供 A / C 读写。
 */
class Prefs(context: Context) {

    private val sp = context.getSharedPreferences("vplayer_prefs", Context.MODE_PRIVATE)

    var playbackSpeed: Float
        get() = sp.getFloat(KEY_SPEED, 1.0f)
        set(value) = sp.edit().putFloat(KEY_SPEED, value).apply()

    var autoPlayNext: Boolean
        get() = sp.getBoolean(KEY_AUTO_NEXT, true)
        set(value) = sp.edit().putBoolean(KEY_AUTO_NEXT, value).apply()

    var subtitleEnabled: Boolean
        get() = sp.getBoolean(KEY_SUBTITLE, false)
        set(value) = sp.edit().putBoolean(KEY_SUBTITLE, value).apply()

    var hardwareDecode: Boolean
        get() = sp.getBoolean(KEY_HW_DECODE, true)
        set(value) = sp.edit().putBoolean(KEY_HW_DECODE, value).apply()

    var darkMode: Boolean
        get() = sp.getBoolean(KEY_DARK, false)
        set(value) = sp.edit().putBoolean(KEY_DARK, value).apply()

    var timerMinutes: Int
        get() = sp.getInt(KEY_TIMER, 0)
        set(value) = sp.edit().putInt(KEY_TIMER, value).apply()

    /** 列表排序方式（存枚举名）。 */
    var sortType: String
        get() = sp.getString(KEY_SORT, SortType.TIME.name) ?: SortType.TIME.name
        set(value) = sp.edit().putString(KEY_SORT, value).apply()

    /** 列表列数（1 或 2）。 */
    var columnCount: Int
        get() = sp.getInt(KEY_COLUMNS, 2)
        set(value) = sp.edit().putInt(KEY_COLUMNS, value).apply()

    private companion object {
        const val KEY_SPEED = "playback_speed"
        const val KEY_AUTO_NEXT = "auto_play_next"
        const val KEY_SUBTITLE = "subtitle_enabled"
        const val KEY_HW_DECODE = "hardware_decode"
        const val KEY_DARK = "dark_mode"
        const val KEY_TIMER = "timer_minutes"
        const val KEY_SORT = "sort_type"
        const val KEY_COLUMNS = "column_count"
    }
}