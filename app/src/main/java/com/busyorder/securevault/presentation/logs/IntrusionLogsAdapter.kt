package com.busyorder.securevault.presentation.logs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.busyorder.securevault.R
import com.busyorder.securevault.data.model.IntrusionLog
import com.busyorder.securevault.data.model.SeverityLevel
import com.busyorder.securevault.databinding.ItemIntrusionLogBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IntrusionLogsAdapter :
    ListAdapter<IntrusionLog, IntrusionLogsAdapter.LogViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LogViewHolder {
        val binding = ItemIntrusionLogBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return LogViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LogViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class LogViewHolder(
        private val binding: ItemIntrusionLogBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(log: IntrusionLog) {

            binding.titleText.text = formatEventType(log.eventType)
            binding.deviceText.text =
                "Device: ${log.deviceModel} | Android ${log.androidVersion}"
            binding.timeText.text = formatTimestamp(log.timestamp)
            binding.attemptText.text = "Attempts: ${log.attemptCount}"

            applySeverityStyle(log.severity)
        }

        private fun applySeverityStyle(severity: String) {

            val context = binding.root.context

            val color = when (severity.uppercase()) {
                "LOW" -> R.color.severityLow
                "MEDIUM" -> R.color.severityMedium
                "HIGH" -> R.color.severityHigh
                "CRITICAL" -> R.color.severityCritical
                else -> R.color.severityMedium
            }

            binding.severityIndicator.setBackgroundColor(
                ContextCompat.getColor(context, color)
            )
        }

        private fun applySeverityStyle(severity: SeverityLevel) {

            val context = binding.root.context

            val color = when (severity) {
                SeverityLevel.LOW -> R.color.severityLow
                SeverityLevel.MEDIUM -> R.color.severityMedium
                SeverityLevel.HIGH -> R.color.severityHigh
                SeverityLevel.CRITICAL -> R.color.severityCritical
            }

            binding.severityIndicator.setBackgroundColor(
                ContextCompat.getColor(context, color)
            )
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("dd MMM yyyy - hh:mm a", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }

        private fun formatEventType(type: String): String {
            return type.replace("_", " ")
                .lowercase()
                .replaceFirstChar { it.uppercase() }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<IntrusionLog>() {
        override fun areItemsTheSame(
            oldItem: IntrusionLog,
            newItem: IntrusionLog
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: IntrusionLog,
            newItem: IntrusionLog
        ): Boolean {
            return oldItem == newItem
        }
    }
}