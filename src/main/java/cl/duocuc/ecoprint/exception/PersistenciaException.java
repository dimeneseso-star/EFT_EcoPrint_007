package cl.duocuc.ecoprint.exception;

/**
 * Se lanza cuando falla el acceso a la base de datos (conexión, SQL,
 * fila no encontrada). El mensaje se puede mostrar al usuario.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    private static final long serialVersionUID = 1L;
}
