\# Student Attendance Management System



\## Project Overview



The Student Attendance Management System is a native Android

application designed to simplify student attendance management.



The application allows users to register students, mark daily

attendance, edit existing attendance records and calculate

individual attendance percentages.



It uses SQLite for local data storage and works without an

internet connection.



\## Key Features



\- User-friendly dashboard

\- Student registration and management

\- Duplicate register number validation

\- Date-wise attendance marking

\- Present and Absent status selection

\- View previously recorded attendance

\- Edit and update attendance

\- Daily attendance summary

\- Attendance records in tabular format

\- Automatic attendance percentage calculation

\- Offline database storage

\- Professional and responsive user interface



\## Technologies Used



| Technology | Purpose |

|------------|---------|

| Kotlin | Application logic |

| XML | User interface design |

| SQLite | Local database storage |

| Android Studio | Application development |

| Gradle | Build and dependency management |

| Android SDK | Android application framework |



\## Application Modules



\### 1. Dashboard

Displays the total number of students and today's present

and absent counts.



\### 2. Manage Students

Allows users to register students using their names and

unique register numbers.



\### 3. Mark Attendance

Allows users to select a date and mark students as present

or absent. Previously recorded attendance can also be edited.



\### 4. Attendance Records

Displays student register numbers, names, date-wise

attendance records and individual attendance percentages.



\## Database Design



The application uses SQLite with two tables:



\### Students Table



\- Student ID

\- Student Name

\- Register Number



\### Attendance Table



\- Attendance ID

\- Student ID

\- Attendance Date

\- Attendance Status



\## Installation and Execution



1\. Clone the repository:



&#x20;  git clone https://github.com/kamilcp1234-ops/StudentAttendanceSystem.git



2\. Open the project in Android Studio.

3\. Allow Gradle synchronization to complete.

4\. Select an Android emulator or physical Android device.

5\. Click Run to launch the application.



\## System Requirements



\- Android Studio

\- Android 7.0 or above

\- Android emulator or physical Android device



\## Future Enhancements



\- Export attendance reports to PDF and CSV.

\- Subject-wise attendance management.

\- Low attendance alerts.

\- Student search and filtering.

\- Secure cloud backup and synchronization.



\## Project Status



Completed and tested using the Android emulator.

An installable Android APK has also been generated.



\## Developer



Kamil CP



B.Tech - Artificial Intelligence and Machine Learning



M. S. Ramaiah University of Applied Sciences

