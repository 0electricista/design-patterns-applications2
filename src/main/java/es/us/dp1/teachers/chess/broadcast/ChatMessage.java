package es.us.dp1.teachers.chess.broadcast;

import java.time.LocalDateTime;

import es.us.dp1.teachers.chess.model.BaseEntity;
import es.us.dp1.teachers.chess.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class ChatMessage extends BaseEntity {

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "broadcast_id")
    private Broadcast broadcast;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @NotBlank
    @Size(max = 200)
    private String text;

    @NotNull
    private LocalDateTime sentAt;
}
