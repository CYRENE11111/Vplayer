package com.team.vplayer.ui.online

import com.team.vplayer.common.network.OnlineVideoApi
import com.team.vplayer.common.network.ServerConfig
import com.team.vplayer.common.network.ServerUrlStore
import com.team.vplayer.data.model.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** 在线片源加载状态。**成员 A 拥有**（联网功能）。 */
sealed interface OnlineStatus {
    data object Idle : OnlineStatus
    data object Loading : OnlineStatus
    data class Success(val count: Int) : OnlineStatus
    data class Error(val message: String) : OnlineStatus
    data object Empty : OnlineStatus
}

/**
 * 进入在线页时是否自动刷新：只要不在 Loading 就刷新。
 * 这样"去设置填好地址再回来"或"服务器恢复后回来"都会自动拉取。
 */
object OnlineRefreshPolicy {
    fun shouldRefreshOnEnter(status: OnlineStatus): Boolean = status !is OnlineStatus.Loading
}

/**
 * 在线片源数据源。**成员 A 拥有**（联网功能）。
 *
 * 在线列表只放内存（不进 Room）。地址为空 / 连不上 / 列表为空分别对应
 * [OnlineStatus.Empty] / [OnlineStatus.Error] / [OnlineStatus.Empty]。
 */
class OnlineRepository(
    private val store: ServerUrlStore,
    private val apiFactory: (String) -> OnlineVideoApi,
) {
    private val _videos = MutableStateFlow<List<Video>>(emptyList())
    val videos: StateFlow<List<Video>> = _videos.asStateFlow()

    private val _covers = MutableStateFlow<Map<Long, String>>(emptyMap())
    val covers: StateFlow<Map<Long, String>> = _covers.asStateFlow()

    private val _status = MutableStateFlow<OnlineStatus>(OnlineStatus.Idle)
    val status: StateFlow<OnlineStatus> = _status.asStateFlow()

    suspend fun refresh() {
        val base = ServerConfig.normalize(store.get())
        if (base == null) {
            _videos.value = emptyList()
            _covers.value = emptyMap()
            _status.value = OnlineStatus.Empty
            return
        }
        _status.value = OnlineStatus.Loading
        try {
            val list = apiFactory(base).listVideos()
            if (list.isEmpty()) {
                _videos.value = emptyList()
                _covers.value = emptyMap()
                _status.value = OnlineStatus.Empty
            } else {
                val mapped = list.map { OnlineVideoMapper.map(it) }
                _videos.value = mapped.map { it.video }
                _covers.value = mapped
                    .mapNotNull { m -> m.cover?.let { c -> m.video.id to c } }
                    .toMap()
                _status.value = OnlineStatus.Success(mapped.size)
            }
        } catch (e: Exception) {
            _status.value = OnlineStatus.Error(messageFor(e))
        }
    }

    fun cachedById(id: Long): Video? = _videos.value.firstOrNull { it.id == id }

    fun coverFor(id: Long): String? = _covers.value[id]

    private fun messageFor(e: Exception): String = when (e) {
        is UnknownHostException -> "服务器地址无法解析"
        is SocketTimeoutException -> "连接超时，请检查服务器是否开启"
        is ConnectException -> "连不上服务器，请检查地址和网络"
        is HttpException -> "服务器返回错误（${e.code()}）"
        else -> "加载失败"
    }
}