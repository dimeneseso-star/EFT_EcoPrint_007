package cl.duocuc.ecoprint.model;

public abstract class OrdenImpresion {
    public enum TipoOrden { DOCUMENTO, AFICHE }
    private int id;
    private String codigo;
    private String descripcion;
    private int cantidadCopias;
    private String estado;
    private String referenciaCliente;

    protected OrdenImpresion(int id,String codigo, String descripcion, int cantidadCopias,
                             String estado, String referenciaCliente) {
        this.id = id;
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadCopias = cantidadCopias;
        this.estado = estado;
        this.referenciaCliente = referenciaCliente;
    }
    public int getId(){return id;}
    public String getCodigo() { return codigo; }
    public String getDescripcion() { return descripcion; }
    public int getCantidadCopias() { return cantidadCopias; }
    public String getEstado() { return estado; }
    public String getReferenciaCliente() { return referenciaCliente; }

    public void setId(int id) {this.id=id;}
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public void setCantidadCopias(int cantidadCopias) { this.cantidadCopias = cantidadCopias; }
    public void setEstado(String estado) { this.estado = estado; }
    public void setReferenciaCliente(String referenciaCliente) { this.referenciaCliente = referenciaCliente; }

    public abstract double calcularValor();
    public abstract TipoOrden getTipo();
}
