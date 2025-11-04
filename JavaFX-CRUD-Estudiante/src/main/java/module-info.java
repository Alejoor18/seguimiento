module com.app.estudiante {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    opens com.app.estudiante to javafx.graphics, javafx.fxml;
    opens com.app.estudiante.controller to javafx.fxml;
    exports com.app.estudiante;
}