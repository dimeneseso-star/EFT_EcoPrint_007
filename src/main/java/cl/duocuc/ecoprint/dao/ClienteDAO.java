package cl.duocuc.ecoprint.dao;

import cl.duocuc.ecoprint.model.Cliente;
import java.util.List;

public interface ClienteDAO {

    List<Cliente> obtenerTodos();

    Cliente obtenerPorCodigo(String codigo);

    void insertar(Cliente cliente);

    void actualizar(Cliente cliente);

    void eliminar(int id);
}
