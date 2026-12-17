package es.us.dp1.teachers.chess.puzzle.plan;

import java.util.List;

import org.jpatterns.gof.CompositePattern;

@CompositePattern.Component
public interface TrainingItem {

    String getName();

    /** Número total de puzzles que contiene este elemento. */
    int getTotalPuzzles();

    /** Minutos estimados para completar este elemento. */
    int getEstimatedMinutes();

    /** Nombres de todos los puzzles que contiene, en orden. */
    List<String> getPuzzleNames();
}
