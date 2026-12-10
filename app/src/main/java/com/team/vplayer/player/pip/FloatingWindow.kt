package com.team.vplayer.player.pip

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView

/** 悬浮窗播放。**成员 C 拥有**。需要 SYSTEM_ALERT_WINDOW 权限。 */
class FloatingWindow(private val context: Context) {

    private var view: PlayerView? = null

    @SuppressLint("ClickableViewAccessibility")
    fun show(player: Player?) {
        if (view != null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            return
        }
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val pv = PlayerView(context)
        pv.useController = false
        pv.player = player

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            width = 640
            height = 360
            x = 100
            y = 200
        }
        runCatching { wm.addView(pv, params) }
        view = pv
    }

    fun dismiss() {
        val pv = view ?: return
        runCatching {
            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).removeView(pv)
        }
        view = null
    }
}