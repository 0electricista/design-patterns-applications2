package es.us.dp1.teachers.chess.broadcast.subscription;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class SubscriptionPriceCalculatorTest {

    private static final double DELTA = 0.001;

    // Este es el sujeto bajo prueba (SUT). NO modifique esta línea.
    SubscriptionPriceCalculator calculator = new ValidPriceCalculator();

    // Caso base y límite inferior válido → detecta NoStudentDiscount si se combina con el siguiente
    @Test
    public void oneMonthCostsFive() {
        assertEquals(5.0, calculator.calculate(1, false), DELTA);
    }

    // Detecta NoStudentDiscount
    @Test
    public void studentGetsHalfPrice() {
        assertEquals(2.5, calculator.calculate(1, true), DELTA);
    }

    // Valor límite del descuento por duración → detecta DiscountFromSevenMonths
    @Test
    public void sixMonthsHaveTwentyPercentDiscount() {
        assertEquals(24.0, calculator.calculate(6, false), DELTA);
    }

    // Descuentos encadenados → detecta AdditiveDiscounts
    @Test
    public void discountsAreChained() {
        assertEquals(12.0, calculator.calculate(6, true), DELTA);
    }

    @Test
    public void twelveMonthsAreAllowed() {
        assertEquals(48.0, calculator.calculate(12, false), DELTA);
    }

    // Límite inferior inválido → detecta ZeroMonthsAllowed
    @Test
    public void zeroMonthsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(0, false));
    }

    // Límite superior inválido → detecta ThirteenMonthsAllowed
    @Test
    public void thirteenMonthsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(13, false));
    }

    // Este método NO debe modificarse
    public void setCalculator(SubscriptionPriceCalculator calculator) {
        this.calculator = calculator;
    }
}
