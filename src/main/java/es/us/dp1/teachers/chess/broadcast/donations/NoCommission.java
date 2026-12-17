package es.us.dp1.teachers.chess.broadcast.donations;

public class NoCommission implements CommissionPolicy {

    @Override
    public double netAmount(double donation) {
        // TODO Ejercicio 2
        return 0;
    }
}
