package es.us.dp1.teachers.chess.league;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface LeagueMatchRepository extends CrudRepository<LeagueMatch, Integer> {

    List<LeagueMatch> findAll();

    List<LeagueMatch> findByRound(Integer round);
}
