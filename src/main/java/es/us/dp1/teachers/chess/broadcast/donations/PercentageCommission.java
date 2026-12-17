package es.us.dp1.teachers.chess.broadcast.donations;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.ConcreteStrategy
public class PercentageCommission implements CommissionPolicy {

    private final double percentage;

    public PercentageCommission(double percentage) {
        this.percentage = percentage;
    }

    @Override
    public double netAmount(double donation) {
        return donation * (1 - percentage / 100);
    }
}
