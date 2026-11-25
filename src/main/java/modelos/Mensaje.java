package modelos;

import java.time.LocalDateTime;

public class Mensaje {
    private int idMensaje;
    private String emisor;
    private String contenido;
    private LocalDateTime hora;

    public Mensaje() {
    }

    public Mensaje(int idMensaje, String emisor, String contenido, LocalDateTime hora) {
        this.idMensaje = idMensaje;
        this.emisor = emisor;
        this.contenido = contenido;
        this.hora = hora;
    }

    public int getIdMensaje() {
        return idMensaje;
    }

    public void setIdMensaje(int idMensaje) {
        this.idMensaje = idMensaje;
    }

    public String getEmisor() {
        return emisor;
    }

    public void setEmisor(String emisor) {
        this.emisor = emisor;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getHora() {
        return hora;
    }

    public void setHora(LocalDateTime hora) {
        this.hora = hora;
    }
}
