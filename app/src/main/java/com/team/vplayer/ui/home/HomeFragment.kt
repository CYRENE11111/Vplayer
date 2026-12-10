package com.team.vplayer.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.SearchView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.tabs.TabLayout
import com.team.vplayer.R
import com.team.vplayer.common.network.OnlinePrefs
import com.team.vplayer.common.network.ServerConfig
import com.team.vplayer.data.model.Video
import com.team.vplayer.data.util.SortType
import com.team.vplayer.databinding.FragmentHomeBinding
import com.team.vplayer.ui.common.GridSpacingItemDecoration
import com.team.vplayer.ui.online.OnlineStatus
import com.team.vplayer.ui.player.PlayerActivity
import kotlinx.coroutines.launch

/** 首页：本地 / 在线视频列表。**成员 A 拥有**。 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: VideoAdapter
    private var currentList: List<Video> = emptyList()
    private var source = Source.LOCAL

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = VideoAdapter(
            onClick = { video -> openPlayer(video) },
            onLongClick = { video -> viewModel.toggleFavorite(video); true },
        )
        binding.recycler.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recycler.adapter = adapter
        binding.recycler.addItemDecoration(
            GridSpacingItemDecoration(resources.getDimensionPixelSize(R.dimen.space_s)),
        )

        // 本地 / 在线 切换
        val tabs = binding.sourceTabs
        tabs.addTab(tabs.newTab().setText(R.string.tab_local))
        tabs.addTab(tabs.newTab().setText(R.string.tab_online))
        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val s = if (tab.position == 0) Source.LOCAL else Source.ONLINE
                source = s
                viewModel.setSource(s)
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.retryButton.setOnClickListener { viewModel.refresh() }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                viewModel.setQuery(query.orEmpty()); return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.setQuery(newText.orEmpty()); return true
            }
        })

        binding.sortButton.setOnClickListener { anchor -> showSortMenu(anchor) }
        binding.columnButton.setOnClickListener { viewModel.toggleColumns() }
        binding.refreshButton.setOnClickListener { viewModel.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    currentList = state.videos
                    adapter.submitList(state.videos)
                    applyState(state)

                    (binding.recycler.layoutManager as? GridLayoutManager)?.let { lm ->
                        if (lm.spanCount != state.columns) lm.spanCount = state.columns
                    }
                    binding.columnButton.setImageResource(
                        if (state.columns == 1) R.drawable.ic_grid else R.drawable.ic_list,
                    )
                }
            }
        }
    }

    /** 根据模式与在线状态设置空态/错误态/重试按钮。 */
    private fun applyState(state: HomeUiState) {
        val online = state.source == Source.ONLINE
        val status = state.onlineStatus
        binding.retryButton.isVisible = online && status is OnlineStatus.Error
        when {
            !online -> {
                binding.emptyView.isVisible = state.videos.isEmpty()
                binding.emptyView.text = getString(R.string.home_empty)
            }
            status is OnlineStatus.Loading -> {
                binding.emptyView.isVisible = true
                binding.emptyView.text = getString(R.string.online_loading)
            }
            status is OnlineStatus.Error -> {
                binding.emptyView.isVisible = true
                binding.emptyView.text = getString(R.string.online_error)
            }
            status is OnlineStatus.Empty -> {
                binding.emptyView.isVisible = true
                binding.emptyView.text = if (hasServerUrl()) {
                    getString(R.string.online_empty)
                } else {
                    getString(R.string.online_no_server)
                }
            }
            else -> binding.emptyView.isVisible = state.videos.isEmpty()
        }
    }

    private fun hasServerUrl(): Boolean =
        ServerConfig.normalize(OnlinePrefs(requireContext()).get()) != null

    private fun showSortMenu(anchor: View) {
        val types = arrayOf(SortType.NAME, SortType.DURATION, SortType.SIZE, SortType.TIME)
        val labels = arrayOf(
            getString(R.string.sort_name),
            getString(R.string.sort_duration),
            getString(R.string.sort_size),
            getString(R.string.sort_time),
        )
        PopupMenu(requireContext(), anchor).apply {
            types.forEachIndexed { index, _ -> menu.add(0, index, index, labels[index]) }
            setOnMenuItemClickListener { item ->
                viewModel.setSortType(types[item.itemId])
                true
            }
            show()
        }
    }

    private fun openPlayer(video: Video) {
        val ids = ArrayList(currentList.map { it.id })
        val index = ids.indexOf(video.id).coerceAtLeast(0)
        startActivity(PlayerActivity.intent(requireContext(), ids, index))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}