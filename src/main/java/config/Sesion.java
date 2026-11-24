package config;

import modelos.Usuario;

public class Sesion {

    private static Usuario usuarioActual;

    private Sesion(){

    }
    public static void setUsuarioActual(Usuario usuario){
        usuarioActual = usuario;
    }
    public static Usuario getUsuarioActual(){
        return  usuarioActual;
    }
    public static void cerrarSesion(){
        usuarioActual = null;
    }
}
