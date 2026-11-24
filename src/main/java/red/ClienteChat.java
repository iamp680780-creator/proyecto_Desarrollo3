package red;

import modelos.Mensaje;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class ClienteChat {
    //se usara usuario, arma el mensaje y lo manda a traves de DatagramPacket y el servidor lo recibe con Datagramsocket
    private DatagramSocket socket;
    private InetAddress direccionServer;
    private int puertoservidor;

    public ClienteChat(String host, int puertoservidor) throws SocketException, UnknownHostException {
        this.socket = new DatagramSocket();
        this.direccionServer = InetAddress.getByName(host);
        this.puertoservidor = puertoservidor;

    }

    public void enviarMensaje(Mensaje mensaje) throws IOException{
        if (mensaje == null){
            return;
        }

        String textoPlano = mensaje.getEmisor()
                + "|||" + mensaje.getContenido()
                + "|||" + mensaje.getHora();

        byte[] datos = textoPlano.getBytes(StandardCharsets.UTF_8);

        DatagramPacket paquete = new DatagramPacket(datos, datos.length, direccionServer, puertoservidor);

        socket.send(paquete);
    }
    public void cerrar(){
        if (socket != null & !socket.isClosed())
            socket.close();
    }
}
