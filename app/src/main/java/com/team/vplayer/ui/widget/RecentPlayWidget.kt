package com.team.vplayer.ui.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.team.vplayer.R
import com.team.vplayer.common.ServiceLocator
import com.team.vplayer.data.DataManager
import com.team.vplayer.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** 桌面小组件：最近播放。**成员 A 拥有**，数据来自成员 B。 */
class RecentPlayWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                DataManager.init(context)
                val recent = ServiceLocator.repository.getRecentPlayed(1).firstOrNull()
                for (id in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_recent)
                    views.setTextViewText(
                        R.id.widgetTitle,
                        recent?.title ?: "还没有播放记录",
                    )
                    views.setOnClickPendingIntent(R.id.widgetRoot, openAppIntent(context))
                    appWidgetManager.updateAppWidget(id, views)
                }
            } catch (_: Exception) {
                // 忽略：小组件更新失败不影响主 App
            } finally {
                pending.finish()
            }
        }
    }

    override fun onEnabled(context: Context) {
        updateAll(context)
    }

    private fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, RecentPlayWidget::class.java))
        onUpdate(context, manager, ids)
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}