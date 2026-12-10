package com.team.vplayer.common.network

import android.content.Context

/** 服务器地址存取。**成员 A 拥有**（联网功能）。 */
interface ServerUrlStore {
    fun get(): String
    fun set(url: String)
}

/** A 自己的 SharedPreferences（不动成员 B 的 vplayer_prefs）。 */
class OnlinePrefs(context: Context) : ServerUrlStore {
    private val sp = context.getSharedPreferences("vplayer_online", Context.MODE_PRIVATE)

    override fun get(): String = sp.getString("server_url", "").orEmpty().trim()

    override fun set(url: String) {
        sp.edit().putString("server_url", url.trim()).apply()
    }
}