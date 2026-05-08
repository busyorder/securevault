package com.busyorder.securevault

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.databinding.ActivityMainBinding
import com.busyorder.securevault.presentation.auth.AuthActivity
import com.busyorder.securevault.presentation.vault.VaultActivity
import com.busyorder.securevault.presentation.settings.SettingsActivity
import com.busyorder.securevault.presentation.logs.IntrusionLogsActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupClickListeners()
        updateVaultStatus()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupClickListeners() {

        // 🔐 Open Vault
        binding.openVaultButton.setOnClickListener {
            startActivity(Intent(this, AuthActivity::class.java))
        }

        // 🚨 Intrusion Logs
        binding.intrusionLogsButton.setOnClickListener {
            startActivity(Intent(this, IntrusionLogsActivity::class.java))
        }

        // ⚙ Security Settings
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun updateVaultStatus() {
        // You should replace this with real logic
        val status = "Protected with Biometric & AES Encryption"
        binding.statusText.text = status
    }
}