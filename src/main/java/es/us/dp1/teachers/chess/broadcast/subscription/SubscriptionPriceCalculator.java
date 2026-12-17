package es.us.dp1.teachers.chess.broadcast.subscription;

/**
 * Calcula el precio de una suscripción a un canal de retransmisiones.
 *
 *  1. months debe estar entre 1 y 12 (ambos incluidos); si no, se lanza IllegalArgumentException.
 *  2. El precio base es months × 5.0 €.
 *  3. Si months es 6 o más, se aplica un 20 % de descuento al precio base.
 *  4. Si student es true, se aplica un 50 % de descuento adicional sobre el precio
 *     resultante del paso anterior (los descuentos se encadenan, NO se suman).
 *
 * Ejemplos: (1, false) → 5.0   (6, false) → 24.0   (6, true) → 12.0
 */
public interface SubscriptionPriceCalculator {

    double calculate(int months, boolean student);
}
