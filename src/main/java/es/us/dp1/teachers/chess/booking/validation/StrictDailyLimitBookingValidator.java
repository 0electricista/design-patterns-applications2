package es.us.dp1.teachers.chess.booking.validation;

public class StrictDailyLimitBookingValidator implements BookingValidator {

    @Override
    public void validate(int startHour, int hours, int hoursAlreadyBookedToday) throws InvalidBookingException {
        if (startHour < 9 || startHour > 21)
            throw new InvalidBookingException("Hora de inicio no válida");
        if (hours < 1 || hours > 3)
            throw new InvalidBookingException("Duración no válida");
        if (startHour + hours > 23)
            throw new InvalidBookingException("El club cierra a las 23:00");
        if (hoursAlreadyBookedToday + hours >= 4)
            throw new InvalidBookingException("Máximo 4 horas al día");
    }
}
