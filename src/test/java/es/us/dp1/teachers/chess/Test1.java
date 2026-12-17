package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import es.us.dp1.teachers.chess.league.Club;
import es.us.dp1.teachers.chess.league.ClubRepository;
import es.us.dp1.teachers.chess.league.LeagueMatchRepository;
import es.us.dp1.teachers.chess.league.LeagueService;

@DataJpaTest
public class Test1 {

    @Autowired
    ClubRepository clubRepository;

    @Autowired
    LeagueMatchRepository matchRepository;

    private List<String> names(List<Club> clubs) {
        return clubs.stream().map(Club::getName).toList();
    }

    @Test
    void test1AtLeastOneHomeWin() {
        assertEquals(List.of("Ajedrez Triana", "Club Ajedrez Sevilla", "Caballo Gaditano"),
                names(clubRepository.findClubsWithHomeWins(1L)),
                "Ordenados por victorias como local (desc) y, a igualdad, por nombre (asc)");
    }

    @Test
    void test1AtLeastTwoHomeWins() {
        assertEquals(List.of("Ajedrez Triana", "Club Ajedrez Sevilla"),
                names(clubRepository.findClubsWithHomeWins(2L)));
    }

    @Test
    void test1DrawsAndAwayWinsDoNotCount() {
        List<String> result = names(clubRepository.findClubsWithHomeWins(1L));
        assertTrue(!result.contains("Alfil Cordobes"), "Un empate como local no es una victoria");
        assertTrue(!result.contains("Dama Onubense"), "Perder como local no es una victoria");
        assertTrue(!result.contains("Torre de Malaga"), "Perder como local no es una victoria");
    }

    @Test
    void test1NoResults() {
        assertTrue(clubRepository.findClubsWithHomeWins(3L).isEmpty());
    }

    @Test
    void test1UnplayedMatchesAreIgnored() {
        // Un encuentro aplazado con un resultado "a medias" no debe contar como victoria
        var postponed = matchRepository.findById(9).orElseThrow();
        postponed.setHomeBoardPoints(4.0);
        postponed.setAwayBoardPoints(0.0);
        matchRepository.save(postponed);
        assertEquals(List.of("Ajedrez Triana", "Club Ajedrez Sevilla", "Caballo Gaditano"),
                names(clubRepository.findClubsWithHomeWins(1L)),
                "Solo cuentan los encuentros en estado PLAYED");
    }

    @Test
    void test1ServiceDelegatesToRepository() throws Exception {
        LeagueService service = new LeagueService(clubRepository, matchRepository);
        Method m = Arrays.stream(service.getClass().getMethods())
                .filter(x -> x.getName().equals("getClubsWithHomeWins"))
                .findFirst().orElse(null);
        assertNotNull(m, "Debe existir el método getClubsWithHomeWins en LeagueService");
        Object result = m.invoke(service, 2L);
        assertEquals(clubRepository.findClubsWithHomeWins(2L), result);
    }
}
