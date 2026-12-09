package controller;

import Modelo.Cliente;
import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import Modelo.Pintura;
import Modelo.Vinilo;
import dao.ClienteDAO;
import dao.OrdenDecoracionDAO;
import exception.ValidacionException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;

public class MainController {

    @FXML private TableView<OrdenDecoracion> tablaOrdenes;
    @FXML private TextField txtBuscar;

    @FXML private ComboBox<Cliente> cmbPerfilExistente;

    @FXML private RadioButton rbPintura;
    @FXML private RadioButton rbVinilo;
    @FXML private TextField txtCantidadSectores; // Opcional en FXML; si no existe, usa 1 por defecto
    @FXML private TextField txtM2;
    @FXML private ComboBox<String> cmbSuperficie;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbAcabado;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtValor;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final OrdenDecoracionDAO ordenDAO = new OrdenDecoracionDAO();

    private final ObservableList<OrdenDecoracion> ordenes = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<OrdenDecoracion> ordenesFiltradas;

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

        configurarComboClientes();

        ordenesFiltradas = new FilteredList<>(ordenes, o -> true);
        tablaOrdenes.setItems(ordenesFiltradas);

        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            ordenesFiltradas.setPredicate(o -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = o.getCodigo().toLowerCase().contains(filtro);
                boolean coincideCliente = o.getCliente() != null && (
                        o.getCliente().getNombre().toLowerCase().contains(filtro)
                                || o.getCliente().getCodigo().toLowerCase().contains(filtro)
                );
                return coincideCodigo || coincideCliente;
            });
        });

        cargarClientes();
        cargarOrdenes();
    }

    private void configurarComboClientes() {
        cmbPerfilExistente.setItems(clientes);
        cmbPerfilExistente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente cliente) {
                return (cliente == null) ? "" : cliente.getCodigo() + " - " + cliente.getNombre();
            }

            @Override
            public Cliente fromString(String texto) {
                return null;
            }
        });
    }

    private void cargarClientes() {
        try {
            clientes.setAll(clienteDAO.listarTodos());
        } catch (SQLException | ValidacionException e) {
            mostrarError("No se pudieron cargar los clientes desde la base de datos:\n" + e.getMessage());
        }
    }

    private void cargarOrdenes() {
        try {
            ordenes.setAll(ordenDAO.listarTodas());
        } catch (SQLException | ValidacionException e) {
            mostrarError("No se pudieron cargar las solicitudes desde la base de datos:\n" + e.getMessage());
        }
    }

    @FXML
    private void abrirNuevoPerfil(ActionEvent event) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registro_cliente.fxml"));
        Parent root = loader.load();

        ControllerSecundario controlador = loader.getController();
        controlador.setClienteDAO(clienteDAO);

        Stage ventana = new Stage();
        ventana.setTitle("Perfil");
        ventana.setScene(new Scene(root));
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();

        Cliente nuevo = controlador.getClienteCreado();
        if (nuevo != null) {
            cargarClientes();
            clientes.stream()
                    .filter(c -> c.getIdCliente() == nuevo.getIdCliente())
                    .findFirst()
                    .ifPresent(c -> cmbPerfilExistente.getSelectionModel().select(c));
        }
    }

    @FXML
    private void calcular(ActionEvent event) {
        try {
            OrdenDecoracion ordenTemporal = construirOrden("MUR-0000");
            txtValor.setText(String.format("%.2f", ordenTemporal.calcularValor()));
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        }
    }

    @FXML
    private void guardarSolicitud(ActionEvent event) {
        try {
            String codigo = ordenDAO.generarSiguienteCodigo();
            OrdenDecoracion nuevaOrden = construirOrden(codigo);

            ordenDAO.guardar(nuevaOrden);
            txtValor.setText(String.format("%.2f", nuevaOrden.calcularValor()));

            cargarOrdenes();
            limpiar(null);
            mostrarInfo("Solicitud " + nuevaOrden.getCodigo() + " guardada correctamente.");
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error al guardar la solicitud en la base de datos:\n" + e.getMessage());
        }
    }

    private OrdenDecoracion construirOrden(String codigo) throws ValidacionException {
        Cliente cliente = cmbPerfilExistente.getValue();
        if (cliente == null) {
            throw new ValidacionException("Debe seleccionar un cliente existente o crear uno nuevo.");
        }

        String descripcion = txtDescripcion.getText();
        int cantidadSectores = obtenerCantidadSectores();

        if (rbPintura.isSelected()) {
            double metrosCuadrados;
            try {
                metrosCuadrados = Double.parseDouble(txtM2.getText().trim());
            } catch (NumberFormatException e) {
                throw new ValidacionException("Los metros cuadrados deben ser un número válido.");
            }

            String superficie = cmbSuperficie.getValue();
            if (superficie == null) {
                throw new ValidacionException("Debe seleccionar el tipo de superficie.");
            }

            Pintura pintura = new Pintura(
                    codigo, descripcion, cantidadSectores, EstadoOrden.PENDIENTE,
                    cliente, metrosCuadrados, superficie
            );
            pintura.setMetrosCuadrados(metrosCuadrados);
            pintura.setSuperficie(superficie);
            return pintura;
        }

        if (rbVinilo.isSelected()) {
            String material = cmbMaterial.getValue();
            String acabado = cmbAcabado.getValue();

            if (material == null) {
                throw new ValidacionException("Debe seleccionar el material del vinilo.");
            }
            if (acabado == null) {
                throw new ValidacionException("Debe seleccionar el acabado del vinilo.");
            }

            return new Vinilo(
                    codigo, descripcion, cantidadSectores, EstadoOrden.PENDIENTE,
                    cliente, material, acabado
            );
        }

        throw new ValidacionException("Debe seleccionar el tipo de orden (Pintura o Vinilo).");
    }

    private int obtenerCantidadSectores() throws ValidacionException {
        if (txtCantidadSectores == null || txtCantidadSectores.getText() == null
                || txtCantidadSectores.getText().trim().isEmpty()) {
            return 1;
        }
        try {
            return Integer.parseInt(txtCantidadSectores.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("La cantidad de sectores debe ser un número entero.");
        }
    }

    @FXML
    private void limpiar(ActionEvent event) {
        rbPintura.setSelected(false);
        rbVinilo.setSelected(false);
        if (txtCantidadSectores != null) {
            txtCantidadSectores.clear();
        }
        txtM2.clear();
        txtDescripcion.clear();
        txtValor.clear();
        cmbPerfilExistente.getSelectionModel().clearSelection();
        cmbSuperficie.getSelectionModel().clearSelection();
        cmbMaterial.getSelectionModel().clearSelection();
        cmbAcabado.getSelectionModel().clearSelection();
    }

    @FXML
    private void editarSolicitud(ActionEvent event) throws IOException {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Selecciona una solicitud para editar.");
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/editar.fxml"));
        Parent root = loader.load();

        EditarSolicitudController controlador = loader.getController();
        controlador.setDatos(seleccionada, ordenDAO);

        Stage ventana = new Stage();
        ventana.setTitle("Editar solicitud");
        ventana.setScene(new Scene(root));
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.showAndWait();

        if (controlador.isGuardado()) {
            cargarOrdenes();
        }
    }

    @FXML
    private void eliminarSolicitud(ActionEvent event) {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Selecciona una solicitud para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Seguro que desea eliminar la solicitud " + seleccionada.getCodigo() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText(null);

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    ordenDAO.eliminar(seleccionada.getIdOrden());
                    cargarOrdenes();
                } catch (SQLException e) {
                    mostrarError("No se pudo eliminar la solicitud de la base de datos:\n" + e.getMessage());
                }
            }
        });
    }

    private void mostrarAviso(String mensaje) {
        Alert aviso = new Alert(Alert.AlertType.WARNING, mensaje);
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert info = new Alert(Alert.AlertType.INFORMATION, mensaje);
        info.setHeaderText(null);
        info.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR, mensaje);
        error.setHeaderText(null);
        error.showAndWait();
    }
}