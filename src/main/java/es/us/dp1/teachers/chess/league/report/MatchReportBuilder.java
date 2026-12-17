package es.us.dp1.teachers.chess.league.report;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.jpatterns.gof.BuilderPattern;

@BuilderPattern.ConcreteBuilder
public class MatchReportBuilder {

    private static final Set<String> VALID_RESULTS = Set.of("1-0", "0-1", "1/2-1/2");

    private final String homeClub;
    private final String awayClub;
    private Integer round;
    private String arbiter;
    private final List<String> boards = new ArrayList<>();

    public MatchReportBuilder(String homeClub, String awayClub) {
        this.homeClub = homeClub;
        this.awayClub = awayClub;
    }

    public MatchReportBuilder round(int round) {
        this.round = round;
        return this;
    }

    public MatchReportBuilder arbiter(String arbiter) {
        this.arbiter = arbiter;
        return this;
    }

    public MatchReportBuilder board(String result) {
        if (!VALID_RESULTS.contains(result))
            throw new IllegalArgumentException("Resultado de tablero no válido: " + result);
        boards.add(result);
        return this;
    }

    public MatchReport build() {
        if (round == null)
            throw new IllegalStateException("Falta la jornada");
        if (arbiter == null)
            throw new IllegalStateException("Falta el árbitro");
        if (boards.size() != 4)
            throw new IllegalStateException("Un encuentro se juega a 4 tableros");
        return new MatchReport(homeClub, awayClub, round, arbiter, boards);
    }
}
