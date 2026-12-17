package es.us.dp1.teachers.chess.booking.agenda;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class BookSlotCommand implements AgendaCommand {

    private final ClubAgenda agenda;
    private final String table;
    private final int hour;
    private boolean changed; // ¿la ejecución cambió algo? Solo entonces hay que deshacer

    public BookSlotCommand(ClubAgenda agenda, String table, int hour) {
        this.agenda = agenda;
        this.table = table;
        this.hour = hour;
    }

    @Override
    public void execute() {
        changed = agenda.book(table, hour);
    }

    @Override
    public void undo() {
        if (changed)
            agenda.free(table, hour);
    }
}
