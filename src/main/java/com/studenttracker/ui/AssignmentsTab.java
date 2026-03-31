package com.studenttracker.ui;

import com.studenttracker.model.*;
import com.studenttracker.util.DataStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Tab for managing assignments, quizzes, projects, and exams.
 */
public class AssignmentsTab {

    private BorderPane content;
    private ListView<AcademicItem> listView;
    private ObservableList<AcademicItem> items;
    private MainWindow parent;
    private ComboBox<String> filterBox;

    public AssignmentsTab(MainWindow parent) {
        this.parent = parent;
        items = FXCollections.observableArrayList();

        content = new BorderPane();
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #f4f6fb;");

        content.setTop(buildTopBar());
        content.setCenter(buildList());
        content.setBottom(buildForm());

        refresh();
    }

    private HBox buildTopBar() {
        Text heading = new Text("Assignments & Exams");
        heading.setFont(Font.font("System", FontWeight.BOLD, 20));
        heading.setFill(Color.web("#2c3e6b"));

        filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All", "Assignments", "Quizzes", "Projects", "Exams",
                "Pending", "Completed", "Overdue");
        filterBox.setValue("All");
        filterBox.setOnAction(e -> refresh());
        filterBox.setStyle("-fx-background-radius: 6; -fx-font-size: 13;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox bar = new HBox(12, heading, spacer, new Label("Filter:"), filterBox);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(0, 0, 16, 0));
        return bar;
    }

    private ListView<AcademicItem> buildList() {
        listView = new ListView<>(items);
        listView.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(AcademicItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setStyle(""); return; }

                HBox row = new HBox(12);
                row.setPadding(new Insets(8, 12, 8, 12));
                row.setAlignment(Pos.CENTER_LEFT);

                CheckBox cb = new CheckBox();
                cb.setSelected(item.isCompleted());
                cb.setOnAction(e -> {
                    item.setCompleted(cb.isSelected());
                    parent.refreshAll();
                });

                String typeColor = switch (item.getType()) {
                    case "Exam"    -> "#e74c3c";
                    case "Quiz"    -> "#9b59b6";
                    case "Project" -> "#27ae60";
                    default        -> "#3d8af7";
                };

                Label typeBadge = new Label(item.getType());
                typeBadge.setStyle("-fx-background-color: " + typeColor + "22; "
                        + "-fx-text-fill: " + typeColor + "; -fx-background-radius: 4; "
                        + "-fx-padding: 2 7; -fx-font-size: 11; -fx-font-weight: bold;");

                Text title = new Text(item.getTitle());
                title.setFont(Font.font(13));
                title.setFill(item.isCompleted() ? Color.GRAY : Color.web("#2c3e6b"));
                if (item.isCompleted()) title.setStrikethrough(true);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                String dateStr = item.getDate() != null ? item.getDate().toString() : "No date";
                String dateColor = item.isOverdue() ? "#e74c3c"
                        : item.isDueToday() ? "#e67e22" : "#888";
                Label dateLbl = new Label(dateStr);
                dateLbl.setStyle("-fx-text-fill: " + dateColor + "; -fx-font-size: 12;");

                row.getChildren().addAll(cb, typeBadge, title, spacer, dateLbl);

                String rowBg = item.isOverdue() && !item.isCompleted() ? "#fdecea"
                        : item.isDueToday() && !item.isCompleted() ? "#fff8e1" : "white";
                row.setStyle("-fx-background-color: " + rowBg + ";");

                setGraphic(row);
                setStyle("-fx-padding: 0; -fx-background-color: transparent;");
            }
        });
        BorderPane.setMargin(listView, new Insets(0, 0, 16, 0));
        return listView;
    }

    private VBox buildForm() {
        VBox form = new VBox(12);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 16;");

        Text formTitle = new Text("Add Item");
        formTitle.setFont(Font.font("System", FontWeight.BOLD, 15));
        formTitle.setFill(Color.web("#2c3e6b"));

        // Type selector
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Assignment", "Quiz", "Project", "Exam");
        typeBox.setValue("Assignment");
        typeBox.setStyle("-fx-font-size: 13; -fx-background-radius: 6;");

        // Course selector
        ComboBox<String> courseBox = new ComboBox<>();
        refreshCourseBox(courseBox);
        courseBox.setPromptText("Select Course");
        courseBox.setStyle("-fx-font-size: 13; -fx-background-radius: 6;");

        TextField titleField = new TextField(); titleField.setPromptText("Title");
        DatePicker datePicker = new DatePicker(LocalDate.now().plusDays(7));
        TextField marksField = new TextField(); marksField.setPromptText("Total Marks");

        styleField(titleField); styleField(marksField);

        HBox row1 = new HBox(12, typeBox, courseBox, titleField, datePicker, marksField);
        HBox.setHgrow(titleField, Priority.ALWAYS);

        Button addBtn = styledButton("➕ Add", "#3d8af7");
        Button delBtn = styledButton("🗑 Delete", "#e74c3c");
        Button markBtn = styledButton("✅ Mark Done", "#27ae60");
        Button gradeBtn = styledButton("📊 Enter Marks", "#9b59b6");

        addBtn.setOnAction(e -> {
            String type = typeBox.getValue();
            String course = courseBox.getValue();
            String title = titleField.getText().trim();
            LocalDate date = datePicker.getValue();

            if (course == null || title.isEmpty()) {
                showAlert("Select a course and enter a title."); return;
            }

            double marks = 100;
            try { if (!marksField.getText().isBlank()) marks = Double.parseDouble(marksField.getText()); }
            catch (NumberFormatException ex) { showAlert("Marks must be a number."); return; }

            Course c = getCourseByName(course);
            if (c == null) { showAlert("Course not found."); return; }

            switch (type) {
                case "Assignment" -> c.addAssignment(new Assignment(title, "", date, marks, course, Assignment.Priority.MEDIUM));
                case "Quiz"       -> c.addAssignment(new Quiz(title, "", date, marks, course, 30, false));
                case "Project"    -> c.addAssignment(new Project(title, "", date, marks, course, "", ""));
                case "Exam"       -> c.addExam(new Exam(title, course, date, "TBA", "", 180, marks));
            }
            refresh();
            parent.refreshAll();
            titleField.clear(); marksField.clear();
        });

        delBtn.setOnAction(e -> {
            AcademicItem sel = listView.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select an item to delete."); return; }
            for (Course c : DataStore.getInstance().getCourses()) {
                if (sel instanceof Assignment a) c.removeAssignment(a);
                else if (sel instanceof Exam ex) c.removeExam(ex);
            }
            refresh(); parent.refreshAll();
        });

        markBtn.setOnAction(e -> {
            AcademicItem sel = listView.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select an item."); return; }
            sel.setCompleted(true);
            refresh(); parent.refreshAll();
        });

        gradeBtn.setOnAction(e -> {
            AcademicItem sel = listView.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select an item."); return; }
            TextInputDialog dlg = new TextInputDialog();
            dlg.setTitle("Enter Marks");
            dlg.setHeaderText("Marks for: " + sel.getTitle());
            dlg.setContentText("Marks obtained:");
            dlg.showAndWait().ifPresent(val -> {
                try {
                    double v = Double.parseDouble(val);
                    if (sel instanceof Assignment a) { a.setMarksObtained(v); a.setCompleted(true); }
                    else if (sel instanceof Exam ex) { ex.setMarksObtained(v); ex.setCompleted(true); }
                    refresh(); parent.refreshAll();
                } catch (NumberFormatException ex) { showAlert("Enter a valid number."); }
            });
        });

        HBox btnRow = new HBox(12, addBtn, markBtn, gradeBtn, delBtn);
        form.getChildren().addAll(formTitle, row1, btnRow);
        return form;
    }

    public void refresh() {
        String filter = filterBox != null ? filterBox.getValue() : "All";
        items.clear();
        List<AcademicItem> all = DataStore.getInstance().getUpcoming(3650);

        // Also include completed
        for (Course c : DataStore.getInstance().getCourses()) {
            for (Assignment a : c.getAssignments()) if (!all.contains(a)) all.add(a);
            for (Exam ex : c.getExams()) if (!all.contains(ex)) all.add(ex);
        }

        for (AcademicItem item : all) {
            boolean include = switch (filter) {
                case "Assignments" -> item instanceof Assignment && !(item instanceof Quiz) && !(item instanceof Project);
                case "Quizzes"     -> item instanceof Quiz;
                case "Projects"    -> item instanceof Project;
                case "Exams"       -> item instanceof Exam;
                case "Pending"     -> !item.isCompleted();
                case "Completed"   -> item.isCompleted();
                case "Overdue"     -> item.isOverdue();
                default            -> true;
            };
            if (include) items.add(item);
        }
    }

    private void refreshCourseBox(ComboBox<String> box) {
        box.getItems().clear();
        for (Course c : DataStore.getInstance().getCourses())
            box.getItems().add(c.getName());
    }

    private Course getCourseByName(String name) {
        for (Course c : DataStore.getInstance().getCourses())
            if (c.getName().equals(name)) return c;
        return null;
    }

    private void styleField(TextField f) {
        f.setStyle("-fx-background-radius: 6; -fx-border-color: #ddd; "
                + "-fx-border-radius: 6; -fx-padding: 7 10;");
    }

    private Button styledButton(String text, String color) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; "
                + "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 13; -fx-padding: 7 14;");
        return b;
    }

    private void showAlert(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }

    public BorderPane getContent() { return content; }
}
