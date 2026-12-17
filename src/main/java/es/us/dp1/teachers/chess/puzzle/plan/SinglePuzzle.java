package es.us.dp1.teachers.chess.puzzle.plan;

import java.util.List;

import org.jpatterns.gof.CompositePattern;

@CompositePattern.Leaf
public class SinglePuzzle implements TrainingItem {

    private final String name;
    private final int minutes;

    public SinglePuzzle(String name, int minutes) {
        this.name = name;
        this.minutes = minutes;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getTotalPuzzles() {
        return 1;
    }

    @Override
    public int getEstimatedMinutes() {
        return minutes;
    }

    @Override
    public List<String> getPuzzleNames() {
        return List.of(name);
    }
}
