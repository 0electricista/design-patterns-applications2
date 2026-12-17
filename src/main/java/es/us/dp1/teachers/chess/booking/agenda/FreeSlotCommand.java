package es.us.dp1.teachers.chess.booking.agenda;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class FreeSlotCommand implements AgendaCommand {

    private final ClubAgenda agenda;
    private final String table;
    private final int hour;
    private boolean changed; // ¿la ejecución cambió algo? Solo entonces hay que deshacer

    public FreeSlotCommand(ClubAgenda agenda, String table, int hour) {
        this.agenda = agenda;
        this.table = table;
        this.hour = hour;
    }

    @Override
    public void execute() {
        changed = agenda.free(table, hour);
    }

    @Override
    public void undo() {
        if (changed)
            agenda.book(table, hour);
    }
}
