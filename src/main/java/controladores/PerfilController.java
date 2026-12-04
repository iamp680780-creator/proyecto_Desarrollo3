package controladores;

import config.Sesion;
import datos.PerfilDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modelos.Perfil;
import modelos.Usuario;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.SQLException;

public class PerfilController {

    @FXML
    private ImageView FotoPerfil;

    @FXML
    private TextField DescripcionPerfil;

    @FXML
    private TextField RedesPerfil;

    @FXML
    private Label estadoPerfilLabel;

    private final PerfilDAO perfilDAO = new PerfilDAO();

    @FXML
    public void initialize() {
        Usuario usuario = Sesion.getUsuarioActual();
        if (usuario == null) {
            if (estadoPerfilLabel != null) {
                estadoPerfilLabel.setText("No hay sesión activa.");
            }
            return;
        }

        cargarPerfil(usuario.getIdUsuario());
    }

    private void cargarPerfil(int idUsuario) {
        try {
            Perfil perfil = perfilDAO.obtenerPorIdUsuario(idUsuario);
            if (perfil != null) {
                if (DescripcionPerfil != null) {
                    DescripcionPerfil.setText(perfil.getBiografia() != null ? perfil.getBiografia() : "");
                }
                if (RedesPerfil != null) {
                    RedesPerfil.setText(perfil.getRedes() != null ? perfil.getRedes() : "");
                }
                if (perfil.getFotoPerfil() != null && perfil.getFotoPerfil().length > 0 && FotoPerfil != null) {
                    FotoPerfil.setImage(new Image(new ByteArrayInputStream(perfil.getFotoPerfil())));
                }
            }
        } catch (SQLException e) {
            if (estadoPerfilLabel != null) {
                estadoPerfilLabel.setText("Error al cargar perfil: " + e.getMessage());
            }
        }
    }

    @FXML
    private void abrirConfiguracion() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/ConfigPerfil.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) FotoPerfil.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            if (estadoPerfilLabel != null) {
                estadoPerfilLabel.setText("Error al abrir configuración: " + e.getMessage());
            }
        }
    }

    @FXML
    private void VolverInicio() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/principal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) RedesPerfil.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        }catch (IOException e) {
            RedesPerfil.setText("Error al cambiar de vista: " + e.getMessage());
        }
    }
}