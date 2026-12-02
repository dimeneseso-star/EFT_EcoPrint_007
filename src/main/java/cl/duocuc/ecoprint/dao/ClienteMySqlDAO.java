
package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.config.DatabaseConnection;
import cl.duocuc.ecoprint.model.Cliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteMySqlDAO implements ClienteDAO {

    @Override
    public List<Cliente> obtenerTodos() {
        List<Cliente> clientes = new ArrayList<>();

        String sql = "SELECT * FROM cliente";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id"),
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );

                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener los clientes.", e);
        }

        return clientes;
    }

    @Override
    public Cliente obtenerPorCodigo(String codigo) {
        String sql = "SELECT * FROM cliente WHERE codigo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("id"),
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el cliente.", e);
        }

        return null;
    }

    @Override
    public void insertar(Cliente cliente) {
        String sql = "INSERT INTO cliente (codigo, nombre, correo) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getCodigo());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar el cliente.", e);
        }
    }

    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, correo = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setInt(3, cliente.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el cliente.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM cliente WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el cliente.", e);
        }
    }
}
