package modelos;

public class Perfil {
    private int idPerfil;
    private int idUsuario;
    private String biografia;
    private String carrera;
    private int semestre;
    private byte[] fotoPerfil;
    private String fotoTipo;

    public Perfil() {
    }

    public Perfil(int idPerfil, int idUsuario, String biografia, String carrera,
                  int semestre, byte[] fotoPerfil, String fotoTipo) {
        this.idPerfil = idPerfil;
        this.idUsuario = idUsuario;
        this.biografia = biografia;
        this.carrera = carrera;
        this.semestre = semestre;
        this.fotoPerfil = fotoPerfil;
        this.fotoTipo = fotoTipo;
    }

    public int getIdPerfil() {
        return idPerfil;
    }

    public void setIdPerfil(int idPerfil) {
        this.idPerfil = idPerfil;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getBiografia() {
        return biografia;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public int getSemestre() {
        return semestre;
    }

    public void setSemestre(int semestre) {
        this.semestre = semestre;
    }

    public byte[] getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(byte[] fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public String getFotoTipo() {
        return fotoTipo;
    }

    public void setFotoTipo(String fotoTipo) {
        this.fotoTipo = fotoTipo;
    }
}
