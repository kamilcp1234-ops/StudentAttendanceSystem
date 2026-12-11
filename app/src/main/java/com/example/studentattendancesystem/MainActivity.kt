package com.example.studentattendancesystem

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val manageButton = findViewById<Button>(R.id.btnManage)
        val attendanceButton = findViewById<Button>(R.id.btnAttendance)
        val recordsButton = findViewById<Button>(R.id.btnRecords)

        // Open Manage Students
        manageButton.setOnClickListener {
            val intent = Intent(this, ManageStudentsActivity::class.java)
            startActivity(intent)
        }

        // Mark Attendance
        attendanceButton.setOnClickListener {
            val intent = Intent(this, MarkAttendanceActivity::class.java)
            startActivity(intent)
        }

        // View Attendance Records
        recordsButton.setOnClickListener {
            val intent = Intent(this, AttendanceRecordsActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        updateDashboard()
    }

    private fun updateDashboard() {

        val total = findViewById<TextView>(R.id.tvTotal)
        val present = findViewById<TextView>(R.id.tvPresent)
        val absent = findViewById<TextView>(R.id.tvAbsent)

        val databaseHelper = DatabaseHelper(this)
        val counts = databaseHelper.getDashboardCounts()

        total.text = "Total Students: ${counts.first}"
        present.text = "Present: ${counts.second}"
        absent.text = "Absent: ${counts.third}"
    }
}