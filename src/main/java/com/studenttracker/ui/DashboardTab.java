package com.studenttracker.ui;

import com.studenttracker.model.*;
import com.studenttracker.util.DataStore;
import com.studenttracker.util.GradeCalculator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Dashboard: summary cards, upcoming deadlines, overdue alerts.
 */
public class DashboardTab {

    private ScrollPane content;
    private VBox body;
    private MainWindow parent;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public DashboardTab(MainWindow parent) {
        this.parent = parent;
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
        DataStore ds = DataStore.getInstance();

        Text heading = new Text("Dashboard");
        heading.setFont(Font.font("System", FontWeight.BOLD, 22));
        heading.setFill(Color.web("#2c3e6b"));

        Text date = new Text("Today: " + LocalDate.now().format(FMT));
        date.setFont(Font.font(13));
        date.setFill(Color.web("#666"));

        body.getChildren().addAll(heading, date);

        // Summary cards
        HBox cards = new HBox(16);
        cards.getChildren().addAll(
            summaryCard("📚 Courses",     String.valueOf(ds.getCourses().size()),         "#3d8af7"),
            summaryCard("📝 Assignments",  String.valueOf(ds.getAllAssignments().size()),   "#9b59b6"),
            summaryCard("📅 Exams",        String.valueOf(ds.getAllExams().size()),         "#e67e22"),
            summaryCard("🏅 CGPA",         String.format("%.2f", GradeCalculator.computeCGPA(ds.getCourses())), "#27ae60")
        );
        body.getChildren().add(cards);

        // Overdue items
        List<AcademicItem> upcoming = ds.getUpcoming(30);
        boolean hasOverdue = upcoming.stream().anyMatch(AcademicItem::isOverdue);
        if (hasOverdue) {
            Text overdueHeading = sectionHeading("🔴 Overdue");
            VBox overdueBox = new VBox(8);
            for (AcademicItem item : upcoming) {
                if (item.isOverdue()) overdueBox.getChildren().add(deadlineRow(item, "#fdecea", "#c0392b"));
            }
            body.getChildren().addAll(overdueHeading, overdueBox);
        }

        // Due today / this week
        Text upcomingHeading = sectionHeading("⏰ Upcoming (next 30 days)");
        VBox upcomingBox = new VBox(8);
        boolean any = false;
        for (AcademicItem item : upcoming) {
            if (!item.isOverdue()) {
                String bg = item.isDueToday() ? "#fff8e1" : "#eaf3ff";
                String border = item.isDueToday() ? "#e67e22" : "#3d8af7";
                upcomingBox.getChildren().add(deadlineRow(item, bg, border));
                any = true;
            }
        }
        if (!any) {
            Text none = new Text("No upcoming deadlines. 🎉");
            none.setFont(Font.font(13));
            none.setFill(Color.web("#888"));
            upcomingBox.getChildren().add(none);
        }
        body.getChildren().addAll(upcomingHeading, upcomingBox);

        // Courses snapshot
        if (!ds.getCourses().isEmpty()) {
            Text coursesHeading = sectionHeading("📚 Course Grades");
            VBox courseRows = new VBox(8);
            for (Course c : ds.getCourses()) {
                courseRows.getChildren().add(courseRow(c));
            }
            body.getChildren().addAll(coursesHeading, courseRows);
        }
    }

    private HBox summaryCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.setPadding(new Insets(18, 24, 18, 24));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 10; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.07), 6, 0, 0, 2);");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPrefWidth(200);

        Text lbl = new Text(label);
        lbl.setFont(Font.font(13));
        lbl.setFill(Color.web("#888"));

        Text val = new Text(value);
        val.setFont(Font.font("System", FontWeight.BOLD, 28));
        val.setFill(Color.web(color));

        card.getChildren().addAll(lbl, val);
        HBox.setHgrow(card, Priority.ALWAYS);
        return new HBox(card);
    }

    private HBox deadlineRow(AcademicItem item, String bg, String borderColor) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(10, 16, 10, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: " + bg + "; -fx-background-radius: 8; "
                + "-fx-border-color: " + borderColor + "; -fx-border-radius: 8; -fx-border-width: 0 0 0 4;");

        Text type = new Text("[" + item.getType() + "]");
        type.setFont(Font.font("System", FontWeight.BOLD, 12));
        type.setFill(Color.web(borderColor));

        Text title = new Text(item.getTitle());
        title.setFont(Font.font(13));
        title.setFill(Color.web("#2c3e6b"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Text dateText = new Text(item.getDate().format(FMT));
        dateText.setFont(Font.font(12));
        dateText.setFill(Color.web("#666"));

        row.getChildren().addAll(type, title, spacer, dateText);
        return row;
    }

    private HBox courseRow(Course c) {
        HBox row = new HBox(12);
        row.setPadding(new Insets(10, 16, 10, 16));
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 4, 0, 0, 1);");

        Text name = new Text(c.getCourseCode() + "  " + c.getName());
        name.setFont(Font.font(13));
        name.setFill(Color.web("#2c3e6b"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Grade bar
        double pct = c.getGrade();
        ProgressBar bar = new ProgressBar(pct / 100.0);
        bar.setPrefWidth(120);
        bar.setStyle(pct >= 70 ? "-fx-accent: #27ae60;" :
                     pct >= 50 ? "-fx-accent: #e67e22;" : "-fx-accent: #e74c3c;");

        Text gradeText = new Text(String.format("%.1f%%  %s", pct, c.getLetterGrade()));
        gradeText.setFont(Font.font("System", FontWeight.BOLD, 13));
        gradeText.setFill(Color.web(pct >= 70 ? "#27ae60" : pct >= 50 ? "#e67e22" : "#e74c3c"));

        row.getChildren().addAll(name, spacer, bar, gradeText);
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
