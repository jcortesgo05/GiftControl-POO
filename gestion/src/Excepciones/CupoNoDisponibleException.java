package Excepciones;

public class CupoNoDisponibleException extends NegocioException {
    public CupoNoDisponibleException(String mensaje) {
        super(mensaje);
    }
}
