package datos;

import config.ConexionBD;
import modelos.Perfil;

import java.sql.*;

public class PerfilDAO {

    public Perfil obtenerPorIdUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT id_perfil, id_usuario, biografia, carrera, semestre, foto_perfil, foto_tipo, redes " +
                "FROM perfiles WHERE id_usuario = ?";

        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }

                return new Perfil(
                        rs.getInt("id_perfil"),
                        rs.getInt("id_usuario"),
                        rs.getString("biografia"),
                        rs.getString("carrera"),
                        rs.getInt("semestre"),
                        rs.getBytes("foto_perfil"),
                        rs.getString("foto_tipo"),
                        rs.getString("redes")
                );
            }
        } catch (SQLException e) {
            throw new SQLException("Error al obtener el perfil del usuario.", e);
        }
    }


    // actualizarDatos
    public boolean actualizarDatos(Perfil perfil) throws SQLException {

        // Actualiza los campos de texto, redes y semestre para el usuario
        String sql = "UPDATE perfiles SET biografia = ?, carrera = ?, semestre = ?, redes = ? " +
                "WHERE id_usuario = ?";

        // Abrimos conexión y PreparedStatement
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Se asignan los parámetros
            ps.setString(1, perfil.getBiografia());
            ps.setString(2, perfil.getCarrera());
            ps.setInt(3, perfil.getSemestre());
            ps.setString(4, perfil.getRedes());
            ps.setInt(5, perfil.getIdUsuario());

            // Devuelve cuántas filas cambiaron
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al actualizar los datos del perfil.", e);
        }
    }



    public boolean actualizarFoto(int idUsuario, byte[] fotoPerfil, String fotoTipo) throws SQLException {
        // Actualiza la foto en la base de datos
        String sql = "UPDATE perfiles SET foto_perfil = ?, foto_tipo = ? " +
                "WHERE id_usuario = ?";
        // Abrir conexión
        try (Connection conn = ConexionBD.getConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Si hay foto, asignamos bytes y tipo; si viene null se limpian ambas columnas
            if (fotoPerfil != null) {
                ps.setBytes(1, fotoPerfil);
                ps.setString(2, fotoTipo);
            } else {
                ps.setNull(1, Types.LONGVARBINARY);
                ps.setNull(2, Types.VARCHAR);
            }
            ps.setInt(3, idUsuario);

            // Regresa true si se actualizó la fila del perfil
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new SQLException("Error al actualizar la foto de perfil.", e);
        }
    }
}