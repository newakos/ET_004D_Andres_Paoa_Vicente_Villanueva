package controller;

import Modelo.Cliente;
import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import Modelo.Pintura;
import Modelo.Vinilo;
import exception.PersistenciaException;
import exception.ValidacionException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import repository.ClienteRepository;
import repository.OrdenDecoracionRepository;

import java.io.IOException;
import java.util.Locale;

public class RegistroSolicitudController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtCantidadSectores;
    @FXML private RadioButton rbPintura;
    @FXML private RadioButton rbVinilo;
    @FXML private TextField txtM2;
    @FXML private ComboBox<String> cmbSuperficie;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbAcabado;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtValor;

    private OrdenDecoracionRepository ordenRepository;
    private ClienteRepository clienteRepository;
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private boolean guardado = false;

    @FXML
    public void initialize() {
        ToggleGroup grupoTipo = new ToggleGroup();
        rbPintura.setToggleGroup(grupoTipo);
        rbVinilo.setToggleGroup(grupoTipo);

        txtM2.disableProperty().bind(rbPintura.selectedProperty().not());
        cmbSuperficie.disableProperty().bind(rbPintura.selectedProperty().not());

        cmbMaterial.disableProperty().bind(rbVinilo.selectedProperty().not());
        cmbAcabado.disableProperty().bind(rbVinilo.selectedProperty().not());

        cmbSuperficie.getItems().addAll("Lisa", "Rugosa");
        cmbMaterial.getItems().addAll("Papel", "PVC");
        cmbAcabado.getItems().addAll("Mate", "Brillante");

        cmbCliente.setItems(clientes);
        cmbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return (cliente == null) ? "" : cliente.toString();
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });
    }

    public void setRepositorios(OrdenDecoracionRepository ordenRepository, ClienteRepository clienteRepository) {
        this.ordenRepository = ordenRepository;
        this.clienteRepository = clienteRepository;
        cargarClientes();
        sugerirCodigo();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private void cargarClientes() {
        try {
            clientes.setAll(clienteRepository.listarTodos());
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los clientes:\n" + e.getMessage());
        }
    }

    private void sugerirCodigo() {
        try {
            txtCodigo.setText(ordenRepository.generarSiguienteCodigo());
        } catch (PersistenciaException e) {
            txtCodigo.setText("MUR-0001");
        }
    }

    @FXML
    private void abrirNuevoCliente(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registro_cliente.fxml"));
            Parent root = loader.load();

            ControllerSecundario controlador = loader.getController();
            controlador.setClienteRepository(clienteRepository);

            Stage ventana = new Stage();
            ventana.setTitle("ArteMuro - Nuevo Cliente");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            Cliente nuevo = controlador.getClienteCreado();
            if (nuevo != null) {
                cargarClientes();
                cmbCliente.getSelectionModel().select(nuevo);
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir la ventana de registro de cliente:\n" + e.getMessage());
        }
    }

    @FXML
    private void calcular(ActionEvent event) {
        try {
            OrdenDecoracion ordenTemporal = construirOrden();
            txtValor.setText(formatearPesos(ordenTemporal.calcularValor()));
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        }
    }

    @FXML
    private void guardarSolicitud(ActionEvent event) {
        try {
            OrdenDecoracion nuevaOrden = construirOrden();
            ordenRepository.guardar(nuevaOrden);

            txtValor.setText(formatearPesos(nuevaOrden.calcularValor()));
            guardado = true;
            mostrarInfo("Solicitud " + nuevaOrden.getCodigo() + " guardada correctamente.");
            cerrar(event);
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar la solicitud:\n" + e.getMessage());
        }
    }

    private OrdenDecoracion construirOrden() throws ValidacionException {
        String codigo = txtCodigo.getText();
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new ValidacionException("Debe seleccionar un cliente existente o registrar uno nuevo.");
        }

        int sectores;
        try {
            sectores = Integer.parseInt(txtCantidadSectores.getText().trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("La cantidad de sectores debe ser un número entero entre 1 y 100.");
        }

        String descripcion = txtDescripcion.getText();

        if (rbPintura.isSelected()) {
            double metros;
            try {
                metros = Double.parseDouble(txtM2.getText().trim());
            } catch (NumberFormatException | NullPointerException e) {
                throw new ValidacionException("Los metros cuadrados deben ser un número válido entre 1 y 500.");
            }
            String superficie = cmbSuperficie.getValue();
            return new Pintura(codigo, descripcion, sectores, EstadoOrden.PENDIENTE, cliente, metros, superficie);
        }

        if (rbVinilo.isSelected()) {
            String material = cmbMaterial.getValue();
            String acabado = cmbAcabado.getValue();
            return new Vinilo(codigo, descripcion, sectores, EstadoOrden.PENDIENTE, cliente, material, acabado);
        }

        throw new ValidacionException("Debe seleccionar el tipo de solicitud (Pintura o Vinilo).");
    }

    @FXML
    private void limpiar(ActionEvent event) {
        sugerirCodigo();
        cmbCliente.getSelectionModel().clearSelection();
        txtCantidadSectores.clear();
        rbPintura.setSelected(false);
        rbVinilo.setSelected(false);
        txtM2.clear();
        cmbSuperficie.getSelectionModel().clearSelection();
        cmbMaterial.getSelectionModel().clearSelection();
        cmbAcabado.getSelectionModel().clearSelection();
        txtDescripcion.clear();
        txtValor.clear();
    }

    @FXML
    private void cancelar(ActionEvent event) {
        cerrar(event);
    }

    private void cerrar(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    private String formatearPesos(double valor) {
        return String.format(Locale.US, "$%,.0f", valor).replace(',', '.');
    }

    private void mostrarAviso(String mensaje) {
        Alert aviso = new Alert(Alert.AlertType.WARNING, mensaje);
        aviso.setTitle("Validación");
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert info = new Alert(Alert.AlertType.INFORMATION, mensaje);
        info.setTitle("Éxito");
        info.setHeaderText(null);
        info.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR, mensaje);
        error.setTitle("Error");
        error.setHeaderText(null);
        error.showAndWait();
    }
}
