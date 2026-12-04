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

    public static boolean validar(String campo, int tipo) {
        if (campo.isEmpty()) return false;
        switch (tipo) {
            case 1: { // Nombre, puede ser compuesto
                return campo.matches("^[A-Z][a-z]+( [A-Z][a-z]+)?$");
            }
            case 2: { // Apellido, puede ser tipo Fernández de ...
                return campo.matches("^[A-Z][a-z]+( de [A-Z][a-z]+)?$");
            }
            case 3: { // Edad: entre 18 y 120 años
                if (!campo.matches("^[0-9]{1,3}$")) return false;
                int edad = Integer.parseInt(campo);
                return edad >= 18 && edad <= 120;
            }
            case 4: { // Email
                return campo.matches("^[a-zA-Z]+@[a-z]+\\.[a-z]+$");
            }
            case 5: { // Usuario: cualquier carácter, entre 1 y 30
                return campo.matches("^.{1,30}$");
            }
            case 6: { // Contraseña
                // Al menos una minúscula.
                // Al menos una mayúscula.
                // Al menos un número.
                // Al menos un carácter especial.
                // Entre 8 y 15 caracteres.
                return campo.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[$@!%*?&])[A-Za-z\\d$@!%*?&]{8,15}$");
            }
            default:
                return false;
        }
    }

}
