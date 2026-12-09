import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.security.*;
import java.security.spec.X509EncodedKeySpec;
import java.util.HashMap;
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

                int longitud = dis.readInt();
                byte[] clavePublicaBytes = new byte[longitud];
                dis.readFully(clavePublicaBytes);

                KeyFactory generador = KeyFactory.getInstance("RSA");
                X509EncodedKeySpec especificacion = new X509EncodedKeySpec(clavePublicaBytes);
                PublicKey clavePublicaServidor = generador.generatePublic(especificacion);

                System.out.println("Clave pública del servidor recibida correctamente.");

                KeyGenerator generadorAES = KeyGenerator.getInstance("AES");
                generadorAES.init(128);
                SecretKey claveAES = generadorAES.generateKey();

                Cipher cifrador = Cipher.getInstance("RSA/ECB/PKCS1Padding");
                cifrador.init(Cipher.ENCRYPT_MODE, clavePublicaServidor);

                byte[] claveAESEncriptada = cifrador.doFinal(claveAES.getEncoded());

                dos.writeInt(claveAESEncriptada.length);
                dos.write(claveAESEncriptada);
                dos.flush();

                System.out.println("Clave AES enviada al servidor.");

                KeyPairGenerator generadorRSA = KeyPairGenerator.getInstance("RSA");
                generadorRSA.initialize(2048);
                KeyPair parClavesCliente = generadorRSA.generateKeyPair();

                byte[] clavePublicaCliente = parClavesCliente.getPublic().getEncoded();

                dos.writeInt(clavePublicaCliente.length);
                dos.write(clavePublicaCliente);
                dos.flush();

                System.out.println("Clave pública del cliente enviada al servidor.");

                boolean salir = false;

                while (!salir) {
                    System.out.println("\n===== MENÚ PRINCIPAL =====");
                    System.out.println("1. Consultar catálogo de subastas");
                    System.out.println("2. Salir");
                    System.out.print("Selecciona una opción: ");

                    String opcion = sc.nextLine();

                    if (opcion.equals("1")) {
                        dos.writeInt(1);

                        int cantidad = dis.readInt();
                        HashMap<Integer, Articulo> articulos = new HashMap<>();

                        for (int i = 0; i < cantidad; i++) {
                            int id = dis.readInt();
                            String nombreArticulo = dis.readUTF();
                            String descripcion = dis.readUTF();
                            double precioInicial = dis.readDouble();
                            double precioActual = dis.readDouble();
                            boolean vendido = dis.readBoolean();

                            Articulo articulo = new Articulo(id, nombreArticulo, descripcion, precioInicial);
                            articulo.setPrecioActual(precioActual);
                            articulo.setVendido(vendido);

                            articulos.put(id, articulo);
                        }

                        System.out.println("\n===== CATÁLOGO DE SUBASTAS =====");

                        for (Articulo articulo : articulos.values()) {
                            System.out.println("\nID: " + articulo.getId());
                            System.out.println("Nombre: " + articulo.getNombre());
                            System.out.println("Descripción: " + articulo.getDescripcion());
                            System.out.println("Precio inicial: " + articulo.getPrecioInicial() + " €");
                            System.out.println("Precio actual: " + articulo.getPrecioActual() + " €");
                            System.out.println("Vendido: " + articulo.isVendido());
                        }

                    } else if (opcion.equals("2")) {
                        dos.writeInt(2);
                        salir = true;
                        System.out.println("Cerrando sesión. ¡Hasta pronto!");

                    } else {
                        dos.writeInt(0);
                        String mensaje = dis.readUTF();
                        System.out.println(mensaje);
                    }
                }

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

    private static byte[] cifrarPuja(int idArticulo, double importe, SecretKey claveAES) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeInt(idArticulo);
        dos.writeDouble(importe);

        byte[] datosPuja = baos.toByteArray();

        Cipher cifrador = Cipher.getInstance("AES");
        cifrador.init(Cipher.ENCRYPT_MODE, claveAES);

        return cifrador.doFinal(datosPuja);
    }

    private static byte[] firmarPuja(byte[] datosPuja, PrivateKey clavePrivada) throws Exception {
        Signature firma = Signature.getInstance("SHA256withRSA");
        firma.initSign(clavePrivada);
        firma.update(datosPuja);

        return firma.sign();
    }
}