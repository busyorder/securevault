package com.busyorder.securevault.presentation.vault

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.journeyapps.barcodescanner.BarcodeEncoder

class QrShareActivity : AppCompatActivity() {

    private lateinit var qrImage: ImageView
    private var downloadUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Prevent screenshots (since this is SecureVault)
        window.setFlags(
            android.view.WindowManager.LayoutParams.FLAG_SECURE,
            android.view.WindowManager.LayoutParams.FLAG_SECURE
        )

        setContentView(R.layout.activity_qr_share)

        qrImage = findViewById(R.id.qrImage)
        val urlText: TextView? = findViewById(R.id.urlText)
        val closeButton: Button? = findViewById(R.id.closeButton)

        downloadUrl = intent.getStringExtra("DOWNLOAD_URL")

        if (downloadUrl.isNullOrEmpty()) {
            Toast.makeText(this, "Invalid download link", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        urlText?.text = downloadUrl

        generateQr(downloadUrl!!)

        closeButton?.setOnClickListener {
            finish()
        }
    }

    private fun generateQr(data: String) {
        try {

            val writer = MultiFormatWriter()
            val bitMatrix = writer.encode(
                data,
                BarcodeFormat.QR_CODE,
                800,
                800
            )

            val bitmap = BarcodeEncoder().createBitmap(bitMatrix)

            qrImage.setImageBitmap(bitmap)

        } catch (e: Exception) {
            Toast.makeText(this, "QR generation failed: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}