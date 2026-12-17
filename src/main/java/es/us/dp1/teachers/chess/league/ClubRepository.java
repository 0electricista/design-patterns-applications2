package es.us.dp1.teachers.chess.league;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface ClubRepository extends CrudRepository<Club, Integer> {

    List<Club> findAll();

    // Ejercicio 1: modifique esta consulta
    @Query("SELECT c FROM Club c")
    List<Club> findClubsWithHomeWins(Long minWins);
}
