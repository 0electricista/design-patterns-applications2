package es.us.dp1.teachers.chess.league.state;

import org.jpatterns.gof.StatePattern;

@StatePattern.ConcreteState
public class InProgressState implements SheetState {

    @Override
    public void start(MatchSheet sheet) {
        throw new IllegalStateException("Operación no permitida en estado " + getName());
    }

    @Override
    public void recordResult(MatchSheet sheet, double homePoints, double awayPoints) {
        if (homePoints < 0 || awayPoints < 0 || homePoints + awayPoints != 4)
            throw new IllegalArgumentException("Un encuentro reparte exactamente 4 puntos");
        sheet.setResult(homePoints, awayPoints);
        sheet.setState(new FinishedState());
    }

    @Override
    public void postpone(MatchSheet sheet) {
        throw new IllegalStateException("Operación no permitida en estado " + getName());
    }

    @Override
    public String getName() {
        return "EN JUEGO";
    }
}
