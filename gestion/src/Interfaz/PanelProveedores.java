package Interfaz;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import Entidades.Proveedor;
import Excepciones.NegocioException;
import Servicio.Negocio;

public class PanelProveedores extends Pagina {
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[] {"Proveedor", "Teléfono", "Correo", "Suministra"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);

    public PanelProveedores(Negocio negocio) {
        super(negocio, "Proveedores");
        Boton registrar = Boton.primario("+  Registrar proveedor");
        registrar.addActionListener(e -> abrirFormulario(null));
        agregarAccion(registrar);

        Tarjeta tarjeta = new Tarjeta();
        tarjeta.add(tituloDeTarjeta("Directorio de proveedores",
                "Contactos de quienes te surten telas, cajas, vinilos y más."), BorderLayout.NORTH);
        Tema.estilarTabla(tabla);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        tarjeta.add(scroll, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        acciones.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        Boton editar = Boton.secundario("Editar seleccionado");
        editar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) {
                Tema.error(this, "Primero selecciona un proveedor de la tabla.");
            } else {
                abrirFormulario(negocio.getProveedores().get(fila));
            }
        });
        acciones.add(editar);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        cuerpo.add(tarjeta, BorderLayout.CENTER);
    }
    private void abrirFormulario(Proveedor existente) {
        JTextField nombre = Tema.campo(18);
        JTextField telefono = Tema.campo(18);
        JTextField correo = Tema.campo(18);
        JTextField suministra = Tema.campo(18);
        if (existente != null) {
            nombre.setText(existente.getNombre());
            telefono.setText(existente.getTelefono());
            correo.setText(existente.getCorreo());
            suministra.setText(existente.getSuministra());
        }
        JPanel formulario = new JPanel();
        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.setPreferredSize(new Dimension(320, 290));
        formulario.add(Tema.fila("Nombre del proveedor", nombre));
        formulario.add(Tema.fila("Teléfono", telefono));
        formulario.add(Tema.fila("Correo", correo));
        formulario.add(Tema.fila("¿Qué suministra?", suministra));

        String titulo = existente == null ? "Registrar proveedor" : "Editar proveedor";
        boolean terminado = false;
        while (!terminado) {
            int respuesta = JOptionPane.showConfirmDialog(this, formulario, titulo,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (respuesta != JOptionPane.OK_OPTION) {
                terminado = true;
            } else {
                try {
                    if (existente == null) {
                        negocio.registrarProveedor(nombre.getText(), telefono.getText(), correo.getText(),
                                suministra.getText());
                    } else {
                        negocio.editarProveedor(existente, nombre.getText(), telefono.getText(), correo.getText(),
                                suministra.getText());
                    }
                    actualizar();
                    terminado = true;
                } catch (NegocioException ex) {
                    Tema.error(this, ex.getMessage());
                }
            }
        }
    }

    @Override
    public void actualizar() {
        modelo.setRowCount(0);
        List<Proveedor> lista = negocio.getProveedores();
        for (Proveedor p : lista) {
            modelo.addRow(new Object[] {p.getNombre(), p.getTelefono(), p.getCorreo(), p.getSuministra()});
        }
    }
}
