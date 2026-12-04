
import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;

public class Hilo extends Thread {

    private Socket socket;

    public Hilo(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try {
            // Creamos el flujo para recibir los datos.
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            System.out.println("Datos de registro recibidos.");

            // Recibimos los seis campos del cliente.
            String nombre = dis.readUTF();
            String apellido = dis.readUTF();
            String edad = dis.readUTF();
            String email = dis.readUTF();
            String usuario = dis.readUTF();
            String contrasena = dis.readUTF();

            boolean registroValido = validar(nombre, apellido, edad, email, usuario, contrasena);

            if (registroValido) {
                System.out.println("Registro validado correctamente.");
            } else {
                System.out.println("Registro rechazado.");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    public boolean validar(String nombre, String apellido, String edad, String email, String usuario, String contrasena) {
        boolean nombreValido = Validaciones.validar(nombre, 1);
        boolean apellidoValido = Validaciones.validar(apellido, 2);
        boolean edadValida = Validaciones.validar(edad, 3);
        boolean emailValido = Validaciones.validar(email, 4);
        boolean usuarioValido = Validaciones.validar(usuario, 5);
        boolean contrasenaValida = Validaciones.validar(contrasena, 6);

        if (nombreValido && apellidoValido && edadValida && emailValido && usuarioValido && contrasenaValida) {
            System.out.println("Todos los datos son válidos.");
        } else {
            if (!nombreValido) System.out.println("Nombre incorrecto.");
            if (!apellidoValido) System.out.println("Apellido incorrecto.");
            if (!edadValida) System.out.println("Edad incorrecta.");
            if (!emailValido) System.out.println("Email incorrecto.");
            if (!usuarioValido) System.out.println("Usuario incorrecto.");
            if (!contrasenaValida) System.out.println("Contraseña incorrecta.");
        }

        return nombreValido && apellidoValido && edadValida && emailValido && usuarioValido && contrasenaValida;
    }
}
