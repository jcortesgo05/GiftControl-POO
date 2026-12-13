package Interfaz;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import javax.swing.JPanel;

public class GraficaBarras extends JPanel {
    private static final int DIAS = 7;
    private final double[] valores = new double[DIAS];
    private final String[] etiquetas = new String[DIAS];

    public GraficaBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(320, 200));
        setDatos(java.util.Collections.emptyMap());
    }

    public void setDatos(Map<LocalDate, Double> ventasPorDia) {
        LocalDate hoy = LocalDate.now();
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM");
        for (int i = 0; i < DIAS; i++) {
            LocalDate dia = hoy.minusDays(DIAS - 1 - i);
            valores[i] = ventasPorDia.getOrDefault(dia, 0.0);
            etiquetas[i] = dia.format(formato);
        }
        repaint();
    }

    public double[] getValores() { return valores; }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int izq = 8;
        int abajo = 24;
        int arriba = 22;
        int areaAlto = getHeight() - abajo - arriba;
        int areaAncho = getWidth() - izq * 2;
        double maximo = 0;
        for (double v : valores) {
            maximo = Math.max(maximo, v);
        }
        int ranura = areaAncho / DIAS;
        int barra = Math.min(34, ranura - 12);

        g2.setColor(new Color(0xEFEDF6));
        g2.drawLine(izq, arriba + areaAlto, izq + areaAncho, arriba + areaAlto);

        for (int i = 0; i < DIAS; i++) {
            int cx = izq + ranura * i + ranura / 2;
            int alto = maximo > 0 ? (int) Math.round(areaAlto * valores[i] / maximo) : 0;
            if (valores[i] > 0) {
                alto = Math.max(alto, 4);
                g2.setColor(i == DIAS - 1 ? Tema.MORADO : new Color(0xB9A8F4));
                g2.fillRoundRect(cx - barra / 2, arriba + areaAlto - alto, barra, alto, 8, 8);
                g2.setColor(Tema.TEXTO);
                g2.setFont(Tema.fuente(Font.BOLD, 10.5f));
                String v = Tema.pesos(valores[i] / 1000) + "k";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(v, cx - fm.stringWidth(v) / 2, arriba + areaAlto - alto - 5);
            }
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.setFont(Tema.fuente(Font.PLAIN, 10.5f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(etiquetas[i], cx - fm.stringWidth(etiquetas[i]) / 2, getHeight() - 7);
        }
        if (maximo <= 0) {
            g2.setColor(Tema.TEXTO_SUAVE);
            g2.setFont(Tema.fuente(Font.PLAIN, 12));
            String t = "Sin ventas en los últimos 7 días";
            g2.drawString(t, (getWidth() - g2.getFontMetrics().stringWidth(t)) / 2, arriba + areaAlto / 2);
        }
        g2.dispose();
    }
}
