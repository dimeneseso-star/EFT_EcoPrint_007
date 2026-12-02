package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.util.List;

public interface OrdenDAO {

    List<OrdenImpresion> obtenerTodos();

    OrdenImpresion obtenerPorCodigo(String codigo);

    /** Inserta la orden (y los datos de su subtipo) y le asigna el id generado. */
    void insertar(OrdenImpresion orden);

    void actualizar(OrdenImpresion orden);

    void eliminar(int id);

    /** Cuenta las órdenes de un cliente, sin contar la orden indicada (0 = no excluir ninguna). */
    int contarPorCliente(int clienteId, int excluirOrdenId);
}
