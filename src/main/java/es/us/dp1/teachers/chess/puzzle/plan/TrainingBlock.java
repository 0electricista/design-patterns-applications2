package es.us.dp1.teachers.chess.puzzle.plan;

import java.util.ArrayList;
import java.util.List;

import org.jpatterns.gof.CompositePattern;

@CompositePattern.Composite
public class TrainingBlock implements TrainingItem {

    private final String name;
    private final List<TrainingItem> children = new ArrayList<>();

    public TrainingBlock(String name) {
        this.name = name;
    }

    public void add(TrainingItem item) {
        children.add(item);
    }

    public void remove(TrainingItem item) {
        children.remove(item);
    }

    public List<TrainingItem> getChildren() {
        return List.copyOf(children);
    }

    @Override
    public String getName() {
        return name;
    }

    // Cada operación se delega recursivamente en los hijos, sin preguntar si son hojas o bloques
    @Override
    public int getTotalPuzzles() {
        return children.stream().mapToInt(TrainingItem::getTotalPuzzles).sum();
    }

    @Override
    public int getEstimatedMinutes() {
        return children.stream().mapToInt(TrainingItem::getEstimatedMinutes).sum();
    }

    @Override
    public List<String> getPuzzleNames() {
        List<String> names = new ArrayList<>();
        for (TrainingItem child : children)
            names.addAll(child.getPuzzleNames());
        return names;
    }
}
