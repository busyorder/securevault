package com.busyorder.securevault.presentation.vault

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.WindowManager
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.busyorder.securevault.R
import com.busyorder.securevault.VaultSession
import com.busyorder.securevault.core.crypto.CryptoManager
import com.busyorder.securevault.databinding.ActivityVaultBinding
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.busyorder.securevault.presentation.settings.SettingsActivity
import java.util.concurrent.Executor
import java.io.File
import java.io.FileOutputStream
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.RemoteMessage
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class VaultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVaultBinding
    private lateinit var cryptoManager: CryptoManager
    private lateinit var adapter: VaultAdapter
    private lateinit var biometricPrompt: BiometricPrompt
    private lateinit var promptInfo: BiometricPrompt.PromptInfo
    private lateinit var executor: Executor
    private var pendingFile: File? = null
    private var intrusionTriggered = false

    private var biometricFailCount = 0

    private lateinit var encryptedBytes: ByteArray


    private val vaultDir by lazy {
        File(filesDir, "vault_files").apply { mkdirs() }
    }

    // ================================
    // 🚀 LIFECYCLE
    // ================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityVaultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        if (!VaultSession.isUnlocked) {
            finish()
            return
        }

        cryptoManager = CryptoManager()

        setupRecycler()
        loadVaultFiles()

        binding.fabAddFile.setOnClickListener {
            openFilePicker()
        }

        executor = ContextCompat.getMainExecutor(this)

        biometricPrompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()

                    if (!intrusionTriggered) {
                        intrusionTriggered = true
                        triggerIntrusion("Unauthorized attempt detected")

                    }

                    Log.d("BIOMETRIC", "Authentication failed")
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)

                    if ((errorCode == BiometricPrompt.ERROR_LOCKOUT ||
                                errorCode == BiometricPrompt.ERROR_LOCKOUT_PERMANENT)
                        && !intrusionTriggered
                    ) {
                        intrusionTriggered = true
                        triggerIntrusion("Too many biometric attempts")
                    }
                }

                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult
                ) {
                    super.onAuthenticationSucceeded(result)
                    pendingFile?.let { decryptAndOpen(it) }
                }
            }
        )

        promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Secure Vault")
            .setSubtitle("Authenticate to open file")
            .setNegativeButtonText("Cancel")
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                101
            )
        }

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->

                Log.d("FCM_TEST", "Token: $token")

                // 🔥 ACTUALLY SAVE TOKEN
                FirebaseDatabase.getInstance()
                    .getReference("devices")
                    .child(token)
                    .setValue(true)
                    .addOnSuccessListener {
                        Log.d("FCM_TEST", "Token saved to DB")
                    }
                    .addOnFailureListener {
                        Log.e("FCM_TEST", "Token save failed", it)
                    }
            }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> {
                // implement search logic
                true
            }
            R.id.action_sort -> {
                // implement sorting
                true
            }
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun triggerIntrusion(reason: String) {



        // 2️⃣ Send intrusion event to Firebase
        val intrusionData = mapOf(
            "timestamp" to System.currentTimeMillis(),
            "reason" to reason,
            "device" to android.os.Build.MODEL,
            "attemptCount" to 1
        )

        FirebaseDatabase.getInstance()
            .getReference("intrusion_alerts")
            .push()
            .setValue(intrusionData)
    }

    private fun showLocalAlert(message: String) {

        val channelId = "vault_intrusion"

        val manager =
            getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Vault Security",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("SecureVault Alert")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    // ================================
    // 📂 FILE PICKER
    // ================================

    private val filePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            uri?.let { encryptAndStoreFile(it) }
        }

    private fun openFilePicker() {
        filePicker.launch(arrayOf("*/*"))
    }

    // ================================
// 🔐 ENCRYPT & STORE
// ================================

    private fun encryptAndStoreFile(uri: Uri) {

        val tempFile = File(cacheDir, UUID.randomUUID().toString())

        val originalName = queryFileName(uri)
        val encryptedFile = File(vaultDir, "$originalName.enc")

        try {
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: throw Exception("Cannot open file")

            cryptoManager.encryptFile(tempFile, encryptedFile)

            tempFile.delete()
            loadVaultFiles()

            Toast.makeText(this, "File secured successfully", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Encryption failed", Toast.LENGTH_SHORT).show()
        }
    }

// 🔽 ADD THIS RIGHT BELOW

    private fun queryFileName(uri: Uri): String {
        var name = "secured_file"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (index != -1 && cursor.moveToFirst()) {
                name = cursor.getString(index)
            }
        }
        return name
    }

    // ================================
    // 📜 LOAD FILES
    // ================================

    private fun loadVaultFiles() {
        val files = vaultDir.listFiles()?.toList() ?: emptyList()
        adapter.submitList(files)
    }

    // ================================
    // 👁 OPEN FILE
    // ================================

    private fun openFile(file: File) {
        pendingFile = file
        intrusionTriggered = false
        biometricPrompt.authenticate(promptInfo)
    }

    private fun openDecryptedFile(data: ByteArray) {

        val tempFile = File.createTempFile(
            "vault_",
            null,
            cacheDir
        )

        tempFile.writeBytes(data)

        val uri = FileProvider.getUriForFile(
            this,
            "$packageName.provider",
            tempFile
        )

        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "*/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        startActivity(intent)
    }
    private fun decryptAndOpen(file: File) {
        try {

            val decryptedBytes = cryptoManager.decryptFile(file)

            val tempFile = File(cacheDir, "temp_view_file")
            tempFile.writeBytes(decryptedBytes)

            val uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                "${packageName}.provider",
                tempFile
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(intent)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Decryption failed", Toast.LENGTH_SHORT).show()
        }
    }

    // ================================
    // 🗑 DELETE FILE
    // ================================

    private fun deleteFile(file: File) {
        file.delete()
        loadVaultFiles()
    }

    private fun confirmDelete(file: File) {
        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Delete File")
            .setMessage("Are you sure you want to delete this file?")
            .setPositiveButton("Delete") { _, _ ->
                deleteFile(file)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
    // ================================
    // 📦 RECYCLER
    // ================================

    private fun setupRecycler() {
        adapter = VaultAdapter(
            onOpen = { file ->
                openFile(file)
            },
            onOptionsClick = { file, view ->
                showPopup(view, file)
            }
        )

        binding.recyclerVault.layoutManager = LinearLayoutManager(this)
        binding.recyclerVault.adapter = adapter
    }



    // ================================
    // 📌 POPUP MENU (Optional Use)
    // ================================
    private fun uploadFileAndGenerateQR(file: File) {
        try {

            val decryptedBytes = cryptoManager.decryptFile(file)

            val tempFile = File(cacheDir, "share_temp")
            tempFile.writeBytes(decryptedBytes)

            val storageRef = FirebaseStorage.getInstance().reference
            val fileRef = storageRef.child("shared/${file.name.removeSuffix(".enc")}")

            val uri = Uri.fromFile(tempFile)

            val metadata = com.google.firebase.storage.StorageMetadata.Builder()
                .setContentDisposition("attachment; filename=\"${file.name.removeSuffix(".enc")}\"")
                .build()

            fileRef.putFile(uri, metadata)
                .addOnSuccessListener {
                    fileRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                        tempFile.delete()
                        openQrPage(downloadUrl.toString())
                    }
                }
                .addOnFailureListener {
                    tempFile.delete()
                    Toast.makeText(this, "Upload failed", Toast.LENGTH_SHORT).show()
                }

        } catch (e: Exception) {
            Toast.makeText(this, "Decryption failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openQrPage(downloadUrl: String) {
        val intent = Intent(this, QrShareActivity::class.java)
        intent.putExtra("DOWNLOAD_URL", downloadUrl)
        startActivity(intent)
    }
    private fun showPopup(view: View, file: File) {

        val popup = PopupMenu(view.context, view)
        popup.inflate(R.menu.vault_file_menu)

        popup.setOnMenuItemClickListener {
            when (it.itemId) {
                R.id.menu_open -> {
                    openFile(file)
                    true
                }
                R.id.menu_delete -> {
                    confirmDelete(file)
                    true
                }
                R.id.menu_share -> {
                    uploadFileAndGenerateQR(file)
                    true
                }
                else -> false
            }
        }

        popup.show()
    }
}