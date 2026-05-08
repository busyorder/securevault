package com.busyorder.securevault

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner

class SecureVaultApp : Application(), DefaultLifecycleObserver {

    override fun onCreate() {
        super<Application>.onCreate()
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
    }

    override fun onStop(owner: LifecycleOwner) {

        val prefs = getSharedPreferences("secure_settings", MODE_PRIVATE)
        val autoLock = prefs.getBoolean("auto_lock", true)

        if (autoLock) {
            VaultSession.isUnlocked = false
        }
    }
}

object VaultSession {
    var isUnlocked = false
}