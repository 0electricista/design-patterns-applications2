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

import es.us.dp1.teachers.chess.booking.validation.BookingValidator;
import es.us.dp1.teachers.chess.booking.validation.BookingValidatorTest;
import es.us.dp1.teachers.chess.booking.validation.EarlyStartAllowedBookingValidator;
import es.us.dp1.teachers.chess.booking.validation.FourHoursAllowedBookingValidator;
import es.us.dp1.teachers.chess.booking.validation.InvalidBookingException;
import es.us.dp1.teachers.chess.booking.validation.LateEndAllowedBookingValidator;
import es.us.dp1.teachers.chess.booking.validation.NeverRejectBookingValidator;
import es.us.dp1.teachers.chess.booking.validation.StrictDailyLimitBookingValidator;
import es.us.dp1.teachers.chess.booking.validation.ValidBookingValidator;

/**
 * Corrector del ejercicio 3. NO lo modifique.
 * Ejecuta sus pruebas de BookingValidatorTest contra la implementación correcta
 * (deben pasar todas) y contra cada implementación defectuosa (alguna debe fallar).
 */
public class Test3 {

    static class CountingValidator implements BookingValidator {
        private final BookingValidator delegate;
        int runs = 0;

        CountingValidator(BookingValidator delegate) {
            this.delegate = delegate;
        }

        @Override
        public void validate(int startHour, int hours, int hoursAlreadyBookedToday)
                throws InvalidBookingException {
            runs++;
            delegate.validate(startHour, hours, hoursAlreadyBookedToday);
        }
    }

    static Stream<Arguments> implementations() {
        return Stream.of(
                Arguments.of(new ValidBookingValidator(), false),
                Arguments.of(new NeverRejectBookingValidator(), true),
                Arguments.of(new EarlyStartAllowedBookingValidator(), true),
                Arguments.of(new FourHoursAllowedBookingValidator(), true),
                Arguments.of(new LateEndAllowedBookingValidator(), true),
                Arguments.of(new StrictDailyLimitBookingValidator(), true));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    void test3StudentTestsDetectFaultyImplementations(BookingValidator implementation, boolean shouldFail) {
        BookingValidatorTest studentTests = new BookingValidatorTest();
        CountingValidator counting = new CountingValidator(implementation);
        studentTests.setValidator(counting);

        int executed = 0;
        boolean failureDetected = false;
        String message = "Sus pruebas no detectan el fallo de la implementación "
                + implementation.getClass().getSimpleName();

        for (Method method : BookingValidatorTest.class.getDeclaredMethods()) {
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
            fail("No ha definido ningún método anotado con @Test en BookingValidatorTest");
        if (counting.runs == 0)
            fail("Sus pruebas no invocan al validador (atributo 'validator')");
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
