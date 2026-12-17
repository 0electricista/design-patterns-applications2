package es.us.dp1.teachers.chess.broadcast;

import java.time.LocalDateTime;

import es.us.dp1.teachers.chess.model.NamedEntity;
import es.us.dp1.teachers.chess.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

/** Retransmisión en directo de una partida o torneo. El atributo name es el título. */
@Entity
@Getter
@Setter
public class Broadcast extends NamedEntity {

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "commentator_id")
    private User commentator;

    @NotNull
    private LocalDateTime scheduledAt;

    @NotNull
    @Enumerated(EnumType.STRING)
    private Platform platform;

    @NotNull
    @PositiveOrZero
    private Integer peakViewers;
}
