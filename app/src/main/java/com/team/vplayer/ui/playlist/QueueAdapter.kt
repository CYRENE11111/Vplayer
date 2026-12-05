package com.team.vplayer.ui.playlist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.team.vplayer.common.FormatUtils
import com.team.vplayer.data.model.Video
import com.team.vplayer.databinding.ItemQueueBinding

/** 播放列表适配器。**成员 A 拥有**。 */
class QueueAdapter(
    var currentIndex: Int = -1,
    private val onClick: (Int) -> Unit,
) : ListAdapter<Video, QueueAdapter.VH>(DIFF) {

    class VH(val binding: ItemQueueBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemQueueBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val video = getItem(position)
        with(holder.binding) {
            title.text = video.title
            duration.text = FormatUtils.duration(video.durationMs)
            root.isSelected = position == currentIndex
            root.setOnClickListener { onClick(position) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Video>() {
            override fun areItemsTheSame(oldItem: Video, newItem: Video) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Video, newItem: Video) = oldItem == newItem
        }
    }
}