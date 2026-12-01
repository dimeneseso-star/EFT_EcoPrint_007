package cl.duocuc.ecoprint.model;

public class Documento extends OrdenImpresion {
    public enum Modalidad { BLANCO_Y_NEGRO, COLOR }

    private int numeroPaginas;
    private Modalidad modalidad;

    public Documento(int id,String codigo, String descripcion, int cantidadCopias, String estado,
                     String referenciaCliente, int numeroPaginas, Modalidad modalidad) {
        super(id,codigo, descripcion, cantidadCopias, estado, referenciaCliente);
        setNumeroPaginas(numeroPaginas);
        this.modalidad = modalidad;
    }

    public int getNumeroPaginas() { return numeroPaginas; }

    public void setNumeroPaginas(int numeroPaginas) {
        if (numeroPaginas < 1 || numeroPaginas > 500) {
            throw new IllegalArgumentException("El número de páginas debe estar entre 1 y 500");
        }
        this.numeroPaginas = numeroPaginas;
    }

    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }

    @Override
    public double calcularValor() {
        int tarifaPorPagina = (modalidad == Modalidad.COLOR) ? 150 : 50;
        return getCantidadCopias() * numeroPaginas * tarifaPorPagina;
    }
    @Override public TipoOrden getTipo() { return TipoOrden.DOCUMENTO; }
}
