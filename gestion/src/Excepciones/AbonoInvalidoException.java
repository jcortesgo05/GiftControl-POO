package Excepciones;

public class AbonoInvalidoException extends NegocioException {
    public AbonoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
