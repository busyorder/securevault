package com.busyorder.securevault.presentation.settings

import android.content.Context
import android.content.SharedPreferences

class SecurityPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("secure_settings", Context.MODE_PRIVATE)

    // Auto Lock
    fun setAutoLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("auto_lock", enabled).apply()
    }

    fun isAutoLockEnabled(): Boolean {
        return prefs.getBoolean("auto_lock", true)
    }

    // Cloud Backup
    fun setCloudBackupEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("cloud_backup", enabled).apply()
    }

    fun isCloudBackupEnabled(): Boolean {
        return prefs.getBoolean("cloud_backup", false)
    }
}