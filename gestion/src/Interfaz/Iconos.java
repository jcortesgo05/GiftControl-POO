package Interfaz;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;


public class Iconos {

    private static final String CARPETA = "recursos/iconos/";
    private static final Map<String, BufferedImage> cache = new HashMap<>();

    public static void dibujar(Graphics2D g, String nombre, int x, int y, int s, Color color) {
        BufferedImage img = cargar(nombre);
        if (img == null) {
            return;
        }
        int t = s * 2;
        BufferedImage teñido = new BufferedImage(t, t, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gi = teñido.createGraphics();
        gi.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        gi.drawImage(img, 0, 0, t, t, null);
        gi.setComposite(AlphaComposite.SrcIn); // cambia el color y conserva la forma
        gi.setColor(color);
        gi.fillRect(0, 0, t, t);
        gi.dispose();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(teñido, x, y, s, s, null);
        g2.dispose();
    }

    private static BufferedImage cargar(String nombre) {
        if (!cache.containsKey(nombre)) {
            BufferedImage img = null;
            String[] bases = {"", "gestion/", "../", "../../"};
            for (String base : bases) {
                File f = new File(base + CARPETA + nombre + ".png");
                if (f.exists()) {
                    try {
                        img = ImageIO.read(f);
                    } catch (Exception e) {
                        System.out.println("No se pudo leer el icono " + f.getAbsolutePath());
                    }
                    break;
                }
            }
            if (img == null) {
                System.out.println("Icono no encontrado: " + new File(CARPETA + nombre + ".png").getAbsolutePath());
            }
            cache.put(nombre, img);
        }
        return cache.get(nombre);
    }
}
