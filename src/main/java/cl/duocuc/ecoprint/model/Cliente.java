package cl.duocuc.ecoprint.model;

import cl.duocuc.ecoprint.exception.ValidacionException;

import java.util.Objects;
import java.util.regex.Pattern;

public class Cliente {
    public static final int NOMBRE_MAX = 100;
    public static final int CORREO_MAX = 100;

    private static final Pattern FORMATO_CODIGO = Pattern.compile("CLI-\\d{4}");
    private static final Pattern FORMATO_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private int id;
    private final String codigo;   // inmutable: identifica al cliente
    private String nombre;
    private String correo;

    /** Constructor completo: se usa al reconstruir un cliente desde la base de datos. */
    public Cliente(int id, String codigo, String nombre, String correo) {
        this.id = id;
        this.codigo = validarCodigo(codigo);
        setNombre(nombre);
        setCorreo(correo);
    }

    /** Sobrecarga para un cliente nuevo: el id lo asigna la base de datos al insertar. */
    public Cliente(String codigo, String nombre, String correo) {
        this(0, codigo, nombre, correo);
    }

    private static String validarCodigo(String codigo) {
        if (codigo == null || !FORMATO_CODIGO.matcher(codigo.trim()).matches()) {
            throw new ValidacionException(
                    "El código del cliente debe tener el formato CLI-0001 (CLI- y cuatro dígitos).");
        }
        return codigo.trim();
    }

    public int getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setId(int id) {
        this.id = id;
    }

    public final void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new ValidacionException("El nombre del cliente es obligatorio.");
        }
        if (nombre.trim().length() > NOMBRE_MAX) {
            throw new ValidacionException(
                    "El nombre del cliente no puede superar los " + NOMBRE_MAX + " caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public final void setCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ValidacionException("El correo del cliente es obligatorio.");
        }
        if (!FORMATO_CORREO.matcher(correo.trim()).matches()) {
            throw new ValidacionException(
                    "El correo del cliente no tiene un formato válido (ejemplo: nombre@dominio.cl).");
        }
        if (correo.trim().length() > CORREO_MAX) {
            throw new ValidacionException(
                    "El correo del cliente no puede superar los " + CORREO_MAX + " caracteres.");
        }
        this.correo = correo.trim();
    }

    @Override
    public boolean equals(Object otro) {
        if (this == otro) {
            return true;
        }
        if (!(otro instanceof Cliente)) {
            return false;
        }
        return codigo.equals(((Cliente) otro).codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
