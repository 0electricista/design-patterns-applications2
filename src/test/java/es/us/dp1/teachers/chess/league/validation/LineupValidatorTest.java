package es.us.dp1.teachers.chess.league.validation;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

public class LineupValidatorTest {

    // Este es el sujeto bajo prueba (SUT). NO modifique esta línea.
    LineupValidator validator = new ValidLineupValidator();

    // Implemente tantos métodos de prueba como considere necesarios
    @Test
    public void someTest() {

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
