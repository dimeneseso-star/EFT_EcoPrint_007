package cl.duocuc.ecoprint.exception;

/**
 * Se lanza cuando falla el acceso a la base de datos (conexión caída,
 * consulta rechazada, fila no afectada, etc.). Se distingue de
 * ValidacionException, que representa un dato de negocio inválido.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}