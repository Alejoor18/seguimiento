package com.app.estudiante.model;

import javafx.beans.property.*;

public class Estudiante {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty nombre = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final IntegerProperty edad = new SimpleIntegerProperty();

    public Estudiante() {}

    public Estudiante(int id, String nombre, String email, int edad) {
        this.id.set(id);
        this.nombre.set(nombre);
        this.email.set(email);
        this.edad.set(edad);
    }

    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    public String getNombre() { return nombre.get(); }
    public void setNombre(String value) { nombre.set(value); }
    public StringProperty nombreProperty() { return nombre; }

    public String getEmail() { return email.get(); }
    public void setEmail(String value) { email.set(value); }
    public StringProperty emailProperty() { return email; }

    public int getEdad() { return edad.get(); }
    public void setEdad(int value) { edad.set(value); }
    public IntegerProperty edadProperty() { return edad; }
}
