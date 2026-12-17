package es.us.dp1.teachers.chess.booking.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class BookingValidatorTest {

    // Este es el sujeto bajo prueba (SUT). NO modifique esta línea.
    BookingValidator validator = new ValidBookingValidator();

    @Test
    public void validBookingIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(18, 2, 0));
    }

    // Límites válidos: empieza a las 21 y termina justo a las 23
    @Test
    public void bookingEndingAt23IsAccepted() {
        assertDoesNotThrow(() -> validator.validate(21, 2, 0));
    }

    // Detecta StrictDailyLimit: llegar a 4 horas justas está permitido
    @Test
    public void reachingExactlyFourHoursIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(10, 2, 2));
    }

    // Detecta EarlyStartAllowed (y NeverReject)
    @Test
    public void startingAt8IsRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(8, 1, 0));
    }

    @Test
    public void startingAt22IsRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(22, 1, 0));
    }

    // Detecta FourHoursAllowed (las demás condiciones se cumplen)
    @Test
    public void fourHoursAreRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(10, 4, 0));
    }

    @Test
    public void zeroHoursAreRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(10, 0, 0));
    }

    // Detecta LateEndAllowed: 21 + 3 = 24 (inicio y horas válidos por separado)
    @Test
    public void endingAfter23IsRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(21, 3, 0));
    }

    @Test
    public void exceedingDailyLimitIsRejected() {
        assertThrows(InvalidBookingException.class, () -> validator.validate(10, 2, 3));
    }

    // Este método NO debe modificarse
    public void setValidator(BookingValidator validator) {
        this.validator = validator;
    }
}
