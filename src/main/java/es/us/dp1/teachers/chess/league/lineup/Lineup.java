package es.us.dp1.teachers.chess.league.lineup;

import java.util.ArrayList;
import java.util.List;

import org.jpatterns.gof.PrototypePattern;

/**
 * Alineación de un club para una jornada: capitán y jugadores de los tableros 1 a 4.
 */
@PrototypePattern.ConcretePrototype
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
        // El constructor ya crea una lista nueva: la copia no comparte la lista con el original
        return new Lineup(clubName, captain, boards);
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
