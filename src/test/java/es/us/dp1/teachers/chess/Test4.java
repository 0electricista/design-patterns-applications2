package es.us.dp1.teachers.chess;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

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

import es.us.dp1.teachers.chess.broadcast.ChatMessage;
import es.us.dp1.teachers.chess.broadcast.ChatMessageRepository;

@SpringBootTest
@Transactional
public class Test4 {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ChatMessageRepository messageRepository;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    private String body(String text) {
        return text == null ? "{}" : "{\"text\": \"" + text + "\"}";
    }

    @Test
    @WithMockUser(username = "player5", authorities = { "PLAYER" })
    void test4PlayerSendsMessage() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("Buen final")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.broadcastId", is(3)))
                .andExpect(jsonPath("$.author", is("player5")))
                .andExpect(jsonPath("$.text", is("Buen final")));
        List<ChatMessage> messages = messageRepository.findByBroadcastIdOrderBySentAtAsc(3);
        assertEquals(3, messages.size(), "El mensaje debe guardarse en la base de datos");
        assertEquals("player5", messages.get(2).getAuthor().getUsername(),
                "El autor es el usuario autenticado y sentAt el momento actual (va el último)");
    }

    @Test
    @WithMockUser(username = "admin1", authorities = { "ADMIN" })
    void test4AdminSendsMessage() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/1/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("Recordad las normas del chat")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author", is("admin1")));
    }

    @Test
    @WithMockUser(username = "player5", authorities = { "PLAYER" })
    void test4InvalidTextIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("   ")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body(null)))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("a".repeat(201))))
                .andExpect(status().isBadRequest());
        assertEquals(2, messageRepository.findByBroadcastIdOrderBySentAtAsc(3).size());
    }

    @Test
    @WithMockUser(username = "player5", authorities = { "PLAYER" })
    void test4MaxLengthIsAccepted() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("a".repeat(200))))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "player5", authorities = { "PLAYER" })
    void test4FutureBroadcastIsConflict() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/5/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("Hola")))
                .andExpect(status().isConflict());
        assertEquals(0, messageRepository.findByBroadcastIdOrderBySentAtAsc(5).size());
    }

    @Test
    @WithMockUser(username = "player5", authorities = { "PLAYER" })
    void test4NotFound() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/999/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("Hola")))
                .andExpect(status().isNotFound());
    }

    @Test
    void test4AnonymousIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/broadcasts/3/messages")
                .contentType(MediaType.APPLICATION_JSON).content(body("Hola")))
                .andExpect(status().isUnauthorized());
    }
}
