package cl.duocuc.ecoprint.view;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.Objects;

/** Utilidades de vistas: carga de FXML, hoja de estilos única y diálogos. */
public final class Vistas {

    private static final String CSS = "/cl/duocuc/ecoprint/view/estilos.css";

    private Vistas() {
    }

    public static FXMLLoader cargador(String archivoFxml) {
        return new FXMLLoader(Vistas.class.getResource("/cl/duocuc/ecoprint/view/" + archivoFxml));
    }

    /** RF7: la misma hoja CSS se aplica a todas las ventanas. */
    public static void aplicarEstilos(Scene escena) {
        escena.getStylesheets().add(Objects.requireNonNull(Vistas.class.getResource(CSS)).toExternalForm());
    }

    public static void aplicarEstilos(DialogPane panel) {
        panel.getStylesheets().add(Objects.requireNonNull(Vistas.class.getResource(CSS)).toExternalForm());
    }

    /** Crea una ventana secundaria modal con los estilos aplicados. */
    public static Stage ventanaModal(Window dueno, Parent raiz, String titulo) {
        Stage ventana = new Stage();
        ventana.initOwner(dueno);
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setTitle(titulo);
        Scene escena = new Scene(raiz);
        aplicarEstilos(escena);
        ventana.setScene(escena);
        ventana.setResizable(false);
        return ventana;
    }

    public static void mostrar(Alert.AlertType tipo, Window dueno, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.initOwner(dueno);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        aplicarEstilos(alerta.getDialogPane());
        alerta.showAndWait();
    }

    public static boolean confirmar(Window dueno, String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.initOwner(dueno);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        aplicarEstilos(alerta.getDialogPane());
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }
}
