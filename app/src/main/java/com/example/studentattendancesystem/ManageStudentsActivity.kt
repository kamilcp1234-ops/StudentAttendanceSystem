
package com.example.studentattendancesystem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog

class ManageStudentsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_students)

        val databaseHelper = DatabaseHelper(this)

        val studentName = findViewById<EditText>(R.id.etStudentName)
        val registerNumber = findViewById<EditText>(R.id.etRegisterNumber)

        val saveButton = findViewById<Button>(R.id.btnSaveStudent)
        val viewButton = findViewById<Button>(R.id.btnViewStudents)
        val backButton = findViewById<Button>(R.id.btnBack)

        backButton.setOnClickListener {
            finish()
        }

        saveButton.setOnClickListener {
            val name = studentName.text.toString().trim()
            val regNo = registerNumber.text.toString().trim()

            if (name.isEmpty() || regNo.isEmpty()) {
                Toast.makeText(this, "Please enter all details", Toast.LENGTH_SHORT).show()
            } else {
                val result = databaseHelper.addStudent(name, regNo)

                if (result) {
                    studentName.setText("")
                    registerNumber.setText("")

                    Toast.makeText(this, "Student saved successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Register number already exists!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewButton.setOnClickListener {
            val studentList = databaseHelper.getAllStudents()

            AlertDialog.Builder(this)
                .setTitle("Saved Students")
                .setMessage(studentList)
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
