package es.us.dp1.teachers.chess.broadcast;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.teachers.chess.exceptions.ResourceNotFoundException;
import es.us.dp1.teachers.chess.user.UserService;

@RestController
@RequestMapping("/api/v1/broadcasts")
public class ChatMessageController {

    private final BroadcastService broadcastService;
    private final UserService userService;

    @Autowired
    public ChatMessageController(BroadcastService broadcastService, UserService userService) {
        this.broadcastService = broadcastService;
        this.userService = userService;
    }

    @PostMapping("/{id}/messages")
    public ResponseEntity<ChatMessageDTO> sendMessage(@PathVariable Integer id, @RequestBody NewMessageDTO body) {
        Broadcast broadcast = broadcastService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Broadcast", "id", id));
        LocalDateTime now = LocalDateTime.now();
        if (broadcast.getScheduledAt().isAfter(now))
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        String text = body.text();
        if (text == null || text.isBlank() || text.length() > 200)
            return ResponseEntity.badRequest().build();

        ChatMessage message = new ChatMessage();
        message.setBroadcast(broadcast);
        message.setAuthor(userService.findCurrentUser());
        message.setText(text);
        message.setSentAt(now);
        return ResponseEntity.status(HttpStatus.CREATED).body(ChatMessageDTO.of(broadcastService.saveMessage(message)));
    }
}
