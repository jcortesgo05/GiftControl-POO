package Interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.JPanel;

public class GraficaDona extends JPanel {
    public static final Color[] PALETA = {
        new Color(0x4A22C9), new Color(0x8B6CF0), new Color(0xC9BDF7), new Color(0x2A9D8F), new Color(0xE9A23B)
    };

    private final List<String> nombres = new ArrayList<>();
    private final List<Double> valores = new ArrayList<>();
    private double total = 0;

    public GraficaDona() {
        setOpaque(false);
        setPreferredSize(new Dimension(220, 200));
    }

    public void setDatos(Map<String, Double> datos) {
        nombres.clear();
        valores.clear();
        total = 0;
        // Se ordena de mayor a menor con una lambda
        datos.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(e -> {
                    nombres.add(e.getKey());
                    valores.add(e.getValue());
                    total = total + e.getValue();
                });
        repaint();
    }

    public List<String> getNombres() { return nombres; }
    public List<Double> getValores() { return valores; }
    public double getTotal() { return total; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int lado = Math.min(getWidth(), getHeight()) - 16;
        int x = (getWidth() - lado) / 2;
        int y = (getHeight() - lado) / 2;
        float grosor = Math.max(18f, lado * 0.17f);
        int margen = (int) (grosor / 2);
        if (total <= 0) {
            g2.setStroke(new BasicStroke(grosor));
            g2.setColor(new Color(0xEDEAF6));
            g2.drawOval(x + margen, y + margen, lado - 2 * margen, lado - 2 * margen);
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.setFont(Tema.fuente(Font.PLAIN, 12));
            String t = "Sin ventas aún";
            g2.drawString(t, (getWidth() - g2.getFontMetrics().stringWidth(t)) / 2, getHeight() / 2 + 4);
        } else {
            double inicio = 90;
            g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < valores.size(); i++) {
                double barrido = -360.0 * valores.get(i) / total;
                g2.setColor(PALETA[i % PALETA.length]);
                g2.draw(new Arc2D.Double(x + margen, y + margen, lado - 2 * margen, lado - 2 * margen,
                        inicio, barrido, Arc2D.OPEN));
                inicio += barrido;
            }
            String monto = Tema.pesos(total);
            g2.setColor(Tema.TEXTO);
            g2.setFont(Tema.fuente(Font.BOLD, 15));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(monto, (getWidth() - fm.stringWidth(monto)) / 2, getHeight() / 2 + 2);
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.setFont(Tema.fuente(Font.PLAIN, 11));
            String sub = "Total";
            g2.drawString(sub, (getWidth() - g2.getFontMetrics().stringWidth(sub)) / 2, getHeight() / 2 + 18);
        }
        g2.dispose();
    }
}
