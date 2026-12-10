package com.team.vplayer.common.network

/** 服务器地址规整。**成员 A 拥有**（联网功能）。 */
object ServerConfig {

    /**
     * 把用户输入规整为 Retrofit 需要的 baseUrl（含结尾 `/`）。
     * 空 / 纯空白返回 null；缺少协议时补 `http://`。
     */
    fun normalize(raw: String): String? {
        val t = raw.trim()
        if (t.isEmpty()) return null
        val withScheme =
            if (t.startsWith("http://") || t.startsWith("https://")) t else "http://$t"
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
}