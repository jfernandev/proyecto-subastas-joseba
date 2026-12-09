import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;

public class Servidor {
    private static int PUERTO = 5000;
    private static ServerSocket servidor;
    private static Socket socket;
    private static HashMap<String, Usuario> usuarios = new HashMap<>();
    private static HashMap<Integer, Articulo> articulos = new HashMap<>();
    private static KeyPair clavesRSA;

    public static void main(String[] args) throws NoSuchAlgorithmException, IOException {
        generarClaves();
        cargarDatos();
        servidor = new ServerSocket(PUERTO);
        System.out.println("Servidor iniciado.");

        while (true) {
            socket = servidor.accept();
            System.out.println("Nuevo cliente conectado.");
            Hilo hilo = new Hilo(socket);
            hilo.start();
        }
    }

    public static HashMap<String, Usuario> getUsuarios() {
        return usuarios;
    }

    public static HashMap<Integer, Articulo> getArticulos() {
        return articulos;
    }

    public static void cargarDatos() {
        articulos.put(1, new Articulo(1, "Casio G-Shock", "Reloj deportivo resistente al agua", 90));
        articulos.put(2, new Articulo(2, "Seiko 5 Sports", "Reloj automático con correa de acero", 220));
        articulos.put(3, new Articulo(3, "Tissot PRX", "Reloj elegante con esfera azul", 450));
        articulos.put(4, new Articulo(4, "Citizen Eco-Drive", "Reloj solar con diseño clásico", 180));
        articulos.put(5, new Articulo(5, "Orient Bambino", "Reloj automático de estilo clásico", 250));
    }

    public static void generarClaves() throws NoSuchAlgorithmException {
        KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
        generador.initialize(2048);
        clavesRSA = generador.generateKeyPair();

        System.out.println("Claves RSA generadas correctamente.");
    }

    public static KeyPair getClavesRSA() {
        return clavesRSA;
    }
}