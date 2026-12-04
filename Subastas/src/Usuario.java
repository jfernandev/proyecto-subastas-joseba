public class Usuario {
    private String nombre;
    private String apellido;
    private String edad;
    private String email;
    private String usuario;

    private String salt;
    private String hash;

    public Usuario(String nombre, String apellido, String edad, String email, String usuario, String salt, String hash) {
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.email = email;
        this.usuario = usuario;
        this.salt = salt;
        this.hash = hash;
    }

    public String getNombre() {
        return nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public String getEdad() {
        return edad;
    }

    public String getEmail() {
        return email;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSalt() {
        return salt;
    }

    public String getHash() {
        return hash;
    }
}