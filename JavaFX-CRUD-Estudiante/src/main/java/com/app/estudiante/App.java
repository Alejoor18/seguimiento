package com.app.estudiante;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Usar ruta absoluta para evitar problemas de classpath
        String fxmlPath = "/com/app/estudiante/view/main.fxml";
        URL fxmlUrl = getClass().getResource(fxmlPath);
        if (fxmlUrl == null) {
            Alert a = new Alert(Alert.AlertType.ERROR, "No se encontró el FXML en: " + fxmlPath +
                    "\nVerifica que exista en src/main/resources" + fxmlPath);
            a.showAndWait();
            throw new IllegalStateException("FXML no encontrado: " + fxmlPath);
        }
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setTitle("CRUD Estudiante - JavaFX");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
