module com.studenttracker {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens com.studenttracker to javafx.fxml;
    opens com.studenttracker.model to javafx.base;
    opens com.studenttracker.ui to javafx.fxml;

    exports com.studenttracker;
    exports com.studenttracker.model;
    exports com.studenttracker.ui;
    exports com.studenttracker.util;
}
