package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import es.us.dp1.teachers.chess.puzzle.PuzzleRepository;

@SpringBootTest
@Transactional
public class Test4 {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PuzzleRepository puzzleRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4DeletePuzzleWithoutAttempts() throws Exception {
        mockMvc.perform(delete("/api/v1/puzzles/6")).andExpect(status().isNoContent());
        assertFalse(puzzleRepository.findById(6).isPresent(), "El puzzle debe borrarse de la base de datos");
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4PuzzleWithAttemptsIsConflict() throws Exception {
        mockMvc.perform(delete("/api/v1/puzzles/5")).andExpect(status().isConflict());
        assertTrue(puzzleRepository.findById(5).isPresent(), "No debe borrarse un puzzle con intentos");
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4NotFound() throws Exception {
        mockMvc.perform(delete("/api/v1/puzzles/999")).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4PlayerIsForbidden() throws Exception {
        mockMvc.perform(delete("/api/v1/puzzles/6")).andExpect(status().isForbidden());
        assertTrue(puzzleRepository.findById(6).isPresent());
    }

    @Test
    void test4AnonymousIsRejected() throws Exception {
        mockMvc.perform(delete("/api/v1/puzzles/6")).andExpect(status().isUnauthorized());
    }
}
