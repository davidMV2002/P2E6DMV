package ns.dam.p2e6dmv;

import java.math.BigDecimal;

/** Producto del inventario con su cantidad y precio unitario. */
public record Producto(String nombre, int cantidad, BigDecimal precio) {

    public Producto {
        // Quitamos los espacios de los extremos y rechazamos nombres vacíos.
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Introduce un nombre.");
        }
        nombre = nombre.strip();

        // La cantidad debe ser positiva y el precio no puede ser negativo.
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        if (precio == null || precio.signum() < 0) {
            throw new IllegalArgumentException("El precio debe ser cero o mayor.");
        }
        if (precio.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("El precio admite hasta dos decimales.");
        }
    }

    public BigDecimal subtotal() {
        // BigDecimal permite calcular el importe sin errores de coma flotante.
        return precio.multiply(BigDecimal.valueOf(cantidad));
    }
}
