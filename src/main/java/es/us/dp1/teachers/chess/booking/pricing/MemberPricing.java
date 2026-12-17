package es.us.dp1.teachers.chess.booking.pricing;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.ConcreteStrategy
public class MemberPricing implements PricingPolicy {

    @Override
    public double price(double hourlyRate, int hours) {
        return hourlyRate * Math.max(0, hours - 1);
    }
}
