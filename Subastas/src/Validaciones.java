public class Validaciones {
    public static boolean validar(String campo, int tipo) {
        if (campo.isEmpty()) return false;
        switch (tipo) {
            case 1: { // Nombre, puede ser compuesto
                return campo.matches("^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+( [A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)?$");
            }
            case 2: { // Apellido, puede ser tipo Fernández de ...
                return campo.matches("^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+( de [A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)?$");
            }
            case 3: { // Edad: entre 18 y 120 años
                if (!campo.matches("^[0-9]{1,3}$")) return false;
                int edad = Integer.parseInt(campo);
                return edad >= 18 && edad <= 120;
            }
            case 4: { // Email, texto, seguido por @, otro texto, . y otro texto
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