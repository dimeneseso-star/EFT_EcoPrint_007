package cl.duocuc.ecoprint.exception;

/**
 * Se lanza cuando un dato de negocio no cumple las reglas del caso
 * (formato de código, rangos, campos vacíos, etc.).
 * El mensaje es descriptivo para poder mostrarlo directamente al usuario.
 */
public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    private static final long serialVersionUID = 1L;
}