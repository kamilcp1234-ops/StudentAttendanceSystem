
package com.example.studentattendancesystem

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Student(
    val id: Int,
    val name: String,
    val registerNumber: String
)

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "StudentAttendance.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_STUDENTS = "students"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_REG_NO = "register_number"

        const val TABLE_ATTENDANCE = "attendance"
        const val COL_ATTENDANCE_ID = "attendance_id"
        const val COL_STUDENT_ID = "student_id"
        const val COL_DATE = "attendance_date"
        const val COL_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createStudentsTable = """
            CREATE TABLE $TABLE_STUDENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_REG_NO TEXT NOT NULL UNIQUE
            )
        """.trimIndent()

        db.execSQL(createStudentsTable)
        createAttendanceTable(db)
    }

    private fun createAttendanceTable(db: SQLiteDatabase) {
        val createAttendanceTable = """
            CREATE TABLE $TABLE_ATTENDANCE (
                $COL_ATTENDANCE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_STUDENT_ID INTEGER NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                UNIQUE($COL_STUDENT_ID, $COL_DATE),
                FOREIGN KEY($COL_STUDENT_ID)
                REFERENCES $TABLE_STUDENTS($COL_ID)
            )
        """.trimIndent()

        db.execSQL(createAttendanceTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        if (oldVersion < 2) {
            createAttendanceTable(db)
        }
    }

    fun addStudent(name: String, registerNumber: String): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_NAME, name)
            put(COL_REG_NO, registerNumber)
        }

        val result = db.insert(TABLE_STUDENTS, null, values)
        db.close()

        return result != -1L
    }

    fun getAllStudents(): String {
        val students = getStudents()

        return if (students.isEmpty()) {
            "No students found"
        } else {
            students.mapIndexed { index, student ->
                "${index + 1}) ${student.name}"
            }.joinToString("\n")
        }
    }

    fun getStudents(): List<Student> {
        val db = readableDatabase
        val studentList = mutableListOf<Student>()

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_STUDENTS ORDER BY $COL_NAME",
            null
        )

        if (cursor.moveToFirst()) {
            do {
                studentList.add(
                    Student(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_NO))
                    )
                )
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return studentList
    }

    fun saveAttendance(
        studentId: Int,
        date: String,
        status: String
    ): Boolean {
        val db = writableDatabase

        val values = ContentValues().apply {
            put(COL_STUDENT_ID, studentId)
            put(COL_DATE, date)
            put(COL_STATUS, status)
        }

        val result = db.insertWithOnConflict(
            TABLE_ATTENDANCE,
            null,
            values,
            SQLiteDatabase.CONFLICT_REPLACE
        )

        db.close()
        return result != -1L
    }

    fun getAttendanceRecords(): String {
        val db = readableDatabase

        val records = mutableListOf<String>()

        val query = """
        SELECT students.name, students.register_number,
               attendance.attendance_date, attendance.status
        FROM attendance
        INNER JOIN students
        ON students.id = attendance.student_id
        ORDER BY attendance.attendance_date DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            var count = 1

            do {
                val name = cursor.getString(0)
                val registerNumber = cursor.getString(1)
                val date = cursor.getString(2)
                val status = cursor.getString(3)

                records.add(
                    "$count) $name\nRegister No: $registerNumber\nDate: $date\nStatus: $status"
                )

                count++
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return if (records.isEmpty()) {
            "No attendance records found"
        } else {
            records.joinToString("\n\n")
        }
    }
    fun getDashboardCounts(): Triple<Int, Int, Int> {
        val db = readableDatabase

        val totalStudents = db.rawQuery(
            "SELECT COUNT(*) FROM students", null
        ).use {
            it.moveToFirst()
            it.getInt(0)
        }

        val today = SimpleDateFormat(
            "yyyy-MM-dd", Locale.getDefault()
        ).format(Date())

        val presentCount = db.rawQuery(
            "SELECT COUNT(*) FROM attendance WHERE attendance_date = ? AND status = 'Present'",
            arrayOf(today)
        ).use {
            it.moveToFirst()
            it.getInt(0)
        }

        val absentCount = db.rawQuery(
            "SELECT COUNT(*) FROM attendance WHERE attendance_date = ? AND status = 'Absent'",
            arrayOf(today)
        ).use {
            it.moveToFirst()
            it.getInt(0)
        }

        db.close()

        return Triple(totalStudents, presentCount, absentCount)
    }
    fun getAttendancePercentage(studentId: Int): Double {
        val db = readableDatabase

        val total = db.rawQuery(
            "SELECT COUNT(*) FROM attendance WHERE student_id = ?",
            arrayOf(studentId.toString())
        ).use {
            it.moveToFirst()
            it.getInt(0)
        }

        val present = db.rawQuery(
            "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND status = 'Present'",
            arrayOf(studentId.toString())
        ).use {
            it.moveToFirst()
            it.getInt(0)
        }

        db.close()

        return if (total == 0) {
            0.0
        } else {
            (present.toDouble() / total) * 100
        }
    }
    fun getAttendanceDates(): List<String> {
        val dates = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT DISTINCT attendance_date FROM attendance ORDER BY attendance_date",
            null
        )

        while (cursor.moveToNext()) {
            dates.add(cursor.getString(0))
        }

        cursor.close()
        db.close()

        return dates
    }
    fun getAttendanceStatus(studentId: Int, date: String): String {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT status FROM attendance WHERE student_id = ? AND attendance_date = ?",
            arrayOf(studentId.toString(), date)
        )

        val status = if (cursor.moveToFirst()) {
            cursor.getString(0)
        } else {
            "-"
        }

        cursor.close()
        db.close()

        return when (status) {
            "Present" -> "P"
            "Absent" -> "A"
            else -> "-"
        }
    }

}
