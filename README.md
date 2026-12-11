# Student Attendance Management System

## Project Overview

The Student Attendance Management System is a native Android application designed to simplify and automate student attendance management.

The application allows users to register students, record date-wise attendance, edit existing attendance records, and calculate individual attendance percentages.

It uses SQLite for local database storage and operates without an internet connection.

## Features

- Interactive attendance dashboard
- Student registration using name and register number
- Duplicate register number validation
- Date-wise attendance tracking
- Present and Absent status selection
- Edit previously recorded attendance
- Daily attendance summary
- Colour-coded attendance status
- Attendance records in tabular format
- Automatic attendance percentage calculation
- Offline data storage
- User-friendly interface

## Technologies Used

- Kotlin
- XML
- SQLite
- Android Studio
- Android SDK
- Gradle

## Application Modules

### Dashboard

Displays the total number of registered students and today's present and absent counts.

### Manage Students

Allows users to register new students and view the list of registered students.

### Mark Attendance

Allows users to select a specific date and record attendance for each student. Previously saved attendance can also be viewed and modified.

### Attendance Records

Displays student register numbers, names, date-wise attendance status, and overall attendance percentages in a scrollable table.

## Database Design

The application uses SQLite to store student information and attendance records.

### Students Table

- Student ID
- Student Name
- Register Number

### Attendance Table

- Attendance ID
- Student ID
- Attendance Date
- Attendance Status

## Attendance Percentage Calculation

Attendance Percentage = (Present Days / Total Recorded Days) × 100

## Installation and Execution

1. Clone the repository:

   ```bash
   git clone https://github.com/kamilcp1234-ops/StudentAttendanceSystem.git
   ```

2. Open the project in Android Studio.
3. Complete Gradle synchronization.
4. Select an Android emulator or physical Android device.
5. Click Run to launch the application.

## System Requirements

- Android Studio
- Android 7.0 or above
- Android emulator or physical Android device

## Future Enhancements

- Automatic identification of students with low attendance
- Subject-wise attendance tracking
- Monthly attendance analysis
- Export attendance records to PDF and Excel
- QR code-based attendance marking
- Cloud backup and synchronization

## Project Status

- Application development completed
- SQLite database integration completed
- Tested using Android emulator
- Android APK generated
- Source code uploaded to GitHub

## Developer

**Kamil CP**

B.Tech - Artificial Intelligence and Machine Learning

M. S. Ramaiah University of Applied Sciences

## GitHub Repository

https://github.com/kamilcp1234-ops/StudentAttendanceSystem