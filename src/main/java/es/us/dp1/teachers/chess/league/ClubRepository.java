package es.us.dp1.teachers.chess.league;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface ClubRepository extends CrudRepository<Club, Integer> {

    List<Club> findAll();

    @Query("SELECT c FROM LeagueMatch m JOIN m.homeClub c "
            + "WHERE m.status = es.us.dp1.teachers.chess.league.MatchStatus.PLAYED "
            + "AND m.homeBoardPoints > m.awayBoardPoints "
            + "GROUP BY c "
            + "HAVING COUNT(m) >= ?1 "
            + "ORDER BY COUNT(m) DESC, c.name ASC")
    List<Club> findClubsWithHomeWins(Long minWins);
}
