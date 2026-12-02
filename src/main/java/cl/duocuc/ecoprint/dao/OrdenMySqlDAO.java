
package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.config.DatabaseConnection;
import cl.duocuc.ecoprint.model.Afiche;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.Documento;
import cl.duocuc.ecoprint.model.Estado;
import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrdenMySqlDAO implements OrdenDAO {

    private static final String SQL_SELECT =
            "SELECT o.*, c.codigo AS cliente_codigo, " +
                    "c.nombre AS cliente_nombre, c.correo AS cliente_correo " +
                    "FROM orden_impresion o " +
                    "INNER JOIN cliente c ON o.cliente_id = c.id";

    @Override
    public List<OrdenImpresion> obtenerTodos() {
        List<OrdenImpresion> ordenes = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ordenes.add(mapearOrden(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener las órdenes.", e);
        }

        return ordenes;
    }

    @Override
    public OrdenImpresion obtenerPorCodigo(String codigo) {
        String sql = SQL_SELECT + " WHERE o.codigo = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearOrden(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la orden.", e);
        }

        return null;
    }

    @Override
    public void insertar(OrdenImpresion orden) {
        String sql = "INSERT INTO orden_impresion " +
                "(codigo, descripcion, cantidad_copias, estado, cliente_id, " +
                "tipo, numero_paginas, modalidad, tamanio, acabado) " +
                "VALUES (?, ?, ?, ?, " +
                "(SELECT id FROM cliente WHERE codigo = ?), ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadCopias());
            ps.setString(4, orden.getEstado().name());
            ps.setString(5, orden.getCliente().getCodigo());
            ps.setString(6, orden.getTipo().name());

            establecerDatosEspecificos(ps, orden, 7);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    orden.setId(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar la orden.", e);
        }
    }

    @Override
    public void actualizar(OrdenImpresion orden) {
        String sql = "UPDATE orden_impresion SET " +
                "descripcion = ?, cantidad_copias = ?, estado = ?, " +
                "cliente_id = (SELECT id FROM cliente WHERE codigo = ?), " +
                "tipo = ?, numero_paginas = ?, modalidad = ?, " +
                "tamanio = ?, acabado = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, orden.getDescripcion());
            ps.setInt(2, orden.getCantidadCopias());
            ps.setString(3, orden.getEstado().name());
            ps.setString(4, orden.getCliente().getCodigo());
            ps.setString(5, orden.getTipo().name());

            establecerDatosEspecificos(ps, orden, 6);

            ps.setInt(10, orden.getId());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la orden.", e);
        }
    }

    @Override
    public void eliminar(int id) {
        String sql = "DELETE FROM orden_impresion WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar la orden.", e);
        }
    }

    private OrdenImpresion mapearOrden(ResultSet rs) throws SQLException {

        Cliente cliente = new Cliente(
                rs.getInt("cliente_id"),
                rs.getString("cliente_codigo"),
                rs.getString("cliente_nombre"),
                rs.getString("cliente_correo")
        );

        int id = rs.getInt("id");
        String codigo = rs.getString("codigo");
        String descripcion = rs.getString("descripcion");
        int cantidadCopias = rs.getInt("cantidad_copias");

        Estado estado = Estado.valueOf(rs.getString("estado"));

        String tipo = rs.getString("tipo");

        if ("DOCUMENTO".equals(tipo)) {
            return new Documento(
                    id,
                    codigo,
                    descripcion,
                    cantidadCopias,
                    estado,
                    cliente,
                    rs.getInt("numero_paginas"),
                    Documento.Modalidad.valueOf(rs.getString("modalidad"))
            );
        }

        if ("AFICHE".equals(tipo)) {
            return new Afiche(
                    id,
                    codigo,
                    descripcion,
                    cantidadCopias,
                    estado,
                    cliente,
                    Afiche.Tamanio.valueOf(rs.getString("tamanio")),
                    Afiche.Acabado.valueOf(rs.getString("acabado"))
            );
        }

        throw new IllegalArgumentException("Tipo de orden desconocido: " + tipo);
    }

    private void establecerDatosEspecificos(
            PreparedStatement ps,
            OrdenImpresion orden,
            int posicion
    ) throws SQLException {

        if (orden instanceof Documento documento) {
            ps.setInt(posicion, documento.getNumeroPaginas());
            ps.setString(posicion + 1, documento.getModalidad().name());
            ps.setNull(posicion + 2, Types.VARCHAR);
            ps.setNull(posicion + 3, Types.VARCHAR);

        } else if (orden instanceof Afiche afiche) {
            ps.setNull(posicion, Types.INTEGER);
            ps.setNull(posicion + 1, Types.VARCHAR);
            ps.setString(posicion + 2, afiche.getTamanio().name());
            ps.setString(posicion + 3, afiche.getAcabado().name());
        }
    }
}
