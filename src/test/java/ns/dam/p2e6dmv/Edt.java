package ns.dam.p2e6dmv;

import java.lang.reflect.InvocationTargetException;
import javax.swing.SwingUtilities;

/** Ejecuta las acciones de prueba de Swing en el hilo de eventos. */
final class Edt {

    private Edt() {
    }

    static void run(Runnable accion) {
        // Si ya estamos en el hilo grafico, ejecutamos directamente.
        if (SwingUtilities.isEventDispatchThread()) {
            accion.run();
            return;
        }

        try {
            // Si no, invocamos la accion en el EDT y esperamos a que termine.
            SwingUtilities.invokeAndWait(accion);
        } catch (InterruptedException ex) {
            // Restauramos la marca de interrupcion para no perder la senal.
            Thread.currentThread().interrupt();
            throw new AssertionError("Prueba interrumpida", ex);
        } catch (InvocationTargetException ex) {
            // Desenvolvemos el error original ocurrido dentro de la accion.
            Throwable causa = ex.getCause();
            if (causa instanceof Error error) {
                throw error;
            }
            if (causa instanceof RuntimeException runtime) {
                throw runtime;
            }
            throw new AssertionError(causa);
        }
    }
}




