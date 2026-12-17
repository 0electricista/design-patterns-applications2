package es.us.dp1.teachers.chess.league;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeagueService {

    private final ClubRepository clubRepository;
    private final LeagueMatchRepository matchRepository;

    @Autowired
    public LeagueService(ClubRepository clubRepository, LeagueMatchRepository matchRepository) {
        this.clubRepository = clubRepository;
        this.matchRepository = matchRepository;
    }

    @Transactional(readOnly = true)
    public List<Club> findAllClubs() {
        return clubRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<LeagueMatch> findMatchById(Integer id) {
        return matchRepository.findById(id);
    }

    @Transactional
    public LeagueMatch saveMatch(LeagueMatch match) {
        return matchRepository.save(match);
    }

    @Transactional(readOnly = true)
    public List<Club> getClubsWithHomeWins(Long minWins) {
        return clubRepository.findClubsWithHomeWins(minWins);
    }
}
