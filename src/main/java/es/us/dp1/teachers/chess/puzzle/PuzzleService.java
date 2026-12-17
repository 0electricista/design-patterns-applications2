package es.us.dp1.teachers.chess.puzzle;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PuzzleService {

    private final PuzzleRepository puzzleRepository;
    private final PuzzleAttemptRepository attemptRepository;

    @Autowired
    public PuzzleService(PuzzleRepository puzzleRepository, PuzzleAttemptRepository attemptRepository) {
        this.puzzleRepository = puzzleRepository;
        this.attemptRepository = attemptRepository;
    }

    @Transactional(readOnly = true)
    public List<Puzzle> findAll() {
        return puzzleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Puzzle> findById(Integer id) {
        return puzzleRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public long countAttempts(Integer puzzleId) {
        return attemptRepository.countByPuzzleId(puzzleId);
    }

    @Transactional
    public void delete(Puzzle puzzle) {
        puzzleRepository.delete(puzzle);
    }

    @Transactional(readOnly = true)
    public List<Puzzle> getHardPuzzles(Long minAttempts, Double maxSuccessRate) {
        return puzzleRepository.findHardPuzzles(minAttempts, maxSuccessRate);
    }
}
