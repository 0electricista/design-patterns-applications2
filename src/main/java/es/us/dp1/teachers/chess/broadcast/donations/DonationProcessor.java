package es.us.dp1.teachers.chess.broadcast.donations;

import java.util.List;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Context
public class DonationProcessor {

    private CommissionPolicy policy;

    public DonationProcessor(CommissionPolicy policy) {
        this.policy = policy;
    }

    public void setPolicy(CommissionPolicy policy) {
        this.policy = policy;
    }

    /** Suma de los importes netos de todas las donaciones. */
    public double process(List<Double> donations) {
        return donations.stream().mapToDouble(policy::netAmount).sum();
    }
}
