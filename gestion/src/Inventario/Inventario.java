package Inventario;

import Productos.Producto;
import Entidades.Proveedor;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class Inventario {
    private static final int MAXIMO = 200;

    private ArrayList<Producto> productos;
    private Proveedor proveedor;

    public Inventario() {
        productos = new ArrayList<>();
        proveedor = null;
    }

    public boolean hayEspacio() {
        return productos.size() < MAXIMO;
    }

    public int getMaximo() { return MAXIMO; }

    public void agregarProducto(Producto producto) {
        productos.add(producto);
    }

    public List<Producto> getProductos() {
        return Collections.unmodifiableList(productos);
    }



    public Producto obtenerProducto(int numero) {
        Producto resultado = null;
        if (numero >= 1 && numero <= productos.size()) {
            resultado = productos.get(numero - 1);
        }
        return resultado;
    }
public Producto buscarPorNombre(String nombre) {
    Producto resultado = null;
    for (Producto p : productos) {
        if (p.getNombre().equalsIgnoreCase(nombre.trim())) {
            resultado = p;
        }
    }
    return resultado;
}

    public boolean hayDisponibilidad(int numero, int cantidad) {
        boolean disponible = false;
        Producto p = obtenerProducto(numero);
        if (p != null) {
            disponible = p.hayStock(cantidad);
        }
        return disponible;
    }

    public void actualizarExistencias(int numero, int cantidad) {
        Producto p = obtenerProducto(numero);
        if (p != null) {
            p.descontarStock(cantidad);
        }
    }


    public boolean existeNombre(String nombre) {

        return buscarPorNombre(nombre) != null;
    }


public String buscar(String texto) {
    String resultado = "";
    List<Producto> encontrados = filtrar(texto);
    for (Producto p : encontrados) {
        resultado = resultado + (productos.indexOf(p) + 1) + ". " + p + "\n";
    }
    return resultado;
}
public List<Producto> filtrar(String texto) {
    String buscado = texto.trim().toLowerCase();
    return productos.stream()
            .filter(p -> buscado.isEmpty()
                    || p.getNombre().toLowerCase().contains(buscado)
                    || p.detalle().toLowerCase().contains(buscado)
                    || p.categoria().toLowerCase().contains(buscado))
            .toList();
}



    public double calcularValorInventario() {
        double total = 0;
        for (Producto p : productos) {
            total = total + p.calcularPrecio()* p.getStock();
        }
        return total;
    }

    public int getCantidadProductos() { return productos.size(); }

    public Proveedor getProveedor() { return proveedor; }
    public void setProveedor(Proveedor proveedor) { this.proveedor = proveedor; }

    public String toString() {
        String texto = "";
        for (int i = 0; i < productos.size(); i++) {
            texto = texto + (i + 1) + ". " + productos.get(i) + "\n";
        }
        return texto;
    }
}
