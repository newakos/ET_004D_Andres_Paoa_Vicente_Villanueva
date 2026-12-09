package controller;

import Modelo.Cliente;
import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import Modelo.Pintura;
import Modelo.Vinilo;
import exception.PersistenciaException;
import exception.ValidacionException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import repository.ClienteRepository;
import repository.OrdenDecoracionRepository;

import java.util.Locale;

public class EditarSolicitudController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtTipo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtCantidadSectores;
    @FXML private ComboBox<EstadoOrden> cmbEstado;
    @FXML private TextField txtM2;
    @FXML private ComboBox<String> cmbSuperficie;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbAcabado;
    @FXML private TextArea txtDescripcion;
    @FXML private TextField txtValor;

    private OrdenDecoracion orden;
    private OrdenDecoracionRepository ordenRepository;
    private ClienteRepository clienteRepository;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoOrden.values()));
        cmbSuperficie.getItems().addAll("Lisa", "Rugosa");
        cmbMaterial.getItems().addAll("Papel", "PVC");
        cmbAcabado.getItems().addAll("Mate", "Brillante");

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

    public void setDatos(OrdenDecoracion orden, OrdenDecoracionRepository ordenRepository,
                         ClienteRepository clienteRepository) {
        this.orden = orden;
        this.ordenRepository = ordenRepository;
        this.clienteRepository = clienteRepository;

        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteRepository.listarTodos()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudieron cargar los clientes:\n" + e.getMessage());
        }

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setEditable(false);
        txtCodigo.setDisable(true);

        txtTipo.setText(orden.getTipo());
        txtTipo.setEditable(false);
        txtTipo.setDisable(true);

        cmbCliente.getSelectionModel().select(orden.getCliente());
        txtCantidadSectores.setText(String.valueOf(orden.getCantidadSectores()));
        cmbEstado.getSelectionModel().select(orden.getEstado());
        txtDescripcion.setText(orden.getDescripcion());
        txtValor.setText(formatearPesos(orden.calcularValor()));

        if (orden instanceof Pintura pintura) {
            txtM2.setDisable(false);
            cmbSuperficie.setDisable(false);
            txtM2.setText(String.valueOf(pintura.getMetrosCuadrados()));
            cmbSuperficie.getSelectionModel().select(pintura.getSuperficie());

            cmbMaterial.setDisable(true);
            cmbAcabado.setDisable(true);
        } else if (orden instanceof Vinilo vinilo) {
            txtM2.setDisable(true);
            cmbSuperficie.setDisable(true);

            cmbMaterial.setDisable(false);
            cmbAcabado.setDisable(false);
            cmbMaterial.getSelectionModel().select(vinilo.getMaterial());
            cmbAcabado.getSelectionModel().select(vinilo.getAcabado());
        }
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void calcular(ActionEvent event) {
        try {
            int sectores = Integer.parseInt(txtCantidadSectores.getText().trim());
            if (orden instanceof Pintura) {
                double m2 = Double.parseDouble(txtM2.getText().trim());
                Pintura temp = new Pintura(orden.getCodigo(), txtDescripcion.getText(), sectores,
                        cmbEstado.getValue(), cmbCliente.getValue(), m2, cmbSuperficie.getValue());
                txtValor.setText(formatearPesos(temp.calcularValor()));
            } else if (orden instanceof Vinilo) {
                Vinilo temp = new Vinilo(orden.getCodigo(), txtDescripcion.getText(), sectores,
                        cmbEstado.getValue(), cmbCliente.getValue(), cmbMaterial.getValue(), cmbAcabado.getValue());
                txtValor.setText(formatearPesos(temp.calcularValor()));
            }
        } catch (NumberFormatException | NullPointerException e) {
            mostrarAviso("Verifique que los campos numéricos (sectores / m²) contengan valores válidos.");
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        }
    }

    @FXML
    private void guardar(ActionEvent event) {
        int sectores;
        try {
            sectores = Integer.parseInt(txtCantidadSectores.getText().trim());
        } catch (NumberFormatException | NullPointerException e) {
            mostrarAviso("La cantidad de sectores debe ser un número entero entre 1 y 100.");
            return;
        }

        Cliente clienteAnterior = orden.getCliente();
        int sectoresAnteriores = orden.getCantidadSectores();
        EstadoOrden estadoAnterior = orden.getEstado();
        String descripcionAnterior = orden.getDescripcion();
        double m2Anterior = (orden instanceof Pintura p) ? p.getMetrosCuadrados() : 0;
        String superficieAnterior = (orden instanceof Pintura p) ? p.getSuperficie() : null;
        String materialAnterior = (orden instanceof Vinilo v) ? v.getMaterial() : null;
        String acabadoAnterior = (orden instanceof Vinilo v) ? v.getAcabado() : null;

        try {
            orden.setCliente(cmbCliente.getValue());
            orden.setCantidadSectores(sectores);
            orden.setEstado(cmbEstado.getValue());
            orden.setDescripcion(txtDescripcion.getText());

            if (orden instanceof Pintura pintura) {
                double m2;
                try {
                    m2 = Double.parseDouble(txtM2.getText().trim());
                } catch (NumberFormatException | NullPointerException e) {
                    throw new ValidacionException("Los metros cuadrados deben ser un número válido entre 1 y 500.");
                }
                pintura.setMetrosCuadrados(m2);
                pintura.setSuperficie(cmbSuperficie.getValue());
            } else if (orden instanceof Vinilo vinilo) {
                vinilo.setMaterial(cmbMaterial.getValue());
                vinilo.setAcabado(cmbAcabado.getValue());
            }

            ordenRepository.actualizar(orden, clienteAnterior.getIdCliente());
            guardado = true;
            cerrar(event);
        } catch (ValidacionException e) {
            restaurarOrden(clienteAnterior, sectoresAnteriores, estadoAnterior, descripcionAnterior,
                    m2Anterior, superficieAnterior, materialAnterior, acabadoAnterior);
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            restaurarOrden(clienteAnterior, sectoresAnteriores, estadoAnterior, descripcionAnterior,
                    m2Anterior, superficieAnterior, materialAnterior, acabadoAnterior);
            mostrarError("No se pudo actualizar la solicitud:\n" + e.getMessage());
        }
    }

    private void restaurarOrden(Cliente cliente, int sectores, EstadoOrden estado, String descripcion,
                                double m2, String superficie, String material, String acabado) {
        try {
            orden.setCliente(cliente);
            orden.setCantidadSectores(sectores);
            orden.setEstado(estado);
            orden.setDescripcion(descripcion);
            if (orden instanceof Pintura p) {
                p.setMetrosCuadrados(m2);
                p.setSuperficie(superficie);
            } else if (orden instanceof Vinilo v) {
                v.setMaterial(material);
                v.setAcabado(acabado);
            }
        } catch (ValidacionException ignored) {
        }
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

    private void mostrarError(String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR, mensaje);
        error.setTitle("Error");
        error.setHeaderText(null);
        error.showAndWait();
    }
}
