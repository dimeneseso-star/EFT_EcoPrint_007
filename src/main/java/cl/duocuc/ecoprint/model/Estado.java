package cl.duocuc.ecoprint.model;

/**
 * Estados válidos de una orden (C6). No se exige avance secuencial.
 * En la base de datos se guarda name(); en pantalla se muestra la etiqueta.
 */
public enum Estado {
    PENDIENTE("Pendiente"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}