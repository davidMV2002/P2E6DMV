package ns.dam.p2e6dmv;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

/** Panel para añadir, ordenar y borrar productos del inventario. */
public class PanelInventario extends JPanel {

    final InventarioModelo modelo = new InventarioModelo();
    final JTable tabla = new JTable(modelo);
    final JTextField campoNombre = new JTextField(14);
    final JTextField campoCantidad = new JTextField(6);
    final JTextField campoPrecio = new JTextField(8);
    final JButton botonAgregar = new JButton("Agregar");
    final JButton botonEliminar = new JButton("Eliminar seleccionado");
    final JLabel etiquetaTotal = new JLabel();
    final JLabel aviso = new JLabel("Introduce un producto.");
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-ES"));

    public PanelInventario() {
        setLayout(new BorderLayout(8, 8));

        JPanel formulario = new JPanel(new GridLayout(0, 2, 6, 6));
        formulario.add(new JLabel("Nombre:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Cantidad:"));
        formulario.add(campoCantidad);
        formulario.add(new JLabel("Precio unitario (€):"));
        formulario.add(campoPrecio);
        formulario.add(new JLabel());
        formulario.add(botonAgregar);
        add(formulario, BorderLayout.NORTH);

        // El clasificador permite pulsar las cabeceras para ordenar las filas.
        tabla.setAutoCreateRowSorter(true);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setPreferredSize(new Dimension(420, 180));
        add(desplazamiento, BorderLayout.CENTER);

        JPanel pie = new JPanel(new GridLayout(0, 1));
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(botonEliminar);
        acciones.add(etiquetaTotal);
        pie.add(acciones);
        pie.add(aviso);
        add(pie, BorderLayout.SOUTH);

        botonAgregar.addActionListener(evento -> agregarProducto());
        botonEliminar.addActionListener(evento -> eliminarSeleccionado());
        tabla.getSelectionModel().addListSelectionListener(evento ->
                botonEliminar.setEnabled(tabla.getSelectedRow() >= 0));
        // Cada alta o borrado vuelve a calcular el total.
        modelo.addTableModelListener(evento -> actualizarTotal());
        botonEliminar.setEnabled(false);
        actualizarTotal();
    }

    private void agregarProducto() {
        try {
            int cantidad;
            BigDecimal precio;
            try {
                cantidad = Integer.parseInt(campoCantidad.getText().strip());
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("La cantidad debe ser un número entero.");
            }
            try {
                // Aceptamos coma o punto como separador decimal.
                precio = new BigDecimal(campoPrecio.getText().strip().replace(',', '.'));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Introduce un precio válido.");
            }

            // Producto valida el nombre, la cantidad y el precio.
            Producto producto = new Producto(campoNombre.getText(), cantidad, precio);
            modelo.agregar(producto);
            campoNombre.setText("");
            campoCantidad.setText("");
            campoPrecio.setText("");
            aviso.setText("Producto agregado.");
        } catch (IllegalArgumentException ex) {
            // Si hay un error, conservamos los datos para poder corregirlos.
            aviso.setText(ex.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) {
            return;
        }
        // Al ordenar, la posición visible puede ser distinta de la del modelo.
        int filaModelo = tabla.convertRowIndexToModel(filaVista);
        modelo.eliminar(filaModelo);
        tabla.clearSelection();
        botonEliminar.setEnabled(false);
        aviso.setText("Producto eliminado.");
    }

    private void actualizarTotal() {
        etiquetaTotal.setText("Total: " + moneda.format(modelo.total()));
    }
}
