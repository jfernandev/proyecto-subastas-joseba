import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.HexFormat;
import java.util.HashMap;

public class Hilo extends Thread {
    private Socket socket;

    public Hilo(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            DataInputStream dis = new DataInputStream(socket.getInputStream());
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());

            String nombre = dis.readUTF();
            String apellido = dis.readUTF();
            String edad = dis.readUTF();
            String email = dis.readUTF();
            String nombreUsuario = dis.readUTF();
            String password = dis.readUTF();

            boolean registroValido = validar(nombre, apellido, edad, email, nombreUsuario, password);
            boolean registroAceptado = false;

            if (registroValido) {
                System.out.println("Registro validado correctamente.");

                HashMap<String, Usuario> usuarios = Servidor.getUsuarios();

                synchronized (usuarios) {
                    if (usuarios.containsKey(nombreUsuario)) {
                        System.out.println("El usuario " + nombreUsuario + " ya existe.");
                        dos.writeUTF("DUPLICADO");
                    } else {
                        byte[] saltBytes = generarSalt();
                        String salt = HexFormat.of().formatHex(saltBytes);
                        String hash = calcularHash(password, saltBytes);
                        System.out.println("Hash de contraseña generado correctamente.");

                        Usuario usuario = new Usuario(nombre, apellido, edad, email, nombreUsuario, salt, hash);
                        usuarios.put(nombreUsuario, usuario);

                        System.out.println(nombreUsuario + " registrado correctamente.");
                        dos.writeUTF("ACEPTADO");

                        byte[] clavePublica = Servidor.getClavesRSA().getPublic().getEncoded();

                        dos.writeInt(clavePublica.length);
                        dos.write(clavePublica);

                        registroAceptado = true;
                    }
                }

            } else {
                System.out.println("Registro rechazado.");
                dos.writeUTF("RECHAZADO");
            }

            if (registroAceptado) {
                int longitud = dis.readInt();
                byte[] claveAESEncriptada = new byte[longitud];
                dis.readFully(claveAESEncriptada);

                Cipher descifrador = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                descifrador.init(Cipher.DECRYPT_MODE, Servidor.getClavesRSA().getPrivate());

                byte[] claveAESBytes = descifrador.doFinal(claveAESEncriptada);
                SecretKeySpec claveAES = new SecretKeySpec(claveAESBytes, "AES");

                System.out.println("Clave AES recibida y descifrada correctamente.");

                int longitudClavePublica = dis.readInt();
                byte[] clavePublicaClienteBytes = new byte[longitudClavePublica];
                dis.readFully(clavePublicaClienteBytes);

                KeyFactory generadorRSA = KeyFactory.getInstance("RSA");
                X509EncodedKeySpec especificacion = new X509EncodedKeySpec(clavePublicaClienteBytes);
                PublicKey clavePublicaCliente = generadorRSA.generatePublic(especificacion);

                System.out.println("Clave pública del cliente recibida correctamente.");

                while (true) {
                    int opcion = dis.readInt();

                    if (opcion == 1) {
                        enviarCatalogo(dos);
                    } else if (opcion == 2) {
                        System.out.println(nombreUsuario + " ha cerrado la sesión.");
                        break;
                    } else {
                        dos.writeUTF("OPCION_INVALIDA");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void enviarCatalogo(DataOutputStream dos) throws IOException {
        HashMap<Integer, Articulo> articulos = Servidor.getArticulos();

        dos.writeInt(articulos.size());

        for (Articulo articulo : articulos.values()) {
            dos.writeInt(articulo.getId());
            dos.writeUTF(articulo.getNombre());
            dos.writeUTF(articulo.getDescripcion());
            dos.writeDouble(articulo.getPrecioInicial());
            dos.writeDouble(articulo.getPrecioActual());
            dos.writeBoolean(articulo.isVendido());
        }
    }

    private boolean validar(String nombre, String apellido, String edad, String email, String usuario, String contrasena) {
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

    private byte[] generarSalt() {
        byte[] salt = new byte[16];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(salt);
        return salt;
    }

    private String calcularHash(String password, byte[] salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    }
}