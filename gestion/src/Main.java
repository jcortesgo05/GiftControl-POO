import Interfaz.Tema;
import Interfaz.VentanaPrincipal;
import Servicio.Negocio;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
public class Main{
public static void main(String[] args) {
    try {
        UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
    } catch (Exception e) {
    }
    SwingUtilities.invokeLater(() -> {
        Negocio negocio = new Negocio();
        VentanaPrincipal ventana = new VentanaPrincipal(negocio);
        ventana.setVisible(true);
        if (!negocio.getAvisosDeCarga().isEmpty()) {
            Tema.error(ventana, String.join("\n", negocio.getAvisosDeCarga()));
        }
    });
}
}