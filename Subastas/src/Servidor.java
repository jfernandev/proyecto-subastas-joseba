import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;

public class Servidor {
    private static int PUERTO = 5000;
    private static ServerSocket servidor;
    private static Socket socket;

    private static HashMap<String,Usuario> usuarios = new HashMap<>();

    public static void main(String[] args) throws IOException {
        servidor = new ServerSocket(PUERTO);
        System.out.println("Servidor iniciado.");
        while (true) {
            socket = servidor.accept();
            System.out.println("Cliente conectado.");
            Hilo hilo = new Hilo(socket);
            hilo.start();
        }
    }

    public static HashMap<String, Usuario> getUsuarios() {
        return usuarios;
    }
}