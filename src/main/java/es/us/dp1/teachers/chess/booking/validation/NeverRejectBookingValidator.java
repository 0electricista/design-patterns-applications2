package es.us.dp1.teachers.chess.booking.validation;

public class NeverRejectBookingValidator implements BookingValidator {

    @Override
    public void validate(int startHour, int hours, int hoursAlreadyBookedToday) throws InvalidBookingException {
        // No comprueba nada
    }
}
