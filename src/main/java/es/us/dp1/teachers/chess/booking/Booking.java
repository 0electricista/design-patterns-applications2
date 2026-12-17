package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;

import es.us.dp1.teachers.chess.model.BaseEntity;
import es.us.dp1.teachers.chess.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Reserva de una mesa. Ocupa las franjas startHour, startHour+1, ..., startHour+hours-1
 * (cada franja h va de h:00 a h+1:00).
 */
@Entity
@Getter
@Setter
public class Booking extends BaseEntity {

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    private GameTable table;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "player_id")
    private User player;

    @NotNull
    private LocalDate bookingDate;

    @NotNull
    @Min(9)
    @Max(22)
    private Integer startHour;

    @NotNull
    @Min(1)
    private Integer hours;

    @NotNull
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
}
