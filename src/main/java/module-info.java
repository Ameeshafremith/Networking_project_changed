module lk.java.networking_project {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires javafx.graphics;

    opens lk.java.networking_project to javafx.fxml;
    exports lk.java.networking_project;
}