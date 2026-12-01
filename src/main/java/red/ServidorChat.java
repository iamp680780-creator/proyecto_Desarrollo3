package red;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ServidorChat {

    private static final int MAX_BYTES_HISTORIAL = 1024;
    private static final long INTERVALO_LIMPIEZA_MINUTOS = 30;
    private static final String COMANDO_SYNC = "__SYNC__";

    private final DatagramSocket socket;
    private final Set<InetSocketAddress> clientes;
    private final Deque<String> historialMensajes;
    private final ScheduledExecutorService limpiador;
    private int bytesActualesHistorial;
    private volatile boolean ejecutando;

    public ServidorChat(int puerto) throws SocketException {
        this.socket = new DatagramSocket(puerto);
        this.clientes = ConcurrentHashMap.newKeySet();
        this.historialMensajes = new ArrayDeque<>();
        this.limpiador = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ServidorChat-Limpiador");
            t.setDaemon(true);
            return t;
        });
        this.bytesActualesHistorial = 0;
        this.ejecutando = false;
    }

    private synchronized void guardarEnHistorial(String mensaje) {
        int tamNuevo = mensaje.getBytes(StandardCharsets.UTF_8).length;
        if (tamNuevo > MAX_BYTES_HISTORIAL) {
            return;
        }

        while (!historialMensajes.isEmpty() && (bytesActualesHistorial + tamNuevo) > MAX_BYTES_HISTORIAL) {
            String masViejo = historialMensajes.pollFirst();
            if (masViejo != null) {
                bytesActualesHistorial -= masViejo.getBytes(StandardCharsets.UTF_8).length;
            }
        }

        historialMensajes.addLast(mensaje);
        bytesActualesHistorial += tamNuevo;
    }

    private synchronized void limpiarHistorial() {
        historialMensajes.clear();
        bytesActualesHistorial = 0;
        System.out.println("[ServidorChat] Historial limpiado automáticamente.");
    }

    private synchronized void enviarHistorialA(InetSocketAddress destino) {
        for (String msg : historialMensajes) {
            try {
                byte[] datos = msg.getBytes(StandardCharsets.UTF_8);
                DatagramPacket envio = new DatagramPacket(datos, datos.length, destino.getAddress(), destino.getPort());
                socket.send(envio);
            } catch (IOException e) {
                System.out.println("Error enviando historial a " + destino + ": " + e.getMessage());
            }
        }
    }

    private void difundir(byte[] datos, int longitud, InetSocketAddress origen) {
        for (InetSocketAddress destino : clientes) {
            if (destino.equals(origen)) {
                continue;
            }
            try {
                DatagramPacket envio = new DatagramPacket(datos, longitud, destino.getAddress(), destino.getPort());
                socket.send(envio);
            } catch (IOException e) {
                System.out.println("Error difundiendo a " + destino + ": " + e.getMessage());
            }
        }
    }

    public void iniciar() {
        ejecutando = true;
        limpiador.scheduleAtFixedRate(
                this::limpiarHistorial,
                INTERVALO_LIMPIEZA_MINUTOS,
                INTERVALO_LIMPIEZA_MINUTOS,
                TimeUnit.MINUTES
        );

        byte[] buffer = new byte[2048];
        while (ejecutando) {
            try {
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                InetSocketAddress origen = new InetSocketAddress(paquete.getAddress(), paquete.getPort());
                clientes.add(origen);

                String textoRecibido = new String(
                        paquete.getData(),
                        0,
                        paquete.getLength(),
                        StandardCharsets.UTF_8
                );

                if (COMANDO_SYNC.equals(textoRecibido)) {
                    enviarHistorialA(origen);
                    continue;
                }

                // Ignora cualquier paquete de control interno por si acaso
                if (textoRecibido.startsWith("__")) {
                    continue;
                }

                guardarEnHistorial(textoRecibido);
                System.out.println("Recibe de " + origen + " (" + bytesActualesHistorial + "/"
                        + MAX_BYTES_HISTORIAL + " bytes): " + textoRecibido);
                difundir(paquete.getData(), paquete.getLength(), origen);
            } catch (SocketException e) {
                if (!ejecutando) {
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
        limpiador.shutdownNow();
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    public static void main(String[] args) {
        int puerto = 5000;
        try {
            System.out.println("ServidorChat escuchando en puerto " + puerto + "...");
            ServidorChat servidor = new ServidorChat(puerto);
            servidor.iniciar();
        } catch (SocketException e) {
            System.err.println("No se pudo iniciar el servidor: " + e.getMessage());
        }
    }
}