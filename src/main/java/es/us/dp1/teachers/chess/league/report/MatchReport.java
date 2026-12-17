package es.us.dp1.teachers.chess.league.report;

import java.util.List;

import org.jpatterns.gof.BuilderPattern;

/**
 * Acta final (inmutable) de un encuentro. Solo puede crearse con MatchReportBuilder.
 */
@BuilderPattern.Product
public class MatchReport {

    private final String homeClub;
    private final String awayClub;
    private final int round;
    private final String arbiter;
    private final List<String> boardResults;

    // Constructor de paquete: solo MatchReportBuilder puede usarlo
    MatchReport(String homeClub, String awayClub, int round, String arbiter, List<String> boardResults) {
        this.homeClub = homeClub;
        this.awayClub = awayClub;
        this.round = round;
        this.arbiter = arbiter;
        this.boardResults = List.copyOf(boardResults);
    }

    public String getHomeClub() {
        return homeClub;
    }

    public String getAwayClub() {
        return awayClub;
    }

    public int getRound() {
        return round;
    }

    public String getArbiter() {
        return arbiter;
    }

    public List<String> getBoardResults() {
        return boardResults;
    }

    public double getHomePoints() {
        return boardResults.stream().mapToDouble(MatchReport::homePointsOf).sum();
    }

    public double getAwayPoints() {
        return boardResults.size() - getHomePoints();
    }

    private static double homePointsOf(String result) {
        return switch (result) {
            case "1-0" -> 1.0;
            case "0-1" -> 0.0;
            default -> 0.5;
        };
    }
}
