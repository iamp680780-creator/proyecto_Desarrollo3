package datos;
import config.ConexionBD;
import modelos.Usuario;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

        public class ContactoDAO {

            public Integer buscarIdUsuarioPorCodigo(String codigoContacto) throws SQLException {
                //se busca el id_usuario con el mismo codigo_contacto
                String sql = "SELECT id_usuario FROM usuarios WHERE codigo_contacto = ?";

                // abrimos conexion
                try (Connection conn = ConexionBD.getConexion();
                     PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setString(1, codigoContacto.trim());

                    try (ResultSet rs = ps.executeQuery()) {
                        //si no existe nigniun usuario con el mismo codigo se regresa null
                        if (!rs.next()) {
                            return null;
                        }
                        return rs.getInt("id_usuario");
                    }
                } catch (SQLException e) {
                    throw new SQLException("Error al buscar el usuario por código de contacto.", e);
                }
            }

            public  boolean vincularContacto(int idUsuario, int idContacto) throws SQLException{
                //Un usuario no puedo agregarse a si mismo
                if (idUsuario == idContacto){
                    throw new SQLException("No puedes agregarte a ti mismo como contacto.");
                }

                //insertamos el vinculo en contactos_vinculados
                String sql = "INSERT INTO contactos_vinculados (id_usuario, id_contacto) VALUES (?, ?)";

                // se abre la conexion

                try(Connection conn = ConexionBD.getConexion();
                    PreparedStatement ps = conn.prepareStatement(sql)){

                    ps.setInt(1, idUsuario);
                    ps.setInt(2, idContacto);

                    //indica que se inserto el vinculo
                    return ps.executeUpdate() > 0;
                }catch (SQLException e){
                    if ("23000".equals(e.getSQLState())){
                        throw new SQLException("Este contacto ya esta vinculado.", e);
                    }
                    throw new SQLException("Error al vincular el contacto.", e);

                }
            }

            public List<Usuario> listarContactosVinculados(int idUsuario) throws SQLException {

                //Unimos contactos_vinculados (cv) con usuarios (u) para obtener los datos del contacto vinculado
                String sql = "SELECT u.id_usuario, u.nombre, u.correo, u.contrasena_hash, " +
                        "u.codigo_contacto, u.fecha_registro " +
                        "FROM contactos_vinculados cv " +
                        "INNER JOIN usuarios u ON cv.id_contacto = u.id_usuario " +
                        "WHERE cv.id_usuario = ? " +
                        "ORDER BY u.nombre ASC";

                //Preparamos la lista donde guardaremos los contactos encontrados
                List<Usuario> contactos = new ArrayList<>();

                //abrimos conexion
                try(Connection conn = ConexionBD.getConexion();
                    PreparedStatement ps = conn.prepareStatement(sql)){

                    //asigna el id de la consulta
                    ps.setInt(1, idUsuario);

                    //se ejecuta la consulta
                    try (ResultSet rs = ps.executeQuery()){
                        while (rs.next()){
                            Timestamp ts = rs.getTimestamp("fecha_registro");
                            LocalDateTime fechaRegistro = (ts != null) ? ts.toLocalDateTime() : null;

                            //Se construye el objeto usuario con los datos del contacto
                            Usuario contacto = new Usuario(
                                    rs.getInt("id_usuario"),
                                    rs.getString("nombre"),
                                    rs.getString("correo"),
                                    rs.getString("contrasena_hash"),
                                    rs.getString("codigo_contacto"),
                                    fechaRegistro
                            );
                            contactos.add(contacto);
                        }
                    }
                    //Regresamos la lista
                    return contactos;
                }catch (SQLException e){
                    throw new SQLException("Error al listar los contactos vinculados", e);
                }
            }
        }
