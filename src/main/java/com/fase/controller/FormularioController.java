package com.fase.controller;

import com.fase.dao.AnomaliaDAO;
import com.fase.dao.AnomaliaDAOimpl;
import com.fase.model.Anomalia;
import com.fase.model.Euclid;
import com.fase.model.Keter;
import com.fase.model.Safe;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria (formulario para registrar una anomalía).
 * Por ahora solo arma el objeto con los datos comunes (nombre, año y celda) y los de
 * las clases hijas; el código, el sitio y el estado se van a guardar cuando estén en la clase Anomalia.
 */

public class FormularioController {



    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCelda;
    @FXML private ComboBox<String> cbSitio;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<String> cbAlmacenamiento;
    @FXML private TextField txtInspecciones;

    @FXML private CheckBox chkContenida;
    @FXML private TextField txtIntentos;

    @FXML private TextField txtNivel;
    @FXML private TextField txtBrechas;

    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    // Aquí queda la anomalía creada para que la vista principal la pueda leer
    private Anomalia anomaliaCreada;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Safe.TIPO, Euclid.TIPO, Keter.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbAlmacenamiento.setItems(FXCollections.observableArrayList(
                Safe.CASILLERO, Safe.CAJA_SEGURIDAD, Safe.CAMARA_SELLADA));

        // C6: toda anomalía nueva se registra en el primer estado
        cbEstado.setItems(FXCollections.observableArrayList(
                "Detectada", "En investigación", "Bajo contención", "Neutralizada"));
        cbEstado.setValue("Detectada");
        cbEstado.setDisable(true);

        actualizarCamposPorTipo();
    }

    @FXML
    private void onGuardar() {
        try {
            anomaliaCreada = crearAnomaliaDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        cerrarVentana();
    }

    @FXML
    private void onCancelar() {
        anomaliaCreada = null;
        cerrarVentana();
    }

    public Anomalia getAnomaliaCreada() {
        return anomaliaCreada;
    }

    private Anomalia crearAnomaliaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona la clase de la anomalía.");
        }
        String nombre = txtNombre.getText();
        int anio = leerEntero(txtAnio.getText(), "El año de ingreso debe ser un número entero.");
        int celda = leerEntero(txtCelda.getText(), "La celda de contención debe ser un número entero.");

        if (Safe.TIPO.equals(tipo)) {
            int inspecciones = leerEntero(txtInspecciones.getText(), "Las inspecciones deben ser un número entero.");
            return new Safe(nombre, anio, celda, cbAlmacenamiento.getValue(), inspecciones);
        }
        if (Euclid.TIPO.equals(tipo)) {
            int intentos = leerEntero(txtIntentos.getText(), "Los intentos de brecha deben ser un número entero.");
            return new Euclid(nombre, anio, celda, chkContenida.isSelected(), intentos);
        }
        int nivel = leerEntero(txtNivel.getText(), "El nivel de amenaza debe ser un número entero.");
        int brechas = leerEntero(txtBrechas.getText(), "Las brechas históricas deben ser un número entero.");
        return new Keter(nombre, anio, celda, nivel, brechas);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    // RF6: solo quedan habilitados los datos de la clase elegida
    private void actualizarCamposPorTipo() {
        boolean esSafe = Safe.TIPO.equals(cbTipo.getValue());
        boolean esEuclid = Euclid.TIPO.equals(cbTipo.getValue());
        boolean esKeter = Keter.TIPO.equals(cbTipo.getValue());
        cbAlmacenamiento.setDisable(!esSafe);
        txtInspecciones.setDisable(!esSafe);
        chkContenida.setDisable(!esEuclid);
        txtIntentos.setDisable(!esEuclid);
        txtNivel.setDisable(!esKeter);
        txtBrechas.setDisable(!esKeter);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) btnCancelar.getScene().getWindow();
        ventana.close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
