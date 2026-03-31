package com.studenttracker.ui;

import com.studenttracker.util.DataStore;
import com.studenttracker.util.FileManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Root window: top header + tab pane with 4 tabs.
 */
public class MainWindow {

    private BorderPane root;
    private DashboardTab dashboardTab;
    private CoursesTab coursesTab;
    private AssignmentsTab assignmentsTab;
    private GpaTab gpaTab;

    public MainWindow() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f4f6fb;");

        root.setTop(buildHeader());
        root.setCenter(buildTabPane());
    }

    private HBox buildHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle("-fx-background-color: #2c3e6b;");
        header.setSpacing(12);

        Text icon = new Text("🎓");
        icon.setFont(Font.font(24));

        Text title = new Text("Student Task & Grade Tracker");
        title.setFill(Color.WHITE);
        title.setFont(Font.font("System", FontWeight.BOLD, 20));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button saveBtn = new Button("💾 Save");
        saveBtn.setStyle("-fx-background-color: #3d8af7; -fx-text-fill: white; "
                + "-fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 13;");
        saveBtn.setOnAction(e -> {
            try {
                FileManager.save(DataStore.getInstance().getCourses());
                showAlert(Alert.AlertType.INFORMATION, "Saved", "Data saved successfully.");
            } catch (Exception ex) {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not save: " + ex.getMessage());
            }
        });

        header.getChildren().addAll(icon, title, spacer, saveBtn);
        return header;
    }

    private TabPane buildTabPane() {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: #f4f6fb;");

        dashboardTab    = new DashboardTab(this);
        coursesTab      = new CoursesTab(this);
        assignmentsTab  = new AssignmentsTab(this);
        gpaTab          = new GpaTab();

        Tab t1 = new Tab("📊  Dashboard",   dashboardTab.getContent());
        Tab t2 = new Tab("📚  Courses",      coursesTab.getContent());
        Tab t3 = new Tab("📝  Assignments",  assignmentsTab.getContent());
        Tab t4 = new Tab("🏅  GPA",          gpaTab.getContent());

        tabPane.getTabs().addAll(t1, t2, t3, t4);

        // Refresh dashboard whenever user switches to it
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, old, now) -> {
            if (now == t1) dashboardTab.refresh();
            if (now == t4) gpaTab.refresh();
        });

        return tabPane;
    }

    /** Called by child tabs to trigger a full refresh. */
    public void refreshAll() {
        dashboardTab.refresh();
        coursesTab.refresh();
        assignmentsTab.refresh();
        gpaTab.refresh();
    }

    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public BorderPane getRoot() { return root; }
    public CoursesTab getCoursesTab() { return coursesTab; }
}
