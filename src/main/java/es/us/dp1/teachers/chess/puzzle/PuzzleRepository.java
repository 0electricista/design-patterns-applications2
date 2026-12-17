package es.us.dp1.teachers.chess.puzzle;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface PuzzleRepository extends CrudRepository<Puzzle, Integer> {

    List<Puzzle> findAll();

    @Query("SELECT p FROM PuzzleAttempt a JOIN a.puzzle p "
            + "GROUP BY p "
            + "HAVING COUNT(a) >= ?1 "
            + "AND SUM(CASE WHEN a.solved = true THEN 1.0 ELSE 0.0 END) / COUNT(a) <= ?2 "
            + "ORDER BY p.rating DESC")
    List<Puzzle> findHardPuzzles(Long minAttempts, Double maxSuccessRate);
}
