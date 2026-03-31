package com.studenttracker.ui;

import com.studenttracker.model.Course;
import com.studenttracker.util.DataStore;
import com.studenttracker.util.GradeCalculator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.List;

/**
 * GPA tab: shows CGPA, academic status, and per-course breakdown.
 */
public class GpaTab {

    private ScrollPane content;
    private VBox body;

    public GpaTab() {
        body = new VBox(20);
        body.setPadding(new Insets(24));
        body.setStyle("-fx-background-color: #f4f6fb;");

        content = new ScrollPane(body);
        content.setFitToWidth(true);
        content.setStyle("-fx-background-color: #f4f6fb; -fx-background: #f4f6fb;");
        refresh();
    }

    public void refresh() {
        body.getChildren().clear();
        List<Course> courses = DataStore.getInstance().getCourses();
        double cgpa = GradeCalculator.computeCGPA(courses);
        String status = GradeCalculator.academicStatus(cgpa);
        String color = GradeCalculator.cgpaColor(cgpa);

        // Heading
        Text heading = new Text("GPA & Academic Standing");
        heading.setFont(Font.font("System", FontWeight.BOLD, 22));
        heading.setFill(Color.web("#2c3e6b"));
        body.getChildren().add(heading);

        // CGPA hero card
        VBox heroCard = new VBox(10);
        heroCard.setAlignment(Pos.CENTER);
        heroCard.setPadding(new Insets(32));
        heroCard.setStyle("-fx-background-color: white; -fx-background-radius: 14; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);");

        Text cgpaLabel = new Text("CGPA");
        cgpaLabel.setFont(Font.font(14));
        cgpaLabel.setFill(Color.web("#888"));

        Text cgpaValue = new Text(cgpa > 0 ? String.format("%.2f", cgpa) : "—");
        cgpaValue.setFont(Font.font("System", FontWeight.BOLD, 56));
        cgpaValue.setFill(Color.web(color));

        Text statusText = new Text(status);
        statusText.setFont(Font.font("System", FontWeight.BOLD, 18));
        statusText.setFill(Color.web(color));

        // Credit summary
        int total = GradeCalculator.totalCredits(courses);
        int earned = GradeCalculator.earnedCredits(courses);
        Text creditText = new Text("Credits: " + earned + " earned / " + total + " total");
        creditText.setFont(Font.font(13));
        creditText.setFill(Color.web("#666"));

        heroCard.getChildren().addAll(cgpaLabel, cgpaValue, statusText, creditText);
        body.getChildren().add(heroCard);

        // Grade scale reference
        Text scaleHeading = sectionHeading("📋 Grade Scale (VIT)");
        GridPane scale = buildGradeScale();
        body.getChildren().addAll(scaleHeading, scale);

        // Per-course breakdown
        if (!courses.isEmpty()) {
            Text breakdownHeading = sectionHeading("📚 Course Breakdown");
            VBox breakdown = new VBox(8);
            for (Course c : courses) {
                breakdown.getChildren().add(buildCourseRow(c));
            }
            body.getChildren().addAll(breakdownHeading, breakdown);
        } else {
            Text empty = new Text("Add courses and grades in the Courses tab to see your CGPA.");
            empty.setFont(Font.font(13));
            empty.setFill(Color.web("#888"));
            body.getChildren().add(empty);
        }
    }

    private GridPane buildGradeScale() {
        GridPane grid = new GridPane();
        grid.setHgap(8); grid.setVgap(6);
        grid.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 16;");

        String[][] rows = {
            {"90–100", "O",  "10.0", "#27ae60"},
            {"80–89",  "A+", "9.0",  "#2ecc71"},
            {"70–79",  "A",  "8.0",  "#3d8af7"},
            {"60–69",  "B+", "7.0",  "#2980b9"},
            {"50–59",  "B",  "6.0",  "#e67e22"},
            {"40–49",  "C",  "5.0",  "#e74c3c"},
            {"< 40",   "F",  "0.0",  "#c0392b"},
        };

        addGridHeader(grid, "Range", 0);
        addGridHeader(grid, "Letter", 1);
        addGridHeader(grid, "Points", 2);

        for (int i = 0; i < rows.length; i++) {
            String[] r = rows[i];
            grid.add(cell(r[0], r[3]), 0, i + 1);
            grid.add(cell(r[1], r[3]), 1, i + 1);
            grid.add(cell(r[2], r[3]), 2, i + 1);
        }
        return grid;
    }

    private void addGridHeader(GridPane g, String text, int col) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 12));
        lbl.setStyle("-fx-text-fill: #666; -fx-padding: 4 16;");
        g.add(lbl, col, 0);
    }

    private Label cell(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13; -fx-padding: 4 16;");
        return l;
    }

    private HBox buildCourseRow(Course c) {
        HBox row = new HBox(16);
        row.setPadding(new Insets(10, 16, 10, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.04), 4, 0, 0, 1);");

        Text name = new Text(c.getCourseCode() + "  " + c.getName());
        name.setFont(Font.font(13));
        name.setFill(Color.web("#2c3e6b"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Text credits = new Text(c.getCredits() + " cr");
        credits.setFont(Font.font(12));
        credits.setFill(Color.web("#aaa"));

        double pts = GradeCalculator.gradeToPoints(c.getGrade());
        String ptsColor = pts >= 8 ? "#27ae60" : pts >= 6 ? "#3d8af7" : pts >= 5 ? "#e67e22" : "#e74c3c";
        Text grade = new Text(String.format("%.1f%%  →  %s  (%.1f pts)",
                c.getGrade(), c.getLetterGrade(), pts));
        grade.setFont(Font.font("System", FontWeight.BOLD, 13));
        grade.setFill(Color.web(c.getGrade() > 0 ? ptsColor : "#aaa"));

        row.getChildren().addAll(name, spacer, credits, grade);
        return row;
    }

    private Text sectionHeading(String label) {
        Text t = new Text(label);
        t.setFont(Font.font("System", FontWeight.BOLD, 16));
        t.setFill(Color.web("#2c3e6b"));
        VBox.setMargin(t, new Insets(8, 0, 0, 0));
        return t;
    }

    public ScrollPane getContent() { return content; }
}
