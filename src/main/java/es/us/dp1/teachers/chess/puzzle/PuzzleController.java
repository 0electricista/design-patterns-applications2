package es.us.dp1.teachers.chess.puzzle;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.teachers.chess.exceptions.ResourceNotFoundException;

@RestController
@RequestMapping("/api/v1/puzzles")
public class PuzzleController {

    private final PuzzleService puzzleService;

    @Autowired
    public PuzzleController(PuzzleService puzzleService) {
        this.puzzleService = puzzleService;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        Puzzle puzzle = puzzleService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Puzzle", "id", id));
        if (puzzleService.countAttempts(id) > 0)
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        puzzleService.delete(puzzle);
        return ResponseEntity.noContent().build();
    }
}
