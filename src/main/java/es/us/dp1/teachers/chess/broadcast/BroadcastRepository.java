package es.us.dp1.teachers.chess.broadcast;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface BroadcastRepository extends CrudRepository<Broadcast, Integer> {

    List<Broadcast> findAll();

    // Ejercicio 1: modifique esta consulta
    @Query("SELECT b FROM Broadcast b")
    List<Broadcast> findBroadcastsWhereUserWrote(String username, List<Platform> platforms);
}
