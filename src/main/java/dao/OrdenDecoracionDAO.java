package dao;

import ConexionBD.ConexionBD;
import Modelo.Cliente;
import Modelo.EstadoOrden;
import Modelo.OrdenDecoracion;
import Modelo.Pintura;
import Modelo.Vinilo;
import exception.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrdenDecoracionDAO implements IOrdenDecoracionDAO {

    private static final String SELECT_BASE =
            "SELECT o.id_orden, o.codigo, o.tipo, o.descripcion, o.cantidad_sectores, o.estado, " +
            "       o.metros_cuadrados, o.superficie, o.material, o.acabado, " +
            "       c.id_cliente, c.codigo AS cli_codigo, c.nombre AS cli_nombre, c.correo AS cli_correo " +
            "FROM ordenes_decoracion o " +
            "JOIN clientes c ON o.id_cliente = c.id_cliente ";

    @Override
    public OrdenDecoracion guardar(OrdenDecoracion orden) throws SQLException {
        String sql =
                "INSERT INTO ordenes_decoracion " +
                "(codigo, tipo, descripcion, cantidad_sectores, estado, id_cliente, " +
                " metros_cuadrados, superficie, material, acabado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getTipo());
            ps.setString(3, orden.getDescripcion());
            ps.setInt(4, orden.getCantidadSectores());
            ps.setString(5, orden.getEstado().name());
            ps.setInt(6, orden.getCliente().getIdCliente());

            if (orden instanceof Pintura pintura) {
                ps.setDouble(7, pintura.getMetrosCuadrados());
                ps.setString(8, pintura.getSuperficie());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (orden instanceof Vinilo vinilo) {
                ps.setNull(7, Types.DOUBLE);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, vinilo.getMaterial());
                ps.setString(10, vinilo.getAcabado());
            } else {
                throw new SQLException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
            }

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se pudo insertar la solicitud en la base de datos.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    orden.setIdOrden(rs.getInt(1));
                }
            }
            return orden;
        }
    }

    @Override
    public Optional<OrdenDecoracion> buscarPorId(int idOrden) throws SQLException, ValidacionException {
        String sql = SELECT_BASE + "WHERE o.id_orden = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearOrden(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<OrdenDecoracion> buscarPorCodigo(String codigo) throws SQLException, ValidacionException {
        String sql = SELECT_BASE + "WHERE o.codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearOrden(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<OrdenDecoracion> listarTodas() throws SQLException, ValidacionException {
        String sql = SELECT_BASE + "ORDER BY o.id_orden";
        List<OrdenDecoracion> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearOrden(rs));
            }
        }
        return lista;
    }

    @Override
    public List<OrdenDecoracion> listarPorCliente(int idCliente) throws SQLException, ValidacionException {
        String sql = SELECT_BASE + "WHERE o.id_cliente = ? ORDER BY o.id_orden";
        List<OrdenDecoracion> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearOrden(rs));
                }
            }
        }
        return lista;
    }

    @Override
    public int contarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ordenes_decoracion WHERE id_cliente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public boolean actualizar(OrdenDecoracion orden) throws SQLException {
        String sql =
                "UPDATE ordenes_decoracion " +
                "SET descripcion = ?, cantidad_sectores = ?, estado = ?, id_cliente = ?, " +
                "    metros_cuadrados = ?, superficie = ?, material = ?, acabado = ? " +
                "WHERE id_orden = ?";

        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidadSectores());
            ps.setString(3, orden.getEstado().name());
            ps.setInt(4, orden.getCliente().getIdCliente());

            if (orden instanceof Pintura pintura) {
                ps.setDouble(5, pintura.getMetrosCuadrados());
                ps.setString(6, pintura.getSuperficie());
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
            } else if (orden instanceof Vinilo vinilo) {
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.VARCHAR);
                ps.setString(7, vinilo.getMaterial());
                ps.setString(8, vinilo.getAcabado());
            } else {
                throw new SQLException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
            }

            ps.setInt(9, orden.getIdOrden());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idOrden) throws SQLException {
        String sql = "DELETE FROM ordenes_decoracion WHERE id_orden = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idOrden);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public String generarSiguienteCodigo() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1 " +
                     "FROM ordenes_decoracion WHERE codigo LIKE 'MUR-%'";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int siguiente = rs.next() ? rs.getInt(1) : 1;
            return String.format("MUR-%04d", siguiente);
        }
    }

    private OrdenDecoracion mapearOrden(ResultSet rs) throws SQLException, ValidacionException {
        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("cli_codigo"),
                rs.getString("cli_nombre"),
                rs.getString("cli_correo")
        );

        int idOrden = rs.getInt("id_orden");
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo");
        String descripcion = rs.getString("descripcion");
        int sectores = rs.getInt("cantidad_sectores");
        EstadoOrden estado = EstadoOrden.desdeEtiqueta(rs.getString("estado"));

        if ("Pintura".equalsIgnoreCase(tipo)) {
            return new Pintura(
                    idOrden, codigo, descripcion, sectores, estado, cliente,
                    rs.getDouble("metros_cuadrados"),
                    rs.getString("superficie")
            );
        } else if ("Vinilo".equalsIgnoreCase(tipo)) {
            return new Vinilo(
                    idOrden, codigo, descripcion, sectores, estado, cliente,
                    rs.getString("material"),
                    rs.getString("acabado")
            );
        }
        throw new SQLException("Tipo de orden desconocido en base de datos: " + tipo);
    }
}
