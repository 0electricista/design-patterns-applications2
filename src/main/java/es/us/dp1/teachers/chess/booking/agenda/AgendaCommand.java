package es.us.dp1.teachers.chess.booking.agenda;

public interface AgendaCommand {

    void execute();

    void undo();
}
