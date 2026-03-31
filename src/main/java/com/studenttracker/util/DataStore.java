package com.studenttracker.util;

import com.studenttracker.model.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Central in-memory store for all courses.
 * Singleton pattern — one instance for the whole app.
 */
public class DataStore {

    private static DataStore instance;
    private List<Course> courses;

    private DataStore() {
        courses = new ArrayList<>();
    }

    public static DataStore getInstance() {
        if (instance == null) instance = new DataStore();
        return instance;
    }

    public List<Course> getCourses() { return courses; }

    public void setCourses(List<Course> courses) { this.courses = courses; }

    public void addCourse(Course c) { courses.add(c); }

    public void removeCourse(Course c) { courses.remove(c); }

    /** Flat list of ALL assignments across all courses. */
    public List<Assignment> getAllAssignments() {
        List<Assignment> all = new ArrayList<>();
        for (Course c : courses) all.addAll(c.getAssignments());
        return all;
    }

    /** Flat list of ALL exams across all courses. */
    public List<Exam> getAllExams() {
        List<Exam> all = new ArrayList<>();
        for (Course c : courses) all.addAll(c.getExams());
        return all;
    }

    /** All items due within the next N days, not completed. */
    public List<AcademicItem> getUpcoming(int days) {
        List<AcademicItem> result = new ArrayList<>();
        java.time.LocalDate cutoff = java.time.LocalDate.now().plusDays(days);
        for (Assignment a : getAllAssignments()) {
            if (!a.isCompleted() && a.getDate() != null && !a.getDate().isAfter(cutoff))
                result.add(a);
        }
        for (Exam e : getAllExams()) {
            if (!e.isCompleted() && e.getDate() != null && !e.getDate().isAfter(cutoff))
                result.add(e);
        }
        result.sort((a, b) -> a.getDate().compareTo(b.getDate()));
        return result;
    }
}
