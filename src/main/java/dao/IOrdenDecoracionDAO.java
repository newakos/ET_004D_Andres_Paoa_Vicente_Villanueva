package dao;

import Modelo.OrdenDecoracion;
import exception.ValidacionException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IOrdenDecoracionDAO {
    OrdenDecoracion guardar(OrdenDecoracion orden) throws SQLException;
    Optional<OrdenDecoracion> buscarPorId(int idOrden) throws SQLException, ValidacionException;
    Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws SQLException, ValidacionException;
    List<OrdenDecoracion> listarTodas() throws SQLException, ValidacionException;
    List<OrdenDecoracion> listarPorCliente(int idCliente) throws SQLException, ValidacionException;
    int contarPorCliente(int idCliente) throws SQLException;
    boolean actualizar(OrdenDecoracion orden) throws SQLException;
    boolean eliminar(int idOrden) throws SQLException;
    String generarSiguienteCodigo() throws SQLException;
}
