package com.busyorder.securevault.presentation.settings

import android.app.AlertDialog
import android.os.Bundle
import android.view.Menu
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.R
import com.busyorder.securevault.databinding.ActivitySettingsBinding
import java.io.File

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: SecurityPreferences

    private val vaultDir by lazy {
        File(filesDir, "vault_files")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        // 1️⃣ FIRST inflate binding
        binding = ActivitySettingsBinding.inflate(layoutInflater)

        // 2️⃣ THEN set content view
        setContentView(binding.root)

        // 3️⃣ ONLY NOW use binding
        setSupportActionBar(binding.toolbar)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        prefs = SecurityPreferences(this)

        loadSettings()
        setupListeners()
    }

    // =====================================
    // 🔄 LOAD SAVED SETTINGS
    // =====================================

    private fun loadSettings() {
        binding.switchAutoLock.isChecked = prefs.isAutoLockEnabled()
        binding.switchCloudBackup.isChecked = prefs.isCloudBackupEnabled()
    }

    // =====================================
    // 🎛 LISTENERS
    // =====================================

    private fun setupListeners() {

        binding.switchAutoLock.setOnCheckedChangeListener { _, isChecked ->
            prefs.setAutoLockEnabled(isChecked)
            Toast.makeText(
                this,
                if (isChecked) "Auto-Lock Enabled" else "Auto-Lock Disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.switchCloudBackup.setOnCheckedChangeListener { _, isChecked ->
            prefs.setCloudBackupEnabled(isChecked)
            Toast.makeText(
                this,
                if (isChecked) "Cloud Backup Enabled" else "Cloud Backup Disabled",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnClearData.setOnClickListener {
            confirmVaultClear()
        }
    }

    // =====================================
    // 🗑 CLEAR VAULT
    // =====================================

    private fun confirmVaultClear() {

        AlertDialog.Builder(this)
            .setTitle("Clear Vault")
            .setMessage("This will permanently delete all encrypted files. Continue?")
            .setPositiveButton("Delete") { _, _ ->
                clearVault()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun clearVault() {

        if (vaultDir.exists()) {
            vaultDir.listFiles()?.forEach { file ->
                file.delete()
            }
        }

        Toast.makeText(this, "Vault Cleared", Toast.LENGTH_SHORT).show()
    }
}