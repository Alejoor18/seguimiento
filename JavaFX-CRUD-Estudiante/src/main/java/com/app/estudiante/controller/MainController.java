package com.app.estudiante.controller;

import com.app.estudiante.model.Estudiante;
import com.app.estudiante.repository.EstudianteRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

public class MainController {

    @FXML private TableView<Estudiante> table;
    @FXML private TableColumn<Estudiante, Number> colId;
    @FXML private TableColumn<Estudiante, String> colNombre;
    @FXML private TableColumn<Estudiante, String> colEmail;
    @FXML private TableColumn<Estudiante, Number> colEdad;

    @FXML private TextField txtId;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private TextField txtEdad;

    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;

    private final ObservableList<Estudiante> datos = FXCollections.observableArrayList();
    private EstudianteRepository repo;

    // Controla el modo edición para no hacer setDisable() sobre propiedades bindeadas
    private final BooleanProperty editMode = new SimpleBooleanProperty(false);

    private enum Modo { VISUALIZAR, EDICION }

    @FXML
    public void initialize() {
        // CSV por defecto en ./data/students.csv
        Path defaultCsv = Paths.get("data", "students.csv");
        repo = new EstudianteRepository(defaultCsv);

        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colNombre.setCellValueFactory(c -> c.getValue().nombreProperty());
        colEmail.setCellValueFactory(c -> c.getValue().emailProperty());
        colEdad.setCellValueFactory(c -> c.getValue().edadProperty());

        table.setItems(datos);
        recargarTabla();

        // Selección vacía al iniciar
        table.getSelectionModel().clearSelection();

        // Bindings de botones
        var noSelection = Bindings.isEmpty(table.getSelectionModel().getSelectedItems());

        btnNuevo.disableProperty().bind(editMode);                     // deshabilitar si estoy editando
        btnGuardar.disableProperty().bind(editMode.not());             // habilitar solo en edición
        btnCancelar.disableProperty().bind(editMode.not());            // habilitar solo en edición
        btnEditar.disableProperty().bind(editMode.or(noSelection));    // deshabilitar si edito o no hay selección
        btnEliminar.disableProperty().bind(editMode.or(noSelection));  // deshabilitar si edito o no hay selección

        setModo(Modo.VISUALIZAR);
    }

    private void recargarTabla() {
        datos.setAll(repo.listar());
    }

    private void setModo(Modo m) {
        boolean edit = (m == Modo.EDICION);
        editMode.set(edit); // actualiza bindings

        txtNombre.setDisable(!edit);
        txtEmail.setDisable(!edit);
        txtEdad.setDisable(!edit);
    }

    @FXML
    private void onNuevo() {
        limpiarForm();
        txtId.setText(String.valueOf(repo.nextId()));
        setModo(Modo.EDICION);
        txtNombre.requestFocus();
    }

    @FXML
    private void onEditar() {
        Estudiante sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        cargarForm(sel);
        setModo(Modo.EDICION);
    }

    @FXML
    private void onEliminar() {
        Estudiante sel = table.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar estudiante " + sel.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = a.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            repo.eliminar(sel.getId());
            recargarTabla();
            table.refresh();
            limpiarForm();
        }
    }

    @FXML
    private void onGuardar() {
        try {
            int id = Integer.parseInt(txtId.getText().trim());
            String nombre = txtNombre.getText().trim();
            String email = txtEmail.getText().trim();
            int edad = Integer.parseInt(txtEdad.getText().trim());

            if (nombre.isEmpty() || email.isEmpty()) {
                throw new IllegalArgumentException("Nombre y Email son obligatorios.");
            }
            if (edad < 0 || edad > 120) {
                throw new IllegalArgumentException("Edad inválida (0-120).");
            }

            Estudiante e = new Estudiante(id, nombre, email, edad);
            repo.guardar(e);
            recargarTabla();
            table.refresh();
            table.getSelectionModel().clearSelection();
            table.getSelectionModel().selectLast();  // mostrar el último (recién guardado o actualizado)
            setModo(Modo.VISUALIZAR);
            new Alert(Alert.AlertType.INFORMATION, "Guardado correctamente.").showAndWait();
        } catch (NumberFormatException nfe) {
            new Alert(Alert.AlertType.ERROR, "ID y Edad deben ser números enteros.").showAndWait();
        } catch (IllegalArgumentException iae) {
            new Alert(Alert.AlertType.ERROR, iae.getMessage()).showAndWait();
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Ocurrió un error al guardar: " + ex.getMessage()).showAndWait();
        }
    }

    @FXML
    private void onCancelar() {
        limpiarForm();
        setModo(Modo.VISUALIZAR);
    }

    private void limpiarForm() {
        txtId.setText("");
        txtNombre.setText("");
        txtEmail.setText("");
        txtEdad.setText("");
    }

    private void cargarForm(Estudiante e) {
        txtId.setText(String.valueOf(e.getId()));
        txtNombre.setText(e.getNombre());
        txtEmail.setText(e.getEmail());
        txtEdad.setText(String.valueOf(e.getEdad()));
    }
}
