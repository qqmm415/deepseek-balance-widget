package com.deepseek.balancewidget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

/**
 * Widget 配置 Activity - 用户在添加 Widget 到桌面时设置 API Key
 *
 * 当用户从桌面 Widget 列表中选择该 Widget 时，会先打开此 Activity
 * 用户在设置好 API Key 后，Widget 才会被添加到桌面
 */
class BalanceWidgetConfig : AppCompatActivity() {

    private lateinit var apiKeyInput: TextInputEditText
    private lateinit var saveButton: MaterialButton
    private var appWidgetId: Int = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.widget_config)

        // 获取 Widget ID
        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        // 如果 Widget ID 无效，直接退出
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // 初始化视图
        apiKeyInput = findViewById(R.id.api_key_input)
        saveButton = findViewById(R.id.save_button)

        // 如果已有保存的 API Key，预填到输入框
        val savedKey = BalanceUpdateService.getApiKey(this)
        if (!savedKey.isNullOrBlank()) {
            apiKeyInput.setText(savedKey)
        }

        // 设置保存按钮点击事件
        saveButton.setOnClickListener {
            saveApiKeyAndFinish()
        }
    }

    /**
     * 保存 API Key 并退出配置
     */
    private fun saveApiKeyAndFinish() {
        val apiKey = apiKeyInput.text?.toString()?.trim()

        if (apiKey.isNullOrBlank()) {
            Toast.makeText(this, R.string.error_no_api_key, Toast.LENGTH_SHORT).show()
            return
        }

        // 保存 API Key
        BalanceUpdateService.saveApiKey(this, apiKey)

        // 显示保存成功
        Toast.makeText(this, R.string.api_key_saved, Toast.LENGTH_SHORT).show()

        // 触发 Widget 更新
        val appWidgetManager = AppWidgetManager.getInstance(this)
        BalanceWidget.updateAppWidget(this, appWidgetManager, appWidgetId)

        // 返回成功结果，让 Widget 添加到桌面
        val resultValue = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(RESULT_OK, resultValue)
        finish()
    }

    /**
     * 如果用户按返回键取消配置，则返回取消结果
     */
    override fun onBackPressed() {
        val resultValue = Intent().apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        }
        setResult(RESULT_CANCELED, resultValue)
        super.onBackPressed()
    }
}