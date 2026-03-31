package com.studenttracker;

import com.studenttracker.ui.MainWindow;
import com.studenttracker.util.DataStore;
import com.studenttracker.util.FileManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.List;

/**
 * JavaFX entry point for Student Task & Grade Tracker.
 */
public class StudentApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Load saved data on startup
        try {
            List<com.studenttracker.model.Course> saved = FileManager.load();
            DataStore.getInstance().setCourses(saved);
        } catch (Exception e) {
            System.out.println("No saved data found, starting fresh.");
        }

        MainWindow mainWindow = new MainWindow();
        Scene scene = new Scene(mainWindow.getRoot(), 1100, 720);

        // Load CSS stylesheet
        String css = getClass().getResource("/styles.css") != null
                ? getClass().getResource("/styles.css").toExternalForm()
                : null;
        if (css != null) scene.getStylesheets().add(css);

        primaryStage.setTitle("Student Task & Grade Tracker");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        // Save data on close
        primaryStage.setOnCloseRequest(e -> {
            try {
                FileManager.save(DataStore.getInstance().getCourses());
            } catch (Exception ex) {
                System.err.println("Could not save data: " + ex.getMessage());
            }
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
