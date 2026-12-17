package es.us.dp1.teachers.chess.broadcast.donations;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.ConcreteStrategy
public class NoCommission implements CommissionPolicy {

    @Override
    public double netAmount(double donation) {
        return donation;
    }
}
