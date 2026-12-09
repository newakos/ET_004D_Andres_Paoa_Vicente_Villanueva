package controller;

import Modelo.Cliente;
import exception.PersistenciaException;
import exception.ValidacionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.ClienteRepository;

public class ControllerSecundario {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    private ClienteRepository clienteRepository;
    private Cliente clienteCreado;

    public void setClienteRepository(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
        try {
            txtCodigo.setText(clienteRepository.generarSiguienteCodigo());
        } catch (PersistenciaException e) {
            txtCodigo.setText("ENT-0001");
        }
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardar(ActionEvent event) {
        if (clienteRepository == null) {
            mostrarError("No se inicializó el repositorio de clientes.");
            return;
        }

        try {
            Cliente nuevo = new Cliente(
                    txtCodigo.getText(),
                    txtNombre.getText(),
                    txtCorreo.getText()
            );
            this.clienteCreado = clienteRepository.guardar(nuevo);
            cerrar(event);
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("No se pudo guardar el cliente:\n" + e.getMessage());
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
