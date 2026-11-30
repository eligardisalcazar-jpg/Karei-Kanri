package com.kareikanri.escritorio;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/** Aplicación stand alone: consulta de lavadoras y creación de reservas. */
public class App extends Application {

    private final ApiClient api = new ApiClient();
    private final TableView<Lavadora> tabla = new TableView<>();
    private final TextField txtBuscar = new TextField();
    private final ComboBox<String> cmbEstado = new ComboBox<>(
            FXCollections.observableArrayList("Todos", "DISPONIBLE", "EN_USO", "MANTENIMIENTO"));
    private final Label lblMensaje = new Label();

    @Override
    public void start(Stage stage) {
        Label titulo = new Label("Karei Kanri - Panel Operacional");
        titulo.setStyle("-fx-font-size:20px;-fx-font-weight:bold;");

        txtBuscar.setPromptText("Buscar por ID o modelo...");
        HBox.setHgrow(txtBuscar, Priority.ALWAYS);
        cmbEstado.getSelectionModel().selectFirst();
        Button btnBuscar = new Button("Consultar");
        Button btnReservar = new Button("Reservar seleccionada");

        btnBuscar.setOnAction(e -> cargar());
        txtBuscar.setOnAction(e -> cargar());
        cmbEstado.setOnAction(e -> cargar());
        btnReservar.setOnAction(e -> reservar());

        tabla.getColumns().addAll(
                columna("ID", "codigo", 90),
                columna("Modelo", "modelo", 200),
                columna("Estado", "estadoEtiqueta", 150));
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        VBox raiz = new VBox(10, titulo, new HBox(8, txtBuscar, cmbEstado, btnBuscar), tabla,
                new HBox(10, btnReservar, lblMensaje));
        raiz.setPadding(new Insets(14));

        stage.setTitle("Karei Kanri");
        stage.setScene(new Scene(raiz, 720, 520));
        stage.show();
        cargar();
    }

    private TableColumn<Lavadora, String> columna(String titulo, String campo, double ancho) {
        TableColumn<Lavadora, String> c = new TableColumn<>(titulo);
        c.setPrefWidth(ancho);
        c.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(switch (campo) {
            case "codigo" -> d.getValue().codigo;
            case "modelo" -> d.getValue().modelo;
            default -> d.getValue().estadoEtiqueta;
        }));
        return c;
    }

    /** Consulta en un hilo aparte para no congelar la ventana. */
    private void cargar() {
        String estado = "Todos".equals(cmbEstado.getValue()) ? null : cmbEstado.getValue();
        String q = txtBuscar.getText().trim();
        new Thread(() -> {
            try {
                var datos = api.listar(estado, q);
                Platform.runLater(() -> tabla.setItems(FXCollections.observableArrayList(datos)));
            } catch (Exception ex) {
                Platform.runLater(() -> lblMensaje.setText("No se pudo conectar con el servidor."));
            }
        }).start();
    }

    private void reservar() {
        Lavadora sel = tabla.getSelectionModel().getSelectedItem();
        if (sel == null) { lblMensaje.setText("Seleccione una lavadora."); return; }

        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Reservar " + sel.codigo);
        dlg.setHeaderText(sel.modelo);
        dlg.setContentText("Nombre del cliente:");
        dlg.showAndWait().filter(n -> !n.isBlank()).ifPresent(nombre -> new Thread(() -> {
            try {
                String error = api.reservar(sel.id, nombre.trim());
                Platform.runLater(() -> {
                    lblMensaje.setText(error == null ? "Reserva creada." : "Error: " + error);
                    cargar();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> lblMensaje.setText("Error de red."));
            }
        }).start());
    }

    public static void main(String[] args) { launch(args); }
}
