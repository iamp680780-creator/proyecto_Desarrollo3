package controladores;

import config.Sesion;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import modelos.Mensaje;
import red.ClienteChat;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ChatController {

    private static final String HOST = "10.10.164.3";
    private static final int PUERTO = 5000;
    private static final String COMANDO_SYNC = "__SYNC__";
    private static final String INICIO_HISTORIAL = "__HISTORIAL_INICIO__";
    private static final String FIN_HISTORIAL = "__HISTORIAL_FIN__";
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    @FXML
    private ScrollPane mensajesScroll;

    @FXML
    private AnchorPane Chatindividual;

    @FXML
    private TextField Mensaje;

    @FXML
    private Button EnviarMensaje;

    @FXML
    private Button Inicio;

    private ClienteChat clienteChat;
    private ScheduledExecutorService hiloActualizador;
    private final Set<String> tramasMostradas = new LinkedHashSet<>();
    private final List<String> bufferSincronizacion = new ArrayList<>();
    private boolean recibiendoSincronizacion = false;
    private double siguienteY = 12.0;

    @FXML
    public void initialize() {
        conectarChat();
        iniciarHiloActualizacion();
    }

    private void conectarChat() {
        try {
            clienteChat = new ClienteChat(HOST, PUERTO);
            clienteChat.iniciarEscucha(this::procesarTrama);
            solicitarSincronizacion();
        } catch (IOException e) {
            agregarBurbuja("Sistema", "No se pudo conectar al chat: " + e.getMessage(), "");
        }
    }

    private void iniciarHiloActualizacion() {
        detenerHiloActualizacion();
        hiloActualizador = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "ChatController-Actualizador");
            t.setDaemon(true);
            return t;
        });

        hiloActualizador.scheduleAtFixedRate(this::solicitarSincronizacion, 1, 2, TimeUnit.SECONDS);
    }

    private void detenerHiloActualizacion() {
        if (hiloActualizador != null && !hiloActualizador.isShutdown()) {
            hiloActualizador.shutdownNow();
        }
    }

    private void solicitarSincronizacion() {
        if (clienteChat == null) {
            return;
        }
        try {
            Mensaje sync = new Mensaje(0, COMANDO_SYNC, "", LocalDateTime.now());
            clienteChat.enviarMensaje(sync);
        } catch (IOException ignored) {
        }
    }

    @FXML
    private void enviarMensaje() {
        String texto = Mensaje.getText() != null ? Mensaje.getText().trim() : "";
        if (texto.isEmpty()) {
            return;
        }

        if (clienteChat == null) {
            agregarBurbuja("Sistema", "El chat no está conectado.", "");
            return;
        }

        try {
            LocalDateTime ahora = LocalDateTime.now();
            String emisor = "Anónimo";
            Mensaje msg = new Mensaje(0, emisor, texto, ahora);
            String trama = emisor + "|||" + texto + "|||" + ahora;

            clienteChat.enviarMensaje(msg);
            tramasMostradas.add(trama);
            agregarBurbuja(emisor, texto, ahora.format(FORMATO_HORA));
            Mensaje.clear();
        } catch (IOException e) {
            agregarBurbuja("Sistema", "Error al enviar mensaje: " + e.getMessage(), "");
        }
    }

    private synchronized void procesarTrama(String trama) {
        if (trama == null || trama.isBlank()) {
            return;
        }

        if (trama.startsWith(INICIO_HISTORIAL)) {
            recibiendoSincronizacion = true;
            bufferSincronizacion.clear();
            return;
        }

        if (trama.startsWith(FIN_HISTORIAL)) {
            recibiendoSincronizacion = false;
            List<String> snapshot = new ArrayList<>(bufferSincronizacion);
            bufferSincronizacion.clear();
            Platform.runLater(() -> renderizarHistorialReciente(snapshot));
            return;
        }

        if (recibiendoSincronizacion) {
            bufferSincronizacion.add(trama);
            return;
        }

        if (tramasMostradas.add(trama)) {
            Platform.runLater(() -> pintarTrama(trama));
        }
    }

    private void renderizarHistorialReciente(List<String> mensajesRecientes) {
        tramasMostradas.clear();
        Chatindividual.getChildren().clear();
        siguienteY = 12.0;
        Chatindividual.setPrefHeight(250.0);

        for (String trama : mensajesRecientes) {
            tramasMostradas.add(trama);
            pintarTrama(trama);
        }
    }

    private void pintarTrama(String trama) {
        String[] partes = trama.split("\\|\\|\\|", 3);
        String emisor = partes.length > 0 ? partes[0] : "Anónimo";
        String contenido = partes.length > 1 ? partes[1] : trama;
        String hora = "";

        if (partes.length > 2) {
            try {
                LocalDateTime fechaHora = LocalDateTime.parse(partes[2]);
                hora = fechaHora.format(FORMATO_HORA);
            } catch (Exception ignored) {
                hora = "";
            }
        }

        agregarBurbuja(emisor, contenido, hora);
    }

    private void agregarBurbuja(String emisor, String contenido, String hora) {
        if (Chatindividual == null) {
            return;
        }

        String etiquetaHora = (hora != null && !hora.isEmpty()) ? " [" + hora + "]" : "";
        Label burbuja = new Label(emisor + etiquetaHora + ": " + contenido);
        burbuja.setWrapText(true);
        burbuja.setMaxWidth(540.0);
        burbuja.setStyle("-fx-background-color: #193830; -fx-text-fill: white; "
                + "-fx-padding: 8 12; -fx-background-radius: 8;");

        AnchorPane.setLeftAnchor(burbuja, 16.0);
        AnchorPane.setTopAnchor(burbuja, siguienteY);
        Chatindividual.getChildren().add(burbuja);

        siguienteY += 46.0;
        if (siguienteY + 40.0 > Chatindividual.getPrefHeight()) {
            Chatindividual.setPrefHeight(siguienteY + 40.0);
        }

        if (mensajesScroll != null) {
            mensajesScroll.layout();
            mensajesScroll.setVvalue(1.0);
        }
    }

    @FXML
    private void volverInicio() {
        detenerHiloActualizacion();
        if (clienteChat != null) {
            clienteChat.cerrar();
        }

        String titulo = Sesion.getUsuarioActual() != null
                ? "Comunidad Unison - " + Sesion.getUsuarioActual().getNombre()
                : "Comunidad Unison";

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vistas/principal.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) Inicio.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle(titulo);
            stage.show();
        } catch (IOException e) {
            agregarBurbuja("Sistema", "Error al volver a inicio: " + e.getMessage(), "");
        }
    }
}