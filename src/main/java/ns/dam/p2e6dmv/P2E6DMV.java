package ns.dam.p2e6dmv;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/** Punto de entrada para mostrar el inventario. */
public class P2E6DMV {

    public static void main(String[] args) {
        // Creamos la ventana en el hilo de eventos de Swing.
        SwingUtilities.invokeLater(() -> {
            JFrame ventana = new JFrame("Inventario");
            ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            ventana.setContentPane(new PanelInventario());
            ventana.pack();
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });
    }
}
