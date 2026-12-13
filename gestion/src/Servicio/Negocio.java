package Servicio;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import Entidades.Proveedor;
import Excepciones.AbonoInvalidoException;
import Excepciones.CupoNoDisponibleException;
import Excepciones.DatoInvalidoException;
import Excepciones.NegocioException;
import Excepciones.StockInsuficienteException;
import Inventario.Inventario;
import Modelo.Cupo;
import Persistencia.Archivos;
import Productos.Empaque;
import Productos.Personalizacion;
import Productos.Producto;
import Productos.RegaloPersonalizado;


public class Negocio {
    private static final String ARCHIVO_PRODUCTOS = "productos.csv";
    private static final String ARCHIVO_PROVEEDORES = "proveedores.csv";
    private static final String ARCHIVO_PEDIDOS = "pedidos.csv";
    private static final String ARCHIVO_AGENDA = "agenda.csv";
    private static final int PRIMER_PEDIDO = 1001;
    public static final String ESTADO_LISTO = "Listo para entrega";
    public static final String ESTADO_ENTREGADO = "Entregado";

    private Inventario inventario;
    private ArrayList<Proveedor> proveedores;
    private ArrayList<RegaloPersonalizado> pedidos;
    private Cierre cierre;
    private AgendaProduccion agenda;
    private int siguienteNumero;
    private ArrayList<String> avisosDeCarga;

    public Negocio() {
        inventario = new Inventario();
        proveedores = new ArrayList<>();
        pedidos = new ArrayList<>();
        cierre = new Cierre();
        agenda = new AgendaProduccion();
        siguienteNumero = PRIMER_PEDIDO;
        avisosDeCarga = new ArrayList<>();
        cargar();
    }



    private void cargar() {
        try {
            cargarProductos();
            cargarProveedores();
            cargarPedidos();
            cargarAgenda();
            reconstruirCierre();
        } catch (IOException | RuntimeException e) {
            avisosDeCarga.add("No se pudieron leer algunos archivos de la carpeta datos/: " + e.getMessage());
        }
    }

    private void cargarProductos() throws IOException {
        if (!Archivos.existe(ARCHIVO_PRODUCTOS)) {
            inventario.agregarProducto(new Modelo.Accesorio("Pocillo blanco", 9000, 40, "Cerámica"));
            inventario.agregarProducto(new Modelo.Papeleria("Esfero plástico", 3500, 40, "Pequeño"));
            inventario.agregarProducto(new Modelo.Textil("Cartuchera", 12000, 40, "Poliéster"));
            inventario.agregarProducto(new Modelo.Textil("Monedero", 10000, 40, "Algodón"));
            inventario.agregarProducto(new Modelo.Textil("Camiseta básica", 25000, 40, "Algodón"));
        } else {
            for (String[] f : Archivos.leer(ARCHIVO_PRODUCTOS)) {
                try {
                    inventario.agregarProducto(FabricaProductos.crear(
                            f[0], f[1], Double.parseDouble(f[2]), Integer.parseInt(f[3]), f[4]));
                } catch (NegocioException | RuntimeException e) {
                    avisosDeCarga.add("Se omitió un producto con datos dañados: " + String.join(";", f));
                }
            }
        }
    }

    private void cargarProveedores() throws IOException {
        for (String[] f : Archivos.leer(ARCHIVO_PROVEEDORES)) {
            if (f.length >= 4) {
                proveedores.add(new Proveedor(f[0], f[1], f[2], f[3]));
            }
        }
    }

    private void cargarPedidos() throws IOException {
        for (String[] f : Archivos.leer(ARCHIVO_PEDIDOS)) {
            try {
                Producto producto = inventario.buscarPorNombre(f[2]);
                if (producto == null) {
                    avisosDeCarga.add("Un pedido se omitió porque su producto ya no existe: " + f[2]);
                } else {
                    Personalizacion pers = new Personalizacion(f[4], f[5], f[6], Boolean.parseBoolean(f[7]), f[8]);
                    Empaque empaque = new Empaque(f[9], f[10]);
                    RegaloPersonalizado regalo = new RegaloPersonalizado(producto, pers, empaque, Integer.parseInt(f[3]));
                    regalo.calcularPrecio();
                    regalo.registrarAbono(Double.parseDouble(f[11]));
                    regalo.setNumero(Integer.parseInt(f[0]));
                    regalo.setCliente(f[1]);
                    regalo.setFechaCreacion(LocalDate.parse(f[12]));
                    regalo.setFechaEntrega(LocalDate.parse(f[13]));
                    regalo.setEstado(f[14]);
                    regalo.setJornadaCerrada(Boolean.parseBoolean(f[15]));
                    pedidos.add(regalo);
                    if (regalo.getNumero() >= siguienteNumero) {
                        siguienteNumero = regalo.getNumero() + 1;
                    }
                }
            } catch (RuntimeException e) {
                avisosDeCarga.add("Se omitió un pedido con datos dañados: " + String.join(";", f));
            }
        }
    }

    private void cargarAgenda() throws IOException {
        for (String[] f : Archivos.leer(ARCHIVO_AGENDA)) {
            try {
                int fila = Integer.parseInt(f[0]);
                int columna = Integer.parseInt(f[1]);
                if (agenda.posicionValida(fila, columna)) {
                    Cupo cupo = agenda.obtenerCupo(fila, columna);
                    if (f[2].charAt(0) == Cupo.OCUPADO) {
                        cupo.ocupar(f[3]);
                    } else if (f[2].charAt(0) == Cupo.RESERVADO) {
                        cupo.reservar(f[3]);
                    }
                }
            } catch (RuntimeException e) {
                avisosDeCarga.add("Se omitió un cupo de la agenda con datos dañados.");
            }
        }
    }

    private void guardar() throws NegocioException {
        try {
            Archivos.guardar(ARCHIVO_PRODUCTOS, inventario.getProductos());
            Archivos.guardar(ARCHIVO_PROVEEDORES, proveedores);
            Archivos.guardar(ARCHIVO_PEDIDOS, pedidos);
            List<String> lineasAgenda = new ArrayList<>();
            for (int i = 1; i <= agenda.getFilas(); i++) {
                for (int j = 1; j <= agenda.getColumnas(); j++) {
                    Cupo cupo = agenda.obtenerCupo(i, j);
                    if (cupo.getEstado() != Cupo.LIBRE) {
                        lineasAgenda.add(i + ";" + j + ";" + cupo.getEstado() + ";"
                                + cupo.getReferencia().replace(';', ',').replace('\n', ' '));
                    }
                }
            }
            Archivos.guardarLineas(ARCHIVO_AGENDA, lineasAgenda);
        } catch (IOException e) {
            throw new NegocioException("No se pudo guardar la información en la carpeta datos/: " + e.getMessage());
        }
    }

    public void guardarTodo() throws NegocioException {
        guardar();
    }

    public List<String> getAvisosDeCarga() {
        return Collections.unmodifiableList(avisosDeCarga);
    }


    public List<Producto> getProductos() {
        return inventario.getProductos();
    }

    public List<Producto> filtrarProductos(String texto) {
        return inventario.filtrar(texto);
    }

    public List<Producto> ordenarProductos(List<Producto> lista, String criterio) {
        List<Producto> copia = new ArrayList<>(lista);
        if (criterio.equals("Precio")) {
            copia.sort((a, b) -> Double.compare(a.calcularPrecio(), b.calcularPrecio()));
        } else if (criterio.equals("Stock")) {
            copia.sort((a, b) -> Integer.compare(a.getStock(), b.getStock()));
        } else {
            copia.sort((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()));
        }
        return copia;
    }

    public Producto registrarProducto(String categoria, String nombre, String precioTxt, String stockTxt,
                                      String variante) throws NegocioException {
        String nombreLimpio = Validador.texto(nombre, "Nombre del producto");
        if (inventario.existeNombre(nombreLimpio)) {
            throw new DatoInvalidoException("Ya existe un producto con ese nombre.");
        }
        int precio = Validador.entero(precioTxt, "Precio base");
        if (precio <= 0) {
            throw new DatoInvalidoException("El precio debe ser mayor que 0.");
        }
        int stock = Validador.entero(stockTxt, "Unidades disponibles");
        if (stock < 0) {
            throw new DatoInvalidoException("Las unidades no pueden ser negativas.");
        }
        if (!inventario.hayEspacio()) {
            throw new DatoInvalidoException("El inventario está lleno (máximo " + inventario.getMaximo() + " productos).");
        }
        Producto nuevo = FabricaProductos.crear(categoria, nombreLimpio, precio, stock, variante);
        inventario.agregarProducto(nuevo);
        guardar();
        return nuevo;
    }

    public double valorInventario() {
        return inventario.calcularValorInventario();
    }

    public List<Proveedor> getProveedores() {
        return Collections.unmodifiableList(proveedores);
    }

    public Proveedor registrarProveedor(String nombre, String telefono, String correo, String suministra)
            throws NegocioException {
        Proveedor nuevo = new Proveedor(Validador.texto(nombre, "Nombre"), "", "", "");
        aplicarDatosProveedor(nuevo, nombre, telefono, correo, suministra);
        proveedores.add(nuevo);
        guardar();
        return nuevo;
    }

    public void editarProveedor(Proveedor proveedor, String nombre, String telefono, String correo,
                                String suministra) throws NegocioException {
        aplicarDatosProveedor(proveedor, nombre, telefono, correo, suministra);
        guardar();
    }

    private void aplicarDatosProveedor(Proveedor p, String nombre, String telefono, String correo, String suministra)
            throws NegocioException {
        String n = Validador.texto(nombre, "Nombre");
        String t = Validador.texto(telefono, "Teléfono");
        if (t.length() < 7) {
            throw new DatoInvalidoException("El teléfono debe tener al menos 7 caracteres.");
        }
        String c = Validador.texto(correo, "Correo");
        if (!c.contains("@")) {
            throw new DatoInvalidoException("El correo debe contener una @.");
        }
        String s = Validador.texto(suministra, "Qué suministra");
        p.setNombre(n);
        p.setTelefono(t);
        p.setCorreo(c);
        p.setSuministra(s);
    }

    public List<RegaloPersonalizado> getPedidos() {
        return Collections.unmodifiableList(pedidos);
    }

    public RegaloPersonalizado cotizar(Producto producto, String tecnica, String tamanoDiseno, String contenido,
                                       boolean servicioDiseno, String descripcion, String materialEmpaque,
                                       String tamanoEmpaque, int cantidad) {
        Personalizacion pers = new Personalizacion(tecnica, tamanoDiseno, contenido, servicioDiseno, descripcion);
        String tamano = tamanoEmpaque;
        if (materialEmpaque.equals("Sin empaque")) {
            tamano = "N/A";
        }
        Empaque empaque = new Empaque(materialEmpaque, tamano);
        RegaloPersonalizado regalo = new RegaloPersonalizado(producto, pers, empaque, cantidad);
        regalo.calcularPrecio();
        return regalo;
    }

    public void verificarStock(Producto producto, int cantidad) throws NegocioException {
        if (cantidad < 1) {
            throw new DatoInvalidoException("La cantidad debe ser al menos 1.");
        }
        if (!producto.estaDisponible()) {
            throw new StockInsuficienteException(producto.getNombre(), 0);
        }
        if (!producto.hayStock(cantidad)) {
            throw new StockInsuficienteException(producto.getNombre(), producto.getStock());
        }
    }

    public void validarDescripcion(String descripcion) throws NegocioException {
        String texto = Validador.texto(descripcion, "Descripción del diseño");
        if (texto.length() > 40) {
            throw new DatoInvalidoException("La descripción no puede superar los 40 caracteres.");
        }
    }

    public LocalDate validarEntrega(String cliente, String fechaEntregaTxt) throws NegocioException {
        Validador.texto(cliente, "Cliente");
        LocalDate entrega = Validador.fecha(fechaEntregaTxt, "Fecha de entrega");
        if (entrega.isBefore(LocalDate.now())) {
            throw new DatoInvalidoException("La fecha de entrega no puede ser anterior a hoy.");
        }
        return entrega;
    }

    public RegaloPersonalizado confirmarPedido(RegaloPersonalizado regalo, String cliente, String fechaEntregaTxt,
                                               String abonoTxt) throws NegocioException {
        String nombreCliente = Validador.texto(cliente, "Cliente");
        validarDescripcion(regalo.getPersonalizacion().getDescripcion());
        LocalDate entrega = validarEntrega(cliente, fechaEntregaTxt);
        Producto producto = regalo.getProducto();
        verificarStock(producto, regalo.getCantidad());
        int abono = Validador.entero(abonoTxt, "Abono");
        double minimo = regalo.calcularAbonoMinimo();
        if (abono < minimo || abono > regalo.getTotal()) {
            throw new AbonoInvalidoException("El abono debe estar entre $" + formatear(minimo)
                    + " (30%) y $" + formatear(regalo.getTotal()) + ".");
        }

        regalo.registrarAbono(abono);
        producto.descontarStock(regalo.getCantidad());
        regalo.setNumero(siguienteNumero);
        siguienteNumero++;
        regalo.setCliente(nombreCliente);
        regalo.setFechaCreacion(LocalDate.now());
        regalo.setFechaEntrega(entrega);
        regalo.setEstado(Catalogo.ESTADOS[0]);
        pedidos.add(regalo);
        cierre.registrar(regalo);
        guardar();
        return regalo;
    }

    public void cambiarEstado(RegaloPersonalizado regalo, String estado) throws NegocioException {
        if (estado.equals(ESTADO_ENTREGADO) && regalo.getSaldoPendiente() > 0) {
            throw new DatoInvalidoException("Cobra el saldo pendiente ($" + formatear(regalo.getSaldoPendiente())
                    + ") antes de marcar el pedido como entregado.");
        }
        regalo.setEstado(estado);
        guardar();
    }

    public void cobrarSaldo(RegaloPersonalizado regalo) throws NegocioException {
        if (regalo.getSaldoPendiente() <= 0) {
            throw new DatoInvalidoException("Este pedido ya está pago.");
        }
        regalo.registrarAbono(regalo.getTotal());
        reconstruirCierre();
        guardar();
    }

    public int pedidosActivos() {
        int total = 0;
        for (RegaloPersonalizado r : pedidos) {
            if (!r.getEstado().equals(ESTADO_ENTREGADO)) {
                total++;
            }
        }
        return total;
    }

    public int pedidosPorEntregar() {
        int total = 0;
        for (RegaloPersonalizado r : pedidos) {
            if (r.getEstado().equals(ESTADO_LISTO)) {
                total++;
            }
        }
        return total;
    }

    public double ventasDelDia() {
        double total = 0;
        for (RegaloPersonalizado r : pedidos) {
            if (r.getFechaCreacion().equals(LocalDate.now())) {
                total = total + r.getTotal();
            }
        }
        return total;
    }

    public Cierre getCierre() {
        return cierre;
    }

    private void reconstruirCierre() {
        cierre.reiniciar();
        for (RegaloPersonalizado r : pedidos) {
            if (!r.isJornadaCerrada()) {
                cierre.registrar(r);
            }
        }
    }
    public Cierre cerrarJornada() throws NegocioException {
        if (cierre.getTotalRegalos() == 0) {
            throw new DatoInvalidoException("No hay pedidos nuevos para cerrar en esta jornada.");
        }
        Cierre resumen = new Cierre();
        for (RegaloPersonalizado r : pedidos) {
            if (!r.isJornadaCerrada()) {
                resumen.registrar(r);
                r.setJornadaCerrada(true);
            }
        }
        cierre.reiniciar();
        guardar();
        return resumen;
    }

    public Map<String, Integer> ventasPorProducto() {
        HashMap<String, Integer> mapa = new HashMap<>();
        for (RegaloPersonalizado r : pedidos) {
            mapa.merge(r.getProducto().getNombre(), r.getCantidad(), (a, b) -> a + b);
        }
        return mapa;
    }

    public Map<String, Double> ventasPorCategoria() {
        HashMap<String, Double> mapa = new HashMap<>();
        for (RegaloPersonalizado r : pedidos) {
            mapa.merge(r.getProducto().categoria(), r.getTotal(), (a, b) -> a + b);
        }
        return mapa;
    }

    public Map<LocalDate, Double> ventasPorDia() {
        HashMap<LocalDate, Double> mapa = new HashMap<>();
        for (RegaloPersonalizado r : pedidos) {
            mapa.merge(r.getFechaCreacion(), r.getTotal(), (a, b) -> a + b);
        }
        return mapa;
    }

    public double ventasTotales() {
        double total = 0;
        for (RegaloPersonalizado r : pedidos) {
            total = total + r.getTotal();
        }
        return total;
    }

    public int unidadesVendidas() {
        int total = 0;
        for (RegaloPersonalizado r : pedidos) {
            total = total + r.getCantidad();
        }
        return total;
    }

    public double ticketPromedio() {
        double promedio = 0;
        if (!pedidos.isEmpty()) {
            promedio = ventasTotales() / pedidos.size();
        }
        return promedio;
    }

    public AgendaProduccion getAgenda() {
        return agenda;
    }

    public void ocuparCupo(int fila, int columna, String referencia) throws NegocioException {
        String ref = Validador.texto(referencia, "Referencia del pedido");
        if (!agenda.ocupar(fila, columna, ref)) {
            throw new CupoNoDisponibleException("Ese cupo ya está ocupado.");
        }
        guardar();
    }

    public void reservarCupo(int fila, int columna, String referencia) throws NegocioException {
        String ref = Validador.texto(referencia, "Referencia de la reserva");
        if (!agenda.reservar(fila, columna, ref)) {
            throw new CupoNoDisponibleException("Solo se puede reservar un cupo libre.");
        }
        guardar();
    }

    public void liberarCupo(int fila, int columna) throws NegocioException {
        if (!agenda.liberar(fila, columna)) {
            throw new CupoNoDisponibleException("Ese cupo ya está libre.");
        }
        guardar();
    }
    public int contarCupos(char estado) {
        int total = 0;
        for (int i = 1; i <= agenda.getFilas(); i++) {
            for (int j = 1; j <= agenda.getColumnas(); j++) {
                if (agenda.obtenerCupo(i, j).getEstado() == estado) {
                    total++;
                }
            }
        }
        return total;
    }


    private static String formatear(double valor) {
        return String.format(java.util.Locale.forLanguageTag("es-CO"), "%,.0f", valor);
    }
}
