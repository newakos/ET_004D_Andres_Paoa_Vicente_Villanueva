package exception;

public class Validador {

    private static String limpio;

    public static String validaCodigoOrden(String codigo) throws ValidacionException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new ValidacionException("el codigo de la orden es obligatorio ");
        }
        String limpio = codigo.trim().toUpperCase();
        if (limpio.matches("MUR-[0-9] {4}")){
            throw new ValidacionException("el codigo debe tener el formato indicado (ejemplo: MUR-0001 ");
        }
        
        return limpio;
    }
    public static String validarTexto(String texto, String nombreCampo) throws ValidacionException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacionException("el texto debe tener el formato indicado");
        }
        return texto.trim();
    }
    public static int validarRango(int valor, int minimo, int maximo, String nombreCampo) throws ValidacionException {
        if (valor < minimo || valor > maximo) {
            throw new ValidacionException("el campo"+nombreCampo+" debe estar entre"+minimo+"y"+maximo+ ".");
        }
        return valor;
    }

    public static String validarCodigoCliente(String codigo) {
        return codigo.trim().toUpperCase();
    }

    public static String validarCorreo(String correo) {
        return correo.trim();
    }
}
