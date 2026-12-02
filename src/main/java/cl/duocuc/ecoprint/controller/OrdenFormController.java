package cl.duocuc.ecoprint.controller;

import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.exception.ValidacionException;
import cl.duocuc.ecoprint.model.Afiche;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.model.Documento;
import cl.duocuc.ecoprint.model.Estado;
import cl.duocuc.ecoprint.model.OrdenImpresion;
import cl.duocuc.ecoprint.model.OrdenImpresion.TipoOrden;
import cl.duocuc.ecoprint.repository.EcoPrintRepository;
import cl.duocuc.ecoprint.view.Vistas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/** Vista secundaria: registrar una orden nueva o editar una existente (RF1, RF4, RF6). */
public class OrdenFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<TipoOrden> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtCopias;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private Node boxDocumento;
    @FXML private TextField txtPaginas;
    @FXML private ComboBox<Documento.Modalidad> cmbModalidad;
    @FXML private Node boxAfiche;
    @FXML private ComboBox<Afiche.Tamanio> cmbTamanio;
    @FXML private ComboBox<Afiche.Acabado> cmbAcabado;
    @FXML private Label lblError;

    private EcoPrintRepository repositorio;
    private OrdenImpresion original;   // null = orden nueva
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoOrden.values()));
        cmbModalidad.setItems(FXCollections.observableArrayList(Documento.Modalidad.values()));
        cmbTamanio.setItems(FXCollections.observableArrayList(Afiche.Tamanio.values()));
        cmbAcabado.setItems(FXCollections.observableArrayList(Afiche.Acabado.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cmbTipo.valueProperty().addListener((observado, anterior, actual) -> actualizarCamposPorTipo());
    }

    /** Recibe el repositorio y la orden a editar (o null para una nueva). */
    public void iniciar(EcoPrintRepository repositorio, OrdenImpresion orden) {
        this.repositorio = repositorio;
        this.original = orden;
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(repositorio.listarClientes()));
        } catch (PersistenciaException e) {
            lblError.setText("No se pudieron cargar los clientes: " + e.getMessage());
        }

        if (orden == null) {
            lblTitulo.setText("Nueva orden de impresión");
            cmbTipo.getSelectionModel().selectFirst();
            cmbEstado.setValue(Estado.PENDIENTE);   // C6: toda orden nueva inicia Pendiente
            cmbEstado.setDisable(true);
        } else {
            lblTitulo.setText("Editar orden " + orden.getCodigo());
            cmbTipo.setValue(orden.getTipo());
            cmbTipo.setDisable(true);
            txtCodigo.setText(orden.getCodigo());
            txtCodigo.setDisable(true);               // RF4: el código queda bloqueado
            txtDescripcion.setText(orden.getDescripcion());
            txtCopias.setText(String.valueOf(orden.getCantidadCopias()));
            cmbCliente.setValue(orden.getCliente());
            cmbEstado.setValue(orden.getEstado());
            if (orden instanceof Documento documento) {
                txtPaginas.setText(String.valueOf(documento.getNumeroPaginas()));
                cmbModalidad.setValue(documento.getModalidad());
            } else if (orden instanceof Afiche afiche) {
                cmbTamanio.setValue(afiche.getTamanio());
                cmbAcabado.setValue(afiche.getAcabado());
            }
        }
        actualizarCamposPorTipo();
    }

    public boolean isGuardado() {
        return guardado;
    }

    /** RF6: solo se habilitan los campos del tipo elegido. */
    private void actualizarCamposPorTipo() {
        boolean documento = cmbTipo.getValue() == TipoOrden.DOCUMENTO;
        boxDocumento.setDisable(!documento);
        boxAfiche.setDisable(documento);
    }

    @FXML
    private void onNuevoCliente() {
        try {
            FXMLLoader loader = Vistas.cargador("cliente-form.fxml");
            Parent raiz = loader.load();
            ClienteFormController controlador = loader.getController();
            controlador.iniciar(repositorio);

            Stage dialogo = Vistas.ventanaModal(ventana(), raiz, "Nuevo cliente");
            dialogo.showAndWait();

            Cliente nuevo = controlador.getClienteCreado();
            if (nuevo != null) {
                cmbCliente.getItems().add(nuevo);
                cmbCliente.setValue(nuevo);
            }
        } catch (IOException e) {
            Vistas.mostrar(Alert.AlertType.ERROR, ventana(), "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            OrdenImpresion orden = crearDesdeFormulario();
            if (original == null) {
                repositorio.registrarOrden(orden);
            } else {
                repositorio.actualizarOrden(orden);
            }
            guardado = true;   // solo después de confirmar la persistencia
            ventana().close();
        } catch (ValidacionException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        ventana().close();
    }

    /** Lee solo los campos habilitados del tipo elegido (RF6). */
    private OrdenImpresion crearDesdeFormulario() {
        Cliente cliente = cmbCliente.getValue();
        if (cliente == null) {
            throw new ValidacionException("Seleccione un cliente existente o registre uno nuevo.");
        }
        String descripcion = txtDescripcion.getText();
        int copias = leerEntero(txtCopias.getText(), "La cantidad de copias");
        TipoOrden tipo = cmbTipo.getValue();

        if (tipo == TipoOrden.DOCUMENTO) {
            int paginas = leerEntero(txtPaginas.getText(), "El número de páginas");
            Documento.Modalidad modalidad = cmbModalidad.getValue();
            if (original == null) {
                return new Documento(txtCodigo.getText(), descripcion, copias, cliente, paginas, modalidad);
            }
            return new Documento(original.getId(), original.getCodigo(), descripcion, copias,
                    cmbEstado.getValue(), cliente, paginas, modalidad);
        }

        Afiche.Tamanio tamanio = cmbTamanio.getValue();
        Afiche.Acabado acabado = cmbAcabado.getValue();
        if (original == null) {
            return new Afiche(txtCodigo.getText(), descripcion, copias, cliente, tamanio, acabado);
        }
        return new Afiche(original.getId(), original.getCodigo(), descripcion, copias,
                cmbEstado.getValue(), cliente, tamanio, acabado);
    }

    private static int leerEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException(campo + " debe ser un número entero.");
        }
    }

    private Stage ventana() {
        return (Stage) lblTitulo.getScene().getWindow();
    }
}
