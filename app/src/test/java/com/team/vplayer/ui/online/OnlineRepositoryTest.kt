package com.team.vplayer.ui.online

import com.team.vplayer.common.network.OnlineVideoApi
import com.team.vplayer.common.network.OnlineVideoDto
import com.team.vplayer.common.network.ServerUrlStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeStore(var url: String) : ServerUrlStore {
    override fun get() = url
    override fun set(url: String) {
        this.url = url
    }
}

private class FakeApi(
    private val result: List<OnlineVideoDto>,
    private val throwIt: Exception? = null,
) : OnlineVideoApi {
    override suspend fun listVideos(): List<OnlineVideoDto> {
        throwIt?.let { throw it }
        return result
    }
}

class OnlineRepositoryTest {
    private val one = OnlineVideoDto("v1", "A", "http://h/a.mp4")

    @Test
    fun `无地址时为 Empty`() = runBlocking {
        val repo = OnlineRepository(FakeStore("  ")) { FakeApi(listOf(one)) }
        repo.refresh()
        assertTrue(repo.status.value is OnlineStatus.Empty)
        assertTrue(repo.videos.value.isEmpty())
    }

    @Test
    fun `成功写入 videos 与 covers`() = runBlocking {
        val dto = one.copy(cover = "http://h/a.jpg")
        val repo = OnlineRepository(FakeStore("http://h:8000")) { FakeApi(listOf(dto)) }
        repo.refresh()
        assertEquals(OnlineStatus.Success(1), repo.status.value)
        assertEquals(1, repo.videos.value.size)
        val id = repo.videos.value[0].id
        assertEquals("http://h/a.jpg", repo.coverFor(id))
        assertEquals(repo.videos.value[0], repo.cachedById(id))
        assertNull(repo.cachedById(999L))
    }

    @Test
    fun `空列表为 Empty`() = runBlocking {
        val repo = OnlineRepository(FakeStore("http://h:8000")) { FakeApi(emptyList()) }
        repo.refresh()
        assertTrue(repo.status.value is OnlineStatus.Empty)
    }

    @Test
    fun `进入在线页时非 Loading 状态都应自动刷新`() {
        assertTrue(OnlineRefreshPolicy.shouldRefreshOnEnter(OnlineStatus.Idle))
        assertTrue(OnlineRefreshPolicy.shouldRefreshOnEnter(OnlineStatus.Empty))
        assertTrue(OnlineRefreshPolicy.shouldRefreshOnEnter(OnlineStatus.Error("x")))
        assertTrue(OnlineRefreshPolicy.shouldRefreshOnEnter(OnlineStatus.Success(1)))
    }

    @Test
    fun `Loading 状态不重复刷新`() {
        assertFalse(OnlineRefreshPolicy.shouldRefreshOnEnter(OnlineStatus.Loading))
    }

    @Test
    fun `地址被清空时清掉旧缓存`() = runBlocking {
        val store = FakeStore("http://h:8000")
        val repo = OnlineRepository(store) { FakeApi(listOf(one.copy(cover = "http://h/a.jpg"))) }
        repo.refresh()
        assertEquals(1, repo.videos.value.size)

        store.url = "   "
        repo.refresh()
        assertTrue(repo.videos.value.isEmpty())
        assertTrue(repo.covers.value.isEmpty())
        assertTrue(repo.status.value is OnlineStatus.Empty)
    }

    @Test
    fun `异常为 Error 且文案非空`() = runBlocking {
        val repo = OnlineRepository(FakeStore("http://h:8000")) {
            FakeApi(emptyList(), RuntimeException("boom"))
        }
        repo.refresh()
        assertTrue(repo.status.value is OnlineStatus.Error)
        assertTrue((repo.status.value as OnlineStatus.Error).message.isNotBlank())
    }
}