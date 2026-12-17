package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import es.us.dp1.teachers.chess.puzzle.Puzzle;
import es.us.dp1.teachers.chess.puzzle.PuzzleAttemptRepository;
import es.us.dp1.teachers.chess.puzzle.PuzzleRepository;
import es.us.dp1.teachers.chess.puzzle.PuzzleService;

@DataJpaTest
public class Test1 {

    @Autowired
    PuzzleRepository puzzleRepository;

    @Autowired
    PuzzleAttemptRepository attemptRepository;

    private List<String> titles(List<Puzzle> puzzles) {
        return puzzles.stream().map(Puzzle::getTitle).toList();
    }

    @Test
    void test1HardPuzzlesOrderedByRating() {
        assertEquals(List.of("Final de torres", "Clavada absoluta", "Horquilla de caballo"),
                titles(puzzleRepository.findHardPuzzles(2L, 0.5)),
                "Al menos 2 intentos y tasa de acierto <= 0.5, ordenados por rating descendente");
    }

    @Test
    void test1SuccessRateBoundaryIsInclusive() {
        assertTrue(titles(puzzleRepository.findHardPuzzles(2L, 0.5)).contains("Horquilla de caballo"),
                "Horquilla de caballo tiene exactamente 0.5 de acierto (2 de 4) y debe aparecer");
        assertTrue(!titles(puzzleRepository.findHardPuzzles(2L, 0.49)).contains("Horquilla de caballo"));
    }

    @Test
    void test1MinAttempts() {
        assertEquals(List.of("Mate de Anastasia", "Clavada absoluta"),
                titles(puzzleRepository.findHardPuzzles(1L, 0.0)));
        assertEquals(List.of("Final de torres"), titles(puzzleRepository.findHardPuzzles(3L, 0.4)));
    }

    @Test
    void test1PuzzlesWithoutAttemptsAreNotReturned() {
        List<String> all = titles(puzzleRepository.findHardPuzzles(0L, 1.0));
        assertEquals(5, all.size(), "El puzzle sin intentos no tiene tasa de acierto y no debe aparecer");
        assertTrue(!all.contains("Doble ataque de dama"));
    }

    @Test
    void test1NoResults() {
        assertTrue(puzzleRepository.findHardPuzzles(5L, 1.0).isEmpty());
    }

    @Test
    void test1ServiceDelegatesToRepository() throws Exception {
        PuzzleService service = new PuzzleService(puzzleRepository, attemptRepository);
        Method m = Arrays.stream(service.getClass().getMethods())
                .filter(x -> x.getName().equals("getHardPuzzles"))
                .findFirst().orElse(null);
        assertNotNull(m, "Debe existir el método getHardPuzzles en PuzzleService");
        Object result = m.invoke(service, 2L, 0.5);
        assertEquals(puzzleRepository.findHardPuzzles(2L, 0.5), result);
    }
}
