package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.util.List;

public interface OrdenDAO {

    List<OrdenImpresion> obtenerTodos();

    OrdenImpresion obtenerPorCodigo(String codigo);

    void insertar(OrdenImpresion orden);

    void actualizar(OrdenImpresion orden);

    void eliminar(int id);

    int contarPorCliente(int clienteId, int excluirOrdenId);
}
