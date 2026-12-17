package es.us.dp1.teachers.chess.league.state;

import org.jpatterns.gof.StatePattern;

/**
 * Acta de un encuentro de liga. Su comportamiento depende del estado en el que se encuentre.
 */
@StatePattern.Context
public class MatchSheet {

    private final String homeClub;
    private final String awayClub;
    private Double homePoints;
    private Double awayPoints;
    private SheetState state;

    public MatchSheet(String homeClub, String awayClub) {
        this.homeClub = homeClub;
        this.awayClub = awayClub;
        this.state = new ScheduledState();
    }

    public void start() {
        state.start(this);
    }

    public void recordResult(double homePoints, double awayPoints) {
        state.recordResult(this, homePoints, awayPoints);
    }

    public void postpone() {
        state.postpone(this);
    }

    public String getStateName() {
        return state.getName();
    }

    public void setState(SheetState state) {
        this.state = state;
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
