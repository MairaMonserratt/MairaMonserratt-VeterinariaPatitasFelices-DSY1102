package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.App;
import cl.duoc.veterinaria.exception.NegocioException;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.AtencionPerro;
import cl.duoc.veterinaria.model.AtencionVeterinaria;
import cl.duoc.veterinaria.repository.VeterinariaRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private Label lblTotalAtenciones;
    @FXML private Label lblRecaudacionTotal;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;

    @FXML private TableView<AtencionVeterinaria> tablaAtenciones;
    @FXML private TableColumn<AtencionVeterinaria, String> colCodigo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTipo;
    @FXML private TableColumn<AtencionVeterinaria, String> colMotivo;
    @FXML private TableColumn<AtencionVeterinaria, String> colTutor;
    @FXML private TableColumn<AtencionVeterinaria, String> colRut;
    @FXML private TableColumn<AtencionVeterinaria, String> colPeso;
    @FXML private TableColumn<AtencionVeterinaria, String> colEstado;
    @FXML private TableColumn<AtencionVeterinaria, String> colCosto;

    private final VeterinariaRepository repository = App.getRepository();
    private final ObservableList<AtencionVeterinaria> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<AtencionVeterinaria> listaFiltrada;
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltros();
        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAtencion()));
        colMotivo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMotivo()));
        colTutor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTutor().getNombreCompleto()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTutor().getRut()));
        colPeso.setCellValueFactory(c -> new SimpleStringProperty(String.format("%.1f kg", c.getValue().getPesoKg())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().name()));
        colCosto.setCellValueFactory(c -> new SimpleStringProperty(formatoMoneda.format(c.getValue().calcularCostoTotal())));
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("TODOS", "PERRO", "GATO"));
        cmbFiltroTipo.setValue("TODOS");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaAtenciones.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, viejo, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(atencion -> {
            boolean coincideTipo = "TODOS".equals(tipoSeleccionado)
                    || atencion.getTipoAtencion().equalsIgnoreCase(tipoSeleccionado);

            boolean coincideTexto = texto.isEmpty()
                    || atencion.getCodigo().toLowerCase().contains(texto)
                    || atencion.getMotivo().toLowerCase().contains(texto)
                    || atencion.getTutor().getNombreCompleto().toLowerCase().contains(texto)
                    || atencion.getTutor().getRut().toLowerCase().contains(texto);

            return coincideTipo && coincideTexto;
        });
    }

    private void cargarDatos() {
        try {
            listaMaestra.setAll(repository.listarTodasLasAtenciones());
            lblTotalAtenciones.setText(String.valueOf(repository.obtenerTotalAtenciones()));
            lblRecaudacionTotal.setText(formatoMoneda.format(repository.obtenerRecaudacionTotal()));
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void handleNuevaAtencion() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarAtencion() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una atención de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void handleEliminarAtencion() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una atención de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Eliminar atención " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción eliminará el registro permanentemente de MySQL.");

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                repository.eliminarAtencion(seleccionada.getCodigo());
                cargarDatos();
            } catch (NegocioException | PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleVerDetalle() {
        AtencionVeterinaria seleccionada = tablaAtenciones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Seleccione una atención para ver el detalle.");
            return;
        }

        String detalleExtra = (seleccionada instanceof AtencionPerro perro)
                ? "Tamaño: " + perro.getTamano() + " | Antirrábica: " + (perro.isRequiereAntirrabica() ? "Sí" : "No")
                : "Detalle clínico felino registrado";

        String mensaje = String.format(
                "Código: %s\nEspecie: %s\nMotivo: %s\nPeso: %.1f kg\nEstado: %s\n%s\n\nTutor: %s (%s)\nTeléfono: %s\n\nTotal a Pagar: %s",
                seleccionada.getCodigo(),
                seleccionada.getTipoAtencion(),
                seleccionada.getMotivo(),
                seleccionada.getPesoKg(),
                seleccionada.getEstado(),
                detalleExtra,
                seleccionada.getTutor().getNombreCompleto(),
                seleccionada.getTutor().getRut(),
                seleccionada.getTutor().getTelefono(),
                formatoMoneda.format(seleccionada.calcularCostoTotal())
        );

        mostrarAlerta(Alert.AlertType.INFORMATION, "Detalle de Atención", mensaje);
    }

    private void abrirFormulario(AtencionVeterinaria atencionEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/veterinaria/view/FormularioAtencionView.fxml"));
            Parent root = loader.load();

            FormularioAtencionController controller = loader.getController();
            controller.setAtencionEditar(atencionEditar);

            Stage modal = new Stage();
            modal.setTitle(atencionEditar == null ? "Registrar Nueva Atención" : "Editar Atención " + atencionEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/duoc/veterinaria/view/estilos.css").toExternalForm());
            modal.setScene(scene);
            modal.setResizable(false);
            modal.showAndWait();

            if (controller.isGuardadoExitoso()) {
                cargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Interfaz", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}