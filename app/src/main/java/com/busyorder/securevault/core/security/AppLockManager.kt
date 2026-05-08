package com.busyorder.securevault.core.security

import android.content.Context
import android.content.SharedPreferences

class AppLockManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("vault_security", Context.MODE_PRIVATE)

    private val MAX_ATTEMPTS = 5

    fun recordFailure(): Boolean {
        val attempts = prefs.getInt("failed_attempts", 0) + 1
        prefs.edit().putInt("failed_attempts", attempts).apply()
        return attempts >= MAX_ATTEMPTS
    }

    fun resetAttempts() {
        prefs.edit().putInt("failed_attempts", 0).apply()
    }
}