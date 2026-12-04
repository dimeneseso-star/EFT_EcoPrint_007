package cl.duocuc.ecoprint.exception;


public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    private static final long serialVersionUID = 1L;
}
