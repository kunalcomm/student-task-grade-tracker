package com.studenttracker.model;

import java.time.LocalDate;

/**
 * Represents a student assignment.
 * Extends AcademicItem — demonstrates inheritance.
 */
public class Assignment extends AcademicItem {

    private static final long serialVersionUID = 1L;

    private double marksObtained;
    private double totalMarks;
    private String courseName;
    private Priority priority;

    public enum Priority { LOW, MEDIUM, HIGH }

    public Assignment(String title, String description, LocalDate dueDate,
                      double totalMarks, String courseName, Priority priority) {
        super(title, description, dueDate);
        this.totalMarks = totalMarks;
        this.marksObtained = -1; // -1 means not yet graded
        this.courseName = courseName;
        this.priority = priority;
    }

    @Override
    public String getType() { return "Assignment"; }

    @Override
    public String getSummary() {
        String gradeStr = marksObtained < 0
                ? "Not graded"
                : String.format("%.1f / %.1f", marksObtained, totalMarks);
        return getTitle() + " | " + courseName + " | Due: " + getDate() + " | " + gradeStr;
    }

    public double getPercentage() {
        if (marksObtained < 0 || totalMarks == 0) return -1;
        return (marksObtained / totalMarks) * 100.0;
    }

    // Getters and setters
    public double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(double marksObtained) { this.marksObtained = marksObtained; }

    public double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(double totalMarks) { this.totalMarks = totalMarks; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }
}
