package es.us.dp1.teachers.chess.booking.agenda;

import java.util.ArrayDeque;
import java.util.Deque;

import org.jpatterns.gof.CommandPattern;

/** Recepción del club: ejecuta las operaciones sobre la agenda y permite deshacerlas. */
@CommandPattern.Invoker
public class ReceptionDesk {

    private final Deque<AgendaCommand> history = new ArrayDeque<>();

    public void run(AgendaCommand command) {
        command.execute();
        history.push(command);
    }

    public void undoLast() {
        if (!history.isEmpty())
            history.pop().undo();
    }

    public int getHistorySize() {
        return history.size();
    }
}
