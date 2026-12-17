package es.us.dp1.teachers.chess.broadcast.subscription;

public class AdditiveDiscountsPriceCalculator implements SubscriptionPriceCalculator {

    @Override
    public double calculate(int months, boolean student) {
        if (months < 1 || months > 12)
            throw new IllegalArgumentException("Duración no válida: " + months);
        double price = months * 5.0;
        double discount = 0;
        if (months >= 6)
            discount += 0.2;
        if (student)
            discount += 0.5;
        return price * (1 - discount);
    }
}
