package com.example.studentattendancesystem

import android.app.DatePickerDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MarkAttendanceActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var studentListLayout: LinearLayout
    private lateinit var saveButton: Button
    private lateinit var chooseDateButton: Button
    private lateinit var cancelButton: Button

    private data class AttendanceItem(
        val studentId: Int,
        val radioGroup: RadioGroup
    )

    private val attendanceItems = mutableListOf<AttendanceItem>()

    private var selectedDate = ""
    private var isRecorded = false
    private var isEditing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mark_attendance)

        databaseHelper = DatabaseHelper(this)

        studentListLayout = findViewById(R.id.llStudentList)
        saveButton = findViewById(R.id.btnSaveAttendance)
        chooseDateButton = findViewById(R.id.btnChooseDate)
        cancelButton = findViewById(R.id.btnCancelEdit)

        val dateText = findViewById<TextView>(R.id.tvSelectedDate)
        val backButton = findViewById<Button>(R.id.btnBack)

        selectedDate = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())

        dateText.text = "Selected Date: ${formatDisplayDate(selectedDate)}"

        chooseDateButton.setOnClickListener {

            val calendar = Calendar.getInstance()

            SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.getDefault()
            ).parse(selectedDate)?.let {
                calendar.time = it
            }

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    selectedDate = String.format(
                        Locale.getDefault(),
                        "%04d-%02d-%02d",
                        year,
                        month + 1,
                        day
                    )

                    dateText.text =
                        "Selected Date: ${formatDisplayDate(selectedDate)}"

                    isEditing = false
                    loadStudents()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        saveButton.setOnClickListener {

            if (isRecorded && !isEditing) {
                isEditing = true
                loadStudents()
            } else {
                saveAttendance()
            }
        }

        cancelButton.setOnClickListener {
            isEditing = false
            loadStudents()
        }

        backButton.setOnClickListener {
            finish()
        }

        loadStudents()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    // Display date in DD-MM-YYYY format
    private fun formatDisplayDate(date: String): String {

        val inputFormat = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        )

        val outputFormat = SimpleDateFormat(
            "dd-MM-yyyy",
            Locale.ENGLISH
        )

        val parsedDate = inputFormat.parse(date)

        return parsedDate?.let {
            outputFormat.format(it)
        } ?: date
    }

    // Create attendance summary cards
    private fun createSummaryCard(
        label: String,
        count: Int,
        color: String
    ): LinearLayout {

        val card = LinearLayout(this).apply {

            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER

            setPadding(
                dp(5),
                dp(15),
                dp(5),
                dp(15)
            )

            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            ).apply {
                setMargins(dp(4), 0, dp(4), 0)
            }

            background = GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = dp(14).toFloat()

                setStroke(
                    dp(1),
                    Color.parseColor("#E2E8F0")
                )
            }
        }

        val countView = TextView(this).apply {

            text = count.toString()
            textSize = 28f
            gravity = Gravity.CENTER

            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(color))
        }

        val labelView = TextView(this).apply {

            text = label
            textSize = 12f
            gravity = Gravity.CENTER

            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor(color))

            setPadding(0, dp(5), 0, 0)
        }

        card.addView(countView)
        card.addView(labelView)

        return card
    }

    private fun loadStudents() {

        studentListLayout.removeAllViews()
        attendanceItems.clear()

        val students = databaseHelper.getStudents()

        val savedStatuses = students.associate { student ->
            student.id to databaseHelper.getAttendanceStatus(
                student.id,
                selectedDate
            )
        }

        isRecorded = savedStatuses.values.any {
            it == "P" || it == "A"
        }

        cancelButton.visibility = if (isEditing) {
            View.VISIBLE
        } else {
            View.GONE
        }

        chooseDateButton.isEnabled = !isEditing

        if (students.isEmpty()) {

            saveButton.isEnabled = false

            Toast.makeText(
                this,
                "No students found. Add students first.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        saveButton.isEnabled = true

        // Attendance status heading
        val statusView = TextView(this).apply {

            text = when {
                isEditing -> "Editing Attendance"
                isRecorded -> "Attendance Already Recorded"
                else -> "Attendance Not Recorded"
            }

            textSize = 17f
            gravity = Gravity.CENTER

            setTypeface(null, Typeface.BOLD)

            setTextColor(
                Color.parseColor(
                    if (isRecorded && !isEditing)
                        "#15803D"
                    else
                        "#183153"
                )
            )

            setPadding(0, dp(10), 0, dp(20))
        }

        studentListLayout.addView(statusView)

        // ATTENDANCE SUMMARY CARDS
        if (isRecorded && !isEditing) {

            val totalCount = students.size

            val presentCount = savedStatuses.values.count {
                it == "P"
            }

            val absentCount = savedStatuses.values.count {
                it == "A"
            }

            val summaryLayout = LinearLayout(this).apply {

                orientation = LinearLayout.HORIZONTAL
                weightSum = 3f

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(100)
                ).apply {
                    setMargins(0, 0, 0, dp(20))
                }
            }

            summaryLayout.addView(
                createSummaryCard(
                    "Total Students",
                    totalCount,
                    "#183153"
                )
            )

            summaryLayout.addView(
                createSummaryCard(
                    "Present",
                    presentCount,
                    "#15803D"
                )
            )

            summaryLayout.addView(
                createSummaryCard(
                    "Absent",
                    absentCount,
                    "#DC2626"
                )
            )

            studentListLayout.addView(summaryLayout)

            // Student list heading
            val listHeading = TextView(this).apply {

                text = "Student Attendance"
                textSize = 17f

                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.parseColor("#183153"))

                setPadding(0, 0, 0, dp(12))
            }

            studentListLayout.addView(listHeading)
        }

        for (student in students) {

            val savedStatus = savedStatuses[student.id]

            // READ-ONLY VIEW MODE
            if (isRecorded && !isEditing) {

                val card = LinearLayout(this).apply {

                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL

                    setPadding(
                        dp(12),
                        dp(14),
                        dp(12),
                        dp(14)
                    )

                    background = GradientDrawable().apply {

                        setColor(Color.WHITE)
                        cornerRadius = dp(14).toFloat()

                        setStroke(
                            dp(1),
                            Color.parseColor("#E2E8F0")
                        )
                    }

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, dp(10))
                    }
                }

                // Student profile initial
                val initialView = TextView(this).apply {

                    text = student.name.take(1).uppercase()
                    textSize = 20f
                    gravity = Gravity.CENTER

                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#183153"))

                    background = GradientDrawable().apply {

                        setColor(Color.parseColor("#E8EAF6"))
                        shape = GradientDrawable.OVAL
                    }

                    layoutParams = LinearLayout.LayoutParams(
                        dp(44),
                        dp(44)
                    )
                }

                // Student information
                val details = LinearLayout(this).apply {

                    orientation = LinearLayout.VERTICAL

                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )

                    setPadding(dp(12), 0, dp(6), 0)
                }

                val studentName = TextView(this).apply {

                    text = student.name
                    textSize = 17f

                    setTypeface(null, Typeface.BOLD)
                    setTextColor(Color.parseColor("#183153"))
                }

                val registerNumber = TextView(this).apply {

                    text = "Reg No: ${student.registerNumber}"
                    textSize = 13f

                    setTextColor(Color.parseColor("#64748B"))
                    setPadding(0, dp(3), 0, 0)
                }

                details.addView(studentName)
                details.addView(registerNumber)

                // Attendance status indicator
                val attendanceView = TextView(this).apply {

                    text = when (savedStatus) {
                        "P" -> "Present"
                        "A" -> "Absent"
                        else -> "Not Recorded"
                    }

                    textSize = 12f
                    gravity = Gravity.CENTER

                    setTypeface(null, Typeface.BOLD)

                    setTextColor(
                        Color.parseColor(
                            when (savedStatus) {
                                "P" -> "#15803D"
                                "A" -> "#DC2626"
                                else -> "#64748B"
                            }
                        )
                    )

                    background = GradientDrawable().apply {

                        setColor(
                            Color.parseColor(
                                when (savedStatus) {
                                    "P" -> "#DCFCE7"
                                    "A" -> "#FEE2E2"
                                    else -> "#E2E8F0"
                                }
                            )
                        )

                        cornerRadius = dp(30).toFloat()
                    }

                    setPadding(
                        dp(10),
                        dp(7),
                        dp(10),
                        dp(7)
                    )
                }

                card.addView(initialView)
                card.addView(details)
                card.addView(attendanceView)

                studentListLayout.addView(card)

            } else {

                // NEW ATTENDANCE OR EDIT MODE
                val nameView = TextView(this).apply {

                    text = "${student.name} (${student.registerNumber})"
                    textSize = 18f

                    setTextColor(Color.parseColor("#183153"))
                    setPadding(0, dp(10), 0, dp(5))
                }

                studentListLayout.addView(nameView)

                val radioGroup = RadioGroup(this).apply {
                    orientation = RadioGroup.HORIZONTAL
                }

                val presentButton = RadioButton(this).apply {
                    text = "Present"
                    id = View.generateViewId()
                }

                val absentButton = RadioButton(this).apply {
                    text = "Absent"
                    id = View.generateViewId()
                }

                radioGroup.addView(presentButton)
                radioGroup.addView(absentButton)

                // Select previously recorded attendance
                when (savedStatus) {
                    "P" -> radioGroup.check(presentButton.id)
                    "A" -> radioGroup.check(absentButton.id)
                }

                studentListLayout.addView(radioGroup)

                attendanceItems.add(
                    AttendanceItem(student.id, radioGroup)
                )
            }
        }

        saveButton.text = when {
            isEditing -> "Save Changes"
            isRecorded -> "Edit Attendance"
            else -> "Save Attendance"
        }
    }

    private fun saveAttendance() {

        if (attendanceItems.isEmpty()) {
            return
        }

        // Validate attendance selections
        for (item in attendanceItems) {

            if (item.radioGroup.checkedRadioButtonId == -1) {

                Toast.makeText(
                    this,
                    "Select attendance for every student",
                    Toast.LENGTH_SHORT
                ).show()

                return
            }
        }

        var savedCount = 0

        // Save attendance into SQLite
        for (item in attendanceItems) {

            val selectedId =
                item.radioGroup.checkedRadioButtonId

            val selectedButton =
                item.radioGroup.findViewById<RadioButton>(
                    selectedId
                )

            val status = selectedButton.text.toString()

            if (databaseHelper.saveAttendance(
                    item.studentId,
                    selectedDate,
                    status
                )
            ) {
                savedCount++
            }
        }

        if (savedCount == attendanceItems.size) {

            val message = if (isEditing) {
                "Attendance updated successfully!"
            } else {
                "Attendance saved successfully!"
            }

            Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
            ).show()

            isEditing = false

            studentListLayout.removeAllViews()
            attendanceItems.clear()

            saveButton.isEnabled = false
            chooseDateButton.isEnabled = false
            cancelButton.visibility = View.GONE

            // Reload student list after one second
            studentListLayout.postDelayed({

                if (!isFinishing && !isDestroyed) {
                    loadStudents()
                }

            }, 1000)

        } else {

            Toast.makeText(
                this,
                "Some attendance records could not be saved",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}