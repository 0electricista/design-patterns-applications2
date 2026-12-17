package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.us.dp1.teachers.chess.broadcast.subscription.AdditiveDiscountsPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.DiscountFromSevenMonthsPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.NoStudentDiscountPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.SubscriptionPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.SubscriptionPriceCalculatorTest;
import es.us.dp1.teachers.chess.broadcast.subscription.ThirteenMonthsAllowedPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.ValidPriceCalculator;
import es.us.dp1.teachers.chess.broadcast.subscription.ZeroMonthsAllowedPriceCalculator;

/**
 * Corrector del ejercicio 3. NO lo modifique.
 * Ejecuta sus pruebas de SubscriptionPriceCalculatorTest contra la implementación correcta
 * (deben pasar todas) y contra cada implementación defectuosa (alguna debe fallar).
 */
public class Test3 {

    static class CountingCalculator implements SubscriptionPriceCalculator {
        private final SubscriptionPriceCalculator delegate;
        int runs = 0;

        CountingCalculator(SubscriptionPriceCalculator delegate) {
            this.delegate = delegate;
        }

        @Override
        public double calculate(int months, boolean student) {
            runs++;
            return delegate.calculate(months, student);
        }
    }

    static Stream<Arguments> implementations() {
        return Stream.of(
                Arguments.of(new ValidPriceCalculator(), false),
                Arguments.of(new ZeroMonthsAllowedPriceCalculator(), true),
                Arguments.of(new ThirteenMonthsAllowedPriceCalculator(), true),
                Arguments.of(new DiscountFromSevenMonthsPriceCalculator(), true),
                Arguments.of(new NoStudentDiscountPriceCalculator(), true),
                Arguments.of(new AdditiveDiscountsPriceCalculator(), true));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    void test3StudentTestsDetectFaultyImplementations(SubscriptionPriceCalculator implementation, boolean shouldFail) {
        SubscriptionPriceCalculatorTest studentTests = new SubscriptionPriceCalculatorTest();
        CountingCalculator counting = new CountingCalculator(implementation);
        studentTests.setCalculator(counting);

        int executed = 0;
        boolean failureDetected = false;
        String message = "Sus pruebas no detectan el fallo de la implementación "
                + implementation.getClass().getSimpleName();

        for (Method method : SubscriptionPriceCalculatorTest.class.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(org.junit.jupiter.api.Test.class))
                continue;
            if (method.getParameterCount() > 0)
                fail("Los métodos @Test no deben tener parámetros: " + method.getName());
            executed++;
            try {
                invokeAnnotated(studentTests, BeforeEach.class);
                method.setAccessible(true);
                method.invoke(studentTests);
                invokeAnnotated(studentTests, AfterEach.class);
            } catch (InvocationTargetException e) {
                failureDetected = true;
                if (e.getTargetException() instanceof AssertionError)
                    message = "El test " + method.getName() + " ha fallado (y no debería) con "
                            + implementation.getClass().getSimpleName() + ": " + e.getTargetException().getMessage();
                else
                    message = "El test " + method.getName() + " lanzó una excepción inesperada: "
                            + e.getTargetException();
            } catch (IllegalAccessException e) {
                fail("No se pudo invocar " + method.getName());
            }
        }

        if (executed == 0)
            fail("No ha definido ningún método anotado con @Test en SubscriptionPriceCalculatorTest");
        if (counting.runs == 0)
            fail("Sus pruebas no invocan a la calculadora (atributo 'calculator')");
        if (failureDetected != shouldFail)
            fail(message);
    }

    private void invokeAnnotated(Object target, Class<? extends java.lang.annotation.Annotation> annotation) {
        for (Method m : target.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(annotation)) {
                try {
                    m.setAccessible(true);
                    m.invoke(target);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
