package cl.duocuc.ecoprint.model;

import cl.duocuc.ecoprint.exception.ValidacionException;

public class Documento extends OrdenImpresion {

    public enum Modalidad {
        BLANCO_Y_NEGRO("Blanco y negro", 50),
        COLOR("Color", 150);

        private final String etiqueta;
        private final int tarifaPorPagina;

        Modalidad(String etiqueta, int tarifaPorPagina) {
            this.etiqueta = etiqueta;
            this.tarifaPorPagina = tarifaPorPagina;
        }

        public int getTarifaPorPagina() {
            return tarifaPorPagina;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public static final int PAGINAS_MIN = 1;
    public static final int PAGINAS_MAX = 500;

    private int numeroPaginas;
    private Modalidad modalidad;

    /** Reconstruye un documento existente (desde la BD). */
    public Documento(int id, String codigo, String descripcion, int cantidadCopias, Estado estado,
                     Cliente cliente, int numeroPaginas, Modalidad modalidad) {
        super(id, codigo, descripcion, cantidadCopias, estado, cliente);
        setNumeroPaginas(numeroPaginas);
        setModalidad(modalidad);
    }

    /** Documento nuevo: queda en estado Pendiente. */
    public Documento(String codigo, String descripcion, int cantidadCopias, Cliente cliente,
                     int numeroPaginas, Modalidad modalidad) {
        super(codigo, descripcion, cantidadCopias, cliente);
        setNumeroPaginas(numeroPaginas);
        setModalidad(modalidad);
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public final void setNumeroPaginas(int numeroPaginas) {
        if (numeroPaginas < PAGINAS_MIN || numeroPaginas > PAGINAS_MAX) {
            throw new ValidacionException("El número de páginas debe estar entre "
                    + PAGINAS_MIN + " y " + PAGINAS_MAX + ".");
        }
        this.numeroPaginas = numeroPaginas;
    }

    public final void setModalidad(Modalidad modalidad) {
        if (modalidad == null) {
            throw new ValidacionException("Debe seleccionar la modalidad del documento.");
        }
        this.modalidad = modalidad;
    }

    @Override
    public int calcularValor() {
        return getCantidadCopias() * numeroPaginas * modalidad.getTarifaPorPagina();
    }

    @Override
    public TipoOrden getTipo() {
        return TipoOrden.DOCUMENTO;
    }

    @Override
    public String obtenerResumen() {
        return String.format("Documento %s: %d páginas, %s, %d copias. Cliente: %s. Total: %s",
                getCodigo(), numeroPaginas, modalidad, getCantidadCopias(),
                getCliente().getNombre(), formatearPesos(calcularValor()));
    }
}