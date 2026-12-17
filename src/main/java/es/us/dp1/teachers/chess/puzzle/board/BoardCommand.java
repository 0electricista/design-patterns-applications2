package es.us.dp1.teachers.chess.puzzle.board;

public interface BoardCommand {

    void execute();

    void undo();
}
