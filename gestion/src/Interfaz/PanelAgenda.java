package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import Excepciones.NegocioException;
import Modelo.Cupo;
import Servicio.AgendaProduccion;
import Servicio.Negocio;

public class PanelAgenda extends Pagina {
    private final JLabel libres = cifra();
    private final JLabel ocupados = cifra();
    private final JLabel reservados = cifra();
    private final JLabel total = cifra();
    private final JPanel rejilla = new JPanel(new GridBagLayout());

    public PanelAgenda(Negocio negocio) {
        super(negocio, "Agenda de producción");

        JPanel cifras = new JPanel(new GridLayout(1, 4, 14, 0));
        cifras.setOpaque(false);
        cifras.add(tarjetaDeCifra("Cupos disponibles", libres));
        cifras.add(tarjetaDeCifra("En producción", ocupados));
        cifras.add(tarjetaDeCifra("Reservados", reservados));
        cifras.add(tarjetaDeCifra("Total de cupos", total));

        Tarjeta tarjeta = new Tarjeta();
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(tituloDeTarjeta("Semana de producción",
                "Haz clic en un cupo para ocuparlo, reservarlo o liberarlo."), BorderLayout.WEST);
        JPanel leyenda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 4));
        leyenda.setOpaque(false);
        leyenda.add(punto("Libre", CupoBoton.colorBorde(Cupo.LIBRE)));
        leyenda.add(punto("Ocupado", CupoBoton.colorBorde(Cupo.OCUPADO)));
        leyenda.add(punto("Reservado", CupoBoton.colorBorde(Cupo.RESERVADO)));
        encabezado.add(leyenda, BorderLayout.EAST);
        tarjeta.add(encabezado, BorderLayout.NORTH);
        rejilla.setOpaque(false);
        tarjeta.add(rejilla, BorderLayout.CENTER);

        cuerpo.add(cifras, BorderLayout.NORTH);
        cuerpo.add(tarjeta, BorderLayout.CENTER);
    }

    private JLabel punto(String texto, Color color) {
        JLabel l = Tema.etiqueta(texto, 12, false, Tema.TEXTO_SUAVE);
        l.setIcon(new javax.swing.Icon() {
            public void paintIcon(java.awt.Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.fillOval(x, y, 10, 10);
                g2.dispose();
            }

            public int getIconWidth() { return 10; }

            public int getIconHeight() { return 10; }
        });
        l.setIconTextGap(6);
        return l;
    }

    private void dibujarRejilla() {
        rejilla.removeAll();
        AgendaProduccion agenda = negocio.getAgenda();
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(5, 5, 5, 5);
        c.weighty = 0;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 0;
        rejilla.add(espacioVacio(), c);
        for (int j = 1; j <= agenda.getColumnas(); j++) {
            c.gridx = j;
            c.weightx = 1;
            JLabel dia = Tema.etiqueta(agenda.getDia(j), 12.5f, true, Tema.TEXTO_SUAVE);
            dia.setHorizontalAlignment(SwingConstants.CENTER);
            rejilla.add(dia, c);
        }
        for (int i = 1; i <= agenda.getFilas(); i++) {
            c.gridy = i;
            c.gridx = 0;
            c.weightx = 0;
            c.weighty = 1;
            JLabel turno = Tema.etiqueta(agenda.getTurno(i), 12.5f, true, Tema.TEXTO_SUAVE);
            turno.setPreferredSize(new Dimension(80, 10));
            rejilla.add(turno, c);
            for (int j = 1; j <= agenda.getColumnas(); j++) {
                final int fila = i;
                final int columna = j;
                CupoBoton b = new CupoBoton(agenda.obtenerCupo(i, j));
                b.addActionListener(e -> abrirCupo(fila, columna));
                c.gridx = j;
                c.weightx = 1;
                rejilla.add(b, c);
            }
        }
        rejilla.revalidate();
        rejilla.repaint();
    }

    private JPanel espacioVacio() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    private void abrirCupo(int fila, int columna) {
        AgendaProduccion agenda = negocio.getAgenda();
        Cupo cupo = agenda.obtenerCupo(fila, columna);
        JTextField referencia = Tema.campo(20);
        referencia.setText(cupo.getReferencia());

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setPreferredSize(new Dimension(320, 120));
        JLabel descripcion = Tema.etiqueta(agenda.describirCupo(fila, columna), 13, true, Tema.TEXTO);
        descripcion.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(descripcion);
        panel.add(javax.swing.Box.createVerticalStrut(10));
        panel.add(Tema.fila("Referencia del pedido (para ocupar o reservar)", referencia));

        String[] opciones;
        if (cupo.getEstado() == Cupo.LIBRE) {
            opciones = new String[] {"Ocupar", "Reservar", "Cancelar"};
        } else if (cupo.getEstado() == Cupo.RESERVADO) {
            opciones = new String[] {"Ocupar", "Liberar", "Cancelar"};
        } else {
            opciones = new String[] {"Liberar", "Cancelar"};
        }
        int elegida = JOptionPane.showOptionDialog(this, panel, "Cupo de producción", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
        if (elegida >= 0 && !opciones[elegida].equals("Cancelar")) {
            try {
                String accion = opciones[elegida];
                if (accion.equals("Ocupar")) {
                    negocio.ocuparCupo(fila, columna, referencia.getText());
                } else if (accion.equals("Reservar")) {
                    negocio.reservarCupo(fila, columna, referencia.getText());
                } else {
                    negocio.liberarCupo(fila, columna);
                }
                actualizar();
            } catch (NegocioException ex) {
                Tema.error(this, ex.getMessage());
            }
        }
    }

    @Override
    public void actualizar() {
        libres.setText(String.valueOf(negocio.contarCupos(Cupo.LIBRE)));
        ocupados.setText(String.valueOf(negocio.contarCupos(Cupo.OCUPADO)));
        reservados.setText(String.valueOf(negocio.contarCupos(Cupo.RESERVADO)));
        total.setText(String.valueOf(negocio.getAgenda().getFilas() * negocio.getAgenda().getColumnas()));
        dibujarRejilla();
    }

    private static class CupoBoton extends JButton {
        private final Cupo cupo;

        CupoBoton(Cupo cupo) {
            this.cupo = cupo;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(110, 70));
        }

        static Color colorBorde(char estado) {
            Color c = new Color(0x4CC38A);
            if (estado == Cupo.OCUPADO) {
                c = new Color(0xEF6B73);
            } else if (estado == Cupo.RESERVADO) {
                c = new Color(0xF0B429);
            }
            return c;
        }

        private static Color colorFondo(char estado) {
            Color c = new Color(0xE8F8EF);
            if (estado == Cupo.OCUPADO) {
                c = new Color(0xFDECEC);
            } else if (estado == Cupo.RESERVADO) {
                c = new Color(0xFFF5DB);
            }
            return c;
        }

        private static Color colorTexto(char estado) {
            Color c = new Color(0x15764A);
            if (estado == Cupo.OCUPADO) {
                c = new Color(0xB42330);
            } else if (estado == Cupo.RESERVADO) {
                c = new Color(0x8A5B00);
            }
            return c;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            char estado = cupo.getEstado();
            g2.setColor(colorFondo(estado));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(colorBorde(estado));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

            String estadoTexto = "Libre";
            if (estado == Cupo.OCUPADO) {
                estadoTexto = "Ocupado";
            } else if (estado == Cupo.RESERVADO) {
                estadoTexto = "Reservado";
            }
            g2.setColor(colorTexto(estado));
            g2.setFont(Tema.fuente(Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            int cy = getHeight() / 2;
            if (cupo.getReferencia().isEmpty()) {
                g2.drawString(estadoTexto, (getWidth() - fm.stringWidth(estadoTexto)) / 2, cy + 5);
            } else {
                g2.drawString(estadoTexto, (getWidth() - fm.stringWidth(estadoTexto)) / 2, cy - 4);
                g2.setFont(Tema.fuente(Font.PLAIN, 11.5f));
                fm = g2.getFontMetrics();
                String ref = cupo.getReferencia();
                while (fm.stringWidth(ref) > getWidth() - 16 && ref.length() > 1) {
                    ref = ref.substring(0, ref.length() - 1);
                }
                if (!ref.equals(cupo.getReferencia())) {
                    ref = ref + "…";
                }
                g2.drawString(ref, (getWidth() - fm.stringWidth(ref)) / 2, cy + 14);
            }
            g2.dispose();
        }
    }
}
