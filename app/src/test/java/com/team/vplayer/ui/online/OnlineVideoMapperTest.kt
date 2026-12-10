package com.team.vplayer.ui.online

import com.team.vplayer.common.network.OnlineVideoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OnlineVideoMapperTest {
    private val dto = OnlineVideoDto(
        id = "v1",
        title = "示例",
        url = "http://1.2.3.4:8000/videos/a.mp4",
        cover = "http://1.2.3.4:8000/covers/a.jpg",
        durationMs = 60_000,
        sizeBytes = 1_000_000,
    )

    @Test
    fun `id 为 url 哈希取负`() {
        assertEquals(-(dto.url.hashCode().toLong()), OnlineVideoMapper.map(dto).video.id)
    }

    @Test
    fun `path 存网络地址且 folderName 固定`() {
        val v = OnlineVideoMapper.map(dto).video
        assertEquals(dto.url, v.path)
        assertEquals("在线", v.folderName)
        assertEquals(60_000L, v.durationMs)
        assertEquals(1_000_000L, v.sizeBytes)
    }

    @Test
    fun `cover 可空`() {
        assertEquals("http://1.2.3.4:8000/covers/a.jpg", OnlineVideoMapper.map(dto).cover)
        assertNull(OnlineVideoMapper.map(dto.copy(cover = null)).cover)
    }
}