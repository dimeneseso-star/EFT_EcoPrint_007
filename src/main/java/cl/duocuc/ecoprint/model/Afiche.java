package cl.duocuc.ecoprint.model;

public class Afiche extends OrdenImpresion {
    public enum Tamanio { A3, A2 }
    public enum Acabado { MATE, BRILLANTE }

    private Tamanio tamanio;
    private Acabado acabado;

    public Afiche(int id, String codigo, String descripcion, int cantidadCopias, String estado,
                  String referenciaCliente, Tamanio tamanio, Acabado acabado) {
        super(id, codigo, descripcion, cantidadCopias, estado, referenciaCliente);
        this.tamanio = tamanio;
        this.acabado = acabado;
    }

    public Tamanio getTamanio() { return tamanio; }
    public void setTamanio(Tamanio tamanio) { this.tamanio = tamanio; }
    public Acabado getAcabado() { return acabado; }
    public void setAcabado(Acabado acabado) { this.acabado = acabado; }

    @Override
    public double calcularValor() {
        int tarifaTamanio = (tamanio == Tamanio.A2) ? 3500 : 2000;
        int recargo = (acabado == Acabado.BRILLANTE) ? 500 : 0;
        return getCantidadCopias() * (tarifaTamanio + recargo);
    }
    @Override public TipoOrden getTipo() { return TipoOrden.AFICHE; }
}