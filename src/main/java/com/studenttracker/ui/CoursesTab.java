package com.studenttracker.ui;

import com.studenttracker.model.Course;
import com.studenttracker.util.DataStore;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.Optional;

/**
 * Tab for managing courses: add, delete, update grade.
 */
public class CoursesTab {

    private BorderPane content;
    private TableView<Course> table;
    private ObservableList<Course> courseList;
    private MainWindow parent;

    public CoursesTab(MainWindow parent) {
        this.parent = parent;
        courseList = FXCollections.observableArrayList(DataStore.getInstance().getCourses());

        content = new BorderPane();
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: #f4f6fb;");

        content.setTop(buildTopBar());
        content.setCenter(buildTable());
        content.setBottom(buildForm());
    }

    private HBox buildTopBar() {
        Text heading = new Text("Courses");
        heading.setFont(Font.font("System", FontWeight.BOLD, 20));
        heading.setFill(Color.web("#2c3e6b"));

        HBox bar = new HBox(heading);
        bar.setPadding(new Insets(0, 0, 16, 0));
        return bar;
    }

    @SuppressWarnings("unchecked")
    private TableView<Course> buildTable() {
        table = new TableView<>();
        table.setItems(courseList);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Course, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        codeCol.setPrefWidth(100);

        TableColumn<Course, String> nameCol = new TableColumn<>("Course Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Course, Integer> credCol = new TableColumn<>("Credits");
        credCol.setCellValueFactory(new PropertyValueFactory<>("credits"));
        credCol.setPrefWidth(70);

        TableColumn<Course, String> instrCol = new TableColumn<>("Instructor");
        instrCol.setCellValueFactory(new PropertyValueFactory<>("instructor"));

        TableColumn<Course, Double> gradeCol = new TableColumn<>("Grade %");
        gradeCol.setCellValueFactory(new PropertyValueFactory<>("grade"));
        gradeCol.setPrefWidth(90);
        gradeCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(String.format("%.1f%%", item));
                setStyle(item >= 70 ? "-fx-text-fill: #27ae60; -fx-font-weight: bold;"
                        : item >= 50 ? "-fx-text-fill: #e67e22; -fx-font-weight: bold;"
                        : item > 0   ? "-fx-text-fill: #e74c3c; -fx-font-weight: bold;"
                        : "");
            }
        });

        TableColumn<Course, String> letterCol = new TableColumn<>("Letter");
        letterCol.setCellValueFactory(new PropertyValueFactory<>("letterGrade"));
        letterCol.setPrefWidth(70);

        table.getColumns().addAll(codeCol, nameCol, credCol, instrCol, gradeCol, letterCol);
        VBox.setVgrow(table, Priority.ALWAYS);
        BorderPane.setMargin(table, new Insets(0, 0, 16, 0));
        return table;
    }

    private VBox buildForm() {
        VBox form = new VBox(12);
        form.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 16;");

        Text formTitle = new Text("Add / Update Course");
        formTitle.setFont(Font.font("System", FontWeight.BOLD, 15));
        formTitle.setFill(Color.web("#2c3e6b"));

        TextField codeField  = new TextField(); codeField.setPromptText("Course Code (e.g. CS101)");
        TextField nameField  = new TextField(); nameField.setPromptText("Course Name");
        TextField credField  = new TextField(); credField.setPromptText("Credits (e.g. 4)");
        TextField instrField = new TextField(); instrField.setPromptText("Instructor Name");
        TextField gradeField = new TextField(); gradeField.setPromptText("Your Grade % (0–100, optional)");

        styleField(codeField); styleField(nameField);
        styleField(credField); styleField(instrField); styleField(gradeField);

        HBox row1 = new HBox(12, codeField, nameField, credField);
        HBox row2 = new HBox(12, instrField, gradeField);
        HBox.setHgrow(codeField, Priority.ALWAYS);
        HBox.setHgrow(nameField, Priority.ALWAYS);
        HBox.setHgrow(credField, Priority.ALWAYS);
        HBox.setHgrow(instrField, Priority.ALWAYS);
        HBox.setHgrow(gradeField, Priority.ALWAYS);

        Button addBtn = styledButton("➕ Add Course", "#3d8af7");
        Button delBtn = styledButton("🗑 Delete Selected", "#e74c3c");
        Button updBtn = styledButton("✏️ Update Grade", "#27ae60");

        addBtn.setOnAction(e -> {
            try {
                String code = codeField.getText().trim();
                String name = nameField.getText().trim();
                int cred = Integer.parseInt(credField.getText().trim());
                String instr = instrField.getText().trim();
                if (code.isEmpty() || name.isEmpty()) { showAlert("Fill in code and name."); return; }
                Course c = new Course(name, code, cred, instr);
                if (!gradeField.getText().isBlank())
                    c.setGrade(Double.parseDouble(gradeField.getText().trim()));
                DataStore.getInstance().addCourse(c);
                refresh();
                clearFields(codeField, nameField, credField, instrField, gradeField);
                parent.refreshAll();
            } catch (NumberFormatException ex) {
                showAlert("Credits must be a number, grade must be 0–100.");
            }
        });

        delBtn.setOnAction(e -> {
            Course sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a course to delete."); return; }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete " + sel.getName() + " and all its data?", ButtonType.YES, ButtonType.NO);
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.YES) {
                DataStore.getInstance().removeCourse(sel);
                refresh();
                parent.refreshAll();
            }
        });

        updBtn.setOnAction(e -> {
            Course sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showAlert("Select a course to update."); return; }
            TextInputDialog dlg = new TextInputDialog(String.valueOf(sel.getGrade()));
            dlg.setTitle("Update Grade");
            dlg.setHeaderText("Update grade for " + sel.getName());
            dlg.setContentText("New grade (0–100):");
            dlg.showAndWait().ifPresent(val -> {
                try {
                    sel.setGrade(Double.parseDouble(val));
                    refresh();
                    parent.refreshAll();
                } catch (NumberFormatException ex) { showAlert("Enter a valid number."); }
            });
        });

        HBox btnRow = new HBox(12, addBtn, updBtn, delBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        form.getChildren().addAll(formTitle, row1, row2, btnRow);
        return form;
    }

    public void refresh() {
        courseList.setAll(DataStore.getInstance().getCourses());
        table.refresh();
    }

    private void clearFields(TextField... fields) {
        for (TextField f : fields) f.clear();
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
