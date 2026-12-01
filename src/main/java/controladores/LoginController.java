package controladores;

import config.Sesion;
import datos.UsuarioDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import modelos.Usuario;

import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    @FXML
    private TextField nombreField;

    @FXML
    private TextField correoField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label estadoLabel;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @FXML
    private void iniciarSesion() {
        String correo = correoField.getText() != null ? correoField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (correo.isEmpty() || password.isEmpty()) {
            estadoLabel.setText("Ingresa tu correo y contraseña.");
            return;
        }

        if (!correoValido(correo)) {
            estadoLabel.setText("Solo se permiten correos institucionales (@unison.mx).");
            return;
        }

        try {
            Usuario usuario = usuarioDAO.iniciarSesion(correo, password);
            Sesion.setUsuarioActual(usuario);
            estadoLabel.setText("Sesión iniciada como " + usuario.getNombre());
            abrirPrincipal();
        } catch (SQLException e) {
            estadoLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void registrarUsuario() {
        String nombre = nombreField.getText() != null ? nombreField.getText().trim() : "";
        String correo = correoField.getText() != null ? correoField.getText().trim() : "";
        String password = passwordField.getText() != null ? passwordField.getText() : "";

        if (nombre.isEmpty() || correo.isEmpty() || password.isEmpty()) {
            estadoLabel.setText("Completa nombre, correo y contraseña para registrarte.");
            return;
        }

        if (!correoValido(correo)) {
            estadoLabel.setText("El correo debe terminar en @unison.mx.");
            return;
        }

        try {
            usuarioDAO.registrarUsuario(nombre, correo, password);
            estadoLabel.setText("Usuario registrado. Ya puedes iniciar sesión.");
            passwordField.clear();
        } catch (SQLException e) {
            estadoLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        nombreField.clear();
        correoField.clear();
        passwordField.clear();
        estadoLabel.setText("");
    }

    private boolean correoValido(String correo) {
        if (correo == null) {
            return false;
        }
        String correoLimpio = correo.trim().toLowerCase();
        return correoLimpio.matches("^[a-z0-9._%+-]+@unison\\.mx$");
    }

    private void abrirPrincipal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/principal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) correoField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Foro Anónimo en Vivo");
            stage.show();
        } catch (IOException e) {
            estadoLabel.setText("Error al abrir la pantalla principal: " + e.getMessage());
        }
    }
}