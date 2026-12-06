package com.team.vplayer.ui.history

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.VideoRepository
import com.team.vplayer.data.model.HistoryItem
import com.team.vplayer.data.model.Video
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 历史/收藏 UI 状态。 */
data class HistoryUiState(
    val history: List<HistoryItem> = emptyList(),
    val favorites: List<Video> = emptyList(),
)

/** 历史与收藏。**成员 A 拥有**。 */
class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val repo: VideoRepository = ServiceLocator.repository
    private val onlineRepo = ServiceLocator.online

    val uiState: StateFlow<HistoryUiState> =
        combine(
            repo.history, repo.videos, repo.favoriteIds, onlineRepo.videos,
        ) { history, videos, favIds, onlineVideos ->
            val favSet = favIds.toSet()
            HistoryUiState(
                history = history,
                // 本地收藏 + 在线收藏（在线 id 为负数，来自 OnlineRepository 内存列表）
                favorites = videos.filter { it.id in favSet } +
                    onlineVideos.filter { it.id in favSet },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun removeHistory(videoId: Long) {
        viewModelScope.launch { repo.removeHistory(videoId) }
    }

    fun removeHistories(ids: List<Long>) {
        viewModelScope.launch { ids.forEach { repo.removeHistory(it) } }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }
}