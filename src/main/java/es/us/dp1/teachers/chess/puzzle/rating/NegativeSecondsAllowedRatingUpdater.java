package es.us.dp1.teachers.chess.puzzle.rating;

public class NegativeSecondsAllowedRatingUpdater implements PuzzleRatingUpdater {

    @Override
    public int newRating(int playerRating, int puzzleRating, boolean solved, int secondsSpent) {

        if (solved) {
            int rating = playerRating + 10;
            if (puzzleRating > playerRating)
                rating += 5;
            if (secondsSpent <= 30)
                rating += 5;
            return rating;
        }
        return Math.max(400, playerRating - 8);
    }
}
