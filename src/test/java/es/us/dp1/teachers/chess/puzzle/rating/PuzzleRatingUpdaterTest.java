package es.us.dp1.teachers.chess.puzzle.rating;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public class PuzzleRatingUpdaterTest {

    // Este es el sujeto bajo prueba (SUT). NO modifique esta línea.
    PuzzleRatingUpdater updater = new ValidRatingUpdater();

    @Test
    public void solvedHarderPuzzleFast() {
        assertEquals(1520, updater.newRating(1500, 1600, true, 20));
    }

    // Valor límite del puzzle "más difícil" (igual rating) → detecta HarderPuzzleInclusive
    @Test
    public void sameRatingGivesNoDifficultyBonus() {
        assertEquals(1510, updater.newRating(1500, 1500, true, 31));
    }

    // Valor límite del tiempo (30 s justos) → detecta FastBonusStrict
    @Test
    public void exactlyThirtySecondsGetsFastBonus() {
        assertEquals(1515, updater.newRating(1500, 1400, true, 30));
    }

    // Detecta FailureIgnored
    @Test
    public void failureSubtractsEight() {
        assertEquals(1492, updater.newRating(1500, 1600, false, 50));
    }

    // Valor límite del suelo → detecta NoFloor
    @Test
    public void ratingNeverGoesBelow400() {
        assertEquals(400, updater.newRating(405, 1200, false, 50));
    }

    // Detecta NegativeSecondsAllowed
    @Test
    public void negativeSecondsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> updater.newRating(1500, 1600, true, -1));
    }

    // Este método NO debe modificarse
    public void setUpdater(PuzzleRatingUpdater updater) {
        this.updater = updater;
    }
}
