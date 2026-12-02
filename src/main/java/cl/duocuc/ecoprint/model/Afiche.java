package cl.duocuc.ecoprint.model;

import cl.duocuc.ecoprint.exception.ValidacionException;

public class Afiche extends OrdenImpresion {

    public enum Tamanio {
        A3("A3", 2000),
        A2("A2", 3500);

        private final String etiqueta;
        private final int tarifa;

        Tamanio(String etiqueta, int tarifa) {
            this.etiqueta = etiqueta;
            this.tarifa = tarifa;
        }

        public int getTarifa() {
            return tarifa;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public enum Acabado {
        MATE("Mate", 0),
        BRILLANTE("Brillante", 500);

        private final String etiqueta;
        private final int recargo;

        Acabado(String etiqueta, int recargo) {
            this.etiqueta = etiqueta;
            this.recargo = recargo;
        }

        public int getRecargo() {
            return recargo;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private Tamanio tamanio;
    private Acabado acabado;

    /** Reconstruye un afiche existente (desde la BD). */
    public Afiche(int id, String codigo, String descripcion, int cantidadCopias, Estado estado,
                  Cliente cliente, Tamanio tamanio, Acabado acabado) {
        super(id, codigo, descripcion, cantidadCopias, estado, cliente);
        setTamanio(tamanio);
        setAcabado(acabado);
    }

    /** Afiche nuevo: queda en estado Pendiente. */
    public Afiche(String codigo, String descripcion, int cantidadCopias, Cliente cliente,
                  Tamanio tamanio, Acabado acabado) {
        super(codigo, descripcion, cantidadCopias, cliente);
        setTamanio(tamanio);
        setAcabado(acabado);
    }

    public Tamanio getTamanio() {
        return tamanio;
    }

    public Acabado getAcabado() {
        return acabado;
    }

    public final void setTamanio(Tamanio tamanio) {
        if (tamanio == null) {
            throw new ValidacionException("Debe seleccionar el tamaño del afiche (A3 o A2).");
        }
        this.tamanio = tamanio;
    }

    public final void setAcabado(Acabado acabado) {
        if (acabado == null) {
            throw new ValidacionException("Debe seleccionar el acabado del afiche (mate o brillante).");
        }
        this.acabado = acabado;
    }

    @Override
    public int calcularValor() {
        return getCantidadCopias() * (tamanio.getTarifa() + acabado.getRecargo());
    }

    @Override
    public TipoOrden getTipo() {
        return TipoOrden.AFICHE;
    }

    @Override
    public String obtenerResumen() {
        return String.format("Afiche %s: tamaño %s, acabado %s, %d copias. Cliente: %s. Total: %s",
                getCodigo(), tamanio, acabado, getCantidadCopias(),
                getCliente().getNombre(), formatearPesos(calcularValor()));
    }
}