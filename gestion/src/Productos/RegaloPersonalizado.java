package Productos;


import Persistencia.Persistible;

import java.time.LocalDate;

public class RegaloPersonalizado implements Persistible {
    private Producto producto;                
    private Personalizacion personalizacion;  
    private Productos.Empaque empaque;                
    private int cantidad;
    private double precioUnitario;
    private double total;
    private double abono;
    private double saldoPendiente;

    //Para la interfaz grafica
    private int numero;
    private String cliente = "";
    private LocalDate fechaCreacion = LocalDate.now();
    private LocalDate fechaEntrega = LocalDate.now();
    private String estado = "En diseño";
    private boolean jornadaCerrada = false;
    public RegaloPersonalizado(Producto producto, Personalizacion personalizacion,
                               Productos.Empaque empaque, int cantidad) {
        this.producto = producto;
        this.personalizacion = personalizacion;
        this.empaque = empaque;
        this.cantidad = cantidad;
        this.precioUnitario = 0;
        this.total = 0;
        this.abono = 0;
        this.saldoPendiente = 0;
    }

    
    public void calcularPrecio() {
        precioUnitario = producto.calcularPrecio()
                + personalizacion.getCostoAdicional()
                + empaque.getCosto();
        total = precioUnitario * cantidad;
    }

   
    public double calcularAbonoMinimo() {
        return total * 30 / 100;
    }

    public void registrarAbono(double abono) {
        this.abono = abono;
        saldoPendiente = total - abono;
    }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public String getCliente() { return cliente; }
    public void setCliente(String cliente) { this.cliente = cliente; }

    public LocalDate getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDate fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean isJornadaCerrada() { return jornadaCerrada; }
    public void setJornadaCerrada(boolean jornadaCerrada) { this.jornadaCerrada = jornadaCerrada; }

    @Override
    public String toCSV() {
        return numero + ";" + limpiar(cliente) + ";" + limpiar(producto.getNombre()) + ";" + cantidad
                + ";" + personalizacion.getTecnica() + ";" + personalizacion.getTamanoDiseno()
                + ";" + personalizacion.getTipoContenido() + ";" + personalizacion.isServicioDiseno()
                + ";" + limpiar(personalizacion.getDescripcion())
                + ";" + empaque.getMaterial() + ";" + empaque.getTamano()
                + ";" + (long) abono + ";" + fechaCreacion + ";" + fechaEntrega
                + ";" + estado + ";" + jornadaCerrada;
    }

    private static String limpiar(String t) {
        return t.replace(';', ',').replace('\n', ' ');
    }

    public Producto getProducto() { return producto; }
    public void setProducto(Producto producto) { this.producto = producto; }

    public Personalizacion getPersonalizacion() { return personalizacion; }
    public void setPersonalizacion(Personalizacion personalizacion) { this.personalizacion = personalizacion; }

    public Productos.Empaque getEmpaque() { return empaque; }
    public void setEmpaque(Empaque empaque) { this.empaque = empaque; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public double getPrecioUnitario() { return precioUnitario; }
    public double getTotal() { return total; }
    public double getAbono() { return abono; }
    public double getSaldoPendiente() { return saldoPendiente; }

    public String toString() {
        String texto = "\n===== REGALO PERSONALIZADO =====\n"
                + "Producto: " + producto.getNombre() + " (base $" + producto.getPrecioBase() + ")\n"
                + "Personalización: " + personalizacion + "\n"
                + "Empaque: " + empaque + "\n"
                + "Cantidad: " + cantidad + "\n"
                + "Precio por unidad: $" + precioUnitario + "\n"
                + "TOTAL: $" + total + "\n";
        if (abono > 0) {
            texto = texto + "Abono recibido: $" + abono + "\n"
                    + "Saldo pendiente: $" + saldoPendiente + "\n";
        }
        texto = texto + "================================";
        return texto;
    }
}

