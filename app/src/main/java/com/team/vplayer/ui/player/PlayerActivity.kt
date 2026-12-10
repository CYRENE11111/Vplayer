package com.team.vplayer.ui.player

import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.team.vplayer.R
import com.team.vplayer.common.FormatUtils
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.model.Video
import com.team.vplayer.databinding.ActivityPlayerBinding
import com.team.vplayer.player.core.PlayerManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** 播放页。**成员 A 拥有**。
 *
 * 中间纯视频，上下黑边；点击屏幕才显示顶部视频名 + 底部进度条/功能栏。
 */
class PlayerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlayerBinding
    private lateinit var gestureController: GestureController

    private val playback get() = ServiceLocator.playback
    private val playerManager get() = ServiceLocator.playback as? PlayerManager

    private var currentVideo: Video? = null
    private var locked = false
    private var landscape = false

    private val handler = Handler(Looper.getMainLooper())
    private val hideControlsRunnable = Runnable { hideControls() }

    companion object {
        const val EXTRA_IDS = "extra_ids"
        const val EXTRA_INDEX = "extra_index"

        fun intent(context: Context, ids: ArrayList<Long>, index: Int): Intent =
            Intent(context, PlayerActivity::class.java)
                .putExtra(EXTRA_IDS, ids.toLongArray())
                .putExtra(EXTRA_INDEX, index)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        gestureController = GestureController(this) { toggleControls() }
        binding.gestureLayer.setOnTouchListener { _, event -> gestureController.onTouch(event) }

        setupControls()
        observeState()
        loadVideos()
    }

    private fun setupControls() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnPlayPause.setOnClickListener {
            playback.playPause()
            showControls()
        }
        binding.btnNext.setOnClickListener { playback.next() }
        binding.btnPrev.setOnClickListener { playback.previous() }
        binding.btnSpeed.setOnClickListener { PlayerMenuPopup.showSpeed(this, it) }
        binding.btnTimer.setOnClickListener { PlayerMenuPopup.showTimer(this, it) }
        binding.btnPip.setOnClickListener { playback.enterPip(this) }
        binding.btnLandscape.setOnClickListener { toggleLandscape() }
        binding.lockButton.setOnClickListener { toggleLock() }
        binding.lockOverlay.setOnClickListener { toggleLock() }

        binding.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {}
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                handler.removeCallbacks(hideControlsRunnable)
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                playback.seekTo((seekBar?.progress?.toLong() ?: 0L) * 1000L)
                showControls()
            }
        })
    }

    private fun observeState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                playback.state.collect { st ->
                    binding.title.text = st.current?.title.orEmpty()
                    binding.btnPlayPause.setImageResource(
                        if (st.isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                    )
                    binding.position.text = FormatUtils.duration(st.positionMs)
                    binding.duration.text = FormatUtils.duration(st.durationMs)
                    binding.seekBar.max = (st.durationMs / 1000L).toInt().coerceAtLeast(0)
                    binding.seekBar.progress = (st.positionMs / 1000L).toInt()
                    binding.buffering.isVisible = st.isBuffering
                    binding.errorView.isVisible = st.error != null
                    binding.errorView.text = st.error.orEmpty()
                    currentVideo = st.current
                }
            }
        }
    }

    private fun loadVideos() {
        val ids = intent.getLongArrayExtra(EXTRA_IDS)?.toList() ?: emptyList()
        val index = intent.getIntExtra(EXTRA_INDEX, 0)

        playerManager?.ensurePlayer(this)
        playerManager?.attachTo(binding.playerView)

        lifecycleScope.launch {
            val videos = resolveVideos(ids)
            if (videos.isEmpty()) {
                Toast.makeText(this@PlayerActivity, R.string.online_unavailable, Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }
            playback.setItems(videos, index)
            // 按设置应用字幕开关（关闭时禁用字幕轨）
            playback.setSubtitlesEnabled(ServiceLocator.repository.subtitleEnabled)
            ServiceLocator.repository.saveQueue(ids)

            val video = videos.getOrNull(index) ?: return@launch
            ServiceLocator.repository.addHistory(video)

            val progress = ServiceLocator.repository.getProgress(video.id)
            if (progress != null && progress.positionMs > 0 &&
                progress.positionMs < progress.durationMs - 5_000L
            ) {
                playback.seekTo(progress.positionMs)
            }

            // 进入后先显示一次控件，随后自动隐藏
            showControls()
        }
    }

    /**
     * 按 id 解析播放列表：正数 id 从本地（Room）取，负数 id（在线视频）从
     * OnlineRepository 内存缓存取；缓存缺失时自动刷新一次再重试。
     */
    private suspend fun resolveVideos(ids: List<Long>): List<Video> {
        val local = ServiceLocator.repository.videos.first()
        fun resolve(): List<Video> = ids.mapNotNull { id ->
            local.firstOrNull { it.id == id } ?: ServiceLocator.online.cachedById(id)
        }
        var videos = resolve()
        val hasOnline = ids.any { it < 0 }
        if (hasOnline && videos.size < ids.size) {
            binding.buffering.isVisible = true
            ServiceLocator.online.refresh()
            videos = resolve()
        }
        return videos
    }

    private fun toggleControls() {
        if (locked) return
        if (binding.controlsContainer.isVisible) hideControls() else showControls()
    }

    private fun showControls() {
        binding.controlsContainer.isVisible = true
        binding.lockOverlay.isVisible = false
        handler.removeCallbacks(hideControlsRunnable)
        if (playback.state.value.isPlaying) {
            handler.postDelayed(hideControlsRunnable, 4_000L)
        }
    }

    private fun hideControls() {
        handler.removeCallbacks(hideControlsRunnable)
        binding.controlsContainer.isVisible = false
    }

    private fun toggleLock() {
        locked = !locked
        binding.lockButton.setImageResource(
            if (locked) R.drawable.ic_lock else R.drawable.ic_lock_open,
        )
        if (locked) {
            handler.removeCallbacks(hideControlsRunnable)
            binding.controlsContainer.isVisible = false
            binding.lockOverlay.isVisible = true
        } else {
            binding.lockOverlay.isVisible = false
            showControls()
        }
    }

    private fun toggleLandscape() {
        landscape = !landscape
        requestedOrientation = if (landscape) {
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        showControls()
    }

    override fun onPause() {
        super.onPause()
        saveProgress()
    }

    override fun onDestroy() {
        saveProgress()
        binding.playerView.player = null
        if (isFinishing) {
            // 用户主动退出播放页：停止播放，避免返回后音频仍在后台继续。
            // PlaybackService 未运行时，只能由界面释放播放器。
            playback.release()
        }
        super.onDestroy()
    }

    private fun saveProgress() {
        val video = currentVideo ?: return
        val st = playback.state.value
        lifecycleScope.launch {
            ServiceLocator.repository.saveProgress(video.id, st.positionMs, st.durationMs)
        }
    }
}