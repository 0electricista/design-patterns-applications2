package es.us.dp1.teachers.chess.league.state;

import org.jpatterns.gof.StatePattern;

@StatePattern.ConcreteState
public class PostponedState implements SheetState {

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
        throw new IllegalStateException("Operación no permitida en estado " + getName());
    }

    @Override
    public String getName() {
        return "APLAZADO";
    }
}
