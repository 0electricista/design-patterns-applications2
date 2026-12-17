package es.us.dp1.teachers.chess.broadcast.donations;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Strategy
public interface CommissionPolicy {

    /** Importe que recibe el comentarista de una donación, tras descontar la comisión. */
    double netAmount(double donation);
}
