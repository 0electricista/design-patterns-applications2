package es.us.dp1.teachers.chess.league.validation;

import java.util.List;

/**
 * Valida la alineación de un club para un encuentro. Recibe los ELO de los jugadores
 * en orden de tablero (posición 0 = tablero 1, posición 3 = tablero 4).
 *
 * La alineación NO es válida (se lanza InvalidLineupException) si:
 *  1. No tiene exactamente 4 jugadores.
 *  2. Algún jugador tiene un ELO menor que 1000 (1000 está permitido).
 *  3. Los jugadores no están ordenados de mayor a menor ELO: cada tablero debe tener un ELO
 *     mayor o IGUAL que el del tablero siguiente (dos jugadores con el mismo ELO están permitidos).
 *
 * En cualquier otro caso la alineación es válida y no se lanza ninguna excepción.
 */
public interface LineupValidator {

    void validate(List<Integer> boardElos) throws InvalidLineupException;
}
