package com.team.vplayer.ui.player

import android.content.Context
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.R as MaterialR
import com.google.android.material.color.MaterialColors
import com.team.vplayer.R
import com.team.vplayer.common.FormatUtils
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.player.core.PlayerManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/** 播放页弹窗菜单（倍速 / 定时 / 重复）。**成员 A 拥有**。 */
object PlayerMenuPopup {

    private val SPEEDS = floatArrayOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f)

    /** 定时预设档位（分钟）。 */
    private val TIMER_OPTIONS = intArrayOf(15, 30, 60, 90)

    /** 自定义定时的上限（分钟）。 */
    private const val MAX_TIMER_MINUTES = 480

    /** 定时菜单打开期间收集倒计时。 */
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun showSpeed(context: Context, anchor: View) {
        val popup = PopupMenu(context, anchor)
        SPEEDS.forEachIndexed { index, speed -> popup.menu.add(0, index, index, "${speed}x") }
        popup.setOnMenuItemClickListener { item ->
            ServiceLocator.playback.setSpeed(SPEEDS[item.itemId])
            true
        }
        popup.show()
    }

    fun showTimer(context: Context, anchor: View) {
        val density = context.resources.displayMetrics.density
        val pad = (18 * density).toInt()
        val titleColor = themedTextColor(context)

        val title = TextView(context).apply {
            text = context.getString(R.string.player_timer)
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(titleColor)
        }
        val countdown = TextView(context).apply {
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(titleColor)
        }
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(pad, pad / 2, pad, 0)
            addView(title)
            addView(countdown)
        }

        val labels = TIMER_OPTIONS.map { context.getString(R.string.sleep_timer_option, it) }
            .toMutableList()
        labels.add(context.getString(R.string.sleep_timer_custom))

        val dialog = AlertDialog.Builder(context)
            .setCustomTitle(header)
            .setItems(labels.toTypedArray()) { _, which ->
                if (which < TIMER_OPTIONS.size) {
                    startTimer(context, TIMER_OPTIONS[which])
                } else {
                    showCustomTimer(context)
                }
            }
            .setNegativeButton(R.string.sleep_timer_off) { _, _ -> cancelTimer(context) }
            .setNeutralButton(R.string.cancel, null)
            .show()

        // 打开期间每秒刷新剩余时间
        countdown.text = context.getString(R.string.sleep_timer_none)
        val job = scope.launch {
            ServiceLocator.playback.state.collect { st ->
                countdown.text = if (st.sleepTimerRemainingMs > 0) {
                    context.getString(
                        R.string.sleep_timer_remaining,
                        FormatUtils.duration(st.sleepTimerRemainingMs),
                    )
                } else {
                    context.getString(R.string.sleep_timer_none)
                }
            }
        }
        dialog.setOnDismissListener { job.cancel() }
    }

    /** 取当前主题（含夜间模式）的主文字颜色。 */
    private fun themedTextColor(context: Context): Int =
        MaterialColors.getColor(context, MaterialR.attr.colorOnSurface, 0xFF212121.toInt())

    /** 自定义分钟数输入。 */
    private fun showCustomTimer(context: Context) {
        val input = EditText(context).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = context.getString(R.string.sleep_timer_custom_hint)
            textSize = 16f
        }
        val density = context.resources.displayMetrics.density
        val container = FrameLayout(context).apply {
            setPadding(
                (20 * density).toInt(),
                (12 * density).toInt(),
                (20 * density).toInt(),
                0,
            )
            addView(input)
        }
        AlertDialog.Builder(context)
            .setTitle(R.string.sleep_timer_custom_title)
            .setView(container)
            .setPositiveButton(R.string.confirm) { _, _ ->
                val minutes = input.text.toString().toIntOrNull() ?: 0
                if (minutes in 1..MAX_TIMER_MINUTES) {
                    startTimer(context, minutes)
                } else {
                    Toast.makeText(
                        context,
                        R.string.sleep_timer_invalid,
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun startTimer(context: Context, minutes: Int) {
        (ServiceLocator.playback as? PlayerManager)?.startSleepTimer(minutes)
        Toast.makeText(
            context,
            context.getString(R.string.sleep_timer_set, minutes),
            Toast.LENGTH_SHORT,
        ).show()
    }

    private fun cancelTimer(context: Context) {
        (ServiceLocator.playback as? PlayerManager)?.cancelSleepTimer()
        Toast.makeText(context, R.string.sleep_timer_cancelled, Toast.LENGTH_SHORT).show()
    }
}