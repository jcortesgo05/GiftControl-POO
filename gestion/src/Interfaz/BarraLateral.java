package Interfaz;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import javax.imageio.ImageIO;
import java.util.function.Consumer;
import javax.swing.JPanel;

public class BarraLateral extends JPanel {
    private static final String[][] ITEMS = {
        {"Inicio", "Inicio", "inicio"},
        {"Productos", "Productos", "productos"},
        {"Personalizacion", "Personalización", "personalizacion"},
        {"Regalos", "Regalos", "regalos"},
        {"Proveedores", "Proveedores", "proveedores"},
        {"Cierre", "Cierre del día", "cierre"},
        {"Agenda", "Agenda de producción", "agenda"},
        {"Reportes", "Reportes", "reportes"}
    };

    private final ArrayList<ItemMenu> items = new ArrayList<>();
    private final Consumer<String> alElegir;
    private final BufferedImage logo = cargarLogo();

    private static BufferedImage cargarLogo() {
        BufferedImage imagen = null;
        for (String nombre : new String[] {"recursos/logo.png", "recursos/logo.jpg", "gestion/recursos/logo.png", "gestion/recursos/logo.jpg", "../recursos/logo.png", "../recursos/logo.jpg"}) {
            File archivo = new File(nombre);
            if (imagen == null && archivo.exists()) {
                try {
                    imagen = ImageIO.read(archivo);
                } catch (java.io.IOException e) {
                    imagen = null;
                }
            }
        }
        return imagen;
    }

    public BarraLateral(Consumer<String> alElegir) {
        this.alElegir = alElegir;
        setLayout(null);
        setPreferredSize(new Dimension(232, 700));
        int y = 112;
        for (String[] datos : ITEMS) {
            ItemMenu item = new ItemMenu(datos[0], datos[1], datos[2]);
            item.setBounds(14, y, 204, 40);
            item.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    seleccionar(item.clave);
                    alElegir.accept(item.clave);
                }
            });
            items.add(item);
            add(item);
            y += 44;
        }
    }

    public void seleccionar(String clave) {
        for (ItemMenu item : items) {
            item.activo = item.clave.equals(clave);
            item.repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, new Color(0x5A30DD), 0, getHeight(), new Color(0x280A80)));
        g2.fillRect(0, 0, getWidth(), getHeight());

        if (logo != null) {
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(20, 26, 44, 44, 12, 12));
            double escala = Math.min(36.0 / logo.getWidth(), 36.0 / logo.getHeight());
            int w = (int) Math.round(logo.getWidth() * escala);
            int h = (int) Math.round(logo.getHeight() * escala);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.drawImage(logo, 20 + (44 - w) / 2, 26 + (44 - h) / 2, w, h, null);
        }

        g2.setColor(Color.WHITE);
        g2.setFont(Tema.fuente(Font.BOLD, 17));
        g2.drawString("GiftControl", 74, 47);
        g2.setColor(new Color(0xC9BDF5));
        g2.setFont(Tema.fuente(Font.PLAIN, 9.5f));
        g2.drawString("SISTEMA DE GESTIÓN", 74, 62);
        g2.dispose();
    }
    private static class ItemMenu extends JPanel {
        final String clave;
        final String texto;
        final String icono;
        boolean activo = false;
        boolean encima = false;

        ItemMenu(String clave, String texto, String icono) {
            this.clave = clave;
            this.texto = texto;
            this.icono = icono;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (activo) {
                g2.setColor(new Color(255, 255, 255, 46));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (encima) {
                g2.setColor(new Color(255, 255, 255, 22));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            Color c = activo ? Color.WHITE : new Color(0xD8CEFA);
            Iconos.dibujar(g2, icono, 14, 11, 18, c);
            g2.setColor(c);
            g2.setFont(Tema.fuente(activo ? Font.BOLD : Font.PLAIN, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texto, 44, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
