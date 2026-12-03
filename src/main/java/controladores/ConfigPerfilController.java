package controladores;

import config.Sesion;
import datos.PerfilDAO;
import datos.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import modelos.Perfil;
import modelos.Usuario;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.util.Optional;

public class ConfigPerfilController {

    @FXML
    private ImageView previewFoto;

    @FXML
    private TextArea descripcionArea;

    @FXML
    private TextField redesField;

    @FXML
    private Label estadoLabel;

    private final PerfilDAO perfilDAO = new PerfilDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Perfil perfilActual;
    private byte[] nuevaFotoBytes;
    private String nuevaFotoTipo;

    @FXML
    public void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            estadoLabel.setText("No hay sesión activa.");
            return;
        }

        try {
            perfilActual = perfilDAO.obtenerPorIdUsuario(usuario.getIdUsuario());
            if (perfilActual != null) {
                descripcionArea.setText(perfilActual.getBiografia() != null ? perfilActual.getBiografia() : "");
                redesField.setText(perfilActual.getRedes() != null ? perfilActual.getRedes() : "");
                if (perfilActual.getFotoPerfil() != null && perfilActual.getFotoPerfil().length > 0) {
                    previewFoto.setImage(new Image(new ByteArrayInputStream(perfilActual.getFotoPerfil())));
                }
            }
        } catch (SQLException e) {
            estadoLabel.setText("Error al cargar datos: " + e.getMessage());
        }
    }

    @FXML
    private void seleccionarFoto() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir imagen de perfil");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) previewFoto.getScene().getWindow();
        File archivo = selector.showOpenDialog(stage);
        if (archivo == null) {
            return;
        }

        try {
            nuevaFotoBytes = Files.readAllBytes(archivo.toPath());
            String nombre = archivo.getName().toLowerCase();
            nuevaFotoTipo = nombre.endsWith(".png") ? "image/png" : "image/jpeg";
            previewFoto.setImage(new Image(archivo.toURI().toString()));
            estadoLabel.setText("Imagen lista. Pulsa Guardar para aplicar.");
        } catch (IOException e) {
            estadoLabel.setText("Error al leer imagen: " + e.getMessage());
        }
    }

    @FXML
    private void guardarPerfil() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null || perfilActual == null) {
            estadoLabel.setText("No hay perfil cargado.");
            return;
        }

        String descripcion = descripcionArea.getText() != null ? descripcionArea.getText().trim() : "";
        String redes = redesField.getText() != null ? redesField.getText().trim() : "";

        perfilActual.setBiografia(descripcion);
        perfilActual.setRedes(redes);

        try {
            perfilDAO.actualizarDatos(perfilActual);
            if (nuevaFotoBytes != null) {
                perfilDAO.actualizarFoto(usuario.getIdUsuario(), nuevaFotoBytes, nuevaFotoTipo);
                perfilActual.setFotoPerfil(nuevaFotoBytes);
                nuevaFotoBytes = null;
            }
            estadoLabel.setText("Cambios guardados.");
        } catch (SQLException e) {
            estadoLabel.setText("Error al guardar: " + e.getMessage());
        }
    }

    @FXML
    private void eliminarCuenta() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            estadoLabel.setText("No hay sesión activa.");
            return;
        }

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Eliminar cuenta");
        alerta.setHeaderText("¿Seguro que deseas eliminar tu cuenta?");

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isEmpty() || resultado.get() != ButtonType.OK) {
            return;
        }

        try {
            boolean eliminada = usuarioDAO.eliminarUsuario(usuario.getIdUsuario());
            if (!eliminada) {
                estadoLabel.setText("No se pudo eliminar la cuenta.");
                return;
            }

            Sesion.setUsuarioActual(null);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) previewFoto.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (SQLException e) {
            estadoLabel.setText("Error en base de datos al eliminar cuenta: " + e.getMessage());
        } catch (IOException e) {
            estadoLabel.setText("Cuenta eliminada, pero error al cargar la pantalla de inicio: " + e.getMessage());
        }
    }

    @FXML
    private void volverPerfil() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/perfil.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) previewFoto.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            estadoLabel.setText("Error al volver al perfil: " + e.getMessage());
        }
    }
}