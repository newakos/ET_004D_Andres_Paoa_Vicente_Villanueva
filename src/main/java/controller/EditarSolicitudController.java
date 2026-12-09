package controller;

import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import dao.OrdenDecoracionDAO;
import exception.ValidacionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class EditarSolicitudController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtReferencia;
    @FXML private TextField txtCantidadSectores;
    @FXML private TextField txtEstado;
    @FXML private TextArea txtDescripcion;

    private OrdenDecoracion orden;
    private OrdenDecoracionDAO ordenDAO;
    private boolean guardado = false;

    public void setDatos(OrdenDecoracion orden, OrdenDecoracionDAO ordenDAO) {
        this.orden = orden;
        this.ordenDAO = ordenDAO;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setEditable(false);

        String referencia = (orden.getCliente() != null)
                ? orden.getCliente().getClass() + " - " + orden.getCliente().getClass()
                : "";
        txtReferencia.setText(referencia);
        txtReferencia.setEditable(false);

        txtCantidadSectores.setText(String.valueOf(orden.getCantidadSectores()));
        txtEstado.setText(orden.getEstado().getEtiqueta());
        txtDescripcion.setText(orden.getDescripcion());
    }

    public boolean isGuardado() {
        return guardado;
    }

    @FXML
    private void guardar(ActionEvent event) {
        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidadSectores.getText().trim());
        } catch (NumberFormatException e) {
            mostrarAviso("La cantidad de sectores debe ser un número entero.");
            return;
        }

        int sectoresAnteriores = orden.getCantidadSectores();
        EstadoOrden estadoAnterior = orden.getEstado();
        String descripcionAnterior = orden.getDescripcion();

        try {
            EstadoOrden nuevoEstado = EstadoOrden.desdeEtiqueta(txtEstado.getText());

            orden.setCantidadSectores(cantidad);
            orden.setEstado(nuevoEstado);
            orden.setDescripcion(txtDescripcion.getText());

            ordenDAO.actualizar(orden);
            guardado = true;
            cerrar(event);
        } catch (ValidacionException e) {
            restaurarOrden(sectoresAnteriores, estadoAnterior, descripcionAnterior);
            mostrarAviso(e.getMessage());
        } catch (SQLException e) {
            restaurarOrden(sectoresAnteriores, estadoAnterior, descripcionAnterior);
            mostrarError("No se pudo actualizar la solicitud en la base de datos:\n" + e.getMessage());
        }
    }

    private void restaurarOrden(int sectores, EstadoOrden estado, String descripcion) {
        try {
            orden.setCantidadSectores(sectores);
            orden.setEstado(estado);
            orden.setDescripcion(descripcion);
        } catch (ValidacionException ignored) {
            // Valores previamente válidos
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