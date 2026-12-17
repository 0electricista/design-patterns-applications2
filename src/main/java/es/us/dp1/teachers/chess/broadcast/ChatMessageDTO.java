package es.us.dp1.teachers.chess.broadcast;

public record ChatMessageDTO(Integer id, Integer broadcastId, String author, String text) {

    public static ChatMessageDTO of(ChatMessage m) {
        return new ChatMessageDTO(m.getId(), m.getBroadcast().getId(), m.getAuthor().getUsername(), m.getText());
    }
}
