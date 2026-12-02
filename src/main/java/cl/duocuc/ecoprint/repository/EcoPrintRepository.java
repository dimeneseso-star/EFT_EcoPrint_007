package cl.duocuc.ecoprint.repository;

import cl.duocuc.ecoprint.dao.ClienteDAO;
import cl.duocuc.ecoprint.dao.OrdenDAO;
import cl.duocuc.ecoprint.exception.ValidacionException;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.OrdenImpresion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Repository: centraliza las operaciones sobre clientes y órdenes.
 *
 * Es la única clase con la que conversan los controladores. Recibe los DAO
 * por su interfaz (inyección por constructor), así que no conoce la
 * implementación concreta (MySQL) ni escribe SQL.
 *
 * Aquí viven las reglas que dependen de lo que ya está guardado:
 * códigos duplicados, cliente existente o nuevo y el límite R2
 * (máximo 5 solicitudes por cliente, contando todos los estados).
 */
public class EcoPrintRepository {

    public static final int MAX_ORDENES_POR_CLIENTE = 5;

    private final ClienteDAO clienteDAO;
    private final OrdenDAO ordenDAO;

    public EcoPrintRepository(ClienteDAO clienteDAO, OrdenDAO ordenDAO) {
        this.clienteDAO = Objects.requireNonNull(clienteDAO, "clienteDAO");
        this.ordenDAO = Objects.requireNonNull(ordenDAO, "ordenDAO");
    }

    // ------------------------------------------------------------------
    // Clientes
    // ------------------------------------------------------------------

    public List<Cliente> listarClientes() {
        return clienteDAO.obtenerTodos();
    }

    /** Devuelve el cliente con ese código, o null si no existe. */
    public Cliente buscarCliente(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return clienteDAO.obtenerPorCodigo(codigo.trim());
    }

    /** Registra un cliente nuevo. Rechaza códigos ya existentes. */
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new ValidacionException("Debe indicar los datos del cliente.");
        }
        if (clienteDAO.obtenerPorCodigo(cliente.getCodigo()) != null) {
            throw new ValidacionException(
                    "Ya existe un cliente con el código " + cliente.getCodigo() + ".");
        }
        clienteDAO.insertar(cliente);

        // El DAO no devuelve el id generado: se lee para que el objeto quede
        // identificado como un cliente ya registrado.
        Cliente guardado = clienteDAO.obtenerPorCodigo(cliente.getCodigo());
        if (guardado != null) {
            cliente.setId(guardado.getId());
        }
    }

    // ------------------------------------------------------------------
    // Consultas de órdenes
    // ------------------------------------------------------------------

    public List<OrdenImpresion> listarOrdenes() {
        return ordenDAO.obtenerTodos();
    }

    /** Búsqueda por código de orden. Devuelve null si no existe. */
    public OrdenImpresion buscar(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        return ordenDAO.obtenerPorCodigo(codigo.trim());
    }

    /** Sobrecarga: búsqueda de todas las órdenes de un cliente. */
    public List<OrdenImpresion> buscar(Cliente cliente) {
        List<OrdenImpresion> resultado = new ArrayList<>();
        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {
            if (orden.getCliente().equals(cliente)) {
                resultado.add(orden);
            }
        }
        return resultado;
    }

    /** Cantidad de solicitudes del cliente, en cualquier estado. */
    public int contarOrdenes(Cliente cliente) {
        return contarOrdenes(cliente, null);
    }

    /**
     * Sobrecarga: igual que la anterior, pero sin contar la orden indicada.
     * Se usa al editar, para no contar dos veces la solicitud que se modifica.
     */
    public int contarOrdenes(Cliente cliente, String codigoOrdenExcluida) {
        int cantidad = 0;
        for (OrdenImpresion orden : ordenDAO.obtenerTodos()) {
            boolean esDelCliente = orden.getCliente().equals(cliente);
            boolean esLaExcluida = orden.getCodigo().equals(codigoOrdenExcluida);
            if (esDelCliente && !esLaExcluida) {
                cantidad++;
            }
        }
        return cantidad;
    }

    /** Suma polimórfica: cada orden calcula su valor según su subtipo. */
    public int calcularValorTotal(Cliente cliente) {
        int total = 0;
        for (OrdenImpresion orden : buscar(cliente)) {
            total += orden.calcularValor();
        }
        return total;
    }

    // ------------------------------------------------------------------
    // Escritura de órdenes
    // ------------------------------------------------------------------

    /**
     * Registra una orden nueva. El cliente puede ser uno existente (id mayor
     * que 0) o uno nuevo (id 0), que se registra en este mismo paso.
     */
    public void registrarOrden(OrdenImpresion orden) {
        if (orden == null) {
            throw new ValidacionException("Debe indicar la orden a registrar.");
        }
        if (ordenDAO.obtenerPorCodigo(orden.getCodigo()) != null) {
            throw new ValidacionException(
                    "Ya existe una orden con el código " + orden.getCodigo() + ".");
        }
        prepararCliente(orden.getCliente(), orden.getCodigo());
        ordenDAO.insertar(orden);
    }

    /**
     * Actualiza una orden existente. El código no se modifica. Si cambia el
     * cliente, se valida el límite R2 sin contar la propia orden.
     */
    public void actualizarOrden(OrdenImpresion orden) {
        if (orden == null) {
            throw new ValidacionException("Debe indicar la orden a actualizar.");
        }
        OrdenImpresion actual = ordenDAO.obtenerPorCodigo(orden.getCodigo());
        if (actual == null) {
            throw new ValidacionException(
                    "La orden " + orden.getCodigo() + " no existe, no se puede actualizar.");
        }
        orden.setId(actual.getId());

        if (!actual.getCliente().equals(orden.getCliente())) {
            prepararCliente(orden.getCliente(), orden.getCodigo());
        }
        ordenDAO.actualizar(orden);
    }

    public void eliminarOrden(OrdenImpresion orden) {
        if (orden == null) {
            throw new ValidacionException("Debe seleccionar una orden para eliminar.");
        }
        OrdenImpresion actual = ordenDAO.obtenerPorCodigo(orden.getCodigo());
        if (actual == null) {
            throw new ValidacionException(
                    "La orden " + orden.getCodigo() + " no existe, no se puede eliminar.");
        }
        ordenDAO.eliminar(actual.getId());
    }

    // ------------------------------------------------------------------
    // Reglas internas
    // ------------------------------------------------------------------

    /**
     * Deja al cliente listo para recibir una orden: si es nuevo lo registra
     * y si ya existe valida que tenga cupo (R2).
     */
    private void prepararCliente(Cliente cliente, String codigoOrdenExcluida) {
        if (cliente.getId() == 0) {
            registrarCliente(cliente);   // cliente nuevo: sin órdenes, no aplica R2
            return;
        }
        if (clienteDAO.obtenerPorCodigo(cliente.getCodigo()) == null) {
            throw new ValidacionException(
                    "El cliente " + cliente.getCodigo() + " no está registrado.");
        }
        validarLimite(cliente, codigoOrdenExcluida);
    }

    private void validarLimite(Cliente cliente, String codigoOrdenExcluida) {
        int cantidad = contarOrdenes(cliente, codigoOrdenExcluida);
        if (cantidad >= MAX_ORDENES_POR_CLIENTE) {
            throw new ValidacionException(String.format(
                    "El cliente %s ya tiene %d solicitudes; el máximo permitido es %d.",
                    cliente, cantidad, MAX_ORDENES_POR_CLIENTE));
        }
    }
}