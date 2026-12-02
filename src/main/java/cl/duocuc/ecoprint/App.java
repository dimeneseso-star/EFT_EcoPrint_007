package cl.duocuc.ecoprint;

import cl.duocuc.ecoprint.controller.MainController;
import cl.duocuc.ecoprint.dao.ClienteDAO;
import cl.duocuc.ecoprint.dao.ClienteMySqlDAO;
import cl.duocuc.ecoprint.dao.OrdenMySqlDAO;
import cl.duocuc.ecoprint.repository.EcoPrintRepository;
import cl.duocuc.ecoprint.view.Vistas;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Clase de inicio: arma el Repository (inyectando los DAO) y carga la vista principal. */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        ClienteDAO clienteDAO = new ClienteMySqlDAO();
        EcoPrintRepository repositorio = new EcoPrintRepository(clienteDAO, new OrdenMySqlDAO(clienteDAO));

        FXMLLoader loader = Vistas.cargador("main-view.fxml");
        Parent raiz = loader.load();
        MainController controlador = loader.getController();
        controlador.setRepositorio(repositorio);

        Scene escena = new Scene(raiz, 980, 640);
        Vistas.aplicarEstilos(escena);
        stage.setTitle("EcoPrint | Gestión de órdenes de impresión");
        stage.setMinWidth(820);
        stage.setMinHeight(520);
        stage.setScene(escena);
        stage.show();
    }
}
