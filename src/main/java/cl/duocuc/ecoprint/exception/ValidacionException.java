package cl.duocuc.ecoprint.exception;


public class ValidacionException extends RuntimeException {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    private static final long serialVersionUID = 1L;
}