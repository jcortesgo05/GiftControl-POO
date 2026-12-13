package Interfaz;

import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

public class RenderizadorEstado implements TableCellRenderer {
    private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
    private final Pastilla pastilla = new Pastilla();

    public RenderizadorEstado() {
        panel.add(pastilla);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada,
                                                   boolean foco, int fila, int columna) {
        panel.setBackground(seleccionada ? Tema.SELECCION : Color.WHITE);
        pastilla.setEstado(String.valueOf(valor));
        int alto = tabla.getRowHeight(fila);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder((alto - 26) / 2, 0, 0, 0));
        return panel;
    }
    public static Color[] coloresDe(String estado) {
        Color[] colores;
        if (estado.equals("En diseño")) {
            colores = new Color[] {new Color(0xFFF3D6), new Color(0x8A5B00)};
        } else if (estado.equals("En producción")) {
            colores = new Color[] {new Color(0xE6E0FF), new Color(0x3B1FA8)};
        } else if (estado.equals("Listo para entrega")) {
            colores = new Color[] {new Color(0xD9F5E6), new Color(0x15764A)};
        } else {
            colores = new Color[] {new Color(0xE9E8EF), new Color(0x55526B)};
        }
        return colores;
    }

    private static class Pastilla extends JLabel {
        private Color fondo = Color.LIGHT_GRAY;

        Pastilla() {
            setFont(Tema.fuente(Font.BOLD, 11.5f));
            setOpaque(false);
        }

        void setEstado(String estado) {
            Color[] c = coloresDe(estado);
            fondo = c[0];
            setForeground(c[1]);
            setText(estado);
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new java.awt.Dimension(fm.stringWidth(getText()) + 22, 26);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.setColor(getForeground());
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }
}
