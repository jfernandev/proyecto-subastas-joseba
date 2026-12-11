public class Validaciones {
    public static boolean validarDatoRegistro(String campo, int tipo) {
        if (campo.isEmpty()) {
            return false;
        }

        switch (tipo) {
            case 1: {
                return campo.matches("^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+( [A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)?$");
            }
            case 2: {
                return campo.matches("^[A-ZÁÉÍÓÚÑ][a-záéíóúñ]+( de [A-ZÁÉÍÓÚÑ][a-záéíóúñ]+)?$");
            }
            case 3: {
                if (!campo.matches("^[0-9]{1,3}$")) {
                    return false;
                }

                int edad = Integer.parseInt(campo);
                return edad >= 18 && edad <= 120;
            }
            case 4: {
                return campo.matches("^[a-zA-Z]+@[a-z]+\\.[a-z]+$");
            }
            case 5: {
                return campo.matches("^.{1,30}$");
            }
            case 6: {
                return campo.matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[$@!%*?&])[A-Za-z\\d$@!%*?&]{8,15}$");
            }
            default:
                return false;
        }
    }

    public static boolean validarOpcionMenu(String opcion) {
        return opcion.matches("[123]");
    }
}