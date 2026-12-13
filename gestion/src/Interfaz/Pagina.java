package Interfaz;

import java.awt.BorderLayout;
import java.awt.Font;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import Servicio.Negocio;


public abstract class Pagina extends JPanel implements Actualizable {
    protected final Negocio negocio;
    protected final JPanel cuerpo;

    private final JPanel encabezado;

    protected Pagina(Negocio negocio, String titulo) {
        super(new BorderLayout(0, 16));
        this.negocio = negocio;
        setBackground(Tema.FONDO);
        setBorder(new EmptyBorder(22, 28, 22, 28));

        encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(Tema.etiqueta(titulo, 22, true, Tema.TEXTO), BorderLayout.WEST);
        add(encabezado, BorderLayout.NORTH);

        cuerpo = new JPanel(new BorderLayout(0, 16));
        cuerpo.setOpaque(false);
        add(cuerpo, BorderLayout.CENTER);
    }

    protected void agregarAccion(JComponent accion) {
        encabezado.add(accion, BorderLayout.EAST);
    }

    protected static JPanel tituloDeTarjeta(String titulo, String subtitulo) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        javax.swing.JLabel t = Tema.etiqueta(titulo, 15, true, Tema.TEXTO);
        javax.swing.JLabel s = Tema.etiqueta(subtitulo, 12, false, Tema.TEXTO_SUAVE);
        t.setAlignmentX(LEFT_ALIGNMENT);
        s.setAlignmentX(LEFT_ALIGNMENT);
        p.add(t);
        p.add(javax.swing.Box.createVerticalStrut(2));
        p.add(s);
        p.setBorder(new EmptyBorder(0, 0, 12, 0));
        return p;
    }

    protected static Tarjeta tarjetaDeCifra(String etiqueta, javax.swing.JLabel valor) {
        Tarjeta t = new Tarjeta();
        t.setBorder(new EmptyBorder(14, 18, 14, 18));
        valor.setFont(Tema.fuente(Font.BOLD, 24));
        valor.setForeground(Tema.TEXTO);
        t.add(Tema.etiqueta(etiqueta, 12, false, Tema.TEXTO_SUAVE), BorderLayout.NORTH);
        t.add(valor, BorderLayout.CENTER);
        return t;
    }

    protected static javax.swing.JLabel cifra() {
        return new javax.swing.JLabel("0");
    }
}
