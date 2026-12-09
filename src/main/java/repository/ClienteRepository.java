package repository;

import Modelo.Cliente;
import dao.IClienteDAO;
import exception.PersistenciaException;
import exception.ValidacionException;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ClienteRepository {

    private final IClienteDAO clienteDAO;

    public ClienteRepository(IClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    public Cliente guardar(Cliente cliente) throws ValidacionException, PersistenciaException {
        try {
            if (clienteDAO.buscarPorCodigo(cliente.getCodigo()).isPresent()) {
                throw new ValidacionException("Ya existe un cliente registrado con el código " + cliente.getCodigo() + ".");
            }
            if (clienteDAO.buscarPorCorreo(cliente.getCorreo()).isPresent()) {
                throw new ValidacionException("Ya existe un cliente registrado con el correo " + cliente.getCorreo() + ".");
            }
            return clienteDAO.guardar(cliente);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar el cliente en la base de datos: " + e.getMessage(), e);
        }
    }

    public List<Cliente> listarTodos() throws PersistenciaException {
        try {
            return clienteDAO.listarTodos();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudieron cargar los clientes desde la base de datos: " + e.getMessage(), e);
        }
    }

    public Optional<Cliente> buscarPorCodigo(String codigo) throws PersistenciaException {
        try {
            return clienteDAO.buscarPorCodigo(codigo);
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar cliente por código: " + e.getMessage(), e);
        }
    }

    public String generarSiguienteCodigo() throws PersistenciaException {
        try {
            return clienteDAO.generarSiguienteCodigo();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al generar código de cliente: " + e.getMessage(), e);
        }
    }
}
