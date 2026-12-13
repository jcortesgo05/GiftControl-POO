package Interfaz;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.JButton;

public class Boton extends JButton {
    private final boolean primario;

    public Boton(String texto, boolean primario) {
        super(texto);
        this.primario = primario;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Tema.fuente(Font.BOLD, 12.5f));
        setForeground(primario ? Color.WHITE : Tema.MORADO);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static Boton primario(String texto) {
        return new Boton(texto, true);
    }

    public static Boton secundario(String texto) {
        return new Boton(texto, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth() - 1;
        int h = getHeight() - 1;
        if (!isEnabled()) {
            g2.setColor(new Color(0xE8E6F0));
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            setForeground(new Color(0x9A97B0));
        } else if (primario) {
            g2.setColor(getModel().isRollover() || getModel().isPressed() ? Tema.MORADO_HOVER : Tema.MORADO);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            setForeground(Color.WHITE);
        } else {
            g2.setColor(getModel().isRollover() ? Tema.MORADO_CLARO : Color.WHITE);
            g2.fillRoundRect(0, 0, w, h, 12, 12);
            g2.setColor(new Color(0xCFC6F5));
            g2.drawRoundRect(0, 0, w, h, 12, 12);
            setForeground(Tema.MORADO);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
