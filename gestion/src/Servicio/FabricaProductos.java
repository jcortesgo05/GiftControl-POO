package Servicio;

import Excepciones.DatoInvalidoException;
import Modelo.Accesorio;
import Modelo.Papeleria;
import Modelo.Textil;
import Productos.Producto;

public class FabricaProductos {

    public static Producto crear(String categoria, String nombre, double precio, int stock, String variante)
            throws DatoInvalidoException {
        Producto producto;
        if (categoria.equals("Accesorio")) {
            producto = new Accesorio(nombre, precio, stock, variante);
        } else if (categoria.equals("Papelería")) {
            producto = new Papeleria(nombre, precio, stock, variante);
        } else if (categoria.equals("Textil")) {
            producto = new Textil(nombre, precio, stock, variante);
        } else {
            throw new DatoInvalidoException("Categoría desconocida: " + categoria);
        }
        return producto;
    }
}
