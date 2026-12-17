package es.us.dp1.teachers.chess.league.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

public class LineupValidatorTest {

    // Este es el sujeto bajo prueba (SUT). NO modifique esta línea.
    LineupValidator validator = new ValidLineupValidator();

    // Caso feliz → detecta AlwaysReject
    @Test
    public void orderedLineupIsAccepted() {
        assertDoesNotThrow(() -> validator.validate(lineup(2100, 1900, 1700, 1500)));
    }

    // Valor límite de la condición 3 → detecta RejectEqualElos
    @Test
    public void equalElosAreAccepted() {
        assertDoesNotThrow(() -> validator.validate(lineup(2000, 1800, 1800, 1800)));
    }

    // Valor límite de la condición 2 → detecta MinEloOffByOne
    @Test
    public void eloOfExactly1000IsAccepted() {
        assertDoesNotThrow(() -> validator.validate(lineup(1500, 1200, 1000, 1000)));
    }

    @Test
    public void eloBelow1000IsRejected() {
        assertThrows(InvalidLineupException.class, () -> validator.validate(lineup(1500, 1200, 1000, 999)));
    }

    @Test
    public void threePlayersAreRejected() {
        assertThrows(InvalidLineupException.class, () -> validator.validate(lineup(2000, 1800, 1600)));
    }

    // Detecta MoreBoardsAllowed
    @Test
    public void fivePlayersAreRejected() {
        assertThrows(InvalidLineupException.class, () -> validator.validate(lineup(2000, 1800, 1600, 1400, 1200)));
    }

    // Detecta IgnoreOrder
    @Test
    public void unorderedLineupIsRejected() {
        assertThrows(InvalidLineupException.class, () -> validator.validate(lineup(1800, 2000, 1600, 1400)));
    }

    // Este método NO debe modificarse
    public void setValidator(LineupValidator validator) {
        this.validator = validator;
    }

    // Método auxiliar: lineup(2100, 1900, 1900, 1500) crea la lista de ELO de los 4 tableros
    private List<Integer> lineup(Integer... elos) {
        return Arrays.asList(elos);
    }
}
