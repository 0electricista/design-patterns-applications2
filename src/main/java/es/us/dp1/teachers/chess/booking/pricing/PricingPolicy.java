package es.us.dp1.teachers.chess.booking.pricing;

public interface PricingPolicy {

    double price(double hourlyRate, int hours);
}
