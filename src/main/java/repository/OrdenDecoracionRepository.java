package repository;

import Modelo.Cliente;
import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import dao.IOrdenDecoracionDAO;
import exception.PersistenciaException;
import exception.ValidacionException;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenDecoracionRepository {

    public static final int MAX_SOLICITUDES_POR_CLIENTE = 5;

    private final IOrdenDecoracionDAO ordenDAO;

    public OrdenDecoracionRepository(IOrdenDecoracionDAO ordenDAO) {
        this.ordenDAO = ordenDAO;
    }

    public OrdenDecoracion guardar(OrdenDecoracion orden) throws ValidacionException, PersistenciaException {
        try {
            if (ordenDAO.buscarPorCodigo(orden.getCodigo()).isPresent()) {
                throw new ValidacionException(
                        "Ya existe una solicitud registrada con el código " + orden.getCodigo() + "."
                );
            }


            int cantidadActual = ordenDAO.contarPorCliente(orden.getCliente().getIdCliente());
            if (cantidadActual >= MAX_SOLICITUDES_POR_CLIENTE) {
                throw new ValidacionException(
                        "El cliente '" + orden.getCliente().getNombre() + "' ya alcanzó el límite máximo de "
                                + MAX_SOLICITUDES_POR_CLIENTE + " solicitudes registradas (Regla R2)."
                );
            }

            return ordenDAO.guardar(orden);
        } catch (SQLException e) {
            throw new PersistenciaException("Error al guardar la solicitud en la base de datos: " + e.getMessage(), e);
        }
    }

    public void actualizar(OrdenDecoracion orden, int idClienteAnterior)
            throws ValidacionException, PersistenciaException {
        try {
            if (orden.getCliente().getIdCliente() != idClienteAnterior) {
                int cantidadNuevoCliente = ordenDAO.contarPorCliente(orden.getCliente().getIdCliente());
                if (cantidadNuevoCliente >= MAX_SOLICITUDES_POR_CLIENTE) {
                    throw new ValidacionException(
                            "No se puede reasignar: el cliente '" + orden.getCliente().getNombre()
                                    + "' ya alcanzó el límite máximo de " + MAX_SOLICITUDES_POR_CLIENTE
                                    + " solicitudes (Regla R2)."
                    );
                }
            }

            boolean actualizado = ordenDAO.actualizar(orden);
            if (!actualizado) {
                throw new PersistenciaException("No se encontró la solicitud para actualizar en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al actualizar la solicitud en la base de datos: " + e.getMessage(), e);
        }
    }

    public void eliminar(int idOrden) throws PersistenciaException {
        try {
            boolean eliminado = ordenDAO.eliminar(idOrden);
            if (!eliminado) {
                throw new PersistenciaException("No se encontró la solicitud para eliminar en la base de datos.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar la solicitud de la base de datos: " + e.getMessage(), e);
        }
    }

    public List<OrdenDecoracion> listarTodas() throws PersistenciaException {
        try {
            return ordenDAO.listarTodas();
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("No se pudieron cargar las solicitudes desde la base de datos: " + e.getMessage(), e);
        }
    }

    public Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws PersistenciaException {
        try {
            return ordenDAO.buscarPorCodigo(codigo);
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar solicitud por código: " + e.getMessage(), e);
        }
    }

    public List<OrdenDecoracion> buscar(String filtro) throws PersistenciaException {
        List<OrdenDecoracion> todas = listarTodas();
        if (filtro == null || filtro.trim().isEmpty()) {
            return todas;
        }
        String texto = filtro.trim().toLowerCase();
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion orden : todas) {
            boolean coincideCodigo = orden.getCodigo().toLowerCase().contains(texto);
            boolean coincideCliente = orden.getCliente() != null && (
                    orden.getCliente().getNombre().toLowerCase().contains(texto)
                            || orden.getCliente().getCodigo().toLowerCase().contains(texto)
            );
            if (coincideCodigo || coincideCliente) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public List<OrdenDecoracion> buscar(Cliente cliente) throws PersistenciaException {
        if (cliente == null) {
            return new ArrayList<>();
        }
        try {
            return ordenDAO.listarPorCliente(cliente.getIdCliente());
        } catch (SQLException | ValidacionException e) {
            throw new PersistenciaException("Error al buscar solicitudes por cliente: " + e.getMessage(), e);
        }
    }

    public List<OrdenDecoracion> buscar(EstadoOrden estado) throws PersistenciaException {
        List<OrdenDecoracion> resultado = new ArrayList<>();
        for (OrdenDecoracion orden : listarTodas()) {
            if (orden.getEstado() == estado) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public double calcularSumaTotal(List<OrdenDecoracion> solicitudes) {
        double suma = 0.0;
        for (OrdenDecoracion orden : solicitudes) {
            suma += orden.calcularValor();
        }
        return suma;
    }

    public String generarSiguienteCodigo() throws PersistenciaException {
        try {
            return ordenDAO.generarSiguienteCodigo();
        } catch (SQLException e) {
            throw new PersistenciaException("Error al generar siguiente código de solicitud: " + e.getMessage(), e);
        }
    }
}
