package com.studenttracker.model;

import java.time.LocalDate;

/**
 * Quiz is a short Assignment with a duration.
 * Extends Assignment — demonstrates polymorphism.
 */
public class Quiz extends Assignment {

    private static final long serialVersionUID = 1L;

    private int durationMinutes;
    private boolean openBook;

    public Quiz(String title, String description, LocalDate date,
                double totalMarks, String courseName, int durationMinutes, boolean openBook) {
        super(title, description, date, totalMarks, courseName, Priority.HIGH);
        this.durationMinutes = durationMinutes;
        this.openBook = openBook;
    }

    @Override
    public String getType() { return "Quiz"; }

    @Override
    public String getSummary() {
        return super.getSummary()
                + " | " + durationMinutes + " min"
                + (openBook ? " [Open Book]" : "");
    }

    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }

    public boolean isOpenBook() { return openBook; }
    public void setOpenBook(boolean openBook) { this.openBook = openBook; }
}
