package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Excepciones.NegocioException;
import Productos.Producto;
import Servicio.Catalogo;
import Servicio.Negocio;

public class PanelProductos extends Pagina {
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"#", "Producto", "Categoría", "Detalle", "Precio", "Stock", "Técnicas"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField buscador = Tema.campo(20);
    private final JComboBox<String> orden = Tema.combo(new String[] {"Nombre", "Precio", "Stock"});
    private final JLabel valorInventario = Tema.etiqueta("", 13, true, Tema.TEXTO);

    public PanelProductos(Negocio negocio) {
        super(negocio, "Productos");
        Boton registrar = Boton.primario("+  Registrar producto");
        registrar.addActionListener(e -> registrarProducto());
        agregarAccion(registrar);

        Tarjeta tarjeta = new Tarjeta();
        JPanel cabecera = new JPanel(new BorderLayout(0, 10));
        cabecera.setOpaque(false);
        cabecera.add(tituloDeTarjeta("Inventario de productos",
                "Consulta precios, existencias, detalles y técnicas disponibles por producto."), BorderLayout.NORTH);
        JPanel herramientas = new JPanel(new BorderLayout(10, 0));
        herramientas.setOpaque(false);
        buscador.putClientProperty("JTextField.placeholderText", "Buscar por nombre, detalle o categoría");
        herramientas.add(buscador, BorderLayout.CENTER);
        JPanel ordenar = new JPanel(new BorderLayout(8, 0));
        ordenar.setOpaque(false);
        ordenar.add(Tema.etiqueta("Ordenar por", 12, false, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        ordenar.add(orden, BorderLayout.CENTER);
        herramientas.add(ordenar, BorderLayout.EAST);
        cabecera.add(herramientas, BorderLayout.CENTER);
        cabecera.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        tarjeta.add(cabecera, BorderLayout.NORTH);

        Tema.estilarTabla(tabla);
        int[] anchos = {40, 170, 100, 130, 100, 80, 220};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        pie.add(Tema.etiqueta("Valor total del inventario: ", 13, false, Tema.TEXTO_SUAVE), BorderLayout.WEST);
        JPanel valor = new JPanel(new BorderLayout());
        valor.setOpaque(false);
        valor.add(valorInventario, BorderLayout.WEST);
        pie.add(valor, BorderLayout.CENTER);
        tarjeta.add(pie, BorderLayout.SOUTH);
        cuerpo.add(tarjeta, BorderLayout.CENTER);
        Tema.alCambiar(buscador, () -> recargar());
        orden.addActionListener(e -> recargar());
    }

    private void recargar() {
        List<Producto> filtrados = negocio.filtrarProductos(buscador.getText());
        List<Producto> ordenados = negocio.ordenarProductos(filtrados, (String) orden.getSelectedItem());
        modelo.setRowCount(0);
        int n = 1;
        for (Producto p : ordenados) {
            String stock = p.estaDisponible() ? String.valueOf(p.getStock()) : "Agotado";
            modelo.addRow(new Object[] {n, p.getNombre(), p.categoria(), p.variante(),
                    Tema.pesos(p.calcularPrecio()), stock, String.join(", ", p.tecnicasDisponibles())});
            n++;
        }
        valorInventario.setText(Tema.pesos(negocio.valorInventario()));
    }

    private void registrarProducto() {
        JTextField nombre = Tema.campo(18);
        JComboBox<String> categoria = Tema.combo(Catalogo.CATEGORIAS);
        JComboBox<String> variante = Tema.combo(Catalogo.variantes(Catalogo.CATEGORIAS[0]));
        JLabel etiquetaVariante = Tema.etiqueta(Catalogo.nombreVariante(Catalogo.CATEGORIAS[0]), 12, false,
                Tema.TEXTO_SUAVE);
        JTextField precio = Tema.campo(18);
        JTextField stock = Tema.campo(18);

        categoria.addActionListener(e -> {
            String cat = (String) categoria.getSelectedItem();
            variante.setModel(new javax.swing.DefaultComboBoxModel<>(Catalogo.variantes(cat)));
            etiquetaVariante.setText(Catalogo.nombreVariante(cat));
        });

        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setPreferredSize(new Dimension(320, 330));
        formulario.add(Tema.fila("Nombre del producto", nombre));
        formulario.add(Tema.fila("Categoría", categoria));
        JPanel filaVariante = Tema.fila("", variante);
        filaVariante.remove(0);
        filaVariante.add(etiquetaVariante, 0);
        etiquetaVariante.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        formulario.add(filaVariante);
        formulario.add(Tema.fila("Precio base (pesos, sin decimales)", precio));
        formulario.add(Tema.fila("Unidades disponibles", stock));

        boolean terminado = false;
        while (!terminado) {
            int respuesta = JOptionPane.showConfirmDialog(this, formulario, "Registrar producto",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (respuesta != JOptionPane.OK_OPTION) {
                terminado = true;
            } else {
                try {
                    Producto nuevo = negocio.registrarProducto((String) categoria.getSelectedItem(),
                            nombre.getText(), precio.getText(), stock.getText(), (String) variante.getSelectedItem());
                    Tema.info(this, "Producto registrado: " + nuevo.getNombre());
                    recargar();
                    terminado = true;
                } catch (NegocioException ex) {
                    Tema.error(this, ex.getMessage());
                }
            }
        }
    }

    @Override
    public void actualizar() {
        recargar();
    }
}
