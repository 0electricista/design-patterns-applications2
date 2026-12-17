package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Set;

import org.jpatterns.gof.CommandPattern;
import org.jpatterns.gof.CompositePattern;
import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.puzzle.board.BoardCommand;
import es.us.dp1.teachers.chess.puzzle.board.HintCommand;
import es.us.dp1.teachers.chess.puzzle.board.MoveCommand;
import es.us.dp1.teachers.chess.puzzle.board.MoveHistory;
import es.us.dp1.teachers.chess.puzzle.board.TrainingBoard;
import es.us.dp1.teachers.chess.puzzle.plan.SinglePuzzle;
import es.us.dp1.teachers.chess.puzzle.plan.TrainingBlock;
import es.us.dp1.teachers.chess.puzzle.plan.TrainingItem;

public class Test2 {

    private void assertAnnotated(Class<?> type, Class<? extends Annotation> annotation) {
        assertNotNull(type.getAnnotation(annotation), "La clase/interfaz " + type.getSimpleName()
                + " debería estar anotada con @" + annotation.getEnclosingClass().getSimpleName() + "."
                + annotation.getSimpleName());
    }

    // ---------------- Requisito A: planes de entrenamiento ----------------

    private TrainingBlock samplePlan() {
        TrainingBlock tactics = new TrainingBlock("Tactica");
        tactics.add(new SinglePuzzle("Horquilla de caballo", 3));
        tactics.add(new SinglePuzzle("Clavada absoluta", 4));
        TrainingBlock mates = new TrainingBlock("Mates");
        mates.add(new SinglePuzzle("Mate del pasillo", 2));
        mates.add(new SinglePuzzle("Mate de Anastasia", 6));
        tactics.add(mates);
        TrainingBlock week = new TrainingBlock("Semana 1");
        week.add(tactics);
        week.add(new SinglePuzzle("Final de torres", 10));
        return week;
    }

    @Test
    void test2PlanAnnotations() {
        assertAnnotated(TrainingItem.class, CompositePattern.Component.class);
        assertAnnotated(SinglePuzzle.class, CompositePattern.Leaf.class);
        assertAnnotated(TrainingBlock.class, CompositePattern.Composite.class);
    }

    @Test
    void test2SinglePuzzle() {
        SinglePuzzle p = new SinglePuzzle("Mate del pasillo", 2);
        assertEquals("Mate del pasillo", p.getName());
        assertEquals(1, p.getTotalPuzzles());
        assertEquals(2, p.getEstimatedMinutes());
        assertEquals(List.of("Mate del pasillo"), p.getPuzzleNames());
    }

    @Test
    void test2NestedBlocks() {
        TrainingBlock week = samplePlan();
        assertEquals(5, week.getTotalPuzzles());
        assertEquals(25, week.getEstimatedMinutes());
        assertEquals(List.of("Horquilla de caballo", "Clavada absoluta", "Mate del pasillo", "Mate de Anastasia",
                "Final de torres"), week.getPuzzleNames());
        assertEquals(2, week.getChildren().size());
    }

    @Test
    void test2EmptyBlockAndRemove() {
        TrainingBlock empty = new TrainingBlock("Vacio");
        assertEquals(0, empty.getTotalPuzzles());
        assertEquals(0, empty.getEstimatedMinutes());
        assertTrue(empty.getPuzzleNames().isEmpty());

        TrainingBlock week = samplePlan();
        TrainingItem tactics = week.getChildren().get(0);
        week.remove(tactics);
        assertEquals(1, week.getTotalPuzzles());
        assertEquals(10, week.getEstimatedMinutes());
    }

    // ---------------- Requisito B: tablero con deshacer/rehacer ----------------

    private TrainingBoard board() {
        TrainingBoard b = new TrainingBoard();
        b.placePiece("d5", "WN");
        b.placePiece("e1", "WK");
        b.placePiece("c7", "BP");
        b.placePiece("e8", "BK");
        return b;
    }

    @Test
    void test2BoardAnnotations() {
        assertAnnotated(BoardCommand.class, CommandPattern.Command.class);
        assertAnnotated(MoveCommand.class, CommandPattern.ConcreteCommand.class);
        assertAnnotated(HintCommand.class, CommandPattern.ConcreteCommand.class);
        assertAnnotated(MoveHistory.class, CommandPattern.Invoker.class);
        assertAnnotated(TrainingBoard.class, CommandPattern.Receiver.class);
    }

    @Test
    void test2RunCommands() {
        TrainingBoard b = board();
        MoveHistory history = new MoveHistory();
        history.run(new HintCommand(b, "c7"));
        history.run(new MoveCommand(b, "d5", "c7"));
        assertEquals("WN", b.getPiece("c7"));
        assertNull(b.getPiece("d5"));
        assertEquals(Set.of("c7"), b.getHints());
        assertEquals(2, history.getUndoableCount());
    }

    @Test
    void test2UndoRestoresCapturedPiece() {
        TrainingBoard b = board();
        MoveHistory history = new MoveHistory();
        history.run(new HintCommand(b, "c7"));
        history.run(new MoveCommand(b, "d5", "c7")); // el caballo captura el peón
        history.undoLast();
        assertEquals("WN", b.getPiece("d5"));
        assertEquals("BP", b.getPiece("c7"), "Al deshacer una captura, la pieza capturada debe volver");
        assertEquals(Set.of("c7"), b.getHints());
        history.undoLast();
        assertTrue(b.getHints().isEmpty());
        assertEquals(0, history.getUndoableCount());
        assertDoesNotThrow(history::undoLast, "Deshacer sin historial no debe lanzar errores");
    }

    @Test
    void test2UndoMoveWithoutCapture() {
        TrainingBoard b = board();
        MoveHistory history = new MoveHistory();
        history.run(new MoveCommand(b, "e1", "e2"));
        history.undoLast();
        assertEquals("WK", b.getPiece("e1"));
        assertNull(b.getPiece("e2"), "Si no hubo captura, la casilla destino debe quedar vacía");
    }

    @Test
    void test2Redo() {
        TrainingBoard b = board();
        MoveHistory history = new MoveHistory();
        history.run(new MoveCommand(b, "d5", "c7"));
        history.run(new MoveCommand(b, "c7", "e8"));
        history.undoLast();
        history.undoLast();
        assertEquals("WN", b.getPiece("d5"));
        history.redoLast();
        assertEquals("WN", b.getPiece("c7"));
        assertEquals(1, history.getUndoableCount());
        history.redoLast();
        assertEquals("WN", b.getPiece("e8"));
        assertDoesNotThrow(history::redoLast, "Rehacer sin nada que rehacer no debe lanzar errores");
    }

    @Test
    void test2NewCommandClearsRedo() {
        TrainingBoard b = board();
        MoveHistory history = new MoveHistory();
        history.run(new MoveCommand(b, "d5", "c7"));
        history.undoLast();
        history.run(new MoveCommand(b, "e1", "e2"));
        history.redoLast(); // no debe rehacer la captura deshecha
        assertEquals("WN", b.getPiece("d5"));
        assertEquals("BP", b.getPiece("c7"));
        assertEquals(1, history.getUndoableCount());
    }
}
