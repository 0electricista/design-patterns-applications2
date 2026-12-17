package es.us.dp1.teachers.chess.puzzle.rating;

/**
 * Calcula el nuevo rating de un jugador tras intentar un puzzle.
 *
 *  1. Si secondsSpent es negativo se lanza IllegalArgumentException.
 *  2. Si el puzzle se resuelve (solved = true): +10 puntos, y además
 *       +5 si el rating del puzzle es ESTRICTAMENTE mayor que el del jugador, y
 *       +5 si se resolvió en 30 segundos o menos (secondsSpent <= 30).
 *  3. Si no se resuelve: -8 puntos, pero el rating nunca baja de 400
 *     (si el resultado fuera menor que 400, se devuelve 400).
 *
 * Ejemplos: (1500, 1600, true, 20) → 1520   (1500, 1500, true, 31) → 1510   (405, 1200, false, 50) → 400
 */
public interface PuzzleRatingUpdater {

    int newRating(int playerRating, int puzzleRating, boolean solved, int secondsSpent);
}
