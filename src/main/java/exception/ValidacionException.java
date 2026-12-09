package exception;

public class ValidacionException extends Exception {

    public ValidacionException(String mensaje) {
        super(mensaje);
    }


    public static String ValidarCodigoOrden(String codigo) {
        return codigo;
    }
}