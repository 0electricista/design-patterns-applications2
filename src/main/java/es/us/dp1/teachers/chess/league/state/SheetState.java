package es.us.dp1.teachers.chess.league.state;

public interface SheetState {

    void start(MatchSheet sheet);

    void recordResult(MatchSheet sheet, double homePoints, double awayPoints);

    void postpone(MatchSheet sheet);

    /** Nombre del estado: "PROGRAMADO", "EN JUEGO", "APLAZADO" o "FINALIZADO". */
    String getName();
}
