package Excepciones;

public class StockInsuficienteException extends NegocioException {
    public StockInsuficienteException(String producto, int disponibles) {
        super("No hay unidades suficientes de \"" + producto + "\". Disponibles: " + disponibles + ".");
    }
}
