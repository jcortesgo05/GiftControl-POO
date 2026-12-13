package Excepciones;

public class NegocioException extends Exception {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
