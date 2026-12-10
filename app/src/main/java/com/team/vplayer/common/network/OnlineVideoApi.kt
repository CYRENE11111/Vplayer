package com.team.vplayer.common.network

import retrofit2.http.GET

/** 在线片源接口。**成员 A 拥有**（联网功能）。 */
interface OnlineVideoApi {

    @GET("api/videos")
    suspend fun listVideos(): List<OnlineVideoDto>
}