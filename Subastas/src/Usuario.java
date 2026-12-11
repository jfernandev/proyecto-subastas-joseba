public class Usuario {
    private String nombre;
    private String apellido;
    private String edad;
    private String email;
    private String usuario;
    private String salt;
    private String hash;

    public Usuario(
            String nombre,
            String apellido,
            String edad,
            String email,
            String usuario,
            String salt,
            String hash) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.email = email;
        this.usuario = usuario;
        this.salt = salt;
        this.hash = hash;
    }
}