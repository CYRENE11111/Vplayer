package com.team.vplayer.ui.home

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.team.vplayer.common.FormatUtils
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.model.Video
import com.team.vplayer.databinding.ItemVideoBinding
import java.io.File

/** 首页视频列表适配器。**成员 A 拥有**。 */
class VideoAdapter(
    private val onClick: (Video) -> Unit,
    private val onLongClick: (Video) -> Unit,
) : ListAdapter<Video, VideoAdapter.VH>(DIFF) {

    class VH(val binding: ItemVideoBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemVideoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val video = getItem(position)
        with(holder.binding) {
            title.text = video.title
            duration.text = FormatUtils.duration(video.durationMs)
            folder.text = "${video.folderName} · ${FormatUtils.size(video.sizeBytes)}"
            if (video.path.startsWith("http")) {
                val coverUrl = ServiceLocator.online.coverFor(video.id)
                if (coverUrl != null) cover.load(coverUrl) else cover.load(video.path)
            } else {
                cover.load(Uri.fromFile(File(video.path)))
            }
            root.setOnClickListener { onClick(video) }
            root.setOnLongClickListener {
                onLongClick(video)
                true
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Video>() {
            override fun areItemsTheSame(oldItem: Video, newItem: Video) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Video, newItem: Video) = oldItem == newItem
        }
    }
}