package es.us.dp1.teachers.chess.booking.agenda;

import java.util.HashSet;
import java.util.Set;

import org.jpatterns.gof.CommandPattern;

/**
 * Agenda del día del club (YA IMPLEMENTADA). Guarda qué franjas horarias de cada mesa
 * están ocupadas, con claves del tipo "M1@18".
 */
@CommandPattern.Receiver
public class ClubAgenda {

    private final Set<String> booked = new HashSet<>();

    /** Ocupa la franja. Devuelve false (y no hace nada) si ya estaba ocupada. */
    public boolean book(String table, int hour) {
        return booked.add(table + "@" + hour);
    }

    /** Libera la franja. Devuelve false (y no hace nada) si ya estaba libre. */
    public boolean free(String table, int hour) {
        return booked.remove(table + "@" + hour);
    }

    public boolean isBooked(String table, int hour) {
        return booked.contains(table + "@" + hour);
    }

    public int getBookedCount() {
        return booked.size();
    }
}
