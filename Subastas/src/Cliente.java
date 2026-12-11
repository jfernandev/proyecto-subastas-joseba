import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class Cliente {

    private static final int PUERTO = 5000;
    private static final String SERVIDOR = "localhost";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            Socket socket = new Socket(SERVIDOR, PUERTO);
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            DataInputStream dis = new DataInputStream(socket.getInputStream());

            solicitarEnviarDatosRegistro(sc, dos);
            String respuesta = dis.readUTF();

            if (respuesta.equals("ACEPTADO")) {
                System.out.println("Registro completado.");

                // La clave AES cifra los datos y la clave RSA del servidor protege el envío de esa clave.
                PublicKey clavePublicaServidor = recibirClavePublicaServidor(dis);
                System.out.println("Clave pública del servidor recibida correctamente.");

                SecretKey claveAES = generarClaveAES();
                enviarClaveAESCifrada(claveAES, clavePublicaServidor, dos);
                System.out.println("Clave AES enviada al servidor.");

                KeyPair parClavesCliente = generarClavesCliente();
                enviarClavePublicaCliente(parClavesCliente, dos);
                System.out.println("Clave pública del cliente enviada al servidor.");

                boolean salir = false;
                while (!salir) {
                    String opcion = mostrarMenuOpciones(sc);

                    if (opcion.equals("1")) {
                        dos.writeInt(1);

                        HashMap<Integer, Articulo> articulos = recibirCatalogo(dis);
                        mostrarCatalogo(articulos);

                    } else if (opcion.equals("2")) {
                        int idArticulo = solicitarIdArticulo(sc);
                        double importe = solicitarImporte(sc);

                        byte[] datosIdArticulo = String.valueOf(idArticulo).getBytes(StandardCharsets.UTF_8);
                        byte[] datosImporte = String.valueOf(importe).getBytes(StandardCharsets.UTF_8);
                        byte[] idCifrado = cifrarPuja(datosIdArticulo, claveAES);
                        byte[] importeCifrado = cifrarPuja(datosImporte, claveAES);
                        // La firma permite al servidor comprobar que los datos proceden de este cliente.
                        byte[] firma = firmarPuja(datosIdArticulo, datosImporte, parClavesCliente.getPrivate());

                        // El servidor lee estos valores en el mismo orden en que se envían aquí.
                        dos.writeInt(2);
                        dos.writeInt(idCifrado.length);
                        dos.write(idCifrado);

                        dos.writeInt(importeCifrado.length);
                        dos.write(importeCifrado);

                        dos.writeInt(firma.length);
                        dos.write(firma);

                        dos.flush();

                        String respuestaPuja = dis.readUTF();
                        System.out.println(respuestaPuja);

                    } else if (opcion.equals("3")) {
                        dos.writeInt(3);
                        salir = true;
                        System.out.println("Cerrando sesión");
                    }
                }
            } else if (respuesta.equals("DUPLICADO")) {
                System.out.println("El nombre de usuario ya está registrado.");
            } else if (respuesta.equals("RECHAZADO")) {
                String erroresRegistro = dis.readUTF();
                System.out.println("El registro ha sido rechazado. " + erroresRegistro);
            }

            socket.close();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    private static void solicitarEnviarDatosRegistro(Scanner sc, DataOutputStream dos) throws IOException {
        System.out.println("Bienvenido/a, regístrate para continuar:\n");

        System.out.print("Nombre: ");
        String nombre = sc.nextLine();
        System.out.print("Apellido: ");
        String apellido = sc.nextLine();
        System.out.print("Edad: ");
        String edad = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Usuario: ");
        String nombreUsuario = sc.nextLine();
        System.out.print("Contraseña: ");
        String contrasena = sc.nextLine();

        enviarDatosRegistro(nombre, apellido, edad, email, nombreUsuario, contrasena, dos);
        System.out.println("\nDatos enviados al servidor.");
    }

    private static void enviarDatosRegistro(
            String nombre,
            String apellido,
            String edad,
            String email,
            String nombreUsuario,
            String contrasena,
            DataOutputStream dos) throws IOException {
        dos.writeUTF(nombre);
        dos.writeUTF(apellido);
        dos.writeUTF(edad);
        dos.writeUTF(email);
        dos.writeUTF(nombreUsuario);
        dos.writeUTF(contrasena);
    }

    private static PublicKey recibirClavePublicaServidor(DataInputStream dis) throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
        int longitudClavePubServ = dis.readInt();
        byte[] clavePubServBytes = new byte[longitudClavePubServ];
        dis.readFully(clavePubServBytes);

        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(new X509EncodedKeySpec(clavePubServBytes));
    }

    private static SecretKey generarClaveAES() throws NoSuchAlgorithmException {
        KeyGenerator keyGenAES = KeyGenerator.getInstance("AES");
        keyGenAES.init(128);
        return keyGenAES.generateKey();
    }

    private static void enviarClaveAESCifrada(
            SecretKey claveAES,
            PublicKey clavePublicaServidor,
            DataOutputStream dos) throws Exception {
        Cipher rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
        rsaCipher.init(Cipher.ENCRYPT_MODE, clavePublicaServidor);
        byte[] claveAESCifrada = rsaCipher.doFinal(claveAES.getEncoded());

        dos.writeInt(claveAESCifrada.length);
        dos.write(claveAESCifrada);
        dos.flush();
    }

    private static KeyPair generarClavesCliente() throws NoSuchAlgorithmException {
        KeyPairGenerator generadorRSA = KeyPairGenerator.getInstance("RSA");
        generadorRSA.initialize(2048);
        return generadorRSA.generateKeyPair();
    }

    private static void enviarClavePublicaCliente(
            KeyPair parClavesCliente,
            DataOutputStream dos) throws IOException {
        byte[] clavePublicaCliente = parClavesCliente.getPublic().getEncoded();
        dos.writeInt(clavePublicaCliente.length);
        dos.write(clavePublicaCliente);
        dos.flush();
    }

    private static String mostrarMenuOpciones(Scanner sc) {
        String opcion;
        do {
            System.out.println("\n---MENÚ PRINCIPAL---");
            System.out.println("1. Consultar catálogo de subastas");
            System.out.println("2. Realizar una puja");
            System.out.println("3. Salir");
            System.out.print("Selecciona una opción: ");
            opcion = sc.nextLine();

            if (!Validaciones.validarOpcionMenu(opcion)) {
                System.out.println("Opción no válida.");
            }
        } while (!Validaciones.validarOpcionMenu(opcion));

        return opcion;
    }

    private static HashMap<Integer, Articulo> recibirCatalogo(DataInputStream dis) throws IOException {
        int cantidad = dis.readInt();
        HashMap<Integer, Articulo> articulos = new HashMap<>();

        for (int i = 0; i < cantidad; i++) {
            int id = dis.readInt();
            String nombreArticulo = dis.readUTF();
            String descripcion = dis.readUTF();
            double precioInicial = dis.readDouble();
            double precioActual = dis.readDouble();
            String mejorPostor = dis.readUTF();

            Articulo articulo = new Articulo(id, nombreArticulo, descripcion, precioInicial);
            articulo.setPrecioActual(precioActual);
            articulo.setMejorPostor(mejorPostor);
            articulos.put(id, articulo);
        }

        return articulos;
    }

    private static void mostrarCatalogo(HashMap<Integer, Articulo> articulos) {
        System.out.println("\n---CATÁLOGO DE SUBASTAS---");

        for (Articulo articulo : articulos.values()) {
            System.out.println("\nID: " + articulo.getId());
            System.out.println("Nombre: " + articulo.getNombre());
            System.out.println("Descripción: " + articulo.getDescripcion());
            System.out.println("Precio inicial: " + articulo.getPrecioInicial() + " €");
            System.out.println("Precio actual: " + articulo.getPrecioActual() + " €");
            if (!articulo.getMejorPostor().isEmpty()) {
                System.out.println("Mejor postor: " + articulo.getMejorPostor());
            }
        }
    }

    private static int solicitarIdArticulo(Scanner sc) {
        int idArticulo = 0;
        boolean valido = false;

        while (!valido) {
            System.out.print("ID del artículo: ");
            try {
                idArticulo = Integer.parseInt(sc.nextLine());
                valido = true;
            } catch (NumberFormatException e) {
                System.out.println("El ID debe ser un número entero.");
            }
        }

        return idArticulo;
    }

    private static double solicitarImporte(Scanner sc) {
        double importe = 0;
        boolean valido = false;

        while (!valido) {
            System.out.print("Importe de la puja: ");
            try {
                importe = Double.parseDouble(sc.nextLine());
                if (!Double.isNaN(importe) && !Double.isInfinite(importe)) {
                    valido = true;
                } else {
                    System.out.println("El importe debe ser un número válido.");
                }
            } catch (NumberFormatException e) {
                System.out.println("El importe debe ser un número.");
            }
        }
        return importe;
    }

    private static byte[] cifrarPuja(byte[] datosPuja, SecretKey claveAES) throws Exception {
        Cipher aesCipher = Cipher.getInstance("AES");
        aesCipher.init(Cipher.ENCRYPT_MODE, claveAES);

        return aesCipher.doFinal(datosPuja);
    }

    private static byte[] firmarPuja(
            byte[] datosIdArticulo,
            byte[] datosImporte,
            PrivateKey clavePrivada) throws Exception {
        Signature firmador = Signature.getInstance("SHA256withRSA");
        firmador.initSign(clavePrivada);
        firmador.update(datosIdArticulo);
        firmador.update(datosImporte);

        return firmador.sign();
    }
}