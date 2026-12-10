package com.team.vplayer.data.repository

import com.team.vplayer.data.VideoRepository
import com.team.vplayer.data.db.VideoDatabase
import com.team.vplayer.data.model.Favorite
import com.team.vplayer.data.model.Folder
import com.team.vplayer.data.model.HistoryItem
import com.team.vplayer.data.model.Progress
import com.team.vplayer.data.model.QueueItem
import com.team.vplayer.data.model.Video
import com.team.vplayer.data.prefs.Prefs
import com.team.vplayer.data.scanner.VideoScanner
import com.team.vplayer.data.util.SortType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * [VideoRepository] 的默认实现。**成员 B 拥有**。
 */
class VideoRepositoryImpl(
    private val db: VideoDatabase,
    private val scanner: VideoScanner,
    private val prefs: Prefs,
) : VideoRepository {

    override val videos: Flow<List<Video>> = db.videoDao().observeAll()

    override val folders: Flow<List<Folder>> = db.videoDao().observeAll().map { list ->
        list.groupBy { it.folderName }
            .map { (name, group) ->
                Folder(
                    name = name,
                    path = group.first().path.substringBeforeLast('/', ""),
                    videoCount = group.size,
                    coverVideoId = group.first().id,
                )
            }
            .sortedBy { it.name }
    }

    override suspend fun search(query: String): List<Video> {
        val all = db.videoDao().getAll()
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter {
            it.title.contains(q, ignoreCase = true) || it.folderName.contains(q, ignoreCase = true)
        }
    }

    override suspend fun refresh() {
        val scanned = scanner.scan()
        db.videoDao().clear()
        if (scanned.isNotEmpty()) db.videoDao().insertAll(scanned)
    }

    override suspend fun addHistory(video: Video) {
        db.historyDao().upsert(
            HistoryItem(
                videoId = video.id,
                title = video.title,
                path = video.path,
                positionMs = 0L,
                durationMs = video.durationMs,
                watchedAt = System.currentTimeMillis(),
            ),
        )
    }

    override val history: Flow<List<HistoryItem>> = db.historyDao().observeAll()

    override suspend fun clearHistory() = db.historyDao().clear()

    override suspend fun removeHistory(id: Long) = db.historyDao().deleteById(id)

    override suspend fun isFavorite(id: Long): Boolean = db.favoriteDao().isFavorite(id)

    override val favoriteIds = db.favoriteDao().observeIds()

    override suspend fun toggleFavorite(id: Long) {
        if (db.favoriteDao().isFavorite(id)) {
            db.favoriteDao().remove(id)
        } else {
            db.favoriteDao().add(Favorite(id))
        }
    }

    override suspend fun saveProgress(id: Long, positionMs: Long, durationMs: Long) {
        db.progressDao().upsert(Progress(id, positionMs, durationMs))
        // 同步更新历史条目的“看到”进度，否则历史页永远显示 00:00
        val history = db.historyDao().getByVideoId(id) ?: return
        db.historyDao().upsert(
            history.copy(positionMs = positionMs, durationMs = durationMs),
        )
    }

    override suspend fun getProgress(id: Long): Progress? = db.progressDao().get(id)

    override suspend fun saveQueue(videoIds: List<Long>) {
        db.queueDao().clear()
        if (videoIds.isNotEmpty()) {
            db.queueDao().insertAll(videoIds.mapIndexed { index, id -> QueueItem(id, index) })
        }
    }

    override suspend fun getQueue(): List<Long> = db.queueDao().getAll().map { it.videoId }

    override suspend fun getRecentPlayed(limit: Int): List<HistoryItem> =
        db.historyDao().getRecent(limit)

    override var playbackSpeed: Float
        get() = prefs.playbackSpeed
        set(value) { prefs.playbackSpeed = value }

    override var autoPlayNext: Boolean
        get() = prefs.autoPlayNext
        set(value) { prefs.autoPlayNext = value }

    override var subtitleEnabled: Boolean
        get() = prefs.subtitleEnabled
        set(value) { prefs.subtitleEnabled = value }

    override var hardwareDecode: Boolean
        get() = prefs.hardwareDecode
        set(value) { prefs.hardwareDecode = value }

    override var sortType: SortType
        get() = runCatching { SortType.valueOf(prefs.sortType) }.getOrDefault(SortType.TIME)
        set(value) { prefs.sortType = value.name }

    override var columnCount: Int
        get() = prefs.columnCount.coerceIn(1, 2)
        set(value) { prefs.columnCount = value.coerceIn(1, 2) }
}