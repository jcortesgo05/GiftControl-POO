package Excepciones;

public class DatoInvalidoException extends NegocioException {
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
