package es.us.dp1.teachers.chess.booking.pricing;

import org.jpatterns.gof.StrategyPattern;

@StrategyPattern.Context
public class BookingPriceCalculator {

    private static final double MANAGEMENT_FEE = 1.0;

    private PricingPolicy policy;

    public BookingPriceCalculator(PricingPolicy policy) {
        this.policy = policy;
    }

    public void setPolicy(PricingPolicy policy) {
        this.policy = policy;
    }

    /** Precio de la reserva con la política actual más 1 € fijo de gastos de gestión. */
    public double total(double hourlyRate, int hours) {
        return policy.price(hourlyRate, hours) + MANAGEMENT_FEE;
    }
}
