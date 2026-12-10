package com.team.vplayer.common.network

import com.google.gson.annotations.SerializedName

/** 服务器返回的在线视频条目。**成员 A 拥有**（联网功能）。 */
data class OnlineVideoDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String,
    @SerializedName("url") val url: String,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("durationMs") val durationMs: Long? = null,
    @SerializedName("sizeBytes") val sizeBytes: Long? = null,
)