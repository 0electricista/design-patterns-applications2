package es.us.dp1.teachers.chess.broadcast.subscription;

public class DiscountFromSevenMonthsPriceCalculator implements SubscriptionPriceCalculator {

    @Override
    public double calculate(int months, boolean student) {
        if (months < 1 || months > 12)
            throw new IllegalArgumentException("Duración no válida: " + months);
        double price = months * 5.0;
        if (months > 6)
            price = price * 0.8;
        if (student)
            price = price * 0.5;
        return price;
    }
}
