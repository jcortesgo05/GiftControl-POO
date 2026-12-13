package Interfaz;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import Excepciones.NegocioException;
import Servicio.Negocio;


public class VentanaPrincipal extends JFrame {
    private final Negocio negocio;
    private final CardLayout cartas = new CardLayout();
    private final JPanel contenido = new JPanel(cartas);
    private final BarraLateral barra;
    private final HashMap<String, Actualizable> pantallas = new HashMap<>();

    public VentanaPrincipal(Negocio negocio) {
        super("GiftControl · Sistema de gestión");
        this.negocio = negocio;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1240, 780);
        setLocationRelativeTo(null);

        barra = new BarraLateral(clave -> mostrar(clave));
        registrar("Inicio", new PanelInicio(negocio, clave -> mostrar(clave)));
        registrar("Productos", new PanelProductos(negocio));
        registrar("Personalizacion", new PanelPersonalizacion(negocio, clave -> mostrar(clave)));
        registrar("Regalos", new PanelPedidos(negocio, clave -> mostrar(clave)));
        registrar("Proveedores", new PanelProveedores(negocio));
        registrar("Cierre", new PanelCierre(negocio));
        registrar("Agenda", new PanelAgenda(negocio));
        registrar("Reportes", new PanelReportes(negocio));

        setLayout(new BorderLayout());
        add(barra, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
        mostrar("Inicio");
    }

    private void registrar(String clave, Actualizable pantalla) {
        pantallas.put(clave, pantalla);
        contenido.add((JPanel) pantalla, clave);
    }

    public void mostrar(String clave) {
        pantallas.get(clave).actualizar();
        cartas.show(contenido, clave);
        barra.seleccionar(clave);
    }

    private void cerrar() {
        try {
            negocio.guardarTodo();
            dispose();
            System.exit(0);
        } catch (NegocioException e) {
            Tema.error(this, e.getMessage());
        }
    }

    public java.util.Collection<Actualizable> getPantallas() {
        return pantallas.values();
    }
}
