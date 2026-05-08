package com.busyorder.securevault.presentation.vault

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.busyorder.securevault.databinding.ActivityFileViewerBinding
import java.io.File
import java.io.FileOutputStream

class FileViewerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFileViewerBinding
    private var decryptedBytes: ByteArray? = null
    private var tempFile: File? = null
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 Block screenshots
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        binding = ActivityFileViewerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        decryptedBytes = intent.getByteArrayExtra("file_bytes")

        if (decryptedBytes == null || decryptedBytes!!.isEmpty()) {
            Toast.makeText(this, "Invalid file", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        displayFile(decryptedBytes!!)
    }

    // =========================
    // FILE TYPE HANDLER
    // =========================

    private fun displayFile(bytes: ByteArray) {

        hideAll()

        when {
            isImage(bytes) -> showImage(bytes)
            isPdf(bytes) -> showPdf(bytes)
            isVideo(bytes) -> showVideo(bytes)
            else -> {
                Toast.makeText(this, "Unsupported file format", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun hideAll() {
        binding.imageViewer.visibility = View.GONE
        binding.videoViewer.visibility = View.GONE
        binding.pdfContainer.visibility = View.GONE
    }

    // =========================
    // IMAGE
    // =========================

    private fun showImage(bytes: ByteArray) {
        binding.imageViewer.visibility = View.VISIBLE
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        binding.imageViewer.setImageBitmap(bitmap)
    }

    // =========================
    // PDF
    // =========================

    private fun showPdf(bytes: ByteArray) {

        binding.pdfContainer.visibility = View.VISIBLE

        tempFile = File(cacheDir, "temp.pdf")
        FileOutputStream(tempFile!!).use {
            it.write(bytes)
        }

        val fileDescriptor =
            android.os.ParcelFileDescriptor.open(
                tempFile,
                android.os.ParcelFileDescriptor.MODE_READ_ONLY
            )

        val pdfRenderer = android.graphics.pdf.PdfRenderer(fileDescriptor)

        val page = pdfRenderer.openPage(0)

        val bitmap = android.graphics.Bitmap.createBitmap(
            page.width,
            page.height,
            android.graphics.Bitmap.Config.ARGB_8888
        )

        page.render(
            bitmap,
            null,
            null,
            android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )

        val imageView = android.widget.ImageView(this)
        imageView.setImageBitmap(bitmap)
        imageView.adjustViewBounds = true

        binding.pdfContainer.removeAllViews()
        binding.pdfContainer.addView(imageView)

        page.close()
        pdfRenderer.close()
        fileDescriptor.close()
    }

    // =========================
    // VIDEO
    // =========================

    private fun showVideo(bytes: ByteArray) {

        binding.videoViewer.visibility = View.VISIBLE

        tempFile = File(cacheDir, "temp_video.mp4")
        FileOutputStream(tempFile!!).use {
            it.write(bytes)
        }

        binding.videoViewer.setVideoURI(Uri.fromFile(tempFile))
        binding.videoViewer.setOnPreparedListener {
            it.start()
        }
    }

    // =========================
    // TYPE CHECKERS
    // =========================

    private fun isImage(bytes: ByteArray): Boolean {
        return bytes.size > 3 &&
                (
                        // JPEG
                        (bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte()) ||
                                // PNG
                                (bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte())
                        )
    }

    private fun isPdf(bytes: ByteArray): Boolean {
        return bytes.size > 4 &&
                bytes[0] == 0x25.toByte() &&
                bytes[1] == 0x50.toByte() &&
                bytes[2] == 0x44.toByte() &&
                bytes[3] == 0x46.toByte()
    }

    private fun isVideo(bytes: ByteArray): Boolean {
        // Basic MP4 check
        return bytes.size > 8 &&
                bytes[4] == 0x66.toByte() &&
                bytes[5] == 0x74.toByte() &&
                bytes[6] == 0x79.toByte() &&
                bytes[7] == 0x70.toByte()
    }

    // =========================
    // CLEANUP
    // =========================

    override fun onDestroy() {
        super.onDestroy()

        decryptedBytes?.fill(0)
        decryptedBytes = null

        webView?.destroy()
        webView = null

        tempFile?.delete()
        tempFile = null
    }
}