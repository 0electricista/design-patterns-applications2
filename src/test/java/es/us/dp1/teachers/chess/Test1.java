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

import es.us.dp1.teachers.chess.broadcast.Broadcast;
import es.us.dp1.teachers.chess.broadcast.BroadcastRepository;
import es.us.dp1.teachers.chess.broadcast.BroadcastService;
import es.us.dp1.teachers.chess.broadcast.ChatMessageRepository;
import es.us.dp1.teachers.chess.broadcast.Platform;

@DataJpaTest
public class Test1 {

    @Autowired
    BroadcastRepository broadcastRepository;

    @Autowired
    ChatMessageRepository messageRepository;

    private static final List<Platform> ALL = List.of(Platform.TWITCH, Platform.YOUTUBE, Platform.KICK);

    private List<String> titles(List<Broadcast> broadcasts) {
        return broadcasts.stream().map(Broadcast::getName).toList();
    }

    @Test
    void test1NoDuplicates() {
        List<Broadcast> result = broadcastRepository.findBroadcastsWhereUserWrote("player3", ALL);
        assertEquals(3, result.size(),
                "player3 escribió 2 mensajes en la retransmisión 1, pero debe aparecer una sola vez");
    }

    @Test
    void test1OrderedByDateDescending() {
        assertEquals(List.of("Blitz nocturno", "Analisis Memorial Capablanca", "Final Sevilla Open en directo"),
                titles(broadcastRepository.findBroadcastsWhereUserWrote("player3", ALL)));
        assertEquals(List.of("Clase abierta de finales", "Blitz nocturno", "Final Sevilla Open en directo"),
                titles(broadcastRepository.findBroadcastsWhereUserWrote("player4", ALL)));
    }

    @Test
    void test1FiltersByPlatform() {
        assertEquals(List.of("Blitz nocturno", "Final Sevilla Open en directo"),
                titles(broadcastRepository.findBroadcastsWhereUserWrote("player3", List.of(Platform.TWITCH))));
        assertEquals(List.of("Clase abierta de finales"),
                titles(broadcastRepository.findBroadcastsWhereUserWrote("player4", List.of(Platform.KICK))));
        assertTrue(broadcastRepository.findBroadcastsWhereUserWrote("player4", List.of(Platform.YOUTUBE)).isEmpty());
    }

    @Test
    void test1CommentatorIsNotAuthor() {
        // player1 comenta las retransmisiones 1 y 3, pero no ha escrito en ningún chat
        assertTrue(broadcastRepository.findBroadcastsWhereUserWrote("player1", ALL).isEmpty());
    }

    @Test
    void test1UnknownUser() {
        assertTrue(broadcastRepository.findBroadcastsWhereUserWrote("nobody", ALL).isEmpty());
    }

    @Test
    void test1ServiceDelegatesToRepository() throws Exception {
        BroadcastService service = new BroadcastService(broadcastRepository, messageRepository);
        Method m = Arrays.stream(service.getClass().getMethods())
                .filter(x -> x.getName().equals("getBroadcastsWhereUserWrote"))
                .findFirst().orElse(null);
        assertNotNull(m, "Debe existir el método getBroadcastsWhereUserWrote en BroadcastService");
        Object result = m.invoke(service, "player4", ALL);
        assertEquals(broadcastRepository.findBroadcastsWhereUserWrote("player4", ALL), result);
    }
}
