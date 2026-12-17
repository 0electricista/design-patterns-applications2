package es.us.dp1.teachers.chess.league.state;

import org.jpatterns.gof.StatePattern;

@StatePattern.ConcreteState
public class ScheduledState implements SheetState {

    @Override
    public void start(MatchSheet sheet) {
        sheet.setState(new InProgressState());
    }

    @Override
    public void recordResult(MatchSheet sheet, double homePoints, double awayPoints) {
        throw new IllegalStateException("Operación no permitida en estado " + getName());
    }

    @Override
    public void postpone(MatchSheet sheet) {
        sheet.setState(new PostponedState());
    }

    @Override
    public String getName() {
        return "PROGRAMADO";
    }
}
