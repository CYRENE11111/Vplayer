package com.team.vplayer.player.pip

import android.app.Activity
import android.app.PictureInPictureParams
import android.os.Build
import androidx.media3.common.Player

/** 画中画 / 悬浮窗入口。**成员 C 拥有**。 */
object PipManager {

    private var floating: FloatingWindow? = null

    fun enterPip(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            activity.enterPictureInPictureMode(PictureInPictureParams.Builder().build())
        }
    }

    fun isInPip(activity: Activity): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && activity.isInPictureInPictureMode

    fun showFloatingWindow(activity: Activity, player: Player?) {
        if (floating == null) floating = FloatingWindow(activity.applicationContext)
        floating?.show(player)
    }

    fun hideFloatingWindow() {
        floating?.dismiss()
        floating = null
    }
}