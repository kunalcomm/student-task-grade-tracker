package com.studenttracker.model;

import java.time.LocalDate;

/**
 * Represents an exam event.
 * Extends AcademicItem — demonstrates inheritance.
 */
public class Exam extends AcademicItem {

    private static final long serialVersionUID = 1L;

    private String venue;
    private String courseName;
    private String syllabus;
    private int durationMinutes;
    private double marksObtained;
    private double totalMarks;

    public Exam(String title, String courseName, LocalDate date,
                String venue, String syllabus, int durationMinutes, double totalMarks) {
        super(title, "Exam for " + courseName, date);
        this.courseName = courseName;
        this.venue = venue;
        this.syllabus = syllabus;
        this.durationMinutes = durationMinutes;
        this.totalMarks = totalMarks;
        this.marksObtained = -1;
    }

    @Override
    public String getType() { return "Exam"; }

    @Override
    public String getSummary() {
        String gradeStr = marksObtained < 0
                ? "Not graded"
                : String.format("%.1f / %.1f (%.1f%%)", marksObtained, totalMarks, getPercentage());
        return getTitle() + " | " + courseName + " | " + getDate() + " @ " + venue + " | " + gradeStr;
    }

    public double getPercentage() {
        if (marksObtained < 0 || totalMarks == 0) return -1;
        return (marksObtained / totalMarks) * 100.0;
    }

    // Getters and setters
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getSyllabus() { return syllabus; }
    public void setSyllabus(String syllabus) { this.syllabus = syllabus; }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(double marksObtained) { this.marksObtained = marksObtained; }

    public double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(double totalMarks) { this.totalMarks = totalMarks; }
}
