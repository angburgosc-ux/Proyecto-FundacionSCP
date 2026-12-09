package com.fase.controller;

import com.fase.App;
import com.fase.dao.AnomaliaDAO;
import com.fase.dao.AnomaliaDAOimpl;
import com.fase.model.Anomalia;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

/**
 * Controlador de la vista principal (tabla de anomalías).
 * Mientras no tengamos el DAO, las anomalías se guardan solo en una lista en memoria.
 */
public class MainController {
    private final AnomaliaDAO dao = new AnomaliaDAOimpl();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;
    @FXML private TableView<Anomalia> tabla;
    @FXML private TableColumn<Anomalia, String> colCodigo;
    @FXML private TableColumn<Anomalia, String> colTipo;
    @FXML private TableColumn<Anomalia, String> colNombre;
    @FXML private TableColumn<Anomalia, String> colSitio;
    @FXML private TableColumn<Anomalia, String> colEstado;
    @FXML private TableColumn<Anomalia, String> colCosto;
    @FXML private Label lblMensaje;

    private final ObservableList<Anomalia> anomalias = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Código, sitio y estado se conectan cuando estén en la clase Anomalia
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreColoquial()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantencionMensual())));
        tabla.setPlaceholder(new Label("No hay anomalías registradas."));
        tabla.setItems(anomalias);
    }

    @FXML
    private void onNuevo() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Stage ventana = new Stage();
            ventana.setTitle("Registrar anomalía");
            ventana.setScene(new Scene(loader.load()));
            ventana.showAndWait();

            FormularioController formulario = loader.getController();
            Anomalia nueva = formulario.getAnomaliaCreada();
            if (nueva != null) {
                anomalias.add(nueva);
                mostrarExito(nueva.getNombreColoquial() + " (" + nueva.getTipo() + ") registrada correctamente.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        if (tabla.getSelectionModel().getSelectedItem() == null) {
            mostrarError("Selecciona una anomalía de la tabla para editar.");
            return;
        }
        mostrarError("Editar todavía no está listo.");
    }

    @FXML
    private void onEliminar() {
        if (tabla.getSelectionModel().getSelectedItem() == null) {
            mostrarError("Selecciona una anomalía de la tabla para eliminar.");
            return;
        }
        mostrarError("Eliminar todavía no está listo.");
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
