package datos;

import config.ConexionBD;
import modelos.Usuario;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.UUID;

public class UsuarioDAO {

    public String hashearPassword(String passwordPlano) {
        try {
            //Calcula el hash SHA-256 en hexadecimal a partir de la contraseña
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(passwordPlano.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al hashear contraseña", e);
        }
    }


    //genera el codigo de contacto
    public String generarCodigoContacto() {
        String base = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "USR-" + base;
    }

    public void registrarUsuario(String nombre, String correo, String passwordPlano) throws SQLException {
        String sqlUsuario = "INSERT INTO usuarios (nombre, correo, contrasena_hash, codigo_contacto) VALUES (?, ?, ?, ?)";
        String sqlPerfil = "INSERT INTO perfiles (id_usuario) VALUES (?)";

        String hash = hashearPassword(passwordPlano);
        String codigo = generarCodigoContacto();

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement psUsuario = conn.prepareStatement(sqlUsuario, Statement.RETURN_GENERATED_KEYS)) {

            psUsuario.setString(1, nombre);
            psUsuario.setString(2, correo);
            psUsuario.setString(3, hash);
            psUsuario.setString(4, codigo);

            psUsuario.executeUpdate();

            //Obtiene el id_usuario y lo inserta en perfiles
            try (ResultSet keys = psUsuario.getGeneratedKeys()) {
                if (keys.next()) {
                    int idGenerado = keys.getInt(1);
                    try (PreparedStatement psPerfil = conn.prepareStatement(sqlPerfil)) {
                        psPerfil.setInt(1, idGenerado);
                        psPerfil.executeUpdate();
                    }
                }
            }

        } catch (SQLException e) {
            //EL error 23000 marca cuando se viola una restriccion de integridad
            if ("23000".equals(e.getSQLState())) {
                throw new SQLException("Ya existe un usuario con ese correo.", e);
            }
            throw new SQLException("Error al registrar el usuario.", e);
        }
    }
    public Usuario iniciarSesion(String correo, String passwordPlano) throws SQLException{
        // consulta las columnas necesarias del usuario
        String sql = "SELECT id_usuario, nombre, correo, contrasena_hash, codigo_contacto, fecha_registro "+ "FROM usuarios WHERE correo = ?";

        //hashea la contraseña ingresada para compararla con la que esta guardad
        String hashIngrasado = hashearPassword(passwordPlano);

        try(Connection conn = ConexionBD.getConexion();
        PreparedStatement ps = conn.prepareStatement(sql)){

            ps.setString(1, correo);

            try(ResultSet rs = ps.executeQuery()) {
                 // si rs.next es false el correo no existe
                if (!rs.next()){
                    throw new SQLException("Contraseña incorrecta.");
                }

                String hashGuardado = rs.getString("contrasena_hash");
                if (!hashGuardado.equals(hashIngrasado)){
                    throw new SQLException("Contraseña incorrecta.");

                }
                int idUsuario = rs.getInt("id_usuario");
                String nombre = rs.getString("nombre");
                String codigoContacto = rs.getString("codigo_contacto");
                Timestamp ts = rs.getTimestamp("fecha_registro");
                LocalDateTime fechaRegistro = (ts != null) ? ts.toLocalDateTime() : null;

                return new Usuario(
                        idUsuario,
                        nombre,
                        correo,
                        hashGuardado,
                        codigoContacto,
                        fechaRegistro
                );
            }
        }catch (SQLException e) {
            if (e.getMessage() != null &&
                    (e.getMessage().startsWith("No existe") || e.getMessage().startsWith("Contraseña"))) {
                throw e;
            }
            throw new SQLException("Error al consultar el usuario en la base de datos.", e);
        }
    }
    public boolean eliminarUsuario(int idUsuario) throws SQLException {
        String sql = "DELETE FROM usuarios WHERE id_usuario = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al eliminar la cuenta del usuario.", e);
        }
    }
}
