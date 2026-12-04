package cl.duocuc.ecoprint.config;

import cl.duocuc.ecoprint.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Parámetros de conexión centralizados. Si tu MySQL usa otro puerto
 * (por ejemplo 3307) o clave, cámbialo solo aquí.
 */
public final class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final String PUERTO = "3306";
    private static final String BASE_DATOS = "ecoprint";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS
            + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=UTF-8";

    private DatabaseConnection() {
    }

    /** Abre una conexión nueva; quien la pide debe cerrarla (try-with-resources). */
    public static Connection abrirConexion() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar con la base de datos. Verifique que MySQL esté iniciado.", e);
        }
    }

    /** Cierra Connection, PreparedStatement o ResultSet sin lanzar excepción. */
    public static void cerrar(AutoCloseable recurso) {
        if (recurso == null) {
            return;
        }
        try {
            recurso.close();
        } catch (Exception e) {
            // Nada que hacer: el recurso ya estaba cerrado o la conexión se perdió.
        }
    }
}
