package es.us.dp1.teachers.chess.league.validation;

import java.util.List;

public class AlwaysRejectLineupValidator implements LineupValidator {

    @Override
    public void validate(List<Integer> boardElos) throws InvalidLineupException {
        throw new InvalidLineupException("Alineación rechazada");
    }
}
