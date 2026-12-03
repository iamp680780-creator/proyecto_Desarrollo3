package controladores;

import config.Sesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    @FXML
    private Label estadoConexionLabel;


    @FXML
    public void initialize() {
        if (Sesion.getUsuarioActual() != null) {
            estadoConexionLabel.setText("Conectado como: " + Sesion.getUsuarioActual().getNombre()
                    + " (en el foro apareces como Anónimo)");
        }
    }

    @FXML
    private void onIrPerfil() {
        cambiarVista("/vistas/perfil.fxml", "Perfil");
    }

    @FXML
    private void onCerrarSesion() {
        Sesion.cerrarSesion();
        cambiarVista("/vistas/login.fxml", "Iniciar sesión / Registro");
    }

    private void cambiarVista(String rutaFxml, String titulo) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(rutaFxml));
            Parent root = loader.load();
            Stage stage = (Stage) estadoConexionLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.show();
        } catch (IOException e) {
            estadoConexionLabel.setText("Error al cambiar de vista: " + e.getMessage());
        }
    }
}