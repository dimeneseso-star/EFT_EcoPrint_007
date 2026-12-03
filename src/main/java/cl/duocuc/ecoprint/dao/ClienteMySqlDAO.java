package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.config.DatabaseConnection;
import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySqlDAO implements ClienteDAO {

    private static final String SQL_SELECT = "SELECT id, codigo, nombre, correo FROM cliente";

    @Override
    public List<Cliente> obtenerTodos() {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT + " ORDER BY codigo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener los clientes: " + e.getMessage(), e);
        }
        return clientes;
    }

    @Override
    public Cliente obtenerPorId(int id) {
        return buscarUno(SQL_SELECT + " WHERE id = ?", id);
    }

    @Override
    public Cliente obtenerPorCodigo(String codigo) {
        return buscarUno(SQL_SELECT + " WHERE codigo = ?", codigo);
    }

    private Cliente buscarUno(String sql, Object parametro) {
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, parametro);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo guardar el cliente.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException(
                        "Ya existe un cliente con el código " + cliente.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No se pudo guardar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, correo = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setInt(3, cliente.getId());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se encontró el cliente a actualizar.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(int id) {
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM cliente WHERE id = ?")) {
            ps.setInt(1, id);
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se encontró el cliente a eliminar.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                throw new PersistenciaException(
                        "No se puede eliminar el cliente porque tiene órdenes registradas.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el cliente: " + e.getMessage(), e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return new Cliente(rs.getInt("id"), rs.getString("codigo"),
                rs.getString("nombre"), rs.getString("correo"));
    }
}
