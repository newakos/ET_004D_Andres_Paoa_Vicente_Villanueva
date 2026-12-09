package controller;

import Modelo.Cliente;
import dao.ClienteDAO;
import exception.ValidacionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ControllerSecundario {

    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;

    private ClienteDAO clienteDAO;
    private Cliente clienteCreado;

    public void setClienteDAO(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void guardar(ActionEvent event) {
        if (clienteDAO == null) {
            mostrarError("No se inicializó la conexión con el repositorio de clientes.");
            return;
        }

        String nombre = txtNombre.getText();
        String correo = txtCorreo.getText();

        try {
            String codigo = clienteDAO.generarSiguienteCodigo();
            Cliente nuevo = new Cliente(codigo, nombre, correo);
            clienteDAO.guardar(nuevo);

            this.clienteCreado = nuevo;
            cerrar(event);
        } catch (ValidacionException e) {
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            mostrarError("No se pudo guardar el cliente en la base de datos.\n"
                    + "Verifica que el correo no esté repetido.\nDetalle: " + e.getMessage());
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
        aviso.setHeaderText(null);
        aviso.showAndWait();
    }

    private void mostrarError(String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR, mensaje);
        error.setHeaderText(null);
        error.showAndWait();
    }
}