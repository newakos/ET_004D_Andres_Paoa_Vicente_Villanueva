package dao;

import ConexionBD.ConexionBD;
import Modelo.Cliente;
import exception.ValidacionException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteDAO implements IClienteDAO {

    @Override
    public Cliente guardar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (codigo, nombre, correo) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = ConexionBD.obtenerConexion();
            ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());

            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó ningún registro de cliente.");
            }

            rs = ps.getGeneratedKeys();
            if (rs.next()) {
                cliente.setIdCliente(rs.getInt(1));
            }
            return cliente;
        } finally {
            ConexionBD.cerrarRecursos(conn, ps, rs);
        }
    }

    @Override
    public Optional<Cliente> buscarPorId(int idCliente) throws SQLException, ValidacionException {
        String sql = "SELECT id_cliente, codigo, nombre, correo FROM clientes WHERE id_cliente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearCliente(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Cliente> buscarPorCodigo(String codigo) throws SQLException, ValidacionException {
        String sql = "SELECT id_cliente, codigo, nombre, correo FROM clientes WHERE codigo = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearCliente(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Cliente> buscarPorCorreo(String correo) throws SQLException, ValidacionException {
        String sql = "SELECT id_cliente, codigo, nombre, correo FROM clientes WHERE LOWER(correo) = LOWER(?)";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, correo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearCliente(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException, ValidacionException {
        String sql = "SELECT id_cliente, codigo, nombre, correo FROM clientes ORDER BY id_cliente";
        List<Cliente> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre = ?, correo = ? WHERE id_cliente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setInt(3, cliente.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public String generarSiguienteCodigo() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) + 1 " +
                     "FROM clientes WHERE codigo LIKE 'ENT-%'";
        try (Connection conn = ConexionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            int siguiente = rs.next() ? rs.getInt(1) : 1;
            return String.format("ENT-%04d", siguiente);
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException, ValidacionException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("correo")
        );
    }
}
