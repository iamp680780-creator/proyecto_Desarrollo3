package modelos;

import java.time.LocalDateTime;

public class Publicacion {
    private int idPublicacion;
    private int idForo;
    private int idUsuario;
    private String titulo;
    private String contenido;
    private LocalDateTime fechaCreacion;

    public Publicacion() {
    }

    public Publicacion(int idPublicacion, int idForo, int idUsuario, String titulo,
                       String contenido, LocalDateTime fechaCreacion) {
        this.idPublicacion = idPublicacion;
        this.idForo = idForo;
        this.idUsuario = idUsuario;
        this.titulo = titulo;
        this.contenido = contenido;
        this.fechaCreacion = fechaCreacion;
    }

    public int getIdPublicacion() {
        return idPublicacion;
    }

    public void setIdPublicacion(int idPublicacion) {
        this.idPublicacion = idPublicacion;
    }

    public int getIdForo() {
        return idForo;
    }

    public void setIdForo(int idForo) {
        this.idForo = idForo;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}