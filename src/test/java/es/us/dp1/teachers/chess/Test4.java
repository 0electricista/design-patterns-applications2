package es.us.dp1.teachers.chess;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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

@SpringBootTest
@Transactional
public class Test4 {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4Availability() throws Exception {
        mockMvc.perform(get("/api/v1/tables/4/availability").param("date", "2026-12-20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.table", is("V1")))
                .andExpect(jsonPath("$.date", is("2026-12-20")))
                .andExpect(jsonPath("$.freeHours", contains(9, 13, 14, 15, 16, 17, 20, 21, 22)));
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4CancelledBookingsLeaveSlotsFree() throws Exception {
        mockMvc.perform(get("/api/v1/tables/1/availability").param("date", "2026-12-10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.freeHours", hasSize(14)))
                .andExpect(jsonPath("$.freeHours[0]", is(9)))
                .andExpect(jsonPath("$.freeHours[13]", is(22)));
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4SeveralBookingsSameDay() throws Exception {
        mockMvc.perform(get("/api/v1/tables/1/availability").param("date", "2026-12-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.freeHours", contains(9, 12, 13, 14, 15, 16, 20, 21, 22)));
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4NotFound() throws Exception {
        mockMvc.perform(get("/api/v1/tables/999/availability").param("date", "2026-12-20"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "player1", authorities = { "PLAYER" })
    void test4MissingDateIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/tables/4/availability"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void test4AnonymousIsRejected() throws Exception {
        mockMvc.perform(get("/api/v1/tables/4/availability").param("date", "2026-12-20"))
                .andExpect(status().isUnauthorized());
    }
}
