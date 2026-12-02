package cl.duocuc.ecoprint;

import cl.duocuc.ecoprint.config.DatabaseConnection;
import cl.duocuc.ecoprint.dao.ClienteDAO;
import cl.duocuc.ecoprint.dao.ClienteMySqlDAO;
import cl.duocuc.ecoprint.dao.OrdenDAO;
import cl.duocuc.ecoprint.dao.OrdenMySqlDAO;
import cl.duocuc.ecoprint.model.Afiche;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.Documento;
import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        // 1. Probar la conexión
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Conexión a MySQL OK: " + conn.getCatalog());
        } catch (Exception e) {
            System.out.println("ERROR de conexión: " + e.getMessage());
            return;
        }

        ClienteDAO clienteDAO = new ClienteMySqlDAO();
        OrdenDAO ordenDAO = new OrdenMySqlDAO();

        // 2. Insertar datos de prueba (solo si no existen)
        if (clienteDAO.obtenerPorCodigo("CLI-0001") == null) {
            clienteDAO.insertar(new Cliente("CLI-0001", "Ana Pérez", "ana@correo.cl"));
        }
        Cliente cliente = clienteDAO.obtenerPorCodigo("CLI-0001");

        if (ordenDAO.obtenerPorCodigo("IMP-0001") == null) {
            ordenDAO.insertar(new Documento("IMP-0001", "Tesis", 2, cliente,
                    100, Documento.Modalidad.COLOR));
        }
        if (ordenDAO.obtenerPorCodigo("IMP-0002") == null) {
            ordenDAO.insertar(new Afiche("IMP-0002", "Afiche feria", 10, cliente,
                    Afiche.Tamanio.A3, Afiche.Acabado.BRILLANTE));
        }

        // 3. Leer todo desde la BD
        System.out.println("\nÓrdenes en la base de datos:");
        for (OrdenImpresion o : ordenDAO.obtenerTodos()) {
            System.out.println(" - " + o.obtenerResumen());
        }
    }
}
