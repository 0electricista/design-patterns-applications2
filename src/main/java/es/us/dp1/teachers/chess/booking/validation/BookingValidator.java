package es.us.dp1.teachers.chess.booking.validation;

/**
 * Valida una nueva reserva de mesa.
 *
 * La reserva NO es válida (se lanza InvalidBookingException) si:
 *  1. startHour no está entre 9 y 21 (ambos incluidos).
 *  2. hours no está entre 1 y 3 (ambos incluidos).
 *  3. La reserva termina después de las 23:00, es decir, startHour + hours > 23.
 *  4. El jugador supera las 4 horas reservadas ese día:
 *     hoursAlreadyBookedToday + hours > 4 (llegar a 4 justas sí está permitido).
 *
 * En cualquier otro caso la reserva es válida y no se lanza ninguna excepción.
 */
public interface BookingValidator {

    void validate(int startHour, int hours, int hoursAlreadyBookedToday) throws InvalidBookingException;
}
