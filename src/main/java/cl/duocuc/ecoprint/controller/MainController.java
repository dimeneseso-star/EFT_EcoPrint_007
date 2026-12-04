package cl.duocuc.ecoprint.controller;

import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.model.OrdenImpresion;
import cl.duocuc.ecoprint.repository.EcoPrintRepository;
import cl.duocuc.ecoprint.view.Vistas;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/** Vista principal: lista, búsqueda en tiempo real, edición y eliminación de órdenes. */
public class MainController {

    private static final String[] CLASES_ESTADO = {"fila-pendiente", "fila-proceso", "fila-finalizada"};

    @FXML private TextField txtBuscar;
    @FXML private TableView<OrdenImpresion> tabla;
    @FXML private TableColumn<OrdenImpresion, String> colCodigo;
    @FXML private TableColumn<OrdenImpresion, String> colTipo;
    @FXML private TableColumn<OrdenImpresion, String> colCliente;
    @FXML private TableColumn<OrdenImpresion, String> colEstado;
    @FXML private TableColumn<OrdenImpresion, Number> colValor;
    @FXML private Label lblMensaje;
    @FXML private Label lblTotal;

    private final ObservableList<OrdenImpresion> datos = FXCollections.observableArrayList();
    private EcoPrintRepository repositorio;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo().toString()));
        colCliente.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCliente().getNombre()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularValor()));
        colValor.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : OrdenImpresion.formatearPesos(valor.intValue()));
                getStyleClass().remove("celda-numerica");
                getStyleClass().add("celda-numerica");
            }
        });

        // I2: un estilo distinto de fila para cada estado.
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenImpresion orden, boolean vacia) {
                super.updateItem(orden, vacia);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacia && orden != null) {
                    getStyleClass().add(switch (orden.getEstado()) {
                        case PENDIENTE -> "fila-pendiente";
                        case EN_PROCESO -> "fila-proceso";
                        case FINALIZADA -> "fila-finalizada";
                    });
                }
            }
        });
        tabla.setItems(datos);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) ->
                lblMensaje.setText(actual == null ? "" : actual.obtenerResumen()));
        tabla.setPlaceholder(new Label("No hay órdenes para mostrar."));
        tabla.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                onEditar();
            }
        });

        // RF3: búsqueda en tiempo real, sin botón. Al limpiar el campo vuelven todas.
        txtBuscar.textProperty().addListener((observado, anterior, actual) -> cargar());
    }

    /** El repositorio se inyecta desde App (el controlador solo conoce el Repository). */
    public void setRepositorio(EcoPrintRepository repositorio) {
        this.repositorio = repositorio;
        cargar();
    }

    private void cargar() {
        if (repositorio == null) {
            return;
        }
        try {
            datos.setAll(repositorio.buscar(txtBuscar.getText()));
            lblTotal.setText(datos.size() + " órdenes · Total: "
                    + OrdenImpresion.formatearPesos(EcoPrintRepository.calcularTotal(datos)));
            lblMensaje.setText("");
        } catch (PersistenciaException e) {
            datos.clear();
            lblTotal.setText("");
            lblMensaje.setText("Error de base de datos: " + e.getMessage());
        }
    }

    @FXML
    private void onNueva() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        OrdenImpresion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Vistas.mostrar(Alert.AlertType.INFORMATION, ventana(), "Editar orden",
                    "Seleccione primero una orden de la tabla.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        OrdenImpresion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            Vistas.mostrar(Alert.AlertType.INFORMATION, ventana(), "Eliminar orden",
                    "Seleccione primero una orden de la tabla.");
            return;
        }
        boolean confirmado = Vistas.confirmar(ventana(), "Eliminar orden",
                "¿Eliminar la orden " + seleccionada.getCodigo() + " de "
                        + seleccionada.getCliente().getNombre() + "?");
        if (!confirmado) {
            return;
        }
        try {
            repositorio.eliminarOrden(seleccionada.getId());
            cargar();
            lblMensaje.setText("Orden " + seleccionada.getCodigo() + " eliminada.");
        } catch (PersistenciaException e) {
            Vistas.mostrar(Alert.AlertType.ERROR, ventana(), "No se pudo eliminar", e.getMessage());
        }
    }

    /** Abre la vista secundaria: orden nueva (null) o edición de la orden recibida. */
    private void abrirFormulario(OrdenImpresion orden) {
        try {
            FXMLLoader loader = Vistas.cargador("orden-form.fxml");
            Parent raiz = loader.load();
            OrdenFormController controlador = loader.getController();
            controlador.iniciar(repositorio, orden);

            Stage dialogo = Vistas.ventanaModal(ventana(), raiz, orden == null ? "Nueva orden" : "Editar orden");
            dialogo.showAndWait();

            if (controlador.isGuardado()) {
                cargar();
                lblMensaje.setText(orden == null ? "Orden registrada correctamente."
                        : "Orden actualizada correctamente.");
            }
        } catch (IOException e) {
            Vistas.mostrar(Alert.AlertType.ERROR, ventana(), "Error", "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private Stage ventana() {
        return (Stage) tabla.getScene().getWindow();
    }
}
