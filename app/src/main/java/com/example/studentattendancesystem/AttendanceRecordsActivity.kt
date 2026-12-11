package com.example.studentattendancesystem

import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class AttendanceRecordsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_records)

        val databaseHelper = DatabaseHelper(this)

        val table = findViewById<TableLayout>(
            R.id.tblAttendanceRecords
        )

        val backButton = findViewById<Button>(R.id.btnBack)

        val students = databaseHelper.getStudents()
        val dates = databaseHelper.getAttendanceDates()

        // Create table header
        val headerRow = TableRow(this)

        headerRow.addView(createCell("Register No.", true))
        headerRow.addView(createCell("Name", true))

        for (date in dates) {
            headerRow.addView(createCell(date, true))
        }

        headerRow.addView(createCell("Percentage", true))

        table.addView(headerRow)

        // Create student rows
        for (student in students) {

            val row = TableRow(this)

            row.addView(createCell(student.registerNumber))
            row.addView(createCell(student.name))

            for (date in dates) {

                val status = databaseHelper.getAttendanceStatus(
                    student.id, date
                )

                val cell = createCell(status)

                when (status) {
                    "P" -> cell.setTextColor(
                        Color.parseColor("#15803D")
                    )

                    "A" -> cell.setTextColor(
                        Color.parseColor("#DC2626")
                    )
                }

                row.addView(cell)
            }

            val percentage = databaseHelper
                .getAttendancePercentage(student.id)

            row.addView(
                createCell(
                    String.format(
                        Locale.getDefault(),
                        "%.1f%%",
                        percentage
                    )
                )
            )

            table.addView(row)
        }

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun createCell(
        value: String,
        isHeader: Boolean = false
    ): TextView {

        return TextView(this).apply {

            text = value
            textSize = 15f
            gravity = Gravity.CENTER
            minWidth = (120 * resources.displayMetrics.density).toInt()

            setPadding(25, 25, 25, 25)

            if (isHeader) {
                setBackgroundColor(Color.parseColor("#183153"))
                setTextColor(Color.WHITE)
                setTypeface(null, Typeface.BOLD)
            } else {
                setBackgroundColor(Color.WHITE)
                setTextColor(Color.parseColor("#183153"))
            }

            layoutParams = TableRow.LayoutParams().apply {
                setMargins(1, 1, 1, 1)
            }
        }
    }
}