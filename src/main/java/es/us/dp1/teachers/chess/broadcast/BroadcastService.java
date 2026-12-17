package es.us.dp1.teachers.chess.broadcast;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BroadcastService {

    private final BroadcastRepository broadcastRepository;
    private final ChatMessageRepository messageRepository;

    @Autowired
    public BroadcastService(BroadcastRepository broadcastRepository, ChatMessageRepository messageRepository) {
        this.broadcastRepository = broadcastRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional(readOnly = true)
    public List<Broadcast> findAll() {
        return broadcastRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Broadcast> findById(Integer id) {
        return broadcastRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> findMessages(Integer broadcastId) {
        return messageRepository.findByBroadcastIdOrderBySentAtAsc(broadcastId);
    }

    @Transactional
    public ChatMessage saveMessage(ChatMessage message) {
        return messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public List<Broadcast> getBroadcastsWhereUserWrote(String username, List<Platform> platforms) {
        return broadcastRepository.findBroadcastsWhereUserWrote(username, platforms);
    }
}
