package es.us.dp1.teachers.chess.booking.agenda;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.Command
public interface AgendaCommand {

    void execute();

    void undo();
}
