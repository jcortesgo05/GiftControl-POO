package Productos;


import Persistencia.Persistible;

public abstract class Producto implements Persistible {
    private String nombre;
    private double precioBase;
    private int stock;

    public Producto(String nombre, double precioBase, int stock) {
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.stock = stock;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double precioBase) { this.precioBase = precioBase; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public boolean estaDisponible() {
        return stock > 0;
    }

    public boolean hayStock(int cantidad) {
        return cantidad <= stock;
    }

    public void descontarStock(int cantidad) {
        stock = stock - cantidad;
    }

    
    public abstract double calcularPrecio();
 
    public abstract String detalle();

    public abstract String[] tecnicasDisponibles();

    public abstract String categoria();

    public abstract String variante();

    @Override
    public String toCSV() {
        return categoria() + ";" + nombre.replace(';', ',') + ";" + (long) precioBase + ";" + stock + ";" + variante();
    }

    public String toString() {
        String disponibilidad;
        if (stock > 0) {
            disponibilidad = stock + " uds";
        } else {
            disponibilidad = "Agotado";
        }
        return String.format("%-16s %-30s $%,9.0f  %s", nombre, detalle(), calcularPrecio(), disponibilidad);
    }
}
