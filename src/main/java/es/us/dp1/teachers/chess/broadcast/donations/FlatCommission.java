package es.us.dp1.teachers.chess.broadcast.donations;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.ConcreteStrategy
public class FlatCommission implements CommissionPolicy {

    private final double fee;

    public FlatCommission(double fee) {
        this.fee = fee;
    }

    @Override
    public double netAmount(double donation) {
        return Math.max(0, donation - fee);
    }
}
