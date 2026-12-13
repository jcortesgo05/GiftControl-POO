package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import Excepciones.NegocioException;
import Productos.RegaloPersonalizado;
import Servicio.Catalogo;
import Servicio.Negocio;
import Servicio.Validador;

public class PanelPedidos extends Pagina {
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"Pedido", "Cliente", "Producto", "Cant.", "Entrega", "Abono", "Saldo", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<String> comboEstado = Tema.combo(Catalogo.ESTADOS);
    private final JLabel pista = Tema.etiqueta("Selecciona un pedido para cambiar su estado o cobrar.",
            12, false, Tema.TEXTO_SUAVE);

    public PanelPedidos(Negocio negocio, Consumer<String> irA) {
        super(negocio, "Pedidos y regalos");
        Boton nuevo = Boton.primario("+  Nuevo pedido");
        nuevo.addActionListener(e -> irA.accept("Personalizacion"));
        agregarAccion(nuevo);

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.add(tituloDeTarjeta("Seguimiento de pedidos", "Consulta estado, abonos y fechas de entrega."),
                BorderLayout.NORTH);
        Tema.estilarTabla(tabla);
        tabla.getColumnModel().getColumn(7).setCellRenderer(new RenderizadorEstado());
        int[] anchos = {70, 140, 170, 50, 100, 90, 90, 150};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new BorderLayout());
        acciones.setOpaque(false);
        acciones.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        derecha.setOpaque(false);
        Boton cambiar = Boton.secundario("Actualizar estado");
        Boton cobrar = Boton.primario("Cobrar saldo");
        derecha.add(Tema.etiqueta("Nuevo estado", 12, false, Tema.TEXTO_SUAVE));
        derecha.add(comboEstado);
        derecha.add(cambiar);
        derecha.add(cobrar);
        acciones.add(pista, BorderLayout.WEST);
        acciones.add(derecha, BorderLayout.EAST);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        cuerpo.add(tarjeta, BorderLayout.CENTER);

        cambiar.addActionListener(e -> cambiarEstado());
        cobrar.addActionListener(e -> cobrarSaldo());
        tabla.getSelectionModel().addListSelectionListener(e -> {
            RegaloPersonalizado r = pedidoElegido();
            if (r != null) {
                comboEstado.setSelectedItem(r.getEstado());
            }
        });
    }

    private RegaloPersonalizado pedidoElegido() {
        int fila = tabla.getSelectedRow();
        RegaloPersonalizado elegido = null;
        if (fila >= 0) {
            int numero = Integer.parseInt(((String) modelo.getValueAt(fila, 0)).substring(1));
            for (RegaloPersonalizado r : negocio.getPedidos()) {
                if (r.getNumero() == numero) {
                    elegido = r;
                }
            }
        }
        return elegido;
    }

    private void cambiarEstado() {
        RegaloPersonalizado r = pedidoElegido();
        if (r == null) {
            Tema.error(this, "Primero selecciona un pedido de la tabla.");
            return;
        }
        try {
            negocio.cambiarEstado(r, (String) comboEstado.getSelectedItem());
            recargar(r.getNumero());
        } catch (NegocioException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void cobrarSaldo() {
        RegaloPersonalizado r = pedidoElegido();
        if (r == null) {
            Tema.error(this, "Primero selecciona un pedido de la tabla.");
            return;
        }
        try {
            negocio.cobrarSaldo(r);
            Tema.info(this, "Saldo cobrado. El pedido #" + r.getNumero() + " quedó pago.");
            recargar(r.getNumero());
        } catch (NegocioException ex) {
            Tema.error(this, ex.getMessage());
        }
    }

    private void recargar(int numeroASeleccionar) {
        modelo.setRowCount(0);
        List<RegaloPersonalizado> pedidos = negocio.getPedidos();
        int filaASeleccionar = -1;
        for (int i = pedidos.size() - 1; i >= 0; i--) {
            RegaloPersonalizado r = pedidos.get(i);
            modelo.addRow(new Object[] {"#" + r.getNumero(), r.getCliente(), r.getProducto().getNombre(),
                    r.getCantidad(), r.getFechaEntrega().format(Validador.FORMATO_FECHA), Tema.pesos(r.getAbono()),
                    Tema.pesos(r.getSaldoPendiente()), r.getEstado()});
            if (r.getNumero() == numeroASeleccionar) {
                filaASeleccionar = modelo.getRowCount() - 1;
            }
        }
        if (filaASeleccionar >= 0) {
            tabla.setRowSelectionInterval(filaASeleccionar, filaASeleccionar);
        }
    }

    @Override
    public void actualizar() {
        recargar(-1);
    }
}
