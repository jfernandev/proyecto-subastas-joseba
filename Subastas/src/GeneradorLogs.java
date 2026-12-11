import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class GeneradorLogs {
    private static final Logger logger = Logger.getLogger(GeneradorLogs.class.getName());
    private static FileHandler fh;

    public static void iniciar() throws IOException {
        fh = new FileHandler("auditoria.log", true);
        fh.setFormatter(new SimpleFormatter());
        logger.addHandler(fh);
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);
    }

    public static void registrar(String mensaje) {
        logger.log(Level.INFO, mensaje);
    }
}
