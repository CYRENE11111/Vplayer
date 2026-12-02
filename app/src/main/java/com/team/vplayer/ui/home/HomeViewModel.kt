package com.team.vplayer.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.VideoRepository
import com.team.vplayer.data.model.Video
import com.team.vplayer.data.util.SortType
import com.team.vplayer.data.util.VideoSorter
import com.team.vplayer.ui.online.OnlineRefreshPolicy
import com.team.vplayer.ui.online.OnlineStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 首页模式。**成员 A 拥有**（联网功能）。 */
enum class Source { LOCAL, ONLINE }

/** 首页 UI 状态。 */
data class HomeUiState(
    val source: Source = Source.LOCAL,
    val videos: List<Video> = emptyList(),
    val query: String = "",
    val columns: Int = 2,
    val onlineStatus: OnlineStatus = OnlineStatus.Idle,
)

/** 首页数据、排序、单列/双列。**成员 A 拥有**，本地数据来自 B，在线数据来自 A 的 OnlineRepository。 */
class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: VideoRepository = ServiceLocator.repository
    private val onlineRepo = ServiceLocator.online

    private val query = MutableStateFlow("")
    // 初始值从偏好读取，切换页面/重启后保持
    private val sortType = MutableStateFlow(repo.sortType)
    private val columns = MutableStateFlow(repo.columnCount)
    private val source = MutableStateFlow(Source.LOCAL)

    val uiState: StateFlow<HomeUiState> = combine(
        combine(repo.videos, onlineRepo.videos) { local, online -> local to online },
        combine(onlineRepo.status, query) { status, q -> status to q },
        combine(sortType, columns, source) { sort, cols, src -> Triple(sort, cols, src) },
    ) { (local, online), (status, q), (sort, cols, src) ->
        val raw = if (src == Source.LOCAL) local else online
        val filtered = if (q.isBlank()) raw else {
            raw.filter { it.title.contains(q, ignoreCase = true) }
        }
        HomeUiState(
            source = src,
            videos = VideoSorter.sort(filtered, sort),
            query = q,
            columns = cols,
            onlineStatus = status,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** 切换本地 / 在线；进入在线页时按策略自动拉取（非 Loading 即刷新）。 */
    fun setSource(s: Source) {
        source.value = s
        if (s == Source.ONLINE &&
            OnlineRefreshPolicy.shouldRefreshOnEnter(onlineRepo.status.value)
        ) {
            viewModelScope.launch { onlineRepo.refresh() }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            if (source.value == Source.ONLINE) onlineRepo.refresh() else repo.refresh()
        }
    }

    fun setQuery(text: String) {
        query.value = text
    }

    fun setSortType(type: SortType) {
        sortType.value = type
        repo.sortType = type
    }

    fun toggleColumns() {
        val next = if (columns.value == 2) 1 else 2
        columns.value = next
        repo.columnCount = next
    }

    fun toggleFavorite(video: Video) {
        viewModelScope.launch { repo.toggleFavorite(video.id) }
    }
}