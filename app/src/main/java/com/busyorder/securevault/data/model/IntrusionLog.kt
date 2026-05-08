package com.busyorder.securevault.data.model

data class IntrusionLog(
    val id: String = "",
    val eventType: String = "",
    val timestamp: Long = 0L,
    val deviceModel: String = "",
    val androidVersion: String = "",
    val attemptCount: Int = 1,
    val severity: String = "MEDIUM"
)