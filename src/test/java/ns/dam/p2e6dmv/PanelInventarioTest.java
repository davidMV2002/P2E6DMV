package ns.dam.p2e6dmv;

import java.math.BigDecimal;
import java.util.List;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PanelInventarioTest {

    private void agregar(PanelInventario panel, String nombre, String cantidad, String precio) {
        panel.campoNombre.setText(nombre);
        panel.campoCantidad.setText(cantidad);
        panel.campoPrecio.setText(precio);
        panel.botonAgregar.doClick(0);
    }

    @Test
    void inventarioInicialVacio() {
        Edt.run(() -> {
            PanelInventario panel = new PanelInventario();

            // Assert: tres columnas y ninguna fila seleccionada.
            assertAll(
                    () -> assertEquals(0, panel.modelo.getRowCount()),
                    () -> assertEquals(3, panel.tabla.getColumnCount()),
                    () -> assertFalse(panel.botonEliminar.isEnabled()),
                    () -> assertEquals(0, BigDecimal.ZERO.compareTo(panel.modelo.total()))
            );
        });
    }

    @Test
    void calculaElTotalConCantidadYPrecio() {
        Edt.run(() -> {
            PanelInventario panel = new PanelInventario();
            agregar(panel, "Cuaderno", "3", "2,50");
            agregar(panel, "Bolígrafo", "2", "1.20");

            // 3 x 2,50 + 2 x 1,20 = 9,90 euros.
            assertEquals(2, panel.modelo.getRowCount());
            assertEquals(0, new BigDecimal("9.90").compareTo(panel.modelo.total()));
            assertTrue(panel.etiquetaTotal.getText().startsWith("Total:"));
        });
    }

    @Test
    void rechazaCantidadesYPreciosInvalidos() {
        Edt.run(() -> {
            PanelInventario panel = new PanelInventario();
            agregar(panel, "Lápiz", "0", "1");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "Lápiz", "-2", "1");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "Lápiz", "abc", "1");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "Lápiz", "2", "-1");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "Lápiz", "2", "abc");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "Lápiz", "2", "1.234");
            assertEquals(0, panel.modelo.getRowCount());
            agregar(panel, "   ", "2", "1");
            assertEquals(0, panel.modelo.getRowCount());

            // Corregir los datos permite agregar el producto.
            agregar(panel, "Lápiz", "2", "1");
            assertEquals(1, panel.modelo.getRowCount());
        });
    }

    @Test
    void productoValidaLosDatosTambienFueraDelPanel() {
        assertThrows(IllegalArgumentException.class,
                () -> new Producto("Producto", 0, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class,
                () -> new Producto("Producto", 1, new BigDecimal("-0.01")));
        assertThrows(IllegalArgumentException.class,
                () -> new Producto("", 1, BigDecimal.ONE));
        // Se permite un producto gratuito.
        assertEquals(0, BigDecimal.ZERO.compareTo(new Producto("Gratis", 2, BigDecimal.ZERO).subtotal()));
    }

    @Test
    void eliminaLaFilaCorrectaDespuesDeOrdenar() {
        Edt.run(() -> {
            PanelInventario panel = new PanelInventario();
            // Zeta queda en el índice 0 del modelo y Alfa en el índice 1.
            agregar(panel, "Zeta", "2", "5");
            agregar(panel, "Alfa", "1", "3");

            panel.tabla.getRowSorter().setSortKeys(
                    List.of(new RowSorter.SortKey(0, SortOrder.ASCENDING)));
            // Alfa aparece primero en la vista, aunque ocupa la segunda fila del modelo.
            panel.tabla.setRowSelectionInterval(0, 0);
            assertEquals(1, panel.tabla.convertRowIndexToModel(0));
            assertTrue(panel.botonEliminar.isEnabled());
            panel.botonEliminar.doClick(0);

            // Si se usara el índice visual, se borraría Zeta por error.
            assertEquals(1, panel.modelo.getRowCount());
            assertEquals("Zeta", panel.modelo.getValueAt(0, 0));
            assertEquals(0, new BigDecimal("10").compareTo(panel.modelo.total()));
            assertFalse(panel.botonEliminar.isEnabled());
        });
    }

    @Test
    void ordenaPreciosNumericamente() {
        Edt.run(() -> {
            PanelInventario panel = new PanelInventario();
            agregar(panel, "A", "1", "12");
            agregar(panel, "B", "1", "2");
            panel.tabla.getRowSorter().setSortKeys(
                    List.of(new RowSorter.SortKey(2, SortOrder.ASCENDING)));

            // El precio 2 debe aparecer antes que 12.
            assertEquals("B", panel.tabla.getValueAt(0, 0));
            assertEquals("A", panel.tabla.getValueAt(1, 0));
        });
    }
}
