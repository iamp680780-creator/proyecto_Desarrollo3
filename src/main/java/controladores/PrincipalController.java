package controladores;

import config.Sesion;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;

public class PrincipalController {

    @FXML
    private ImageView Videojuego1;

    @FXML
    private ImageView Videojuego2;

    @FXML
    private ImageView Videojuego3;

    @FXML
    private ImageView Videojuego4;

    @FXML
    private ImageView Videojuego5;

    @FXML
    private ImageView Videojuego6;

    @FXML
    private ImageView Charla1;

    @FXML
    private ImageView Charla2;

    @FXML
    private ImageView Charla3;

    @FXML
    private ImageView Charla4;

    @FXML
    private ImageView Charla5;

    @FXML
    private ImageView Charla6;

    @FXML
    private ImageView Musica1;

    @FXML
    private ImageView Musica2;

    @FXML
    private ImageView Musica3;

    @FXML
    private ImageView Musica4;

    @FXML
    private ImageView Musica5;

    @FXML
    private ImageView Musica6;

    @FXML
    private ImageView VideojuegoExtra1;

    @FXML
    private ImageView VideojuegoExtra2;

    @FXML
    private ImageView VideojuegoExtra3;

    @FXML
    private ImageView VideojuegoExtra4;

    @FXML
    private ImageView VideojuegoExtra5;

    @FXML
    private ImageView VideojuegoExtra6;

    @FXML
    private Label estadoConexionLabel;

    @FXML
    public void initialize() {
        if (Sesion.getUsuarioActual() != null) {
            estadoConexionLabel.setText("Conectado como: " + Sesion.getUsuarioActual().getNombre()
                    + " (en el foro apareces como Anónimo)");
        }

        configurarClicImagen(Videojuego1, "Videojuegos 1");
        configurarClicImagen(Videojuego2, "Videojuegos 2");
        configurarClicImagen(Videojuego3, "Videojuegos 3");
        configurarClicImagen(Videojuego4, "Videojuegos 4");
        configurarClicImagen(Videojuego5, "Videojuegos 5");
        configurarClicImagen(Videojuego6, "Videojuegos 6");

        configurarClicImagen(Charla1, "Charla 1");
        configurarClicImagen(Charla2, "Charla 2");
        configurarClicImagen(Charla3, "Charla 3");
        configurarClicImagen(Charla4, "Charla 4");
        configurarClicImagen(Charla5, "Charla 5");
        configurarClicImagen(Charla6, "Charla 6");

        configurarClicImagen(Musica1, "Musica 1");
        configurarClicImagen(Musica2, "Musica 2");
        configurarClicImagen(Musica3, "Musica 3");
        configurarClicImagen(Musica4, "Musica 4");
        configurarClicImagen(Musica5, "Musica 5");
        configurarClicImagen(Musica6, "Musica 6");

        configurarClicImagen(VideojuegoExtra1, "Videojuegos Extra 1");
        configurarClicImagen(VideojuegoExtra2, "Videojuegos Extra 2");
        configurarClicImagen(VideojuegoExtra3, "Videojuegos Extra 3");
        configurarClicImagen(VideojuegoExtra4, "Videojuegos Extra 4");
        configurarClicImagen(VideojuegoExtra5, "Videojuegos Extra 5");
        configurarClicImagen(VideojuegoExtra6, "Videojuegos Extra 6");
    }

    private void configurarClicImagen(ImageView imagen, String sala) {
        if (imagen == null) {
            return;
        }
        imagen.setCursor(Cursor.HAND);
        imagen.setOnMouseClicked(event -> abrirChat(sala));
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

    private void abrirChat(String sala) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/chat.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) estadoConexionLabel.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            if (estadoConexionLabel != null) {
                estadoConexionLabel.setText("Error al abrir el chat: " + e.getMessage());
            }
        }
    }
}