package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.config.DatabaseConnection;
import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.model.Afiche;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.Documento;
import cl.duocuc.ecoprint.model.Estado;
import cl.duocuc.ecoprint.model.OrdenImpresion;
import cl.duocuc.ecoprint.model.OrdenImpresion.TipoOrden;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Persistencia de órdenes SIN JOIN: la fila común, el cliente y los datos del
 * subtipo se leen con consultas separadas y se unen en Java.
 */
public class OrdenMySqlDAO implements OrdenDAO {

    private static final String SQL_ORDENES =
            "SELECT id, codigo, descripcion, cantidad_copias, estado, tipo, cliente_id "
                    + "FROM orden_impresion";
    private static final String SQL_DOCUMENTOS =
            "SELECT orden_id, numero_paginas, modalidad FROM documento";
    private static final String SQL_AFICHES =
            "SELECT orden_id, tamanio, acabado FROM afiche";

    private record FilaOrden(int id, String codigo, String descripcion, int copias,
                             Estado estado, TipoOrden tipo, int clienteId) { }

    private record DatosDocumento(int paginas, Documento.Modalidad modalidad) { }

    private record DatosAfiche(Afiche.Tamanio tamanio, Afiche.Acabado acabado) { }

    private final ClienteDAO clienteDAO;

    public OrdenMySqlDAO(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
    }

    // ---------------------------------------------------------------- lectura

    @Override
    public List<OrdenImpresion> obtenerTodos() {
        Map<Integer, Cliente> clientes = new HashMap<>();
        for (Cliente c : clienteDAO.obtenerTodos()) {
            clientes.put(c.getId(), c);
        }
        try (Connection conn = DatabaseConnection.abrirConexion()) {
            List<FilaOrden> filas = leerFilas(conn, " ORDER BY id", null);
            Map<Integer, DatosDocumento> documentos = leerDocumentos(conn, "", null);
            Map<Integer, DatosAfiche> afiches = leerAfiches(conn, "", null);

            List<OrdenImpresion> ordenes = new ArrayList<>();
            for (FilaOrden fila : filas) {
                ordenes.add(construir(fila, clientes.get(fila.clienteId()), documentos, afiches));
            }
            return ordenes;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron obtener las órdenes: " + e.getMessage(), e);
        }
    }

    @Override
    public OrdenImpresion obtenerPorCodigo(String codigo) {
        try (Connection conn = DatabaseConnection.abrirConexion()) {
            List<FilaOrden> filas = leerFilas(conn, " WHERE codigo = ?", codigo);
            if (filas.isEmpty()) {
                return null;
            }
            FilaOrden fila = filas.get(0);
            Cliente cliente = clienteDAO.obtenerPorId(fila.clienteId());
            Map<Integer, DatosDocumento> documentos = leerDocumentos(conn, " WHERE orden_id = ?", fila.id());
            Map<Integer, DatosAfiche> afiches = leerAfiches(conn, " WHERE orden_id = ?", fila.id());
            return construir(fila, cliente, documentos, afiches);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar la orden: " + e.getMessage(), e);
        }
    }

    @Override
    public int contarPorCliente(int clienteId, int excluirOrdenId) {
        String sql = "SELECT COUNT(*) FROM orden_impresion WHERE cliente_id = ? AND id <> ?";
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, excluirOrdenId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar las órdenes del cliente: " + e.getMessage(), e);
        }
    }

    private List<FilaOrden> leerFilas(Connection conn, String sufijo, Object parametro) throws SQLException {
        List<FilaOrden> filas = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_ORDENES + sufijo)) {
            if (parametro != null) {
                ps.setObject(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        filas.add(new FilaOrden(rs.getInt("id"), rs.getString("codigo"),
                                rs.getString("descripcion"), rs.getInt("cantidad_copias"),
                                Estado.valueOf(rs.getString("estado")),
                                TipoOrden.valueOf(rs.getString("tipo")),
                                rs.getInt("cliente_id")));
                    } catch (IllegalArgumentException e) {
                        throw new PersistenciaException(
                                "La orden " + rs.getString("codigo") + " tiene un estado o tipo inválido en la base.", e);
                    }
                }
            }
        }
        return filas;
    }

    private Map<Integer, DatosDocumento> leerDocumentos(Connection conn, String sufijo, Object parametro)
            throws SQLException {
        Map<Integer, DatosDocumento> datos = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_DOCUMENTOS + sufijo)) {
            if (parametro != null) {
                ps.setObject(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datos.put(rs.getInt("orden_id"), new DatosDocumento(rs.getInt("numero_paginas"),
                            Documento.Modalidad.valueOf(rs.getString("modalidad"))));
                }
            }
        }
        return datos;
    }

    private Map<Integer, DatosAfiche> leerAfiches(Connection conn, String sufijo, Object parametro)
            throws SQLException {
        Map<Integer, DatosAfiche> datos = new HashMap<>();
        try (PreparedStatement ps = conn.prepareStatement(SQL_AFICHES + sufijo)) {
            if (parametro != null) {
                ps.setObject(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    datos.put(rs.getInt("orden_id"), new DatosAfiche(
                            Afiche.Tamanio.valueOf(rs.getString("tamanio")),
                            Afiche.Acabado.valueOf(rs.getString("acabado"))));
                }
            }
        }
        return datos;
    }

    private OrdenImpresion construir(FilaOrden fila, Cliente cliente,
                                     Map<Integer, DatosDocumento> documentos,
                                     Map<Integer, DatosAfiche> afiches) {
        if (cliente == null) {
            throw new PersistenciaException("La orden " + fila.codigo() + " no tiene un cliente válido.");
        }
        if (fila.tipo() == TipoOrden.DOCUMENTO) {
            DatosDocumento d = documentos.get(fila.id());
            if (d == null) {
                throw new PersistenciaException("Faltan los datos de documento de la orden " + fila.codigo() + ".");
            }
            return new Documento(fila.id(), fila.codigo(), fila.descripcion(), fila.copias(),
                    fila.estado(), cliente, d.paginas(), d.modalidad());
        }
        DatosAfiche a = afiches.get(fila.id());
        if (a == null) {
            throw new PersistenciaException("Faltan los datos de afiche de la orden " + fila.codigo() + ".");
        }
        return new Afiche(fila.id(), fila.codigo(), fila.descripcion(), fila.copias(),
                fila.estado(), cliente, a.tamanio(), a.acabado());
    }

    // ------------------------------------------------------------- escritura

    @Override
    public void insertar(OrdenImpresion orden) {
        if (orden.getCliente().getId() <= 0) {
            throw new PersistenciaException("El cliente de la orden aún no está guardado en la base de datos.");
        }
        Connection conn = null;
        try {
            conn = DatabaseConnection.abrirConexion();
            conn.setAutoCommit(false);
            int id = insertarOrden(conn, orden);
            insertarDetalle(conn, id, orden);
            conn.commit();
            orden.setId(id);
        } catch (SQLException e) {
            revertir(conn);
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una orden con el código " + orden.getCodigo() + ".", e);
            }
            throw new PersistenciaException("No se pudo guardar la orden: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            revertir(conn);
            throw e;
        } finally {
            DatabaseConnection.cerrar(conn);
        }
    }

    private int insertarOrden(Connection conn, OrdenImpresion orden) throws SQLException {
        String sql = "INSERT INTO orden_impresion "
                + "(codigo, descripcion, cantidad_copias, estado, tipo, cliente_id) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, orden.getCodigo());
            ps.setString(2, orden.getDescripcion());
            ps.setInt(3, orden.getCantidadCopias());
            ps.setString(4, orden.getEstado().name());
            ps.setString(5, orden.getTipo().name());
            ps.setInt(6, orden.getCliente().getId());
            if (ps.executeUpdate() != 1) {
                throw new PersistenciaException("No se pudo guardar la orden.");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new PersistenciaException("La base de datos no entregó el id de la orden.");
    }

    private void insertarDetalle(Connection conn, int ordenId, OrdenImpresion orden) throws SQLException {
        if (orden instanceof Documento documento) {
            String sql = "INSERT INTO documento (orden_id, numero_paginas, modalidad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, ordenId);
                ps.setInt(2, documento.getNumeroPaginas());
                ps.setString(3, documento.getModalidad().name());
                exigirUnaFila(ps.executeUpdate(), "guardar los datos del documento");
            }
        } else if (orden instanceof Afiche afiche) {
            String sql = "INSERT INTO afiche (orden_id, tamanio, acabado) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, ordenId);
                ps.setString(2, afiche.getTamanio().name());
                ps.setString(3, afiche.getAcabado().name());
                exigirUnaFila(ps.executeUpdate(), "guardar los datos del afiche");
            }
        } else {
            throw new PersistenciaException("Tipo de orden no admitido.");
        }
    }

    @Override
    public void actualizar(OrdenImpresion orden) {
        Connection conn = null;
        try {
            conn = DatabaseConnection.abrirConexion();
            conn.setAutoCommit(false);

            String sql = "UPDATE orden_impresion SET descripcion = ?, cantidad_copias = ?, "
                    + "estado = ?, cliente_id = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, orden.getDescripcion());
                ps.setInt(2, orden.getCantidadCopias());
                ps.setString(3, orden.getEstado().name());
                ps.setInt(4, orden.getCliente().getId());
                ps.setInt(5, orden.getId());
                exigirUnaFila(ps.executeUpdate(), "actualizar la orden (no existe)");
            }
            actualizarDetalle(conn, orden);
            conn.commit();
        } catch (SQLException e) {
            revertir(conn);
            throw new PersistenciaException("No se pudo actualizar la orden: " + e.getMessage(), e);
        } catch (RuntimeException e) {
            revertir(conn);
            throw e;
        } finally {
            DatabaseConnection.cerrar(conn);
        }
    }

    private void actualizarDetalle(Connection conn, OrdenImpresion orden) throws SQLException {
        if (orden instanceof Documento documento) {
            String sql = "UPDATE documento SET numero_paginas = ?, modalidad = ? WHERE orden_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, documento.getNumeroPaginas());
                ps.setString(2, documento.getModalidad().name());
                ps.setInt(3, orden.getId());
                exigirUnaFila(ps.executeUpdate(), "actualizar los datos del documento");
            }
        } else if (orden instanceof Afiche afiche) {
            String sql = "UPDATE afiche SET tamanio = ?, acabado = ? WHERE orden_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, afiche.getTamanio().name());
                ps.setString(2, afiche.getAcabado().name());
                ps.setInt(3, orden.getId());
                exigirUnaFila(ps.executeUpdate(), "actualizar los datos del afiche");
            }
        } else {
            throw new PersistenciaException("Tipo de orden no admitido.");
        }
    }

    /** Las tablas documento y afiche se borran solas (ON DELETE CASCADE). */
    @Override
    public void eliminar(int id) {
        try (Connection conn = DatabaseConnection.abrirConexion();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM orden_impresion WHERE id = ?")) {
            ps.setInt(1, id);
            exigirUnaFila(ps.executeUpdate(), "eliminar la orden (no existe)");
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar la orden: " + e.getMessage(), e);
        }
    }

    private static void exigirUnaFila(int filasAfectadas, String accion) {
        if (filasAfectadas != 1) {
            throw new PersistenciaException("No se pudo " + accion + ".");
        }
    }

    private static void revertir(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException e) {
                // la conexión ya estaba perdida; no hay nada más que revertir
            }
        }
    }
}
