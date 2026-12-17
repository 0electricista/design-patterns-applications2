package es.us.dp1.teachers.chess.puzzle.board;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class MoveCommand implements BoardCommand {

    private final TrainingBoard board;
    private final String from;
    private final String to;
    private String captured; // lo necesario para poder deshacer

    public MoveCommand(TrainingBoard board, String from, String to) {
        this.board = board;
        this.from = from;
        this.to = to;
    }

    @Override
    public void execute() {
        captured = board.movePiece(from, to);
    }

    @Override
    public void undo() {
        board.movePiece(to, from);
        if (captured != null)
            board.placePiece(to, captured);
    }
}
