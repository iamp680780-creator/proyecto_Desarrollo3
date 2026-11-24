package modelos;

public class Foro {
    private int idForo;
    private String titulo;
    private String descripcion;

    public Foro() {
    }

    public Foro(int idForo, String titulo, String descripcion) {
        this.idForo = idForo;
        this.titulo = titulo;
        this.descripcion = descripcion;
    }

    public int getIdForo() {
        return idForo;
    }

    public void setIdForo(int idForo) {
        this.idForo = idForo;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return titulo;
    }
}