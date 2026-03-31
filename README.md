# 🎓 Student Task & Grade Tracker

A JavaFX desktop application that helps students manage their courses, assignments, exams, and track their CGPA — all in one clean, offline-first interface.

---

## 📋 Table of Contents

- [About the Project](#about-the-project)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [OOP Concepts Used](#oop-concepts-used)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Setup & Run](#setup--run)
- [How to Use](#how-to-use)
- [Screenshots](#screenshots)
- [Author](#author)

---

## About the Project

Managing deadlines, assignments, and grades manually — through notebooks, scattered apps, or memory alone — is a common problem for students. This project solves that by providing a **single desktop app** that consolidates everything: course management, assignment tracking with due-date alerts, exam scheduling, and automatic CGPA calculation.

This was built as a BYOP (Bring Your Own Project) capstone for a Java Programming course at VIT, applying OOP principles, JavaFX GUI design, and File I/O in a real-world context.

---

## Features

| Feature | Description |
|---|---|
| 📚 Course Manager | Add, update, and delete courses with credits and instructor info |
| 📝 Assignment Tracker | Log assignments, quizzes, and projects with due dates and priority |
| 📅 Exam Scheduler | Track upcoming exams with venue and syllabus details |
| ✅ Completion Tracking | Mark items done; overdue items highlighted automatically |
| 📊 Grade Entry | Enter marks obtained for any assignment or exam |
| 🏅 CGPA Calculator | Weighted CGPA computed automatically from course grades |
| 🔴 Overdue Alerts | Dashboard flags overdue and due-today items at a glance |
| 💾 Auto-Save | All data saved to disk on exit; loaded back on next launch |

---

## Tech Stack

- **Language:** Java 17
- **GUI:** JavaFX 21
- **Build Tool:** Apache Maven
- **Persistence:** Java Object Serialization (File I/O)
- **IDE Recommended:** IntelliJ IDEA / Eclipse with JavaFX plugin

---

## OOP Concepts Used

| Concept | Where Applied |
|---|---|
| **Abstraction** | `AcademicItem` — abstract base class with `getType()` and `getSummary()` |
| **Inheritance** | `Assignment`, `Exam` extend `AcademicItem`; `Quiz`, `Project` extend `Assignment` |
| **Polymorphism** | All item types stored as `AcademicItem`; `getType()` and `getSummary()` called polymorphically |
| **Encapsulation** | All model fields are private with getters/setters |
| **Composition** | `Course` contains `List<Assignment>` and `List<Exam>` |
| **Singleton** | `DataStore` — single shared in-memory state for the app |

---

## Project Structure

```
StudentTracker/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   ├── module-info.java
        │   └── com/studenttracker/
        │       ├── StudentApp.java          ← Entry point (JavaFX Application)
        │       ├── model/
        │       │   ├── AcademicItem.java    ← Abstract base class
        │       │   ├── Course.java          ← Holds assignments & exams
        │       │   ├── Assignment.java      ← Extends AcademicItem
        │       │   ├── Quiz.java            ← Extends Assignment
        │       │   ├── Project.java         ← Extends Assignment
        │       │   └── Exam.java            ← Extends AcademicItem
        │       ├── util/
        │       │   ├── GradeCalculator.java ← CGPA & grade logic
        │       │   ├── FileManager.java     ← Save / load via serialization
        │       │   └── DataStore.java       ← Singleton in-memory store
        │       └── ui/
        │           ├── MainWindow.java      ← Root layout + tab pane
        │           ├── DashboardTab.java    ← Summary cards + alerts
        │           ├── CoursesTab.java      ← Course CRUD + grade entry
        │           ├── AssignmentsTab.java  ← Assignment/exam CRUD
        │           └── GpaTab.java          ← CGPA breakdown
        └── resources/
            └── styles.css
```

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java JDK | 17 or higher |
| Apache Maven | 3.8 or higher |
| Internet access (first run only) | To download JavaFX via Maven |

Check your versions:
```bash
java -version
mvn -version
```

---

## Setup & Run

### 1. Clone the repository
```bash
git clone https://github.com/YOUR_USERNAME/student-task-grade-tracker.git
cd student-task-grade-tracker
```

### 2. Run with Maven
```bash
mvn javafx:run
```

That's it. Maven downloads all dependencies automatically on first run.

### 3. Build a runnable JAR (optional)
```bash
mvn package
java -jar target/student-tracker-1.0.0.jar
```

> **Note:** Data is saved to `~/.studenttracker/courses.dat` on your home directory.

---

## How to Use

### Adding a Course
1. Go to the **Courses** tab
2. Fill in the Course Code, Name, Credits, and Instructor
3. Click **➕ Add Course**
4. Once you receive your final grade, select the course and click **✏️ Update Grade**

### Adding Assignments / Exams
1. Go to the **Assignments & Exams** tab
2. Select the type (Assignment / Quiz / Project / Exam)
3. Choose the course, enter a title, pick a due date, and set total marks
4. Click **➕ Add**

### Marking as Done / Entering Marks
- Select any item and click **✅ Mark Done** to complete it
- Click **📊 Enter Marks** to log marks obtained (automatically marks as done)

### Checking GPA
- Go to the **GPA** tab to see your live CGPA, academic standing, and per-course grade breakdown

### Dashboard
- The **Dashboard** auto-refreshes whenever you switch to it
- Red rows = overdue, yellow rows = due today

---

## Author

**KUNAL KUMAR MISHRA**
Registration No: 24BAI10443
Course: Programming in Java
Institution: VIT

---

## License

This project is submitted as academic coursework for VIT. All rights reserved.
