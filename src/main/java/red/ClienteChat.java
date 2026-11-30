package red;

import modelos.Mensaje;

import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

public class ClienteChat {
    private DatagramSocket socket;
    private InetAddress direccionServer;
    private int puertoservidor;
    private volatile boolean escuchando = false;
    private Thread hiloEscucha;

    public ClienteChat(String host, int puertoservidor) throws SocketException, UnknownHostException {
        this.socket = new DatagramSocket();
        this.direccionServer = InetAddress.getByName(host);
        this.puertoservidor = puertoservidor;

    }


    public void iniciarEscucha(Consumer<String> onMensajeRecibido) {
        if (escuchando) {
            return;
        }
        escuchando = true;

        hiloEscucha = new Thread(() -> {
            byte[] buffer = new byte[2048];
            while (escuchando) {
                try {
                    DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                    socket.receive(paquete);

                    String recibido = new String(
                            paquete.getData(),
                            0,
                            paquete.getLength(),
                            StandardCharsets.UTF_8
                    );

                    if (onMensajeRecibido != null) {
                        onMensajeRecibido.accept(recibido);
                    }
                } catch (SocketException e) {
                    if (!escuchando) {
                        break;
                    }
                    System.err.println("Error de socket en cliente: " + e.getMessage());
                } catch (IOException e) {
                    if (escuchando) {
                        System.err.println("Error recibiendo mensaje: " + e.getMessage());
                    }
                }
            }
        }, "ClienteChat-Receptor");

        hiloEscucha.setDaemon(true);
        hiloEscucha.start();
    }

    public void enviarMensaje(Mensaje mensaje) throws IOException{
        if (mensaje == null){
            return;
        }

        String textoPlano = mensaje.getIdMensaje()
                + "|||" + mensaje.getEmisor()
                + "|||" + mensaje.getContenido()
                + "|||" + mensaje.getHora();

        byte[] datos = textoPlano.getBytes(StandardCharsets.UTF_8);

        DatagramPacket paquete = new DatagramPacket(datos, datos.length, direccionServer, puertoservidor);

        socket.send(paquete);
    }
    public void cerrar(){
        escuchando = false;
        if (socket != null & !socket.isClosed())
            socket.close();
    }
}
