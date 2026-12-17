package es.us.dp1.teachers.chess.league.validation;

import java.util.List;

public class IgnoreOrderLineupValidator implements LineupValidator {

    @Override
    public void validate(List<Integer> boardElos) throws InvalidLineupException {
        if (boardElos.size() != 4)
            throw new InvalidLineupException("Hacen falta 4 jugadores");
        for (Integer elo : boardElos)
            if (elo < 1000)
                throw new InvalidLineupException("ELO insuficiente: " + elo);
    }
}
