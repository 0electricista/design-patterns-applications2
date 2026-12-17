package es.us.dp1.teachers.chess.puzzle.board;

import org.jpatterns.gof.CommandPattern;

@CommandPattern.ConcreteCommand
public class HintCommand implements BoardCommand {

    private final TrainingBoard board;
    private final String square;

    public HintCommand(TrainingBoard board, String square) {
        this.board = board;
        this.square = square;
    }

    @Override
    public void execute() {
        board.addHint(square);
    }

    @Override
    public void undo() {
        board.removeHint(square);
    }
}
