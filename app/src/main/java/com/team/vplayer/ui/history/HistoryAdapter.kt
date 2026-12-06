package com.team.vplayer.ui.history

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.team.vplayer.common.FormatUtils
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.model.HistoryItem
import com.team.vplayer.databinding.ItemHistoryBinding
import java.io.File

/** 历史列表适配器。**成员 A 拥有**。 */
class HistoryAdapter(
    private val onClick: (HistoryItem) -> Unit,
    private val onLongClick: (HistoryItem) -> Unit,
) : ListAdapter<HistoryItem, HistoryAdapter.VH>(DIFF) {

    /** 编辑（多选）模式。 */
    var selectionMode = false
    val selected = linkedSetOf<Long>()

    class VH(val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        with(holder.binding) {
            title.text = item.title
            progress.text = "看到 ${FormatUtils.duration(item.positionMs)} / ${FormatUtils.duration(item.durationMs)}"
            if (item.path.startsWith("http")) {
                val coverUrl = ServiceLocator.online.coverFor(item.videoId)
                if (coverUrl != null) cover.load(coverUrl) else cover.load(item.path)
            } else {
                cover.load(Uri.fromFile(File(item.path)))
            }
            checkBox.isVisible = selectionMode
            checkBox.isChecked = item.videoId in selected
            root.isSelected = item.videoId in selected
            root.setOnClickListener { onClick(item) }
            root.setOnLongClickListener {
                onLongClick(item)
                true
            }
        }
    }

    fun selectAll(items: List<HistoryItem>) {
        selected.addAll(items.map { it.videoId })
        notifyDataSetChanged()
    }

    fun clearSelection() {
        selected.clear()
        selectionMode = false
        notifyDataSetChanged()
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<HistoryItem>() {
            override fun areItemsTheSame(oldItem: HistoryItem, newItem: HistoryItem) =
                oldItem.videoId == newItem.videoId

            override fun areContentsTheSame(oldItem: HistoryItem, newItem: HistoryItem) =
                oldItem == newItem
        }
    }
}