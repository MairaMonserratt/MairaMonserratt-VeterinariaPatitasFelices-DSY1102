package cl.duoc.veterinaria.controller;

import cl.duoc.veterinaria.App;
import cl.duoc.veterinaria.exception.NegocioException;
import cl.duoc.veterinaria.exception.PersistenciaException;
import cl.duoc.veterinaria.model.*;
import cl.duoc.veterinaria.repository.VeterinariaRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormularioAtencionController {

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipoAtencion;
    @FXML private TextField txtMotivo;
    @FXML private TextField txtPeso;
    @FXML private ComboBox<EstadoAtencion> cmbEstado;

    @FXML private TextField txtRutTutor;
    @FXML private TextField txtNombreTutor;
    @FXML private TextField txtTelefonoTutor;

    @FXML private VBox boxPerro;
    @FXML private ComboBox<TamanoPerro> cmbTamanoPerro;
    @FXML private CheckBox chkAntirrabica;

    @FXML private VBox boxGato;
    @FXML private ComboBox<TipoPelaje> cmbTipoPelaje;
    @FXML private CheckBox chkIndoor;

    private final VeterinariaRepository repository = App.getRepository();
    private AtencionVeterinaria atencionEditar;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipoAtencion.setItems(FXCollections.observableArrayList("PERRO", "GATO"));
        cmbTipoAtencion.setValue("PERRO");
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoAtencion.values()));
        cmbEstado.getSelectionModel().selectFirst();

        cmbTamanoPerro.setItems(FXCollections.observableArrayList(TamanoPerro.values()));
        cmbTamanoPerro.setValue(TamanoPerro.MEDIANO);

        cmbTipoPelaje.setItems(FXCollections.observableArrayList(TipoPelaje.values()));
        cmbTipoPelaje.setValue(TipoPelaje.CORTO);

        actualizarPanelEspecie("PERRO");
        cmbTipoAtencion.valueProperty().addListener((obs, viejo, nuevo) -> actualizarPanelEspecie(nuevo));
    }

    private void actualizarPanelEspecie(String tipo) {
        boolean esPerro = "PERRO".equalsIgnoreCase(tipo);
        boxPerro.setVisible(esPerro);
        boxPerro.setManaged(esPerro);
        boxGato.setVisible(!esPerro);
        boxGato.setManaged(!esPerro);
    }

    public void setAtencionEditar(AtencionVeterinaria atencion) {
        this.atencionEditar = atencion;
        if (atencion != null) {
            lblTituloFormulario.setText("Editar Atención: " + atencion.getCodigo());
            txtCodigo.setText(atencion.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipoAtencion.setValue(atencion.getTipoAtencion());
            cmbTipoAtencion.setDisable(true);
            txtMotivo.setText(atencion.getMotivo());
            txtPeso.setText(String.valueOf(atencion.getPesoKg()));
            cmbEstado.setValue(atencion.getEstado());

            txtRutTutor.setText(atencion.getTutor().getRut());
            txtNombreTutor.setText(atencion.getTutor().getNombreCompleto());
            txtTelefonoTutor.setText(atencion.getTutor().getTelefono());

            if (atencion instanceof AtencionPerro perro) {
                cmbTamanoPerro.setValue(perro.getTamano());
                chkAntirrabica.setSelected(perro.isRequiereAntirrabica());
            } else if (atencion instanceof AtencionGato gato) {
                cmbTipoPelaje.setValue(gato.getTipoPelaje());
                chkIndoor.setSelected(gato.isEsIndoor());
            }
        }
    }

    @FXML
    private void handleBuscarTutor() {
        String rut = txtRutTutor.getText();
        if (rut == null || rut.isBlank()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Dato requerido", "Ingrese un RUT para buscar.");
            return;
        }
        try {
            repository.buscarTutorPorRut(rut).ifPresentOrElse(
                    tutor -> {
                        txtNombreTutor.setText(tutor.getNombreCompleto());
                        txtTelefonoTutor.setText(tutor.getTelefono());
                    },
                    () -> mostrarAlerta(Alert.AlertType.INFORMATION, "Tutor nuevo", "No existe un tutor registrado con ese RUT. Complete sus datos.")
            );
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Consulta", e.getMessage());
        }
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = txtCodigo.getText();
            String motivo = txtMotivo.getText();
            double peso = Double.parseDouble(txtPeso.getText().trim().replace(",", "."));
            EstadoAtencion estado = cmbEstado.getValue();

            Tutor tutor = new Tutor(
                    txtRutTutor.getText(),
                    txtNombreTutor.getText(),
                    txtTelefonoTutor.getText()
            );

            AtencionVeterinaria atencion;
            if ("PERRO".equalsIgnoreCase(cmbTipoAtencion.getValue())) {
                atencion = new AtencionPerro(
                        codigo, motivo, peso, estado, tutor,
                        cmbTamanoPerro.getValue(),
                        chkAntirrabica.isSelected()
                );
            } else {
                atencion = new AtencionGato(
                        codigo, motivo, peso, estado, tutor,
                        cmbTipoPelaje.getValue(),
                        chkIndoor.isSelected()
                );
            }

            if (atencionEditar == null) {
                repository.registrarAtencion(atencion);
            } else {
                repository.actualizarAtencion(atencion);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Formato inválido", "El peso debe ser un número válido (ej: 12.5).");
        } catch (NegocioException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Validación de Negocio", e.getMessage());
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}