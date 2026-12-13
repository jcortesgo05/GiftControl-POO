package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import Productos.RegaloPersonalizado;
import Servicio.Negocio;
import Servicio.Validador;
public class PanelReportes extends Pagina {
    private final JLabel nPedidos = cifra();
    private final JLabel ventas = cifra();
    private final JLabel unidades = cifra();
    private final JLabel ticket = cifra();
    private final GraficaDona dona = new GraficaDona();
    private final GraficaBarras barras = new GraficaBarras();
    private final JPanel leyendaDona = new JPanel();
    private final JPanel masVendidos = new JPanel();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"Fecha", "Cliente", "Producto", "Categoría", "Cant.", "Total"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelReportes(Negocio negocio) {
        super(negocio, "Reportes");

        JPanel cifras = new JPanel(new GridLayout(1, 4, 14, 0));
        cifras.setOpaque(false);
        cifras.add(tarjetaDeCifra("Pedidos realizados", nPedidos));
        cifras.add(tarjetaDeCifra("Ventas totales", ventas));
        cifras.add(tarjetaDeCifra("Productos vendidos", unidades));
        cifras.add(tarjetaDeCifra("Ticket promedio", ticket));
        Tarjeta tDona = new Tarjeta();
        tDona.add(tituloDeTarjeta("Ventas por categoría", "Dinero vendido en cada tipo de producto."),
                BorderLayout.NORTH);
        tDona.add(dona, BorderLayout.CENTER);
        leyendaDona.setOpaque(false);
        leyendaDona.setLayout(new BoxLayout(leyendaDona, BoxLayout.Y_AXIS));
        tDona.add(leyendaDona, BorderLayout.SOUTH);

        Tarjeta tBarras = new Tarjeta();
        tBarras.add(tituloDeTarjeta("Evolución de ventas", "Últimos 7 días."), BorderLayout.NORTH);
        tBarras.add(barras, BorderLayout.CENTER);

        Tarjeta tTop = new Tarjeta();
        tTop.add(tituloDeTarjeta("Más vendidos", "Unidades por producto."), BorderLayout.NORTH);
        masVendidos.setOpaque(false);
        masVendidos.setLayout(new BoxLayout(masVendidos, BoxLayout.Y_AXIS));
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.setOpaque(false);
        envoltura.add(masVendidos, BorderLayout.NORTH);
        tTop.add(envoltura, BorderLayout.CENTER);

        JPanel graficas = new JPanel(new GridBagLayout());
        graficas.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 14);
        graficas.add(tDona, c);
        c.gridx = 1;
        c.weightx = 1.5;
        graficas.add(tBarras, c);
        c.gridx = 2;
        c.weightx = 1;
        c.insets = new Insets(0, 0, 0, 0);
        graficas.add(tTop, c);
        graficas.setPreferredSize(new Dimension(100, 270));
        Tarjeta tDetalle = new Tarjeta();
        tDetalle.add(tituloDeTarjeta("Detalle de pedidos", "Todos los pedidos registrados, del más reciente al más antiguo."),
                BorderLayout.NORTH);
        Tema.estilarTabla(tabla);
        tabla.setRowHeight(34);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        tDetalle.add(scroll, BorderLayout.CENTER);

        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(cifras, BorderLayout.NORTH);
        arriba.add(graficas, BorderLayout.CENTER);
        cuerpo.add(arriba, BorderLayout.NORTH);
        cuerpo.add(tDetalle, BorderLayout.CENTER);
    }

    private JPanel filaLeyenda(String nombre, String valor, Color color) {
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel punto = new JLabel("●");
        punto.setForeground(color);
        fila.add(punto, BorderLayout.WEST);
        fila.add(Tema.etiqueta(nombre, 12, false, Tema.TEXTO), BorderLayout.CENTER);
        fila.add(Tema.etiqueta(valor, 12, true, Tema.TEXTO), BorderLayout.EAST);
        return fila;
    }

    @Override
    public void actualizar() {
        nPedidos.setText(String.valueOf(negocio.getPedidos().size()));
        ventas.setText(Tema.pesos(negocio.ventasTotales()));
        unidades.setText(String.valueOf(negocio.unidadesVendidas()));
        ticket.setText(Tema.pesos(negocio.ticketPromedio()));

        dona.setDatos(negocio.ventasPorCategoria());
        barras.setDatos(negocio.ventasPorDia());

        leyendaDona.removeAll();
        for (int i = 0; i < dona.getNombres().size(); i++) {
            double pct = dona.getValores().get(i) * 100 / dona.getTotal();
            leyendaDona.add(filaLeyenda(dona.getNombres().get(i), String.format("%.0f%%", pct),
                    GraficaDona.PALETA[i % GraficaDona.PALETA.length]));
        }
        leyendaDona.revalidate();
        masVendidos.removeAll();
        Map<String, Integer> porProducto = negocio.ventasPorProducto();
        List<Map.Entry<String, Integer>> top = porProducto.entrySet().stream()
                .sorted((a, b) -> b.getValue() - a.getValue())
                .limit(4)
                .toList();
        if (top.isEmpty()) {
            masVendidos.add(Tema.etiqueta("Sin ventas todavía.", 12.5f, false, Tema.TEXTO_SUAVE));
        }
        for (Map.Entry<String, Integer> e : top) {
            JPanel fila = new JPanel(new BorderLayout());
            fila.setOpaque(false);
            fila.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
            fila.add(Tema.etiqueta(e.getKey(), 13, false, Tema.TEXTO), BorderLayout.CENTER);
            fila.add(Tema.etiqueta(e.getValue() + " uds", 13, true, Tema.MORADO), BorderLayout.EAST);
            masVendidos.add(fila);
        }
        masVendidos.revalidate();
        masVendidos.repaint();

        modelo.setRowCount(0);
        List<RegaloPersonalizado> pedidos = negocio.getPedidos();
        for (int i = pedidos.size() - 1; i >= 0; i--) {
            RegaloPersonalizado r = pedidos.get(i);
            modelo.addRow(new Object[] {r.getFechaCreacion().format(Validador.FORMATO_FECHA), r.getCliente(),
                    r.getProducto().getNombre(), r.getProducto().categoria(), r.getCantidad(),
                    Tema.pesos(r.getTotal())});
        }
    }
}
