import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.HexFormat;
import java.util.HashMap;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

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
            String contrasena = dis.readUTF();

            String erroresRegistro = validarDatosRegistro(nombre, apellido, edad, email, nombreUsuario, contrasena);
            boolean datosValidos = erroresRegistro.isEmpty();

            boolean registroAceptado = false;

            if (datosValidos) {
                System.out.println("Registro validado correctamente.");
                HashMap<String, Usuario> usuarios = Servidor.getUsuarios();

                synchronized (usuarios) {
                    if (usuarios.containsKey(nombreUsuario)) {
                        System.out.println("El usuario " + nombreUsuario + " ya existe.");
                        dos.writeUTF("DUPLICADO");
                    } else {
                        byte[] saltBytes = generarSalt();
                        String salt = HexFormat.of().formatHex(saltBytes);
                        String hash = hashearContrasena(contrasena, saltBytes);
                        System.out.println("Hash de contraseña generado correctamente.");

                        Usuario usuario = new Usuario(nombre, apellido, edad, email, nombreUsuario, salt, hash);
                        usuarios.put(nombreUsuario, usuario);
                        System.out.println(nombreUsuario + " registrado correctamente.");
                        dos.writeUTF("ACEPTADO");

                        enviarClavePublicaServidor(dos);

                        registroAceptado = true;
                    }
                }

            } else {
                System.out.println("Registro rechazado.");
                dos.writeUTF("RECHAZADO");
                dos.writeUTF(erroresRegistro);
                dos.flush();
            }
            if (registroAceptado) {

                byte[] claveAESCifrada = recibirClaveAESCifrada(dis);
                SecretKeySpec claveAES = descifrarClaveAES(claveAESCifrada);
                System.out.println("Clave AES recibida y descifrada correctamente.");

                byte[] clavePublicaClienteBytes = recibirClavePublicaClienteBytes(dis);
                PublicKey clavePublicaCliente = reconstruirClavePublicaCliente(clavePublicaClienteBytes);
                System.out.println("Clave pública del cliente recibida correctamente.");

                boolean salir = false;
                while (!salir) {
                    int opcion = dis.readInt();

                    if (opcion == 1) {
                        enviarCatalogo(dos);

                    } else if (opcion == 2) {
                        recibirPuja(dis, dos, claveAES, clavePublicaCliente, nombreUsuario);

                    } else if (opcion == 3) {
                        System.out.println(nombreUsuario + " ha cerrado la sesión.");
                        salir = true;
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

    private String validarDatosRegistro(
            String nombre,
            String apellido,
            String edad,
            String email,
            String usuario,
            String contrasena) {
        boolean nombreValido = Validaciones.validarDatoRegistro(nombre, 1);
        boolean apellidoValido = Validaciones.validarDatoRegistro(apellido, 2);
        boolean edadValida = Validaciones.validarDatoRegistro(edad, 3);
        boolean emailValido = Validaciones.validarDatoRegistro(email, 4);
        boolean usuarioValido = Validaciones.validarDatoRegistro(usuario, 5);
        boolean contrasenaValida = Validaciones.validarDatoRegistro(contrasena, 6);

        if (nombreValido && apellidoValido && edadValida && emailValido && usuarioValido && contrasenaValida) {
            System.out.println("Todos los datos son válidos.");
            return "";
        }

        String errores = "Datos incorrectos: ";
        if (!nombreValido) {
            errores += "Nombre, ";
        }
        if (!apellidoValido) {
            errores += "apellido, ";
        }
        if (!edadValida) {
            errores += "edad, ";
        }
        if (!emailValido) {
            errores += "email, ";
        }
        if (!usuarioValido) {
            errores += "usuario, ";
        }
        if (!contrasenaValida) {
            errores += "contraseña, ";
        }

        return errores;
    }

    private byte[] generarSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private String hashearContrasena(String contrasena, byte[] salt) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(salt);
        byte[] hashBytes = md.digest(contrasena.getBytes());
        return HexFormat.of().withUpperCase().formatHex(hashBytes);
    }

    private void enviarClavePublicaServidor(DataOutputStream dos) throws IOException {
        byte[] clavePubServBytes = Servidor.getClavesRSA().getPublic().getEncoded();
        dos.writeInt(clavePubServBytes.length);
        dos.write(clavePubServBytes);
        dos.flush();
    }

    private byte[] recibirClaveAESCifrada(DataInputStream dis) throws IOException {
        int longitudClaveAESCifrada = dis.readInt();
        byte[] claveAESCifrada = new byte[longitudClaveAESCifrada];
        dis.readFully(claveAESCifrada);
        return claveAESCifrada;
    }

    private SecretKeySpec descifrarClaveAES(byte[] claveAESCifrada) throws Exception {
        Cipher rsaDescipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        rsaDescipher.init(Cipher.DECRYPT_MODE, Servidor.getClavesRSA().getPrivate());
        byte[] claveAESBytes = rsaDescipher.doFinal(claveAESCifrada);
        return new SecretKeySpec(claveAESBytes, "AES");
    }

    private byte[] recibirClavePublicaClienteBytes(DataInputStream dis) throws IOException {
        int longitudClavePublica = dis.readInt();
        byte[] clavePublicaClienteBytes = new byte[longitudClavePublica];
        dis.readFully(clavePublicaClienteBytes);
        return clavePublicaClienteBytes;
    }

    private PublicKey reconstruirClavePublicaCliente(byte[] clavePublicaClienteBytes) throws Exception {
        KeyFactory generadorRSA = KeyFactory.getInstance("RSA");
        X509EncodedKeySpec especificacion = new X509EncodedKeySpec(clavePublicaClienteBytes);
        return generadorRSA.generatePublic(especificacion);
    }

    private void enviarCatalogo(DataOutputStream dos) throws IOException {
        HashMap<Integer, Articulo> articulos = Servidor.getArticulos();

        synchronized (articulos) {
            // Se envía el número de artículos y luego sus datos en el orden esperado por el cliente.
            dos.writeInt(articulos.size());

            for (Articulo articulo : articulos.values()) {
                dos.writeInt(articulo.getId());
                dos.writeUTF(articulo.getNombre());
                dos.writeUTF(articulo.getDescripcion());
                dos.writeDouble(articulo.getPrecioInicial());
                dos.writeDouble(articulo.getPrecioActual());
                dos.writeUTF(articulo.getMejorPostor() == null ? "" : articulo.getMejorPostor());
            }
        }
    }

    private void recibirPuja(
            DataInputStream dis,
            DataOutputStream dos,
            SecretKeySpec claveAES,
            PublicKey clavePublicaCliente,
            String nombreUsuario) throws Exception {
        int longitudId = dis.readInt();
        byte[] idCifrado = new byte[longitudId];
        dis.readFully(idCifrado);

        int longitudImporte = dis.readInt();
        byte[] importeCifrado = new byte[longitudImporte];
        dis.readFully(importeCifrado);

        int longitudFirma = dis.readInt();
        byte[] firma = new byte[longitudFirma];
        dis.readFully(firma);

        byte[] datosIdArticulo = descifrarPuja(idCifrado, claveAES);
        byte[] datosImporte = descifrarPuja(importeCifrado, claveAES);

        Signature verificador = Signature.getInstance("SHA256withRSA");
        verificador.initVerify(clavePublicaCliente);
        verificador.update(datosIdArticulo);
        verificador.update(datosImporte);

        boolean firmaValida = verificador.verify(firma);

        Puja puja;
        if (firmaValida) {
            System.out.println("Firma digital verificada correctamente.");
            int idArticulo = Integer.parseInt(new String(datosIdArticulo, StandardCharsets.UTF_8));
            double importe = Double.parseDouble(new String(datosImporte, StandardCharsets.UTF_8));
            puja = new Puja(nombreUsuario, idArticulo, importe);
        } else {
            System.out.println("Firma digital incorrecta.");
            // El servidor recibe la puja como inválida y la rechaza al registrarla.
            puja = new Puja(nombreUsuario, 0, 0);
        }

        String respuesta = Servidor.registrarPuja(puja, firmaValida);
        dos.writeUTF(respuesta);
        dos.flush();
    }

    private byte[] descifrarPuja(byte[] pujaCifrada, SecretKeySpec claveAES) throws Exception {
        Cipher descifrador = Cipher.getInstance("AES");
        descifrador.init(Cipher.DECRYPT_MODE, claveAES);
        return descifrador.doFinal(pujaCifrada);
    }
}