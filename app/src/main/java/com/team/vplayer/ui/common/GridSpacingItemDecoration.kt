package com.team.vplayer.ui.common

import android.graphics.Rect
import android.view.View
import androidx.recyclerview.widget.RecyclerView

/** 网格列表间距。**成员 A 拥有**。 */
class GridSpacingItemDecoration(
    private val spacingPx: Int,
    private val includeEdge: Boolean = true,
) : RecyclerView.ItemDecoration() {

    override fun getItemOffsets(
        outRect: Rect,
        view: View,
        parent: RecyclerView,
        state: RecyclerView.State,
    ) {
        val pad = if (includeEdge) spacingPx else 0
        outRect.set(pad, pad, pad, pad)
    }
}