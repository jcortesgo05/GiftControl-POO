package Interfaz;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

public class Tema {
    public static final Color MORADO = new Color(0x4A22C9);
    public static final Color MORADO_HOVER = new Color(0x3C18B0);
    public static final Color MORADO_OSCURO = new Color(0x2A0B85);
    public static final Color MORADO_CLARO = new Color(0xF4F1FF);
    public static final Color SELECCION = new Color(0xEDE8FF);
    public static final Color FONDO = new Color(0xF6F5FA);
    public static final Color BORDE = new Color(0xE4E1EE);
    public static final Color TEXTO = new Color(0x1E1B3A);
    public static final Color TEXTO_SUAVE = new Color(0x6E6B85);
    public static final Color VERDE = new Color(0x1E9E63);
    public static final Color ROJO = new Color(0xD9363E);
    public static final Color AMARILLO = new Color(0xB7830B);

    private static final String FAMILIA = elegirFamilia();

    private static String elegirFamilia() {
        String elegida = Font.SANS_SERIF;
        java.util.List<String> disponibles =
                Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        if (disponibles.contains("Inter")) {
            elegida = "Inter";
        } else if (disponibles.contains("Segoe UI")) {
            elegida = "Segoe UI";
        }
        return elegida;
    }

    public static Font fuente(int estilo, float tamano) {
        return new Font(FAMILIA, estilo, 12).deriveFont(estilo, tamano);
    }

    public static String pesos(double valor) {
        return String.format(Locale.forLanguageTag("es-CO"), "$%,.0f", valor);
    }

    public static JLabel etiqueta(String texto, float tamano, boolean negrita, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(negrita ? Font.BOLD : Font.PLAIN, tamano));
        l.setForeground(color);
        return l;
    }

    public static void estilarCampo(JTextComponent campo) {
        campo.setFont(fuente(Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setBackground(Color.WHITE);
        campo.setCaretColor(MORADO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }

    public static JTextField campo(int columnas) {
        JTextField c = new JTextField(columnas);
        estilarCampo(c);
        return c;
    }

    public static <T> JComboBox<T> combo(T[] opciones) {
        JComboBox<T> c = new JComboBox<>(opciones);
        c.setFont(fuente(Font.PLAIN, 13));
        c.setBackground(Color.WHITE);
        c.setForeground(TEXTO);
        c.setPreferredSize(new Dimension(c.getPreferredSize().width, 36));
        return c;
    }
    public static JPanel fila(String etiqueta, JComponent campo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel l = etiqueta(etiqueta, 12, false, TEXTO_SUAVE);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, campo.getPreferredSize().height));
        p.add(l);
        p.add(campo);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return p;
    }

    public static void alCambiar(JTextComponent campo, Runnable accion) {
        campo.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { accion.run(); }
            public void removeUpdate(DocumentEvent e) { accion.run(); }
            public void changedUpdate(DocumentEvent e) { accion.run(); }
        });
    }
    public static void estilarTabla(JTable tabla) {
        tabla.setRowHeight(40);
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(new Color(0xEFEDF6));
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setFont(fuente(Font.PLAIN, 13));
        tabla.setForeground(TEXTO);
        tabla.setBackground(Color.WHITE);
        tabla.setSelectionBackground(SELECCION);
        tabla.setSelectionForeground(TEXTO);
        tabla.setFillsViewportHeight(true);
        tabla.setFocusable(false);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Object.class, new RenderizadorCelda());

        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setReorderingAllowed(false);
        encabezado.setPreferredSize(new Dimension(0, 38));
        encabezado.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                                                           int fila, int columna) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, valor, false, false, fila, columna);
                l.setFont(fuente(Font.BOLD, 12));
                l.setForeground(TEXTO_SUAVE);
                l.setBackground(new Color(0xF8F6FF));
                l.setOpaque(true);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE),
                        BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });
    }
    private static class RenderizadorCelda extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco,
                                                       int fila, int columna) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, valor, sel, false, fila, columna);
            l.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            l.setBackground(sel ? SELECCION : Color.WHITE);
            l.setForeground(TEXTO);
            return l;
        }
    }

    public static void error(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component padre, String mensaje) {
        JOptionPane.showMessageDialog(padre, mensaje, "GiftControl", JOptionPane.INFORMATION_MESSAGE);
    }
}
