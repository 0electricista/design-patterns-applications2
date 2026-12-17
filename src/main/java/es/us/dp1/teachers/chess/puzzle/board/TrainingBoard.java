package es.us.dp1.teachers.chess.puzzle.board;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.jpatterns.gof.CommandPattern;

/**
 * Tablero de entrenamiento (YA IMPLEMENTADO). Guarda qué pieza hay en cada casilla
 * (p. ej. "e4" → "WN" = caballo blanco) y qué casillas están marcadas como pista.
 */
@CommandPattern.Receiver
public class TrainingBoard {

    private final Map<String, String> pieces = new HashMap<>();
    private final Set<String> hints = new HashSet<>();

    public void placePiece(String square, String piece) {
        pieces.put(square, piece);
    }

    public String removePiece(String square) {
        return pieces.remove(square);
    }

    public String getPiece(String square) {
        return pieces.get(square);
    }

    /** Mueve la pieza de from a to y devuelve la pieza capturada en to (o null si no había). */
    public String movePiece(String from, String to) {
        String piece = pieces.remove(from);
        if (piece == null)
            throw new IllegalArgumentException("No hay ninguna pieza en " + from);
        return pieces.put(to, piece);
    }

    public void addHint(String square) {
        hints.add(square);
    }

    public void removeHint(String square) {
        hints.remove(square);
    }

    public Set<String> getHints() {
        return Set.copyOf(hints);
    }
}
