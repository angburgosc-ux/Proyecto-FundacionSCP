package com.fase.controller;

import com.fase.dao.PersistenciaException;
import com.fase.dao.SitioDAO;
import com.fase.dao.SitioDAOimpl;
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
 * Arma el objeto con los datos comunes (código, nombre, año, celda, estado y sitio)
 * y los datos propios de la clase elegida.
 */

public class FormularioController {

    private final SitioDAO sitioDao = new SitioDAOimpl();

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

    // Anomalías que ya están en la tabla, para revisar que el código no se repita (C5)
    private ObservableList<Anomalia> anomaliasRegistradas;

    // Si se está editando, aquí queda la anomalía original (si es null, es una anomalía nueva)
    private Anomalia anomaliaEditada;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Safe.TIPO, Euclid.TIPO, Keter.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbAlmacenamiento.setItems(FXCollections.observableArrayList(
                Safe.CASILLERO, Safe.CAJA_SEGURIDAD, Safe.CAMARA_SELLADA));

        cbTipoInstalacion.setItems(FXCollections.observableArrayList(
                SitioContencion.TIPO_SITIO, SitioContencion.TIPO_AREA));

        // C6: toda anomalía nueva se registra en el primer estado
        cbEstado.setItems(FXCollections.observableArrayList(Anomalia.DETECTADA,
                Anomalia.EN_INVESTIGACION, Anomalia.BAJO_CONTENCION, Anomalia.NEUTRALIZADA));
        cbEstado.setValue(Anomalia.DETECTADA);
        cbEstado.setDisable(true);

        actualizarCamposPorTipo();
    }

    /** La vista principal le pasa la lista de sitios registrados antes de mostrar la ventana. */
    public void setSitios(ObservableList<SitioContencion> sitios) {
        this.sitios = sitios;
        cbSitio.setItems(sitios);
    }

    /** La vista principal le pasa las anomalías registradas para revisar que el código no se repita. */
    public void setAnomaliasRegistradas(ObservableList<Anomalia> anomalias) {
        this.anomaliasRegistradas = anomalias;
    }

    /**
     * Modo edición (RF4): llena el formulario con los datos de la anomalía seleccionada.
     * La clase y el código no se pueden cambiar; el estado sí se puede cambiar al editar.
     */
    public void cargarAnomalia(Anomalia anomalia) {
        anomaliaEditada = anomalia;
        cbTipo.setValue(anomalia.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(anomalia.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(anomalia.getNombreColoquial());
        txtAnio.setText(String.valueOf(anomalia.getAnioPrimRetro()));
        txtCelda.setText(String.valueOf(anomalia.getCelContencion()));
        cbEstado.setValue(anomalia.getEstado());
        cbEstado.setDisable(false);

        // se busca en la lista el sitio de la anomalía (mismo número y tipo)
        SitioContencion sitioAnomalia = anomalia.getSitio();
        for (SitioContencion sitio : sitios) {
            if (sitio.getNumero() == sitioAnomalia.getNumero()
                    && sitio.getTipoInstalacion().equals(sitioAnomalia.getTipoInstalacion())) {
                cbSitio.setValue(sitio);
            }
        }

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
        // no se puede repetir un sitio con el mismo tipo y número
        for (SitioContencion sitio : sitios) {
            if (sitio.getNumero() == nuevo.getNumero()
                    && sitio.getTipoInstalacion().equals(nuevo.getTipoInstalacion())) {
                mostrarError("Ya existe " + sitio + ". Elígelo de la lista.");
                return;
            }
        }
        // RF1 y RF8: el sitio nuevo se guarda en la base en el momento (insertar le pone el id que generó la base)
        try {
            sitioDao.insertar(nuevo);
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
            return;
        }
        sitios.add(nuevo);
        cbSitio.setValue(nuevo);
        txtNumeroSitio.clear();
        txtNombreSitio.clear();
        cbTipoInstalacion.setValue(null);
        mostrarExito(nuevo + " agregado y seleccionado.");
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
        SitioContencion sitio = cbSitio.getValue();
        if (sitio == null) {
            throw new IllegalArgumentException("Selecciona el sitio de contención o registra uno nuevo.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        int anio = leerEntero(txtAnio.getText(), "El año de ingreso debe ser un número entero.");
        int celda = leerEntero(txtCelda.getText(), "La celda de contención debe ser un número entero.");
        String estado = cbEstado.getValue();

        Anomalia anomalia;
        if (Safe.TIPO.equals(tipo)) {
            int inspecciones = leerEntero(txtInspecciones.getText(), "Las inspecciones deben ser un número entero.");
            anomalia = new Safe(nombre, anio, celda, codigo, estado, sitio,
                    cbAlmacenamiento.getValue(), inspecciones);
        } else if (Euclid.TIPO.equals(tipo)) {
            int intentos = leerEntero(txtIntentos.getText(), "Los intentos de brecha deben ser un número entero.");
            anomalia = new Euclid(nombre, anio, celda, codigo, estado, sitio,
                    chkContenida.isSelected(), intentos);
        } else {
            int nivel = leerEntero(txtNivel.getText(), "El nivel de amenaza debe ser un número entero.");
            int brechas = leerEntero(txtBrechas.getText(), "Las brechas históricas deben ser un número entero.");
            anomalia = new Keter(nombre, anio, celda, codigo, estado, sitio, nivel, brechas);
        }
        verificarCodigoUnico(anomalia);
        return anomalia;
    }

    // C5: el código no se puede repetir (al editar no se compara con ella misma)
    private void verificarCodigoUnico(Anomalia nueva) {
        for (Anomalia registrada : anomaliasRegistradas) {
            if (registrada != anomaliaEditada && registrada.getCodigo().equals(nueva.getCodigo())) {
                throw new IllegalArgumentException("Ya existe una anomalía con el código " + nueva.getCodigo() + ".");
            }
        }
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
