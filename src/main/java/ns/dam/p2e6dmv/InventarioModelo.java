package ns.dam.p2e6dmv;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modelo que proporciona los productos a la JTable. */
public class InventarioModelo extends AbstractTableModel {

    private static final String[] COLUMNAS = {"Nombre", "Cantidad", "Precio"};
    private final List<Producto> productos = new ArrayList<>();

    @Override
    public int getRowCount() {
        return productos.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        // Los tipos numéricos permiten ordenar cantidades y precios por su valor.
        return switch (columna) {
            case 0 -> String.class;
            case 1 -> Integer.class;
            case 2 -> BigDecimal.class;
            default -> throw new IndexOutOfBoundsException("Columna: " + columna);
        };
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Producto producto = productos.get(fila);
        return switch (columna) {
            case 0 -> producto.nombre();
            case 1 -> producto.cantidad();
            case 2 -> producto.precio();
            default -> throw new IndexOutOfBoundsException("Columna: " + columna);
        };
    }

    public void agregar(Producto producto) {
        int fila = productos.size();
        productos.add(java.util.Objects.requireNonNull(producto));
        // Avisamos a la tabla de que hay una fila nueva.
        fireTableRowsInserted(fila, fila);
    }

    public void eliminar(int filaModelo) {
        productos.remove(filaModelo);
        fireTableRowsDeleted(filaModelo, filaModelo);
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        // Sumamos cantidad por precio de cada producto.
        for (Producto producto : productos) {
            total = total.add(producto.subtotal());
        }
        return total;
    }
}
