package modelos;

public class Perfil {
    private int idPerfil;
    private int idUsuario;
    private String biografia;
    private String carrera;
    private int semestre;
    private byte[] fotoPerfil;
    private String fotoTipo;
    private String redes;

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

    public Perfil(int idPerfil, int idUsuario, String biografia, String carrera,
                  int semestre, byte[] fotoPerfil, String fotoTipo, String redes) {
        this(idPerfil, idUsuario, biografia, carrera, semestre, fotoPerfil, fotoTipo);
        this.redes = redes;
    }

    public int getIdUsuario() {
        return idUsuario;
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

    public int getSemestre() {
        return semestre;
    }

    public byte[] getFotoPerfil() {
        return fotoPerfil;
    }

    public void setFotoPerfil(byte[] fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }


    public String getRedes() {
        return redes;
    }

    public void setRedes(String redes) {
        this.redes = redes;
    }
}