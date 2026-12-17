package es.us.dp1.teachers.chess.broadcast;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface BroadcastRepository extends CrudRepository<Broadcast, Integer> {

    List<Broadcast> findAll();

    @Query("SELECT DISTINCT m.broadcast FROM ChatMessage m "
            + "WHERE m.author.username = ?1 AND m.broadcast.platform IN ?2 "
            + "ORDER BY m.broadcast.scheduledAt DESC")
    List<Broadcast> findBroadcastsWhereUserWrote(String username, List<Platform> platforms);
}
