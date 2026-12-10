package com.team.vplayer.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.team.vplayer.R
import com.team.vplayer.data.model.HistoryItem
import com.team.vplayer.databinding.FragmentHistoryBinding
import com.team.vplayer.ui.player.PlayerActivity
import kotlinx.coroutines.launch

/** 历史 / 收藏页。**成员 A 拥有**。 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var adapter: HistoryAdapter
    private var currentList: List<HistoryItem> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = HistoryAdapter(
            onClick = { item ->
                if (adapter.selectionMode) toggleSelect(item) else openPlayer(item)
            },
            onLongClick = { item -> enterSelection(item); true },
        )
        binding.recycler.layoutManager = LinearLayoutManager(requireContext())
        binding.recycler.adapter = adapter

        binding.clearButton.setOnClickListener { confirmClearHistory() }
        binding.btnSelectAll.setOnClickListener { toggleSelectAll() }
        binding.btnDeleteSelected.setOnClickListener { deleteSelected() }
        binding.btnExitEdit.setOnClickListener { exitSelection() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    currentList = state.history
                    adapter.submitList(state.history)
                    binding.emptyView.isVisible = state.history.isEmpty()
                }
            }
        }
    }

    /** 清空历史前二次确认 */
    private fun confirmClearHistory() {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.clear_history)
            .setMessage(R.string.clear_history_confirm)
            .setPositiveButton(R.string.confirm) { _, _ -> viewModel.clearHistory() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** 长按：进入多选编辑模式，并选中该条 */
    private fun enterSelection(item: HistoryItem) {
        adapter.selectionMode = true
        adapter.selected.clear()
        adapter.selected.add(item.videoId)
        binding.editBar.isVisible = true
        adapter.notifyDataSetChanged()
        updateCount()
    }

    private fun exitSelection() {
        adapter.clearSelection()
        binding.editBar.isVisible = false
    }

    private fun toggleSelect(item: HistoryItem) {
        if (adapter.selected.contains(item.videoId)) {
            adapter.selected.remove(item.videoId)
        } else {
            adapter.selected.add(item.videoId)
        }
        adapter.notifyDataSetChanged()
        updateCount()
    }

    private fun toggleSelectAll() {
        if (adapter.selected.size == currentList.size) {
            adapter.selected.clear()
        } else {
            adapter.selectAll(currentList)
        }
        updateCount()
    }

    private fun deleteSelected() {
        val ids = adapter.selected.toList()
        if (ids.isEmpty()) return
        viewModel.removeHistories(ids)
        exitSelection()
    }

    private fun updateCount() {
        binding.selectedCount.text = getString(R.string.selected_count, adapter.selected.size)
    }

    private fun openPlayer(item: HistoryItem) {
        val ids = arrayListOf(item.videoId)
        startActivity(PlayerActivity.intent(requireContext(), ids, 0))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}