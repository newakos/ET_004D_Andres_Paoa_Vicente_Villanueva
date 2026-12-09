package dao;

import Modelo.Cliente;
import exception.ValidacionException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IClienteDAO {
    Cliente guardar(Cliente cliente) throws SQLException;
    Optional<Cliente> buscarPorId(int idCliente) throws SQLException, ValidacionException;
    Optional<Cliente> buscarPorCodigo(String codigo) throws SQLException, ValidacionException;
    Optional<Cliente> buscarPorCorreo(String correo) throws SQLException, ValidacionException;
    List<Cliente> listarTodos() throws SQLException, ValidacionException;
    boolean actualizar(Cliente cliente) throws SQLException;
    boolean eliminar(int idCliente) throws SQLException;
    String generarSiguienteCodigo() throws SQLException;
}
