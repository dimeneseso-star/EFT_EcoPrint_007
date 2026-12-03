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

/**
 * Punto único de acceso a los datos para los controladores. Depende solo de las
 * interfaces DAO (se inyectan en el constructor) y aplica las reglas de negocio
 * que requieren consultar la base: códigos únicos, cliente guardado y límite R2.
 */
public class EcoPrintRepository {

    public static final int MAX_ORDENES_POR_CLIENTE = 5;

    private final ClienteDAO clienteDAO;
    private final OrdenDAO ordenDAO;

    public EcoPrintRepository(ClienteDAO clienteDAO, OrdenDAO ordenDAO) {
        this.clienteDAO = clienteDAO;
        this.ordenDAO = ordenDAO;
    }

    // ---------------------------------------------------------------- clientes

    public List<Cliente> listarClientes() {
        return clienteDAO.obtenerTodos();
    }

    /** Guarda un cliente nuevo (queda con su id asignado). */
    public Cliente registrarCliente(Cliente cliente) {
        if (clienteDAO.obtenerPorCodigo(cliente.getCodigo()) != null) {
            throw new ValidacionException("Ya existe un cliente con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);
        return cliente;
    }

    // ----------------------------------------------------------------- órdenes

    public List<OrdenImpresion> listarOrdenes() {
        return ordenDAO.obtenerTodos();
    }

    /** Búsqueda por texto: coincide con el código de la orden o con el nombre del cliente. */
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

    /** Sobrecarga: todas las órdenes de un cliente. */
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
        // R2: solo se revisa el límite si cambió el cliente, sin contar la orden editada.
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

    /** Suma polimórfica: cada orden calcula su valor según su tipo. */
    public static int calcularTotal(Collection<? extends OrdenImpresion> ordenes) {
        int total = 0;
        for (OrdenImpresion orden : ordenes) {
            total += orden.calcularValor();
        }
        return total;
    }
}
