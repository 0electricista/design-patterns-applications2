package es.us.dp1.teachers.chess.league.lineup;

import java.util.HashMap;
import java.util.Map;

/**
 * Guarda alineaciones "plantilla" por clave y entrega copias de ellas.
 */
public class LineupRegistry {

    private final Map<String, Lineup> templates = new HashMap<>();

    public void register(String key, Lineup lineup) {
        templates.put(key, lineup.copy());
    }

    public Lineup create(String key) {
        Lineup template = templates.get(key);
        if (template == null)
            throw new IllegalArgumentException("No hay ninguna alineación registrada con la clave " + key);
        return template.copy();
    }
}
