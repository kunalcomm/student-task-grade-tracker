package com.studenttracker.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Abstract base class for all academic items.
 * Demonstrates OOP: abstraction and polymorphism.
 */
public abstract class AcademicItem implements Serializable {

    private static final long serialVersionUID = 1L;

    private String title;
    private String description;
    private LocalDate date;
    private boolean completed;

    public AcademicItem(String title, String description, LocalDate date) {
        this.title = title;
        this.description = description;
        this.date = date;
        this.completed = false;
    }

    // Abstract methods — subclasses must implement
    public abstract String getType();
    public abstract String getSummary();

    // Common getters and setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }

    public boolean isOverdue() {
        return !completed && date != null && date.isBefore(LocalDate.now());
    }

    public boolean isDueToday() {
        return !completed && date != null && date.isEqual(LocalDate.now());
    }

    public boolean isDueSoon() {
        return !completed && date != null
                && !date.isBefore(LocalDate.now())
                && date.isBefore(LocalDate.now().plusDays(3));
    }

    @Override
    public String toString() {
        return getType() + ": " + title + " (" + (completed ? "Done" : date.toString()) + ")";
    }
}
