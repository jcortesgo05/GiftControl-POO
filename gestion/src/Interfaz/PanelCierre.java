package Interfaz;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import Excepciones.NegocioException;
import Servicio.Cierre;
import Servicio.Negocio;

public class PanelCierre extends Pagina {
    private final JLabel ventas = cifra();
    private final JLabel pedidos = cifra();
    private final JLabel unidades = cifra();
    private final JLabel abonos = cifra();
    private final JLabel pendiente = cifra();
    private final JLabel mayor = cifra();
    private final JLabel promedio = Tema.etiqueta("", 12.5f, false, Tema.TEXTO_SUAVE);

    public PanelCierre(Negocio negocio) {
        super(negocio, "Cierre del día");

        Tarjeta tarjeta = new Tarjeta();
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(tituloDeTarjeta("Resumen de jornada",
                "Resultados de los pedidos registrados desde el último cierre."), BorderLayout.WEST);
        tarjeta.add(encabezado, BorderLayout.NORTH);

        JPanel rejilla = new JPanel(new GridLayout(2, 3, 14, 14));
        rejilla.setOpaque(false);
        rejilla.add(tarjetaDeCifra("Ventas totales", ventas));
        rejilla.add(tarjetaDeCifra("Pedidos registrados", pedidos));
        rejilla.add(tarjetaDeCifra("Productos vendidos", unidades));
        rejilla.add(tarjetaDeCifra("Abonos recibidos", abonos));
        rejilla.add(tarjetaDeCifra("Saldo por cobrar", pendiente));
        rejilla.add(tarjetaDeCifra("Venta más grande", mayor));
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.add(rejilla, BorderLayout.NORTH);
        centro.add(promedio, BorderLayout.CENTER);
        tarjeta.add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        Boton cerrar = Boton.primario("Cerrar jornada");
        cerrar.addActionListener(e -> cerrarJornada());
        pie.add(cerrar);
        tarjeta.add(pie, BorderLayout.SOUTH);
        cuerpo.add(tarjeta, BorderLayout.NORTH);
    }

    private void cerrarJornada() {
        int r = JOptionPane.showConfirmDialog(this,
                "Se cerrará la jornada y los contadores volverán a cero. ¿Continuar?",
                "Cerrar jornada", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.OK_OPTION) {
            try {
                Cierre resumen = negocio.cerrarJornada();
                Tema.info(this, "Jornada cerrada.\n\nPedidos: " + resumen.getTotalRegalos()
                        + "\nProductos vendidos: " + resumen.getTotalUnidades()
                        + "\nVentas totales: " + Tema.pesos(resumen.getTotalVentas())
                        + "\nAbonos recibidos: " + Tema.pesos(resumen.getTotalAbonos())
                        + "\nSaldo por cobrar: " + Tema.pesos(resumen.getTotalPendiente())
                        + "\nPromedio por venta: " + Tema.pesos(resumen.getPromedio()));
                actualizar();
            } catch (NegocioException ex) {
                Tema.error(this, ex.getMessage());
            }
        }
    }

    @Override
    public void actualizar() {
        Cierre c = negocio.getCierre();
        ventas.setText(Tema.pesos(c.getTotalVentas()));
        pedidos.setText(String.valueOf(c.getTotalRegalos()));
        unidades.setText(String.valueOf(c.getTotalUnidades()));
        abonos.setText(Tema.pesos(c.getTotalAbonos()));
        pendiente.setText(Tema.pesos(c.getTotalPendiente()));
        mayor.setText(Tema.pesos(c.getVentaMayor()));
        promedio.setText("Promedio por venta: " + Tema.pesos(c.getPromedio()));
    }
}
