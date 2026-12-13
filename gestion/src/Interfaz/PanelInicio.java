package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import Productos.RegaloPersonalizado;
import Servicio.Negocio;

public class PanelInicio extends Pagina {
    private final JLabel activos = cifra();
    private final JLabel productos = cifra();
    private final JLabel porEntregar = cifra();
    private final JLabel ventasDia = cifra();
    private final JPanel listaRecientes = new JPanel();

    public PanelInicio(Negocio negocio, Consumer<String> irA) {
        super(negocio, "Inicio");

        JPanel banner = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, new Color(0x2E0F92), getWidth(), getHeight(), new Color(0x5B2FE0)));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillOval(getWidth() - 180, -60, 240, 240);
                g2.fillOval(getWidth() - 90, 40, 150, 150);
                g2.dispose();
            }
        };
        banner.setOpaque(false);
        banner.setBorder(new EmptyBorder(24, 28, 24, 28));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.add(Tema.etiqueta("REGALOS · PERSONALIZADOS · CONTROL", 10.5f, true, new Color(0xCFC4FA)));
        textos.add(Box.createVerticalStrut(6));
        textos.add(Tema.etiqueta("Todo tu negocio en un solo lugar", 26, true, Color.WHITE));
        textos.add(Box.createVerticalStrut(6));
        textos.add(Tema.etiqueta("Gestiona pedidos, productos e inventario de regalos desde una sola pantalla.",
                13, false, new Color(0xE4DDFB)));
        banner.add(textos, BorderLayout.WEST);


        JPanel cifras = new JPanel(new GridLayout(1, 4, 14, 0));
        cifras.setOpaque(false);
        cifras.add(tarjetaDeCifra("Pedidos activos", activos));
        cifras.add(tarjetaDeCifra("Productos", productos));
        cifras.add(tarjetaDeCifra("Por entregar", porEntregar));
        cifras.add(tarjetaDeCifra("Ventas del día", ventasDia));

        Tarjeta recientes = new Tarjeta();
        recientes.add(tituloDeTarjeta("Pedidos recientes", "Los últimos regalos que se registraron."), BorderLayout.NORTH);
        listaRecientes.setOpaque(false);
        listaRecientes.setLayout(new BoxLayout(listaRecientes, BoxLayout.Y_AXIS));
        recientes.add(listaRecientes, BorderLayout.CENTER);

        Tarjeta actividad = new Tarjeta();
        actividad.add(tituloDeTarjeta("Actividad", "Atajos para lo de todos los días."), BorderLayout.NORTH);
        JPanel atajos = new JPanel();
        atajos.setOpaque(false);
        atajos.setLayout(new BoxLayout(atajos, BoxLayout.Y_AXIS));
        atajos.add(atajo("Nuevo pedido", "Crear un regalo personalizado", () -> irA.accept("Personalizacion")));
        atajos.add(atajo("Inventario", "Revisar productos y stock", () -> irA.accept("Productos")));
        atajos.add(atajo("Proveedores", "Consultar contactos", () -> irA.accept("Proveedores")));
        atajos.add(atajo("Agenda", "Ver cupos de producción", () -> irA.accept("Agenda")));
        actividad.add(atajos, BorderLayout.CENTER);

        JPanel abajo = new JPanel(new GridBagLayout());
        abajo.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 1.6;
        c.insets = new Insets(0, 0, 0, 14);
        abajo.add(recientes, c);
        c.gridx = 1;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        abajo.add(actividad, c);

        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(banner, BorderLayout.NORTH);
        arriba.add(cifras, BorderLayout.CENTER);
        cuerpo.add(arriba, BorderLayout.NORTH);
        cuerpo.add(abajo, BorderLayout.CENTER);
    }

    private JPanel atajo(String titulo, String detalle, Runnable accion) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(8, 10, 8, 10));
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 56));
        p.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel t = new JPanel();
        t.setOpaque(false);
        t.setLayout(new BoxLayout(t, BoxLayout.Y_AXIS));
        t.add(Tema.etiqueta(titulo, 14, true, Tema.MORADO));
        t.add(Tema.etiqueta(detalle, 12, false, Tema.TEXTO_SUAVE));
        p.add(t, BorderLayout.CENTER);
        p.add(Tema.etiqueta("›", 20, false, Tema.TEXTO_SUAVE), BorderLayout.EAST);
        p.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                accion.run();
            }
        });
        return p;
    }

    private JPanel filaReciente(RegaloPersonalizado r) {
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setOpaque(false);
        fila.setBorder(new EmptyBorder(8, 0, 8, 0));
        fila.setAlignmentX(LEFT_ALIGNMENT);
        fila.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 52));
        fila.add(Tema.etiqueta("#" + r.getNumero(), 12.5f, true, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        JPanel centro = new JPanel();
        centro.setOpaque(false);
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.add(Tema.etiqueta(r.getProducto().getNombre() + " × " + r.getCantidad(), 13.5f, true, Tema.TEXTO));
        centro.add(Tema.etiqueta(r.getCliente() + " · entrega " + r.getFechaEntrega().format(
                Servicio.Validador.FORMATO_FECHA), 12, false, Tema.TEXTO_SUAVE));
        fila.add(centro, BorderLayout.CENTER);
        Color[] colores = RenderizadorEstado.coloresDe(r.getEstado());
        fila.add(Tema.etiqueta(r.getEstado(), 12, true, colores[1]), BorderLayout.EAST);
        return fila;
    }

    @Override
    public void actualizar() {
        activos.setText(String.valueOf(negocio.pedidosActivos()));
        productos.setText(String.valueOf(negocio.getProductos().size()));
        porEntregar.setText(String.valueOf(negocio.pedidosPorEntregar()));
        ventasDia.setText(Tema.pesos(negocio.ventasDelDia()));

        listaRecientes.removeAll();
        List<RegaloPersonalizado> pedidos = negocio.getPedidos();
        if (pedidos.isEmpty()) {
            JLabel vacio = Tema.etiqueta("Aún no hay pedidos. Crea el primero desde \"Nuevo pedido\".", 13, false,
                    Tema.TEXTO_SUAVE);
            vacio.setAlignmentX(LEFT_ALIGNMENT);
            listaRecientes.add(vacio);
        } else {
            int desde = Math.max(0, pedidos.size() - 4);
            for (int i = pedidos.size() - 1; i >= desde; i--) {
                listaRecientes.add(filaReciente(pedidos.get(i)));
            }
        }
        listaRecientes.revalidate();
        listaRecientes.repaint();
    }
}
