
package cl.duocuc.ecoprint.service;

import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.util.ArrayList;
import java.util.List;

public class GestorOrdenes {

    private final List<OrdenImpresion> ordenes = new ArrayList<>();

    public void registrarOrden(OrdenImpresion orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }

        validarLimiteOrdenes(orden.getCliente(), null);

        for (OrdenImpresion existente : ordenes) {
            if (existente.getCodigo().equals(orden.getCodigo())) {
                throw new IllegalArgumentException("El código de orden ya existe.");
            }
        }

        ordenes.add(orden);
    }

    public void validarLimiteOrdenes(Cliente cliente, OrdenImpresion ordenActual) {
        int contador = 0;

        for (OrdenImpresion orden : ordenes) {
            if (orden.getCliente().getCodigo().equals(cliente.getCodigo())
                    && orden != ordenActual) {
                contador++;
            }
        }

        if (contador >= 5) {
            throw new IllegalArgumentException(
                    "El cliente ya tiene el máximo de 5 órdenes registradas."
            );
        }
    }

    public List<OrdenImpresion> obtenerOrdenes() {
        return new ArrayList<>(ordenes);
    }
}
