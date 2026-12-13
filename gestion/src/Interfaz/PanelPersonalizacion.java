package Interfaz;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import Excepciones.NegocioException;
import Productos.Producto;
import Productos.RegaloPersonalizado;
import Servicio.Catalogo;
import Servicio.Negocio;
import Servicio.Validador;


public class PanelPersonalizacion extends Pagina {
    private static final String[] NOMBRES_PASOS = {"Producto", "Personalización", "Entrega", "Resumen"};

    private final Consumer<String> irA;
    private int paso = 0;
    private boolean cargando = false;

    private final IndicadorPasos indicador = new IndicadorPasos();
    private final VistaProducto vista = new VistaProducto();
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenidoPasos = new JPanel(cartas);
    private final JComboBox<Producto> comboProducto = new JComboBox<>();
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 1, 1));
    private final JLabel infoStock = Tema.etiqueta(" ", 12, false, Tema.TEXTO_SUAVE);
    private final JComboBox<String> comboTecnica = Tema.combo(new String[] {"-"});
    private final JComboBox<String> comboTamanoDiseno = Tema.combo(Catalogo.TAMANOS_DISENO);
    private final JComboBox<String> comboContenido = Tema.combo(Catalogo.CONTENIDOS);
    private final JCheckBox servicioDiseno = new JCheckBox("Requiere servicio de diseño (+$35.000)");
    private final JTextField descripcion = Tema.campo(20);
    private final JLabel contador = Tema.etiqueta("0/40", 11.5f, false, Tema.TEXTO_SUAVE);
    private final JTextField cliente = Tema.campo(20);
    private final JTextField fechaEntrega = Tema.campo(20);
    private final JComboBox<String> comboMaterial = Tema.combo(Catalogo.MATERIALES_EMPAQUE);
    private final JComboBox<String> comboTamanoEmpaque = Tema.combo(Catalogo.TAMANOS_EMPAQUE);
    private final JPanel filasResumen = new JPanel(new GridBagLayout());
    private final JTextField abono = Tema.campo(20);
    private final JLabel avisoAbono = Tema.etiqueta(" ", 12, false, Tema.TEXTO_SUAVE);
    private final JLabel lblBase = Tema.etiqueta("", 12.5f, false, Tema.TEXTO);
    private final JLabel lblPers = Tema.etiqueta("", 12.5f, false, Tema.TEXTO);
    private final JLabel lblEmpaque = Tema.etiqueta("", 12.5f, false, Tema.TEXTO);
    private final JLabel lblUnidad = Tema.etiqueta("", 12.5f, false, Tema.TEXTO);
    private final JLabel lblTotal = Tema.etiqueta("", 18, true, Tema.MORADO);

    private final Boton botonAtras = Boton.secundario("Atrás");
    private final Boton botonSiguiente = Boton.primario("Siguiente");

    public PanelPersonalizacion(Negocio negocio, Consumer<String> irA) {
        super(negocio, "Crear regalo personalizado");
        this.irA = irA;

        configurarCampos();
        contenidoPasos.setOpaque(false);
        contenidoPasos.add(pasoProducto(), "0");
        contenidoPasos.add(pasoPersonalizacion(), "1");
        contenidoPasos.add(pasoEntrega(), "2");
        contenidoPasos.add(pasoResumen(), "3");

        Tarjeta izquierda = new Tarjeta();
        izquierda.setPreferredSize(new Dimension(270, 100));
        izquierda.add(vista, BorderLayout.NORTH);
        JPanel cot = new JPanel();
        cot.setOpaque(false);
        cot.setLayout(new BoxLayout(cot, BoxLayout.Y_AXIS));
        cot.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
        cot.add(Tema.etiqueta("Cotización", 14, true, Tema.TEXTO));
        cot.add(Box.createVerticalStrut(8));
        for (JLabel l : new JLabel[] {lblBase, lblPers, lblEmpaque, lblUnidad}) {
            l.setAlignmentX(LEFT_ALIGNMENT);
            cot.add(l);
            cot.add(Box.createVerticalStrut(4));
        }
        cot.add(Box.createVerticalStrut(6));
        cot.add(Tema.etiqueta("Total del pedido", 12, false, Tema.TEXTO_SUAVE));
        cot.add(lblTotal);
        izquierda.add(cot, BorderLayout.CENTER);

        Tarjeta derecha = new Tarjeta();
        derecha.add(contenidoPasos, BorderLayout.CENTER);
        JPanel botones = new JPanel(new BorderLayout());
        botones.setOpaque(false);
        botones.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        botones.add(botonAtras, BorderLayout.WEST);
        botones.add(botonSiguiente, BorderLayout.EAST);
        derecha.add(botones, BorderLayout.SOUTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridx = 0;
        c.weightx = 0;
        c.insets = new Insets(0, 0, 0, 16);
        centro.add(izquierda, c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        centro.add(derecha, c);

        cuerpo.add(indicador, BorderLayout.NORTH);
        cuerpo.add(centro, BorderLayout.CENTER);

        botonAtras.addActionListener(e -> atras());
        botonSiguiente.addActionListener(e -> siguiente());
        mostrarPaso();
    }

    private void configurarCampos() {
        comboProducto.setFont(Tema.fuente(Font.PLAIN, 13));
        comboProducto.setBackground(Color.WHITE);
        comboProducto.setPreferredSize(new Dimension(300, 36));
        comboProducto.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean seleccionado, boolean foco) {
                JLabel l = (JLabel) super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                if (valor instanceof Producto p) {
                    String disponible = p.estaDisponible() ? p.getStock() + " uds" : "Agotado";
                    l.setText(p.getNombre() + "  ·  " + p.categoria() + " " + p.variante().toLowerCase()
                            + "  ·  " + disponible);
                }
                return l;
            }
        });
        Tema.estilarCampo(((JSpinner.DefaultEditor) cantidad.getEditor()).getTextField());
        cantidad.setFont(Tema.fuente(Font.PLAIN, 13));
        cantidad.setPreferredSize(new Dimension(120, 36));
        servicioDiseno.setOpaque(false);
        servicioDiseno.setFont(Tema.fuente(Font.PLAIN, 13));
        servicioDiseno.setForeground(Tema.TEXTO);
        fechaEntrega.setText(LocalDate.now().plusDays(7).format(Validador.FORMATO_FECHA));

        comboProducto.addActionListener(e -> alCambiarProducto());
        cantidad.addChangeListener(e -> actualizarCotizacion());
        comboTecnica.addActionListener(e -> actualizarCotizacion());
        comboTamanoDiseno.addActionListener(e -> actualizarCotizacion());
        comboContenido.addActionListener(e -> actualizarCotizacion());
        servicioDiseno.addActionListener(e -> actualizarCotizacion());
        comboMaterial.addActionListener(e -> {
            comboTamanoEmpaque.setEnabled(!"Sin empaque".equals(comboMaterial.getSelectedItem()));
            actualizarCotizacion();
        });
        comboTamanoEmpaque.addActionListener(e -> actualizarCotizacion());
        Tema.alCambiar(descripcion, () -> {
            int n = descripcion.getText().length();
            contador.setText(n + "/40");
            contador.setForeground(n > 40 ? Tema.ROJO : Tema.TEXTO_SUAVE);
            actualizarCotizacion();
        });
    }

    private JPanel contenedorPaso(String titulo, String subtitulo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        JPanel encabezado = tituloDeTarjeta(titulo, subtitulo);
        encabezado.setAlignmentX(LEFT_ALIGNMENT);
        p.add(encabezado);
        return p;
    }

    private JPanel pasoProducto() {
        JPanel p = contenedorPaso("1. Elige el producto", "Selecciona qué regalo vas a personalizar y cuántas unidades.");
        p.add(Tema.fila("Producto", comboProducto));
        p.add(Tema.fila("Cantidad", cantidad));
        infoStock.setAlignmentX(LEFT_ALIGNMENT);
        p.add(infoStock);
        return envolver(p);
    }

    private JPanel pasoPersonalizacion() {
        JPanel p = contenedorPaso("2. Detalles de personalización",
                "Técnica, tamaño y contenido del diseño. Las técnicas dependen del producto.");
        p.add(Tema.fila("Técnica de estampado", comboTecnica));
        p.add(Tema.fila("Tamaño del diseño", comboTamanoDiseno));
        p.add(Tema.fila("Tipo de contenido", comboContenido));
        servicioDiseno.setAlignmentX(LEFT_ALIGNMENT);
        p.add(servicioDiseno);
        p.add(Box.createVerticalStrut(12));
        JPanel filaDesc = Tema.fila("Texto o descripción del diseño (máx. 40 caracteres)", descripcion);
        contador.setAlignmentX(LEFT_ALIGNMENT);
        p.add(filaDesc);
        p.add(contador);
        return envolver(p);
    }

    private JPanel pasoEntrega() {
        JPanel p = contenedorPaso("3. Entrega y empaque", "¿Para quién es y cuándo se entrega?");
        p.add(Tema.fila("Nombre del cliente", cliente));
        p.add(Tema.fila("Fecha de entrega (dd/mm/aaaa)", fechaEntrega));
        p.add(Tema.fila("Material del empaque", comboMaterial));
        p.add(Tema.fila("Tamaño del empaque", comboTamanoEmpaque));
        return envolver(p);
    }

    private JPanel pasoResumen() {
        JPanel p = contenedorPaso("4. Resumen del pedido", "Revisa los datos y registra el abono para confirmar la venta.");
        filasResumen.setOpaque(false);
        filasResumen.setAlignmentX(LEFT_ALIGNMENT);
        p.add(filasResumen);
        p.add(Box.createVerticalStrut(10));
        p.add(Tema.fila("Valor del abono (pesos)", abono));
        avisoAbono.setAlignmentX(LEFT_ALIGNMENT);
        p.add(avisoAbono);
        return envolver(p);
    }
    private JPanel envolver(JPanel contenido) {
        JPanel marco = new JPanel(new BorderLayout());
        marco.setOpaque(false);
        marco.add(contenido, BorderLayout.NORTH);
        return marco;
    }

    private Producto productoElegido() {
        return (Producto) comboProducto.getSelectedItem();
    }

    private int cantidadElegida() {
        return (Integer) cantidad.getValue();
    }

    private void alCambiarProducto() {
        if (cargando) {
            return;
        }
        Producto p = productoElegido();
        cargando = true;
        if (p != null) {
            comboTecnica.setModel(new DefaultComboBoxModel<>(p.tecnicasDisponibles()));
            int max = Math.max(1, p.getStock());
            cantidad.setModel(new SpinnerNumberModel(Math.min(cantidadElegida(), max), 1, max, 1));
            infoStock.setText(p.estaDisponible() ? "Disponibles: " + p.getStock() + " unidades"
                    : "Este producto está agotado.");
            infoStock.setForeground(p.estaDisponible() ? Tema.TEXTO_SUAVE : Tema.ROJO);
        }
        cargando = false;
        actualizarCotizacion();
    }
    private RegaloPersonalizado construirRegalo() {
        return negocio.cotizar(productoElegido(), (String) comboTecnica.getSelectedItem(),
                (String) comboTamanoDiseno.getSelectedItem(), (String) comboContenido.getSelectedItem(),
                servicioDiseno.isSelected(), descripcion.getText().trim(), (String) comboMaterial.getSelectedItem(),
                (String) comboTamanoEmpaque.getSelectedItem(), cantidadElegida());
    }

    private void actualizarCotizacion() {
        if (cargando) {
            return;
        }
        Producto p = productoElegido();
        if (p == null || comboTecnica.getSelectedItem() == null) {
            lblBase.setText("Producto: -");
            lblPers.setText("Personalización: -");
            lblEmpaque.setText("Empaque: -");
            lblUnidad.setText("Precio por unidad: -");
            lblTotal.setText("-");
            vista.setProducto(null, "");
            return;
        }
        RegaloPersonalizado r = construirRegalo();
        lblBase.setText("Producto: " + Tema.pesos(p.calcularPrecio()));
        lblPers.setText("Personalización: " + Tema.pesos(r.getPersonalizacion().getCostoAdicional()));
        lblEmpaque.setText("Empaque: " + Tema.pesos(r.getEmpaque().getCosto()));
        lblUnidad.setText("Precio por unidad: " + Tema.pesos(r.getPrecioUnitario()));
        lblTotal.setText(Tema.pesos(r.getTotal()));
        vista.setProducto(p, descripcion.getText().trim());
    }

    private void mostrarPaso() {
        cartas.show(contenidoPasos, String.valueOf(paso));
        indicador.setPaso(paso);
        botonAtras.setEnabled(paso > 0);
        botonSiguiente.setText(paso == 3 ? "Confirmar pedido" : "Siguiente");
        if (paso == 3) {
            cargarResumen();
        }
    }

    private void cargarResumen() {
        RegaloPersonalizado r = construirRegalo();
        filasResumen.removeAll();
        String[][] datos = {
            {"Producto", r.getProducto().getNombre() + " × " + r.getCantidad()},
            {"Técnica", r.getPersonalizacion().getTecnica() + " · " + r.getPersonalizacion().getTamanoDiseno()
                    + " · " + r.getPersonalizacion().getTipoContenido()},
            {"Diseño", r.getPersonalizacion().getDescripcion()
                    + (r.getPersonalizacion().isServicioDiseno() ? " (con servicio de diseño)" : "")},
            {"Cliente", cliente.getText().trim()},
            {"Entrega", fechaEntrega.getText().trim()},
            {"Empaque", r.getEmpaque().getMaterial()
                    + ("Sin empaque".equals(r.getEmpaque().getMaterial()) ? "" : " (" + r.getEmpaque().getTamano() + ")")},
            {"Precio por unidad", Tema.pesos(r.getPrecioUnitario())},
            {"Total", Tema.pesos(r.getTotal())},
        };
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        for (String[] d : datos) {
            c.gridx = 0;
            c.weightx = 0;
            c.insets = new Insets(2, 0, 2, 24);
            filasResumen.add(Tema.etiqueta(d[0], 12.5f, false, Tema.TEXTO_SUAVE), c);
            c.gridx = 1;
            c.weightx = 1;
            c.insets = new Insets(2, 0, 2, 0);
            filasResumen.add(Tema.etiqueta(d[1], 13, d[0].equals("Total"), Tema.TEXTO), c);
            c.gridy++;
        }
        filasResumen.revalidate();
        filasResumen.repaint();
        abono.setText(String.valueOf((long) Math.ceil(r.calcularAbonoMinimo())));
        avisoAbono.setText("Abono mínimo (30%): " + Tema.pesos(r.calcularAbonoMinimo())
                + "  ·  Total: " + Tema.pesos(r.getTotal()));
    }

    private void atras() {
        if (paso > 0) {
            paso--;
            mostrarPaso();
        }
    }

    private void siguiente() {
        Producto p = productoElegido();
        if (p == null) {
            Tema.error(this, "Primero registra un producto en la pantalla Productos.");
            return;
        }
        try {
            if (paso == 0) {
                negocio.verificarStock(p, cantidadElegida());
            } else if (paso == 1) {
                negocio.validarDescripcion(descripcion.getText());
            } else if (paso == 2) {
                negocio.validarEntrega(cliente.getText(), fechaEntrega.getText());
            }
            if (paso < 3) {
                paso++;
                mostrarPaso();
            } else {
                confirmar();
            }
        } catch (NegocioException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void confirmar() throws NegocioException {
        RegaloPersonalizado regalo = negocio.confirmarPedido(construirRegalo(), cliente.getText(),
                fechaEntrega.getText(), abono.getText());
        Tema.info(this, "Pedido #" + regalo.getNumero() + " registrado.\nAbono recibido: "
                + Tema.pesos(regalo.getAbono()) + "\nSaldo pendiente: " + Tema.pesos(regalo.getSaldoPendiente()));
        reiniciar();
        irA.accept("Regalos");
    }

    private void reiniciar() {
        paso = 0;
        descripcion.setText("");
        cliente.setText("");
        abono.setText("");
        servicioDiseno.setSelected(false);
        fechaEntrega.setText(LocalDate.now().plusDays(7).format(Validador.FORMATO_FECHA));
        cargarProductos();
        mostrarPaso();
    }

    private void cargarProductos() {
        Producto anterior = productoElegido();
        List<Producto> lista = negocio.getProductos();
        cargando = true;
        comboProducto.setModel(new DefaultComboBoxModel<>(lista.toArray(new Producto[0])));
        if (anterior != null && lista.contains(anterior)) {
            comboProducto.setSelectedItem(anterior);
        }
        cargando = false;
        alCambiarProducto();
    }

    @Override
    public void actualizar() {
        cargarProductos();
    }

    private static class IndicadorPasos extends JPanel {
        private int actual = 0;

        IndicadorPasos() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 64));
        }

        void setPaso(int paso) {
            actual = paso;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int n = NOMBRES_PASOS.length;
            int ancho = getWidth();
            int ranura = ancho / n;
            int cy = 18;
            for (int i = 0; i < n; i++) {
                int cx = ranura * i + ranura / 2;
                if (i < n - 1) {
                    g2.setColor(i < actual ? Tema.MORADO : new Color(0xD9D5E8));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(cx + 20, cy, cx + ranura - 20, cy);
                }
                boolean hecho = i < actual;
                boolean enCurso = i == actual;
                g2.setColor(hecho || enCurso ? Tema.MORADO : Color.WHITE);
                g2.fillOval(cx - 15, cy - 15, 30, 30);
                g2.setColor(hecho || enCurso ? Tema.MORADO : new Color(0xD0CCE3));
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(cx - 15, cy - 15, 30, 30);
                if (hecho) {
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(cx - 6, cy, cx - 2, cy + 5);
                    g2.drawLine(cx - 2, cy + 5, cx + 7, cy - 5);
                } else {
                    g2.setColor(enCurso ? Color.WHITE : Tema.TEXTO_SUAVE);
                    g2.setFont(Tema.fuente(Font.BOLD, 13));
                    String num = String.valueOf(i + 1);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(num, cx - fm.stringWidth(num) / 2, cy + 5);
                }
                g2.setColor(enCurso ? Tema.TEXTO : Tema.TEXTO_SUAVE);
                g2.setFont(Tema.fuente(enCurso ? Font.BOLD : Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(NOMBRES_PASOS[i], cx - fm.stringWidth(NOMBRES_PASOS[i]) / 2, cy + 34);
            }
            g2.dispose();
        }
    }
    private static class VistaProducto extends JPanel {
        private Producto producto;
        private String texto = "";

        VistaProducto() {
            setOpaque(false);
            setPreferredSize(new Dimension(230, 230));
        }

        void setProducto(Producto producto, String texto) {
            this.producto = producto;
            this.texto = texto;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            g2.setPaint(new GradientPaint(0, 0, new Color(0xF1EDFF), 0, 170, new Color(0xE2DAFF)));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, 170, 16, 16));
            int cx = w / 2;
            if (producto != null) {
                String cat = producto.categoria();
                Color cuerpo = new Color(0xFFFFFF);
                g2.setColor(cuerpo);
                int tx;
                int ty;
                int tw;
                if (cat.equals("Accesorio")) {
                    g2.fill(new RoundRectangle2D.Double(cx - 50, 40, 90, 100, 18, 18));
                    g2.setColor(cuerpo);
                    g2.setStroke(new BasicStroke(12f));
                    g2.draw(new Arc2D.Double(cx + 18, 62, 46, 54, -90, 180, Arc2D.OPEN));
                    g2.setColor(new Color(0xCFC4F7));
                    g2.fill(new RoundRectangle2D.Double(cx - 50, 40, 90, 10, 8, 8));
                    tx = cx - 45;
                    tw = 80;
                    ty = 98;
                } else if (cat.equals("Papelería")) {
                    g2.fill(new RoundRectangle2D.Double(cx - 48, 24, 96, 124, 10, 10));
                    g2.setColor(Tema.MORADO);
                    g2.fill(new RoundRectangle2D.Double(cx - 48, 24, 14, 124, 6, 6));
                    g2.setColor(new Color(0xCFC4F7));
                    for (int i = 0; i < 6; i++) {
                        g2.fillOval(cx - 55, 36 + i * 20, 8, 8);
                    }
                    tx = cx - 28;
                    tw = 72;
                    ty = 92;
                } else {
                    Path2D camiseta = new Path2D.Double();
                    camiseta.moveTo(cx - 28, 26);
                    camiseta.lineTo(cx - 62, 50);
                    camiseta.lineTo(cx - 48, 72);
                    camiseta.lineTo(cx - 34, 64);
                    camiseta.lineTo(cx - 34, 144);
                    camiseta.lineTo(cx + 34, 144);
                    camiseta.lineTo(cx + 34, 64);
                    camiseta.lineTo(cx + 48, 72);
                    camiseta.lineTo(cx + 62, 50);
                    camiseta.lineTo(cx + 28, 26);
                    camiseta.quadTo(cx, 44, cx - 28, 26);
                    camiseta.closePath();
                    g2.fill(camiseta);
                    tx = cx - 30;
                    tw = 60;
                    ty = 98;
                }
                if (!texto.isEmpty()) {
                    g2.setColor(Tema.MORADO);
                    g2.setFont(Tema.fuente(Font.BOLD, 11));
                    String t = texto;
                    FontMetrics fm = g2.getFontMetrics();
                    while (fm.stringWidth(t) > tw && t.length() > 1) {
                        t = t.substring(0, t.length() - 1);
                    }
                    g2.drawString(t, tx + (tw - fm.stringWidth(t)) / 2, ty);
                }
                g2.setColor(Tema.TEXTO);
                g2.setFont(Tema.fuente(Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                String nombre = producto.getNombre();
                g2.drawString(nombre, Math.max(0, (w - fm.stringWidth(nombre)) / 2), 196);
                g2.setColor(Tema.TEXTO_SUAVE);
                g2.setFont(Tema.fuente(Font.PLAIN, 12));
                String base = "Base " + Tema.pesos(producto.calcularPrecio());
                g2.drawString(base, (w - g2.getFontMetrics().stringWidth(base)) / 2, 216);
            } else {
                g2.setColor(Tema.TEXTO_SUAVE);
                g2.setFont(Tema.fuente(Font.PLAIN, 12));
                String t = "Sin productos";
                g2.drawString(t, (w - g2.getFontMetrics().stringWidth(t)) / 2, 90);
            }
            g2.dispose();
        }
    }
}
