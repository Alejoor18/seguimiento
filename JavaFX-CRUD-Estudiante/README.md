# JavaFX CRUD Estudiante

Proyecto **JavaFX** (con Maven) que implementa un **CRUD** de *Estudiante* con persistencia en **CSV**.

## Requisitos
- JDK 17 (o superior)
- Maven 3.8+
- (Opcional) Scene Builder para editar `main.fxml`

## Ejecutar
```bash
mvn clean javafx:run
```
> El plugin usa `com.app.estudiante.App` como clase principal.

## Estructura
- `App.java`: arranque de JavaFX, carga `view/main.fxml`.
- `MainController.java`: lógica de la UI (botones y TableView).
- `Estudiante.java`: modelo con *properties* (`id`, `nombre`, `email`, `edad`).
- `EstudianteRepository.java`: persistencia en CSV (`data/students.csv`).
- `main.fxml`: interfaz con ToolBar, TableView y formulario.

## Notas
- Al presionar **Nuevo**, se asigna un `id` incremental automático (`nextId()`).
- **Guardar** actualiza si el ID ya existe, o inserta si es nuevo.
- **Eliminar** pide confirmación antes de borrar.
- Validaciones básicas: nombre/email obligatorios y edad entre 0–120.

## Problemas comunes
- Si `main.fxml` no carga, verifica la ruta: `resources/com/app/estudiante/view/main.fxml`.
- Si falla el run, asegúrate de tener JDK 17+ y conexión para descargar dependencias de Maven.
