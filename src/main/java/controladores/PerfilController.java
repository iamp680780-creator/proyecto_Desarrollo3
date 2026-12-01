package controladores;

import config.Sesion;
import datos.PerfilDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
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

public class PerfilController {

    @FXML
    private ImageView fotoImageView;

    @FXML
    private TextField carreraField;

    @FXML
    private TextField semestreField;

    @FXML
    private TextArea biografiaArea;

    @FXML
    private Label estadoPerfilLabel;

    private final PerfilDAO perfilDAO = new PerfilDAO();
    private Perfil perfilActual;
    private byte[] nuevaFotoBytes;
    private String nuevaFotoTipo;

    @FXML
    public void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            estadoPerfilLabel.setText("No hay sesión activa.");
            return;
        }

        cargarPerfil(usuario.getIdUsuario());
    }

    private void cargarPerfil(int idUsuario) {
        try {
            perfilActual = perfilDAO.obtenerPorIdUsuario(idUsuario);
            if (perfilActual != null) {
                carreraField.setText(perfilActual.getCarrera() != null ? perfilActual.getCarrera() : "");
                semestreField.setText(String.valueOf(perfilActual.getSemestre()));
                biografiaArea.setText(perfilActual.getBiografia() != null ? perfilActual.getBiografia() : "");

                if (perfilActual.getFotoPerfil() != null && perfilActual.getFotoPerfil().length > 0 && fotoImageView != null) {
                    fotoImageView.setImage(new Image(new ByteArrayInputStream(perfilActual.getFotoPerfil())));
                }
            }
        } catch (SQLException e) {
            estadoPerfilLabel.setText("Error al cargar perfil: " + e.getMessage());
        }
    }

    @FXML
    private void seleccionarFoto() {
        FileChooser selector = new FileChooser();
        selector.setTitle("Elegir imagen de perfil");
        selector.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Imágenes", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) carreraField.getScene().getWindow();
        File archivo = selector.showOpenDialog(stage);
        if (archivo == null) {
            return;
        }

        try {
            nuevaFotoBytes = Files.readAllBytes(archivo.toPath());
            String nombreArchivo = archivo.getName().toLowerCase();
            if (nombreArchivo.endsWith(".png")) {
                nuevaFotoTipo = "image/png";
            } else {
                nuevaFotoTipo = "image/jpeg";
            }

            if (fotoImageView != null) {
                fotoImageView.setImage(new Image(archivo.toURI().toString()));
            }
            estadoPerfilLabel.setText("Imagen seleccionada. Guarda cambios para aplicar.");
        } catch (IOException e) {
            estadoPerfilLabel.setText("No se pudo leer la imagen: " + e.getMessage());
        }
    }

    @FXML
    private void guardarPerfil() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null || perfilActual == null) {
            estadoPerfilLabel.setText("No hay perfil cargado para guardar.");
            return;
        }

        String carrera = carreraField.getText() != null ? carreraField.getText().trim() : "";
        String biografia = biografiaArea.getText() != null ? biografiaArea.getText().trim() : "";
        String semestreTexto = semestreField.getText() != null ? semestreField.getText().trim() : "";

        int semestre;
        try {
            semestre = Integer.parseInt(semestreTexto);
            if (semestre < 1) {
                estadoPerfilLabel.setText("El semestre debe ser mayor o igual a 1.");
                return;
            }
        } catch (NumberFormatException e) {
            estadoPerfilLabel.setText("Ingresa un número válido en semestre.");
            return;
        }

        perfilActual.setCarrera(carrera);
        perfilActual.setSemestre(semestre);
        perfilActual.setBiografia(biografia);

        try {
            perfilDAO.actualizarDatos(perfilActual);
            if (nuevaFotoBytes != null) {
                perfilDAO.actualizarFoto(usuario.getIdUsuario(), nuevaFotoBytes, nuevaFotoTipo);
                perfilActual.setFotoPerfil(nuevaFotoBytes);
                nuevaFotoBytes = null;
            }
            estadoPerfilLabel.setText("Perfil guardado correctamente.");
        } catch (SQLException e) {
            estadoPerfilLabel.setText("Error al guardar perfil: " + e.getMessage());
        }
    }

    @FXML
    private void volverPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/principal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) carreraField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Comunidad Unison");
            stage.show();
        } catch (IOException e) {
            estadoPerfilLabel.setText("Error al volver a la pantalla principal: " + e.getMessage());
        }
    }
}