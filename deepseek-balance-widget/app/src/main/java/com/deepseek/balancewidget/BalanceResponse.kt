package com.deepseek.balancewidget

import com.google.gson.annotations.SerializedName

/**
 * DeepSeek API 余额查询响应数据模型
 *
 * API 端点: GET https://api.deepseek.com/user/balance
 * 请求头: Authorization: Bearer {api_key}
 */
data class BalanceResponse(
    @SerializedName("balance_infos")
    val balanceInfos: List<BalanceInfo>? = null,

    @SerializedName("is_available")
    val isAvailable: Boolean? = null,

    @SerializedName("balance")
    val balance: String? = null,

    @SerializedName("available_balance")
    val availableBalance: String? = null,

    @SerializedName("currency")
    val currency: String? = null,

    @SerializedName("status")
    val status: Boolean? = null
)

data class BalanceInfo(
    @SerializedName("total_balance")
    val totalBalance: String? = null,

    @SerializedName("to_use_balance")
    val toUseBalance: String? = null,

    @SerializedName("currency")
    val currency: String? = null
)

/**
 * 解析后的余额信息
 */
data class ParsedBalance(
    val availableBalance: String,
    val totalBalance: String?,
    val currency: String
)