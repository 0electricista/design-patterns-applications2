package es.us.dp1.teachers.chess;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import es.us.dp1.teachers.chess.league.LeagueMatch;
import es.us.dp1.teachers.chess.league.LeagueMatchRepository;
import es.us.dp1.teachers.chess.league.MatchStatus;

@SpringBootTest
@Transactional
public class Test4 {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private LeagueMatchRepository matchRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private String body(double home, double away) {
        return "{\"homeBoardPoints\": " + home + ", \"awayBoardPoints\": " + away + "}";
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4RecordResult() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/10/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(2.5, 1.5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(10)))
                .andExpect(jsonPath("$.homeClub", is("Alfil Cordobes")))
                .andExpect(jsonPath("$.awayClub", is("Caballo Gaditano")))
                .andExpect(jsonPath("$.round", is(4)))
                .andExpect(jsonPath("$.homeBoardPoints", is(2.5)))
                .andExpect(jsonPath("$.awayBoardPoints", is(1.5)))
                .andExpect(jsonPath("$.status", is("PLAYED")));
        LeagueMatch m = matchRepository.findById(10).orElseThrow();
        assertEquals(MatchStatus.PLAYED, m.getStatus(), "El resultado debe guardarse en la base de datos");
        assertEquals(2.5, m.getHomeBoardPoints());
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4PostponedMatchCanBeRecorded() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/9/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(0.0, 4.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PLAYED")));
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4AlreadyPlayedIsConflict() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/1/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(2.0, 2.0)))
                .andExpect(status().isConflict());
        assertEquals(3.0, matchRepository.findById(1).orElseThrow().getHomeBoardPoints());
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4InvalidPointsIsBadRequest() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/11/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(3.0, 2.0)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/v1/league/matches/11/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(-1.0, 5.0)))
                .andExpect(status().isBadRequest());
        LeagueMatch m = matchRepository.findById(11).orElseThrow();
        assertEquals(MatchStatus.SCHEDULED, m.getStatus());
        assertNull(m.getHomeBoardPoints());
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4NotFound() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/999/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(2.0, 2.0)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4PlayerIsForbidden() throws Exception {
        mockMvc.perform(put("/api/v1/league/matches/10/result")
                .contentType(MediaType.APPLICATION_JSON).content(body(2.0, 2.0)))
                .andExpect(status().isForbidden());
    }
}
