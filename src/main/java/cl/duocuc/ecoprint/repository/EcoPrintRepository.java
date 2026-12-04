package cl.duocuc.ecoprint.repository;

import cl.duocuc.ecoprint.dao.ClienteDAO;
import cl.duocuc.ecoprint.dao.OrdenDAO;
import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.exception.ValidacionException;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class EcoPrintRepository {

    public static final int MAX_ORDENES_POR_CLIENTE = 5;

    private final ClienteDAO clienteDAO;
    private final OrdenDAO ordenDAO;

    public EcoPrintRepository(ClienteDAO clienteDAO, OrdenDAO ordenDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenDAO = ordenDAO;
    }


    public List<Cliente> listarClientes() {
        return clienteDAO.obtenerTodos();
    }

    public Cliente registrarCliente(Cliente cliente) {
        if (clienteDAO.obtenerPorCodigo(cliente.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un cliente con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
        return cliente;
    }

    public List<OrdenImpresion> listarOrdenes() {
        return ordenDAO.obtenerTodos();
    }

    public List<OrdenImpresion> buscar(String texto) {
        List<OrdenImpresion> todas = ordenDAO.obtenerTodos();
        if (texto == null || texto.isBlank()) {
            return todas;
        }
        String criterio = texto.trim().toLowerCase(Locale.ROOT);
        List<OrdenImpresion> resultado = new ArrayList<>();
        for (OrdenImpresion orden : todas) {
            boolean porCodigo = orden.getCodigo().toLowerCase(Locale.ROOT).contains(criterio);
            boolean porCliente = orden.getCliente().getNombre().toLowerCase(Locale.ROOT).contains(criterio);
            if (porCodigo || porCliente) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public List<OrdenImpresion> buscar(Cliente cliente) {
        List<OrdenImpresion> resultado = new ArrayList<>();
        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {
            if (orden.getCliente().equals(cliente)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    public void registrarOrden(OrdenImpresion orden) {
        if (orden.getCliente().getId() <= 0) {
            throw new ValidacionException(
                    "Seleccione un cliente existente o regístrelo antes de guardar la orden.");
        }
        if (ordenDAO.obtenerPorCodigo(orden.getCodigo()) != null) {
            throw new ValidacionException("Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        validarLimite(orden.getCliente(), 0);
        ordenDAO.insertar(orden);
    }

    public void actualizarOrden(OrdenImpresion orden) {
        OrdenImpresion original = ordenDAO.obtenerPorCodigo(orden.getCodigo());
        if (original == null) {
            throw new PersistenciaException("La orden " + orden.getCodigo() + " ya no existe en la base de datos.");
        }
        if (original.getCliente().getId() != orden.getCliente().getId()) {
            validarLimite(orden.getCliente(), orden.getId());
        }
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(int id) {
        ordenDAO.eliminar(id);
    }

    private void validarLimite(Cliente cliente, int excluirOrdenId) {
        if (ordenDAO.contarPorCliente(cliente.getId(), excluirOrdenId) >= MAX_ORDENES_POR_CLIENTE) {
            throw new ValidacionException("El cliente " + cliente.getNombre()
                    + " ya tiene el máximo de " + MAX_ORDENES_POR_CLIENTE + " órdenes registradas.");
        }
    }

    public static int calcularTotal(Collection<? extends OrdenImpresion> ordenes) {
        int total = 0;
        for (OrdenImpresion orden : ordenes) {
            total += orden.calcularValor();
        }
        return total;
    }
}
