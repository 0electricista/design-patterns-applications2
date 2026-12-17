package es.us.dp1.teachers.chess.puzzle.board;

import java.util.ArrayDeque;
import java.util.Deque;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.Invoker
public class MoveHistory {

    private final Deque<BoardCommand> done = new ArrayDeque<>();
    private final Deque<BoardCommand> undone = new ArrayDeque<>();

    public void run(BoardCommand command) {
        command.execute();
        done.push(command);
        undone.clear(); // una acción nueva invalida lo que había para rehacer
    }

    public void undoLast() {
        if (done.isEmpty())
            return;
        BoardCommand command = done.pop();
        command.undo();
        undone.push(command);
    }

    public void redoLast() {
        if (undone.isEmpty())
            return;
        BoardCommand command = undone.pop();
        command.execute();
        done.push(command);
    }

    /** Número de órdenes ejecutadas que se pueden deshacer. */
    public int getUndoableCount() {
        return done.size();
    }
}
