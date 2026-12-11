package com.fase.controller;

import com.fase.App;
import com.fase.dao.AnomaliaDAO;
import com.fase.dao.AnomaliaDAOimpl;
import com.fase.model.AlertaBrecha;
import com.fase.model.Anomalia;
import com.fase.model.SitioContencion;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;
import java.util.Optional;

/**
 * Controlador de la vista principal (tabla de anomalías).
 * Mientras no tengamos el DAO, las anomalías y los sitios se guardan solo en listas en memoria.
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
    @FXML private TableColumn<Anomalia, String> colAlerta;
    @FXML private Label lblMensaje;

    private final ObservableList<Anomalia> anomalias = FXCollections.observableArrayList();
    private final ObservableList<SitioContencion> sitios = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreColoquial()));
        colSitio.setCellValueFactory(c -> new SimpleStringProperty(describirSitio(c.getValue())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantencionMensual())));
        colAlerta.setCellValueFactory(c -> new SimpleStringProperty(textoAlerta(c.getValue())));
        tabla.setPlaceholder(new Label("No hay anomalías registradas."));
        tabla.setItems(anomalias);

        // RF3: cada vez que cambia el texto del buscador se filtra la tabla
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarTabla());

        // Sitios de prueba hasta que el DAO los traiga desde MySQL
        sitios.add(new SitioContencion(19, "Zona Norte", SitioContencion.TIPO_SITIO));
        sitios.add(new SitioContencion(14, "Subterráneo", SitioContencion.TIPO_AREA));
    }

    @FXML
    private void onNuevo() {
        Anomalia nueva = abrirFormulario(null);
        if (nueva != null) {
            anomalias.add(nueva);
            filtrarTabla();
            mostrarExito(describir(nueva) + " registrada correctamente.");
        }
    }

    @FXML
    private void onEditar() {
        Anomalia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una anomalía de la tabla para editar.");
            return;
        }
        Anomalia editada = abrirFormulario(seleccionada);
        if (editada != null) {
            editada.setId(seleccionada.getId());
            int posicion = anomalias.indexOf(seleccionada);
            anomalias.set(posicion, editada);
            filtrarTabla();
            mostrarExito(describir(editada) + " actualizada correctamente.");
        }
    }

    @FXML
    private void onEliminar() {
        Anomalia seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una anomalía de la tabla para eliminar.");
            return;
        }
        // RF5: se pide confirmación antes de eliminar
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar anomalía");
        confirmacion.setHeaderText("¿Eliminar " + describir(seleccionada) + "?");
        confirmacion.setContentText("Esta acción no se puede deshacer.");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            anomalias.remove(seleccionada);
            filtrarTabla();
            mostrarExito(describir(seleccionada) + " eliminada correctamente.");
        }
    }

    /**
     * Abre el formulario en otra ventana y espera a que se cierre.
     * Si se pasa una anomalía, el formulario se abre en modo edición con sus datos.
     * @return la anomalía creada, o null si se canceló.
     */
    private Anomalia abrirFormulario(Anomalia aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Stage ventana = new Stage();
            ventana.setScene(new Scene(loader.load()));

            FormularioController formulario = loader.getController();
            formulario.setSitios(sitios);
            formulario.setAnomaliasRegistradas(anomalias);
            if (aEditar == null) {
                ventana.setTitle("Registrar anomalía");
            } else {
                ventana.setTitle("Editar anomalía");
                formulario.cargarAnomalia(aEditar);
            }
            ventana.showAndWait();
            return formulario.getAnomaliaCreada();
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
            return null;
        }
    }

    // RF3: muestra solo las anomalías cuyo código, sitio o nombre contiene el texto buscado
    private void filtrarTabla() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        if (texto.isEmpty()) {
            tabla.setItems(anomalias);
            return;
        }
        ObservableList<Anomalia> resultado = FXCollections.observableArrayList();
        for (Anomalia anomalia : anomalias) {
            boolean coincideCodigo = anomalia.getCodigo().toLowerCase().contains(texto);
            boolean coincideSitio = describirSitio(anomalia).toLowerCase().contains(texto);
            boolean coincideNombre = anomalia.getNombreColoquial().toLowerCase().contains(texto);
            if (coincideCodigo || coincideSitio || coincideNombre) {
                resultado.add(anomalia);
            }
        }
        tabla.setItems(resultado);
    }

    // C3: solo Euclid y Keter implementan AlertaBrecha; Safe no tiene alerta
    private String textoAlerta(Anomalia anomalia) {
        if (anomalia instanceof AlertaBrecha alerta) {
            return alerta.requiereAlertaBrecha() ? "Sí" : "No";
        }
        return "—";
    }

    // C4: muestra el sitio de la anomalía; si está en la lista de sitios, también con su nombre
    private String describirSitio(Anomalia anomalia) {
        for (SitioContencion sitio : sitios) {
            if (sitio.getNumero() == anomalia.getNumSitio()
                    && sitio.getTipoInstalacion().equals(anomalia.getTipoSitio())) {
                return sitio.toString();
            }
        }
        return anomalia.getTipoSitio() + "-" + anomalia.getNumSitio();
    }

    private String describir(Anomalia anomalia) {
        return anomalia.getCodigo() + " " + anomalia.getNombreColoquial() + " (" + anomalia.getTipo() + ")";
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
