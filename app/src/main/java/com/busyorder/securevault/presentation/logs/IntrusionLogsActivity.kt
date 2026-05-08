package com.busyorder.securevault.presentation.logs

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.busyorder.securevault.data.model.IntrusionLog
import com.busyorder.securevault.databinding.ActivityIntrusionLogsBinding

class IntrusionLogsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIntrusionLogsBinding
    private lateinit var adapter: IntrusionLogsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 🔐 Prevent screenshots
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )


        binding = ActivityIntrusionLogsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        loadLogs()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupRecyclerView() {
        adapter = IntrusionLogsAdapter()
        binding.logsRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.logsRecyclerView.adapter = adapter
    }

    private fun loadLogs() {

        val dbRef = com.google.firebase.database.FirebaseDatabase
            .getInstance()
            .getReference("intrusion_alerts")

        dbRef.orderByChild("timestamp")
            .addValueEventListener(object :
                com.google.firebase.database.ValueEventListener {

                override fun onDataChange(snapshot:
                                          com.google.firebase.database.DataSnapshot) {

                    val logs = mutableListOf<IntrusionLog>()

                    for (child in snapshot.children) {

                        val timestamp = child.child("timestamp")
                            .getValue(Long::class.java) ?: 0L

                        val reason = child.child("reason")
                            .getValue(String::class.java) ?: "UNKNOWN"

                        val device = child.child("device")
                            .getValue(String::class.java) ?: "UNKNOWN"

                        logs.add(
                            IntrusionLog(
                                id = child.key ?: "",
                                eventType = reason,
                                timestamp = timestamp,
                                deviceModel = device,
                                androidVersion = android.os.Build.VERSION.RELEASE,
                                attemptCount = 1,
                                severity = "HIGH"
                            )
                        )
                    }

                    logs.sortByDescending { it.timestamp }
                    adapter.submitList(logs)
                }

                override fun onCancelled(error:
                                         com.google.firebase.database.DatabaseError) {
                }
            })
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}