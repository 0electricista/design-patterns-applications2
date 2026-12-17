package es.us.dp1.teachers.chess.booking.pricing;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Strategy
public interface PricingPolicy {

    double price(double hourlyRate, int hours);
}
