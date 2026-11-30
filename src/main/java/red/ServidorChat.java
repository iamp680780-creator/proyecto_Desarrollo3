package red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ServidorChat {
    private DatagramSocket socket;
    private Set<InetSocketAddress> clientes;
    private volatile boolean ejecutando;

    public ServidorChat(int puerto) throws SocketException {
        this.socket = new DatagramSocket(puerto);
        this.clientes = ConcurrentHashMap.newKeySet();
        this.ejecutando = false;
    }

    private void difundir(byte[] datos, int longitud, InetSocketAddress origen){
        for (InetSocketAddress destino : clientes){
            if (!destino.equals(origen)){
                continue;
            }
            try {
                DatagramPacket envio = new DatagramPacket(datos,longitud,destino.getAddress(), destino.getPort());
                socket.send(envio);
            }catch (IOException e){
                System.out.println("Error difundiendo a " + destino + ": " + e.getMessage());
            }
        }

    }

    public void iniciar() {
        ejecutando = true;
        byte[] buffer = new byte[2048];
        while (ejecutando){
            try {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                InetSocketAddress origen = new InetSocketAddress(paquete.getAddress(), paquete.getPort());
                clientes.add(origen);

                String textoRecibido = new String(
                        paquete.getData(),0, paquete.getLength(), StandardCharsets.UTF_8 );

                System.out.println("Recibe de " + origen + ": " + textoRecibido);
                difundir(paquete.getData(), paquete.getLength(), origen);
            } catch (SocketException e) {
                if (!ejecutando){
                    break;
                }
                System.err.println("Error de socket en el servidor: " + e.getMessage());
            } catch (IOException e) {
                if (ejecutando) {
                    System.err.println("Error recibiendo paquete: " + e.getMessage());
                }
            }
        }
    }
    public void cerrar() {
        ejecutando = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}
