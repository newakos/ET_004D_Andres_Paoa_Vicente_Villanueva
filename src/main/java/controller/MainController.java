package controller;

import Modelo.OrdenDecoracion;
import dao.ClienteDAO;
import dao.OrdenDecoracionDAO;
import exception.PersistenciaException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import repository.ClienteRepository;
import repository.OrdenDecoracionRepository;

import java.io.IOException;
import java.util.Locale;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenDecoracion> tablaOrdenes;
    @FXML private TableColumn<OrdenDecoracion, String> colCodigo;
    @FXML private TableColumn<OrdenDecoracion, String> colTipo;
    @FXML private TableColumn<OrdenDecoracion, String> colCliente;
    @FXML private TableColumn<OrdenDecoracion, String> colEstado;
    @FXML private TableColumn<OrdenDecoracion, String> colValor;

    @FXML private Label lblTotalSolicitudes;
    @FXML private Label lblSumaValores;

    private final ClienteRepository clienteRepository = new ClienteRepository(new ClienteDAO());
    private final OrdenDecoracionRepository ordenRepository = new OrdenDecoracionRepository(new OrdenDecoracionDAO());

    private final ObservableList<OrdenDecoracion> ordenes = FXCollections.observableArrayList();
    private FilteredList<OrdenDecoracion> ordenesFiltradas;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarBusquedaEnTiempoReal();
        cargarOrdenes();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getCodigo()));
        colTipo.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTipo()));
        colCliente.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReferenciaCliente()));
        colEstado.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(data -> new SimpleStringProperty(formatearPesos(data.getValue().calcularValor())));

        ordenesFiltradas = new FilteredList<>(ordenes, o -> true);
        tablaOrdenes.setItems(ordenesFiltradas);
    }

    private void configurarBusquedaEnTiempoReal() {
        txtBuscar.textProperty().addListener((obs, anterior, texto) -> {
            String filtro = (texto == null) ? "" : texto.trim().toLowerCase();
            ordenesFiltradas.setPredicate(orden -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(filtro);
                boolean coincideCliente = orden.getCliente() != null && (
                        orden.getCliente().getNombre().toLowerCase().contains(filtro)
                                || orden.getCliente().getCodigo().toLowerCase().contains(filtro)
                );
                return coincideCodigo || coincideCliente;
            });
        });
    }

    private void cargarOrdenes() {
        try {
            ordenes.setAll(ordenRepository.listarTodas());
            actualizarIndicadoresI4();
        } catch (PersistenciaException e) {
            mostrarError("Error de conexión o lectura en base de datos:\n" + e.getMessage());
            actualizarIndicadoresI4();
        }
    }

    private void actualizarIndicadoresI4() {
        int total = ordenes.size();
        double suma = ordenRepository.calcularSumaTotal(ordenes);
        lblTotalSolicitudes.setText("Total solicitudes: " + total);
        lblSumaValores.setText("Suma total: " + formatearPesos(suma));
    }

    @FXML
    private void abrirNuevaSolicitud(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registro_solicitud.fxml"));
            Parent root = loader.load();

            RegistroSolicitudController controlador = loader.getController();
            controlador.setRepositorios(ordenRepository, clienteRepository);

            Stage ventana = new Stage();
            ventana.setTitle("ArteMuro - Nueva Solicitud");
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarOrdenes();
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de registro:\n" + e.getMessage());
        }
    }

    @FXML
    private void editarSolicitud(ActionEvent event) {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Debe seleccionar una solicitud de la tabla para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/editar.fxml"));
            Parent root = loader.load();

            EditarSolicitudController controlador = loader.getController();
            controlador.setDatos(seleccionada, ordenRepository, clienteRepository);

            Stage ventana = new Stage();
            ventana.setTitle("ArteMuro - Editar Solicitud " + seleccionada.getCodigo());
            ventana.setScene(new Scene(root));
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarOrdenes();
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario de edición:\n" + e.getMessage());
        }
    }

    @FXML
    private void eliminarSolicitud(ActionEvent event) {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Debe seleccionar una solicitud de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(
                Alert.AlertType.CONFIRMATION,
                "¿Está seguro que desea eliminar la solicitud " + seleccionada.getCodigo() + "?",
                ButtonType.OK, ButtonType.CANCEL
        );
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);

        confirmacion.showAndWait().ifPresent(respuesta -> {
            if (respuesta == ButtonType.OK) {
                try {
                    ordenRepository.eliminar(seleccionada.getIdOrden());
                    cargarOrdenes();
                    mostrarInfo("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
                } catch (PersistenciaException e) {
                    mostrarError("No se pudo eliminar la solicitud:\n" + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void verResumen(ActionEvent event) {
        OrdenDecoracion seleccionada = tablaOrdenes.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAviso("Seleccione una solicitud para ver su resumen.");
            return;
        }
        Alert info = new Alert(Alert.AlertType.INFORMATION, seleccionada.obtenerResumen());
        info.setTitle("Resumen de Solicitud");
        info.setHeaderText("Detalle ArteMuro");
        info.showAndWait();
    }

    @FXML
    private void recargarDatos(ActionEvent event) {
        txtBuscar.clear();
        cargarOrdenes();
    }

    private String formatearPesos(double valor) {
        return String.format(Locale.US, "$%,.0f", valor).replace(',', '.');
    }

    private void mostrarAviso(String mensaje) {
        Alert aviso = new Alert(Alert.AlertType.WARNING, mensaje);
        aviso.setTitle("Aviso");
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert info = new Alert(Alert.AlertType.INFORMATION, mensaje);
        info.setTitle("Información");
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
