package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.fail;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import es.us.dp1.teachers.chess.puzzle.rating.FailureIgnoredRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.FastBonusStrictRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.HarderPuzzleInclusiveRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.NegativeSecondsAllowedRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.NoFloorRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.PuzzleRatingUpdater;
import es.us.dp1.teachers.chess.puzzle.rating.PuzzleRatingUpdaterTest;
import es.us.dp1.teachers.chess.puzzle.rating.ValidRatingUpdater;

/**
 * Corrector del ejercicio 3. NO lo modifique.
 * Ejecuta sus pruebas de PuzzleRatingUpdaterTest contra la implementación correcta
 * (deben pasar todas) y contra cada implementación defectuosa (alguna debe fallar).
 */
public class Test3 {

    static class CountingUpdater implements PuzzleRatingUpdater {
        private final PuzzleRatingUpdater delegate;
        int runs = 0;

        CountingUpdater(PuzzleRatingUpdater delegate) {
            this.delegate = delegate;
        }

        @Override
        public int newRating(int playerRating, int puzzleRating, boolean solved, int secondsSpent) {
            runs++;
            return delegate.newRating(playerRating, puzzleRating, solved, secondsSpent);
        }
    }

    static Stream<Arguments> implementations() {
        return Stream.of(
                Arguments.of(new ValidRatingUpdater(), false),
                Arguments.of(new NoFloorRatingUpdater(), true),
                Arguments.of(new HarderPuzzleInclusiveRatingUpdater(), true),
                Arguments.of(new FastBonusStrictRatingUpdater(), true),
                Arguments.of(new NegativeSecondsAllowedRatingUpdater(), true),
                Arguments.of(new FailureIgnoredRatingUpdater(), true));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("implementations")
    void test3StudentTestsDetectFaultyImplementations(PuzzleRatingUpdater implementation, boolean shouldFail) {
        PuzzleRatingUpdaterTest studentTests = new PuzzleRatingUpdaterTest();
        CountingUpdater counting = new CountingUpdater(implementation);
        studentTests.setUpdater(counting);

        int executed = 0;
        boolean failureDetected = false;
        String message = "Sus pruebas no detectan el fallo de la implementación "
                + implementation.getClass().getSimpleName();

        for (Method method : PuzzleRatingUpdaterTest.class.getDeclaredMethods()) {
            if (!method.isAnnotationPresent(org.junit.jupiter.api.Test.class))
                continue;
            if (method.getParameterCount() > 0)
                fail("Los métodos @Test no deben tener parámetros: " + method.getName());
            executed++;
            try {
                invokeAnnotated(studentTests, BeforeEach.class);
                method.setAccessible(true);
                method.invoke(studentTests);
                invokeAnnotated(studentTests, AfterEach.class);
            } catch (InvocationTargetException e) {
                failureDetected = true;
                if (e.getTargetException() instanceof AssertionError)
                    message = "El test " + method.getName() + " ha fallado (y no debería) con "
                            + implementation.getClass().getSimpleName() + ": " + e.getTargetException().getMessage();
                else
                    message = "El test " + method.getName() + " lanzó una excepción inesperada: "
                            + e.getTargetException();
            } catch (IllegalAccessException e) {
                fail("No se pudo invocar " + method.getName());
            }
        }

        if (executed == 0)
            fail("No ha definido ningún método anotado con @Test en PuzzleRatingUpdaterTest");
        if (counting.runs == 0)
            fail("Sus pruebas no invocan al actualizador (atributo 'updater')");
        if (failureDetected != shouldFail)
            fail(message);
    }

    private void invokeAnnotated(Object target, Class<? extends java.lang.annotation.Annotation> annotation) {
        for (Method m : target.getClass().getDeclaredMethods()) {
            if (m.isAnnotationPresent(annotation)) {
                try {
                    m.setAccessible(true);
                    m.invoke(target);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }
    }
}
