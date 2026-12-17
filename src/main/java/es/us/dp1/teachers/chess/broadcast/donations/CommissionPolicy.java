package es.us.dp1.teachers.chess.broadcast.donations;

public interface CommissionPolicy {

    /** Importe que recibe el comentarista de una donación, tras descontar la comisión. */
    double netAmount(double donation);
}
