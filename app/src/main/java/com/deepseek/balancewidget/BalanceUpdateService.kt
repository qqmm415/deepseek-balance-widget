package com.deepseek.balancewidget

import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.IBinder
import android.widget.RemoteViews
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * 余额更新服务 - 负责调用 DeepSeek API 获取余额并更新 Widget
 */
class BalanceUpdateService : Service() {

    private val executor = Executors.newSingleThreadExecutor()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "deepseek_balance_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_BALANCE = "cached_balance"
        private const val KEY_CURRENCY = "cached_currency"
        private const val KEY_LAST_UPDATE = "last_update_time"

        const val ACTION_UPDATE = "com.deepseek.balancewidget.ACTION_UPDATE"
        const val EXTRA_APPWIDGET_ID = "appWidgetId"

        private const val API_URL = "https://api.deepseek.com/user/balance"

        /**
         * 启动更新服务的便捷方法
         */
        fun startUpdate(context: Context, appWidgetId: Int) {
            val intent = Intent(context, BalanceUpdateService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_APPWIDGET_ID, appWidgetId)
            }
            context.startService(intent)
        }

        /**
         * 获取缓存的余额
         */
        fun getCachedBalance(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_BALANCE, null)
        }

        /**
         * 获取缓存的货币符号
         */
        fun getCachedCurrency(context: Context): String {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_CURRENCY, "¥") ?: "¥"
        }

        /**
         * 获取上次更新时间
         */
        fun getLastUpdateTime(context: Context): String? {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_LAST_UPDATE, null)
        }

        /**
         * 保存 API Key
         */
        fun saveApiKey(context: Context, apiKey: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_API_KEY, apiKey)
                .apply()
        }

        /**
         * 获取 API Key
         */
        fun getApiKey(context: Context): String? {
            return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_API_KEY, null)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_UPDATE) {
            val appWidgetId = intent.getIntExtra(EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID) {
                executor.execute {
                    fetchAndUpdateBalance(appWidgetId)
                }
            }
        }
        return START_NOT_STICKY
    }

    /**
     * 获取余额并更新 Widget
     */
    private fun fetchAndUpdateBalance(appWidgetId: Int) {
        val apiKey = getApiKey(this)

        if (apiKey.isNullOrBlank()) {
            showError("请先设置 API Key")
            return
        }

        try {
            val request = Request.Builder()
                .url(API_URL)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Accept", "application/json")
                .build()

            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                val errorMsg = when (response.code) {
                    401 -> "API Key 无效"
                    429 -> "请求过于频繁"
                    500 -> "服务器错误"
                    else -> "请求失败 (${response.code})"
                }
                showError(errorMsg)
                return
            }

            val body = response.body?.string()
            if (body.isNullOrBlank()) {
                showError("返回数据为空")
                return
            }

            val balanceResponse = gson.fromJson(body, BalanceResponse::class.java)
            val parsed = parseBalance(balanceResponse)

            // 缓存余额数据
            saveToCache(parsed)

            // 更新 Widget 界面
            updateWidgetUI(appWidgetId, parsed)

        } catch (e: IOException) {
            showError("网络错误")
        } catch (e: Exception) {
            showError("解析错误")
        }
    }

    /**
     * 解析余额数据，兼容多种 API 响应格式
     */
    private fun parseBalance(response: BalanceResponse): ParsedBalance {
        // 格式1: balance_infos 数组形式
        if (response.balanceInfos != null && response.balanceInfos.isNotEmpty()) {
            val info = response.balanceInfos[0]
            return ParsedBalance(
                availableBalance = info.toUseBalance ?: info.totalBalance ?: "0.00",
                totalBalance = info.totalBalance,
                currency = info.currency ?: "CNY"
            )
        }

        // 格式2: 直接返回 balance 字段
        val balance = response.balance ?: response.availableBalance ?: "0.00"
        return ParsedBalance(
            availableBalance = balance,
            totalBalance = null,
            currency = response.currency ?: "CNY"
        )
    }

    /**
     * 缓存余额数据到 SharedPreferences
     */
    private fun saveToCache(parsed: ParsedBalance) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        prefs.edit()
            .putString(KEY_BALANCE, parsed.availableBalance)
            .putString(KEY_CURRENCY, getCurrencySymbol(parsed.currency))
            .putString(KEY_LAST_UPDATE, timeFormat.format(Date()))
            .apply()
    }

    /**
     * 获取货币符号
     */
    private fun getCurrencySymbol(currency: String): String {
        return when (currency.uppercase()) {
            "CNY", "RMB" -> "¥"
            "USD" -> "\$"
            "EUR" -> "€"
            "GBP" -> "£"
            "JPY" -> "¥"
            else -> "¥"
        }
    }

    /**
     * 更新 Widget 界面
     */
    private fun updateWidgetUI(appWidgetId: Int, parsed: ParsedBalance) {
        val views = RemoteViews(packageName, R.layout.widget_layout)

        // 设置余额
        views.setTextViewText(R.id.balance_amount, parsed.availableBalance)
        views.setTextViewText(R.id.currency_symbol, getCurrencySymbol(parsed.currency))

        // 隐藏加载状态，显示余额
        views.setViewVisibility(R.id.balance_amount, android.view.View.VISIBLE)
        views.setViewVisibility(R.id.currency_symbol, android.view.View.VISIBLE)
        views.setViewVisibility(R.id.balance_label, android.view.View.VISIBLE)

        // 设置更新时间
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val updateTime = getString(R.string.last_update_label) + " " + timeFormat.format(Date())
        views.setTextViewText(R.id.last_update, updateTime)
        views.setViewVisibility(R.id.last_update, android.view.View.VISIBLE)

        // 设置刷新按钮点击事件
        val refreshIntent = Intent(this, BalanceUpdateService::class.java).apply {
            action = ACTION_UPDATE
            putExtra(EXTRA_APPWIDGET_ID, appWidgetId)
        }
        val refreshPendingIntent = android.app.PendingIntent.getService(
            this,
            appWidgetId,
            refreshIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.refresh_button, refreshPendingIntent)

        // 更新 Widget
        val appWidgetManager = AppWidgetManager.getInstance(this)
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    /**
     * 显示错误信息在 Widget 上
     */
    private fun showError(errorMsg: String) {
        val widgetManager = AppWidgetManager.getInstance(this)
        val widgetIds = widgetManager.getAppWidgetIds(
            android.content.ComponentName(this, BalanceWidget::class.java)
        )
        for (appWidgetId in widgetIds) {
            val views = RemoteViews(packageName, R.layout.widget_layout)
            views.setTextViewText(R.id.balance_amount, "!")
            views.setTextViewText(R.id.balance_label, errorMsg)
            views.setViewVisibility(R.id.last_update, android.view.View.GONE)

            widgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}