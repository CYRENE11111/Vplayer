package com.team.vplayer.common.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServerConfigTest {
    @Test
    fun `空地址返回 null`() {
        assertNull(ServerConfig.normalize(""))
        assertNull(ServerConfig.normalize("   "))
    }

    @Test
    fun `缺少协议自动补 http`() {
        assertEquals("http://192.168.1.10:8000/", ServerConfig.normalize("192.168.1.10:8000"))
    }

    @Test
    fun `已有协议不重复补`() {
        assertEquals("http://1.2.3.4:9000/", ServerConfig.normalize("http://1.2.3.4:9000"))
        assertEquals("https://a.example/", ServerConfig.normalize("https://a.example"))
    }

    @Test
    fun `结尾斜杠只保留一个`() {
        assertEquals("http://1.2.3.4:8000/", ServerConfig.normalize("http://1.2.3.4:8000/"))
    }
}