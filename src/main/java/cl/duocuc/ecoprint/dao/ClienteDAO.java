package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.model.Cliente;

import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos();

    Cliente obtenerPorId(int id);

    Cliente obtenerPorCodigo(String codigo);

    /** Inserta el cliente y le asigna el id generado por la base. */
    void insertar(Cliente cliente);

    void actualizar(Cliente cliente);

    void eliminar(int id);
}
