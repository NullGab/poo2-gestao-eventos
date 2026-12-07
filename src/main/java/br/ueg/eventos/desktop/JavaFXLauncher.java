package br.ueg.eventos.desktop;

import br.ueg.eventos.Main;
import javafx.application.Application;

import java.net.InetSocketAddress;
import java.net.Socket;

public class JavaFXLauncher {

    public static void main(String[] args) {
        String apiUrl = System.getenv("API_URL");
        boolean usarApiRemota = apiUrl != null
                && !apiUrl.isBlank()
                && !apiUrl.contains("localhost")
                && !apiUrl.contains("127.0.0.1");

        if (!usarApiRemota && !portaEstaAberta("localhost", 8080)) {
            Thread servidorThread = new Thread(() -> Main.main(args));
            servidorThread.setDaemon(true);
            servidorThread.start();

            aguardarPortaAbrir("localhost", 8080, 20, 250);
        }

        Application.launch(JavaFXApp.class, args);
    }

    private static void aguardarPortaAbrir(String host, int porta, int tentativas, long intervaloMs) {
        for (int i = 0; i < tentativas; i++) {
            if (portaEstaAberta(host, porta)) {
                return;
            }
            try {
                Thread.sleep(intervaloMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static boolean portaEstaAberta(String host, int porta) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(host, porta), 300);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
