package es.us.dp1.teachers.chess.league;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.teachers.chess.exceptions.ResourceNotFoundException;

@RestController
@RequestMapping("/api/v1/league/matches")
public class LeagueMatchController {

    private final LeagueService leagueService;

    @Autowired
    public LeagueMatchController(LeagueService leagueService) {
        this.leagueService = leagueService;
    }

    @PutMapping("/{id}/result")
    public ResponseEntity<LeagueMatchDTO> recordResult(@PathVariable Integer id, @RequestBody MatchResultDTO body) {
        LeagueMatch match = leagueService.findMatchById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeagueMatch", "id", id));
        if (match.getStatus() == MatchStatus.PLAYED)
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        Double home = body.homeBoardPoints();
        Double away = body.awayBoardPoints();
        if (home == null || away == null || home < 0 || away < 0 || Math.abs(home + away - 4.0) > 1e-9)
            return ResponseEntity.badRequest().build();
        match.setHomeBoardPoints(home);
        match.setAwayBoardPoints(away);
        match.setStatus(MatchStatus.PLAYED);
        return ResponseEntity.ok(LeagueMatchDTO.of(leagueService.saveMatch(match)));
    }
}
