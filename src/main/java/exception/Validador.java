package exception;

import java.util.regex.Pattern;

public class Validador {

    private static final Pattern PATRON_CODIGO_ORDEN = Pattern.compile("^MUR-\\d{4}$");
    private static final Pattern PATRON_CODIGO_CLIENTE = Pattern.compile("^ENT-\\d{4}$");
    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validador() {
    }

    public static String validarCodigoOrden(String codigo) throws ValidacionException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El código de la solicitud es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO_ORDEN.matcher(limpio).matches()) {
            throw new ValidacionException("El código de solicitud debe tener formato MUR-XXXX (ejemplo: MUR-0001).");
        }
        return limpio;
    }

    public static String validarCodigoCliente(String codigo) throws ValidacionException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("El código del cliente es obligatorio.");
        }
        String limpio = codigo.trim().toUpperCase();
        if (!PATRON_CODIGO_CLIENTE.matcher(limpio).matches()) {
            throw new ValidacionException("El código del cliente debe tener formato ENT-XXXX (ejemplo: ENT-0001).");
        }
        return limpio;
    }

    public static String validarTexto(String texto, String nombreCampo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("El campo '" + nombreCampo + "' es obligatorio y no puede estar vacío.");
        }
        return texto.trim();
    }

    public static String validarCorreo(String correo) throws ValidacionException {
        if (correo == null || correo.trim().isEmpty()) {
            throw new ValidacionException("El correo del cliente es obligatorio.");
        }
        String limpio = correo.trim();
        if (!PATRON_CORREO.matcher(limpio).matches()) {
            throw new ValidacionException("El correo ingresado no tiene un formato válido (ejemplo: nombre@dominio.cl).");
        }
        return limpio;
    }

    public static int validarRango(int valor, int minimo, int maximo, String nombreCampo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(
                    "El campo '" + nombreCampo + "' debe estar entre " + minimo + " y " + maximo + "."
            );
        }
        return valor;
    }

    public static double validarRango(double valor, double minimo, double maximo, String nombreCampo)
            throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException(
                    "El campo '" + nombreCampo + "' debe estar entre " + minimo + " y " + maximo + "."
            );
        }
        return valor;
    }
}
