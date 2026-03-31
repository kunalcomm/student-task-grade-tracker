package com.studenttracker.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a course the student is enrolled in.
 * Holds assignments and exams (composition).
 */
public class Course implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private String courseCode;
    private int credits;
    private double grade; // 0–100
    private String instructor;
    private List<Assignment> assignments;
    private List<Exam> exams;

    public Course(String name, String courseCode, int credits, String instructor) {
        this.name = name;
        this.courseCode = courseCode;
        this.credits = credits;
        this.instructor = instructor;
        this.grade = 0.0;
        this.assignments = new ArrayList<>();
        this.exams = new ArrayList<>();
    }

    public void addAssignment(Assignment a) { assignments.add(a); }
    public void removeAssignment(Assignment a) { assignments.remove(a); }

    public void addExam(Exam e) { exams.add(e); }
    public void removeExam(Exam e) { exams.remove(e); }

    /** Average of all graded assignments in this course */
    public double computeAverageAssignmentGrade() {
        double sum = 0;
        int count = 0;
        for (Assignment a : assignments) {
            if (a.isCompleted() && a.getMarksObtained() >= 0) {
                sum += (a.getMarksObtained() / a.getTotalMarks()) * 100.0;
                count++;
            }
        }
        return count == 0 ? 0 : sum / count;
    }

    public int pendingAssignments() {
        int count = 0;
        for (Assignment a : assignments) {
            if (!a.isCompleted()) count++;
        }
        return count;
    }

    public String getLetterGrade() {
        if (grade >= 90) return "O";
        if (grade >= 80) return "A+";
        if (grade >= 70) return "A";
        if (grade >= 60) return "B+";
        if (grade >= 50) return "B";
        if (grade >= 40) return "C";
        return "F";
    }

    // Getters and setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }

    public double getGrade() { return grade; }
    public void setGrade(double grade) { this.grade = Math.max(0, Math.min(100, grade)); }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public List<Assignment> getAssignments() { return assignments; }
    public List<Exam> getExams() { return exams; }

    @Override
    public String toString() {
        return courseCode + " - " + name + " (" + credits + " credits)";
    }
}
