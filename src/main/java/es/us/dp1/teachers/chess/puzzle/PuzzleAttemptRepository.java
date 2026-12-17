package es.us.dp1.teachers.chess.puzzle;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface PuzzleAttemptRepository extends CrudRepository<PuzzleAttempt, Integer> {

    List<PuzzleAttempt> findByPuzzleId(Integer puzzleId);

    long countByPuzzleId(Integer puzzleId);
}
