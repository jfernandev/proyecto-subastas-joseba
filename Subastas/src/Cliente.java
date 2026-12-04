import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    private static final int PUERTO = 5000;
    private static final String SERVIDOR = "localhost";

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        try {
            Socket socket = new Socket(SERVIDOR, PUERTO);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            System.out.println("Bienvenido/a, antes de continuar, regístrese:\n");
            System.out.print("Nombre: ");
            String nombre = sc.nextLine();
            System.out.print("Apellido: ");
            String apellido = sc.nextLine();
            System.out.print("Edad: ");
            String edad = sc.nextLine();
            System.out.print("Email: ");
            String email = sc.nextLine();
            System.out.print("Usuario: ");
            String usuario = sc.nextLine();
            System.out.print("Contraseña: ");
            String contrasena = sc.nextLine();

            dos.writeUTF(nombre);
            dos.writeUTF(apellido);
            dos.writeUTF(edad);
            dos.writeUTF(email);
            dos.writeUTF(usuario);
            dos.writeUTF(contrasena);

            System.out.println("\nDatos enviados al servidor.");

            String respuesta = dis.readUTF();

            if (respuesta.equals("ACEPTADO")) {
                System.out.println("Registro completado correctamente.");
            } else if (respuesta.equals("DUPLICADO")) {
                System.out.println("El nombre de usuario ya está registrado.");
            } else if (respuesta.equals("RECHAZADO")) {
                System.out.println("El registro ha sido rechazado. Comprueba los datos.");
            }

            socket.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}