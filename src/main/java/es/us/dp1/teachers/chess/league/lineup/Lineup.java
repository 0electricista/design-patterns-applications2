package es.us.dp1.teachers.chess.league.lineup;

import java.util.ArrayList;
import java.util.List;

/**
 * Alineación de un club para una jornada: capitán y jugadores de los tableros 1 a 4.
 */
public class Lineup implements LineupTemplate {

    private String clubName;
    private String captain;
    private List<String> boards;

    public Lineup(String clubName, String captain, List<String> boards) {
        this.clubName = clubName;
        this.captain = captain;
        this.boards = new ArrayList<>(boards);
    }

    @Override
    public Lineup copy() {
        // TODO Ejercicio 2
        return null;
    }

    public String getClubName() {
        return clubName;
    }

    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        this.captain = captain;
    }

    public List<String> getBoards() {
        return boards;
    }

    /** Cambia el jugador del tablero indicado (1..4). */
    public void setBoard(int board, String player) {
        boards.set(board - 1, player);
    }
}
