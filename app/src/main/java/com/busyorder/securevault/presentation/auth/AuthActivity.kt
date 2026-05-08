package com.busyorder.securevault.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.R
import com.busyorder.securevault.VaultSession
import com.busyorder.securevault.core.security.AppLockManager
import com.busyorder.securevault.core.security.BiometricHelper
import com.busyorder.securevault.presentation.vault.VaultActivity

class AuthActivity : AppCompatActivity() {

    private lateinit var biometricHelper: BiometricHelper
    private lateinit var lockManager: AppLockManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 Block screenshots
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_auth)

        biometricHelper = BiometricHelper(this)
        lockManager = AppLockManager(this)

        findViewById<android.view.View>(R.id.btnAuthenticate).setOnClickListener {
            authenticate()
        }
    }

    private fun authenticate() {

        if (!biometricHelper.canAuthenticate()) {
            Toast.makeText(this, "Biometric not available", Toast.LENGTH_SHORT).show()
            return
        }

        biometricHelper.showBiometricPrompt(
            title = "SecureVault",
            subtitle = "Authenticate to access files",
            onSuccess = {
                lockManager.resetAttempts()
                VaultSession.isUnlocked = true
                startActivity(Intent(this, VaultActivity::class.java))
                finish()
            },
            onFailure = {
                val locked = lockManager.recordFailure()

                if (locked) {
                    Toast.makeText(
                        this,
                        "Too many failed attempts",
                        Toast.LENGTH_LONG
                    ).show()

                    // 🔥 You can trigger Firebase alert here
                }
            }
        )
    }
}