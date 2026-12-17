package es.us.dp1.teachers.chess.league.state;

/**
 * Acta de un encuentro de liga. Su comportamiento depende del estado en el que se encuentre.
 */
public class MatchSheet {

    private final String homeClub;
    private final String awayClub;
    private Double homePoints;
    private Double awayPoints;

    public MatchSheet(String homeClub, String awayClub) {
        this.homeClub = homeClub;
        this.awayClub = awayClub;
        // TODO Ejercicio 2: el acta empieza en estado PROGRAMADO
    }

    public void start() {
        // TODO Ejercicio 2
    }

    public void recordResult(double homePoints, double awayPoints) {
        // TODO Ejercicio 2
    }

    public void postpone() {
        // TODO Ejercicio 2
    }

    public String getStateName() {
        // TODO Ejercicio 2
        return null;
    }

    public void setState(SheetState state) {
        // TODO Ejercicio 2
    }

    void setResult(double homePoints, double awayPoints) {
        this.homePoints = homePoints;
        this.awayPoints = awayPoints;
    }

    public String getHomeClub() {
        return homeClub;
    }

    public String getAwayClub() {
        return awayClub;
    }

    public Double getHomePoints() {
        return homePoints;
    }

    public Double getAwayPoints() {
        return awayPoints;
    }
}
