package es.us.dp1.teachers.chess.puzzle.board;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.Command
public interface BoardCommand {

    void execute();

    void undo();
}
