package com.deepseek.balancewidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

/**
 * DeepSeek 余额 Widget - 桌面小部件
 *
 * 占 2x2 网格（4个图标位置），显示 DeepSeek 账户可用余额
 */
class BalanceWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)

        // 处理自定义刷新动作
        if (intent.action == ACTION_REFRESH) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetId = intent.getIntExtra(
                EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                // 触发服务更新
                BalanceUpdateService.startUpdate(context, appWidgetId)
            } else {
                // 如果没有指定 ID，更新所有 Widget
                val widgetIds = appWidgetManager.getAppWidgetIds(
                    android.content.ComponentName(context, BalanceWidget::class.java)
                )
                for (widgetId in widgetIds) {
                    BalanceUpdateService.startUpdate(context, widgetId)
                }
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.deepseek.balancewidget.ACTION_REFRESH"
        const val EXTRA_APPWIDGET_ID = "appWidgetId"

        /**
         * 更新单个 Widget 的界面
         */
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_layout)

            // 检查是否有缓存的余额数据
            val cachedBalance = BalanceUpdateService.getCachedBalance(context)
            val cachedCurrency = BalanceUpdateService.getCachedCurrency(context)
            val lastUpdateTime = BalanceUpdateService.getLastUpdateTime(context)

            if (cachedBalance != null) {
                // 显示缓存的余额
                views.setTextViewText(R.id.balance_amount, cachedBalance)
                views.setTextViewText(R.id.currency_symbol, cachedCurrency)
                views.setViewVisibility(R.id.balance_amount, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.currency_symbol, android.view.View.VISIBLE)
                views.setViewVisibility(R.id.balance_label, android.view.View.VISIBLE)

                if (lastUpdateTime != null) {
                    views.setTextViewText(R.id.last_update, "${context.getString(R.string.last_update_label)} $lastUpdateTime")
                    views.setViewVisibility(R.id.last_update, android.view.View.VISIBLE)
                }
            } else {
                // 没有缓存数据，显示加载中
                views.setTextViewText(R.id.balance_amount, "--")
                views.setTextViewText(R.id.balance_label, context.getString(R.string.loading))
                views.setViewVisibility(R.id.last_update, android.view.View.GONE)
            }

            // 设置刷新按钮点击事件 - 直接发送广播到 Widget Provider
            val refreshIntent = Intent(context, BalanceWidget::class.java).apply {
                action = ACTION_REFRESH
                putExtra(EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.refresh_button, refreshPendingIntent)

            // 更新 Widget
            appWidgetManager.updateAppWidget(appWidgetId, views)

            // 触发后台获取最新余额
            BalanceUpdateService.startUpdate(context, appWidgetId)
        }
    }
}