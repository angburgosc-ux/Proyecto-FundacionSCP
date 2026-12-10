package com.fase.controller;

import com.fase.dao.AnomaliaDAO;
import com.fase.dao.AnomaliaDAOimpl;
import com.fase.model.Anomalia;
import com.fase.model.Euclid;
import com.fase.model.Keter;
import com.fase.model.Safe;
import com.fase.model.SitioContencion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la vista secundaria (formulario para registrar o editar una anomalía).
 * Por ahora arma el objeto con los datos comunes (nombre, año y celda) y los de las clases
 * hijas; el código, el sitio y el estado se van a guardar cuando estén en la clase Anomalia.
 */

public class FormularioController {



    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtAnio;
    @FXML private TextField txtCelda;
    @FXML private ComboBox<SitioContencion> cbSitio;
    @FXML private ComboBox<String> cbEstado;

    @FXML private TextField txtNumeroSitio;
    @FXML private TextField txtNombreSitio;
    @FXML private ComboBox<String> cbTipoInstalacion;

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

    // Lista de sitios que viene desde la vista principal
    private ObservableList<SitioContencion> sitios;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Safe.TIPO, Euclid.TIPO, Keter.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbAlmacenamiento.setItems(FXCollections.observableArrayList(
                Safe.CASILLERO, Safe.CAJA_SEGURIDAD, Safe.CAMARA_SELLADA));

        cbTipoInstalacion.setItems(FXCollections.observableArrayList(
                SitioContencion.TIPO_SITIO, SitioContencion.TIPO_AREA));

        // C6: toda anomalía nueva se registra en el primer estado
        cbEstado.setItems(FXCollections.observableArrayList(
                "Detectada", "En investigación", "Bajo contención", "Neutralizada"));
        cbEstado.setValue("Detectada");
        cbEstado.setDisable(true);

        actualizarCamposPorTipo();
    }

    /** La vista principal le pasa la lista de sitios registrados antes de mostrar la ventana. */
    public void setSitios(ObservableList<SitioContencion> sitios) {
        this.sitios = sitios;
        cbSitio.setItems(sitios);
    }

    /**
     * Modo edición (RF4): llena el formulario con los datos de la anomalía seleccionada.
     * La clase y el código no se pueden cambiar.
     */
    public void cargarAnomalia(Anomalia anomalia) {
        cbTipo.setValue(anomalia.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setDisable(true);
        txtNombre.setText(anomalia.getNombreColoquial());
        txtAnio.setText(String.valueOf(anomalia.getAnioPrimRetro()));
        txtCelda.setText(String.valueOf(anomalia.getCelContencion()));

        if (anomalia instanceof Safe safe) {
            cbAlmacenamiento.setValue(safe.getTipoAlmacenamiento());
            txtInspecciones.setText(String.valueOf(safe.getInspeccionesPorMes()));
        } else if (anomalia instanceof Euclid euclid) {
            chkContenida.setSelected(euclid.isContenidaActualmente());
            txtIntentos.setText(String.valueOf(euclid.getIntentosBrecha()));
        } else if (anomalia instanceof Keter keter) {
            txtNivel.setText(String.valueOf(keter.getNivelAmenaza()));
            txtBrechas.setText(String.valueOf(keter.getBrechasHistoricas()));
        }
    }

    @FXML
    private void onAgregarSitio() {
        SitioContencion nuevo;
        try {
            int numero = leerEntero(txtNumeroSitio.getText(), "El número del sitio debe ser un número entero.");
            nuevo = new SitioContencion(numero, txtNombreSitio.getText(), cbTipoInstalacion.getValue());
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }
        sitios.add(nuevo);
        cbSitio.setValue(nuevo);
        txtNumeroSitio.clear();
        txtNombreSitio.clear();
        cbTipoInstalacion.setValue(null);
        mostrarExito("Sitio " + nuevo + " agregado y seleccionado.");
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

    private void mostrarExito(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #eef5ec;"
                + " -fx-border-color: #a9cfa1; -fx-text-fill: #1e4620;");
        lblMensaje.setText(mensaje);
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
