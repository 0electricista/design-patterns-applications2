package es.us.dp1.teachers.chess.puzzle;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface PuzzleRepository extends CrudRepository<Puzzle, Integer> {

    List<Puzzle> findAll();

    // Ejercicio 1: modifique esta consulta
    @Query("SELECT p FROM Puzzle p")
    List<Puzzle> findHardPuzzles(Long minAttempts, Double maxSuccessRate);
}
