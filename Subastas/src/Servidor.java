import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    private static int PUERTO = 5000;
    private static ServerSocket servidor;
    private static Socket socket;

    public static void main(String[] args) throws IOException {
        servidor = new ServerSocket(PUERTO);
        while (true) {
            socket = servidor.accept();
            System.out.println("Cliente conectado.");
            Hilo hilo = new Hilo(socket);
            hilo.start();
        }
    }
}