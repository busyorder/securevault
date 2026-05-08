package com.busyorder.securevault.presentation.vault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.busyorder.securevault.R
import com.busyorder.securevault.databinding.ItemVaultFileBinding
import java.io.File
import java.util.*

class VaultAdapter(
    private val onOpen: (File) -> Unit,
    private val onOptionsClick: (File, View) -> Unit
) : RecyclerView.Adapter<VaultAdapter.VaultViewHolder>() {

    private var files: List<File> = emptyList()

    fun submitList(newList: List<File>) {
        files = newList
        notifyDataSetChanged()
    }

    inner class VaultViewHolder(
        private val binding: ItemVaultFileBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(file: File) {

            binding.textFileName.text = file.name
            binding.textFileMeta.text = "${file.length() / 1024} KB"

            // Always reset first (RecyclerView safety)
            binding.imageIcon.setImageResource(R.drawable.ic_file)

            when {
                isImage(file) -> binding.imageIcon.setImageResource(R.drawable.ic_image)
                isVideo(file) -> binding.imageIcon.setImageResource(R.drawable.ic_video)
                isPdf(file) -> binding.imageIcon.setImageResource(R.drawable.ic_pdf)
            }

            binding.root.setOnClickListener {
                onOpen(file)
            }

            binding.btnOptions.setOnClickListener { view ->
                onOptionsClick(file, view)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VaultViewHolder {
        val binding = ItemVaultFileBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VaultViewHolder(binding)
    }

    override fun getItemCount() = files.size

    override fun onBindViewHolder(holder: VaultViewHolder, position: Int) {
        holder.bind(files[position])
    }

    // =========================
    // FILE TYPE CHECKERS
    // =========================

    private fun isImage(file: File): Boolean {
        val name = file.name.lowercase(Locale.getDefault())
        return name.contains(".jpg") ||
                name.contains(".jpeg") ||
                name.contains(".png") ||
                name.contains(".webp")
    }

    private fun isVideo(file: File): Boolean {
        val name = file.name.lowercase(Locale.getDefault())
        return name.contains(".mp4") ||
                name.contains(".mkv") ||
                name.contains(".3gp") ||
                name.contains(".webm")
    }

    private fun isPdf(file: File): Boolean {
        return file.name.lowercase(Locale.getDefault()).contains(".pdf")
    }
}