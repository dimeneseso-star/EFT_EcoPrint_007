package cl.duocuc.ecoprint.controller;

import cl.duocuc.ecoprint.exception.PersistenciaException;
import cl.duocuc.ecoprint.exception.ValidacionException;
import cl.duocuc.ecoprint.model.Cliente;
import cl.duocuc.ecoprint.repository.EcoPrintRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/** Vista secundaria para registrar un cliente durante el ingreso de una orden. */
public class ClienteFormController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtCorreo;
    @FXML private Label lblError;

    private EcoPrintRepository repositorio;
    private Cliente clienteCreado;

    public void iniciar(EcoPrintRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** Cliente guardado, o null si el usuario canceló. */
    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            Cliente cliente = new Cliente(txtCodigo.getText(), txtNombre.getText(), txtCorreo.getText());
            repositorio.registrarCliente(cliente);
            clienteCreado = cliente;
            ventana().close();
        } catch (ValidacionException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        ventana().close();
    }

    private Stage ventana() {
        return (Stage) txtCodigo.getScene().getWindow();
    }
}
