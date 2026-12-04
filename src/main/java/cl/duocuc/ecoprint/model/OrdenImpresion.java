package cl.duocuc.ecoprint.model;

import cl.duocuc.ecoprint.exception.ValidacionException;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public abstract class OrdenImpresion implements Resumible {

    public enum TipoOrden {
        DOCUMENTO("Documento"),
        AFICHE("Afiche");

        private final String etiqueta;

        TipoOrden(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    public static final int DESCRIPCION_MAX = 255;
    public static final int COPIAS_MIN = 1;
    public static final int COPIAS_MAX = 100;
    private static final Pattern FORMATO_CODIGO = Pattern.compile("IMP-\\d{4}");

    private int id;
    private final String codigo;   // inmutable después del registro (C5)
    private String descripcion;
    private int cantidadCopias;
    private Estado estado;
    private Cliente cliente;

    /** Constructor completo: reconstruye una orden existente (por ejemplo, desde la BD). */
    protected OrdenImpresion(int id, String codigo, String descripcion, int cantidadCopias,
                             Estado estado, Cliente cliente) {
        this.id = id;
        this.codigo = validarCodigo(codigo);
        setDescripcion(descripcion);
        setCantidadCopias(cantidadCopias);
        setEstado(estado);
        setCliente(cliente);
    }

    /** Constructor para una orden nueva: sin id y siempre en estado Pendiente (C6). */
    protected OrdenImpresion(String codigo, String descripcion, int cantidadCopias, Cliente cliente) {
        this(0, codigo, descripcion, cantidadCopias, Estado.PENDIENTE, cliente);
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || !FORMATO_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException(
                    "El código de la orden debe tener el formato IMP-0001 (IMP- y cuatro dígitos).");
        }
        return codigo.trim();
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCantidadCopias() {
        return cantidadCopias;
    }

    public Estado getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Los setters son final porque el constructor los invoca para validar.
    public final void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionException("La descripción de la orden es obligatoria.");
        }
        if (descripcion.trim().length() > DESCRIPCION_MAX) {
            throw new ValidacionException(
                    "La descripción no puede superar los " + DESCRIPCION_MAX + " caracteres.");
        }
        this.descripcion = descripcion.trim();
    }

    public final void setCantidadCopias(int cantidadCopias) {
        if (cantidadCopias < COPIAS_MIN || cantidadCopias > COPIAS_MAX) {
            throw new ValidacionException("La cantidad de copias debe estar entre "
                    + COPIAS_MIN + " y " + COPIAS_MAX + ".");
        }
        this.cantidadCopias = cantidadCopias;
    }

    public final void setEstado(Estado estado) {
        if (estado == null) {
            throw new ValidacionException("Debe seleccionar un estado para la orden.");
        }
        this.estado = estado;
    }

    public final void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new ValidacionException("La orden debe pertenecer a un cliente.");
        }
        this.cliente = cliente;
    }

    /** Costo total en pesos chilenos. Cada subtipo lo redefine (C2). */
    public abstract int calcularValor();

    /** Discriminador para persistir y reconstruir el subtipo correcto. */
    public abstract TipoOrden getTipo();

    public static String formatearPesos(int monto) {
        return "$" + NumberFormat.getIntegerInstance(Locale.of("es", "CL")).format(monto);
    }

    @Override
    public boolean equals(Object otra) {
        if (this == otra) {
            return true;
        }
        if (!(otra instanceof OrdenImpresion)) {
            return false;
        }
        return codigo.equals(((OrdenImpresion) otra).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}