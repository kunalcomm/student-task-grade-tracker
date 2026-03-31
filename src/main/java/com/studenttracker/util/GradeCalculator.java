package com.studenttracker.util;

import com.studenttracker.model.Course;
import java.util.List;

/**
 * Computes GPA and academic standing from course grades.
 * Demonstrates utility class design and encapsulation.
 */
public class GradeCalculator {

    // VIT-style grade points
    public static double gradeToPoints(double grade) {
        if (grade >= 90) return 10.0;
        if (grade >= 80) return 9.0;
        if (grade >= 70) return 8.0;
        if (grade >= 60) return 7.0;
        if (grade >= 50) return 6.0;
        if (grade >= 40) return 5.0;
        return 0.0;
    }

    /**
     * Computes weighted CGPA across all courses.
     * Formula: sum(grade_points * credits) / sum(credits)
     */
    public static double computeCGPA(List<Course> courses) {
        double weightedSum = 0;
        int totalCredits = 0;
        for (Course c : courses) {
            if (c.getGrade() > 0) {
                weightedSum += gradeToPoints(c.getGrade()) * c.getCredits();
                totalCredits += c.getCredits();
            }
        }
        if (totalCredits == 0) return 0.0;
        return Math.round((weightedSum / totalCredits) * 100.0) / 100.0;
    }

    public static int totalCredits(List<Course> courses) {
        return courses.stream().mapToInt(Course::getCredits).sum();
    }

    public static int earnedCredits(List<Course> courses) {
        return courses.stream()
                .filter(c -> c.getGrade() >= 40)
                .mapToInt(Course::getCredits)
                .sum();
    }

    public static String academicStatus(double cgpa) {
        if (cgpa >= 9.0) return "🏆 Distinction";
        if (cgpa >= 7.5) return "✅ First Class";
        if (cgpa >= 6.0) return "📘 Second Class";
        if (cgpa >= 5.0) return "⚠️ Pass";
        if (cgpa > 0)    return "❌ At Risk";
        return "—";
    }

    public static String cgpaColor(double cgpa) {
        if (cgpa >= 8.0) return "#27ae60";
        if (cgpa >= 6.5) return "#2980b9";
        if (cgpa >= 5.0) return "#e67e22";
        if (cgpa > 0)    return "#e74c3c";
        return "#888";
    }
}
