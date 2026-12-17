package es.us.dp1.teachers.chess.broadcast;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface ChatMessageRepository extends CrudRepository<ChatMessage, Integer> {

    List<ChatMessage> findByBroadcastIdOrderBySentAtAsc(Integer broadcastId);
}
