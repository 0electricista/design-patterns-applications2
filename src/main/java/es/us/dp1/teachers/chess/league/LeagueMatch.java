package es.us.dp1.teachers.chess.league;

import java.time.LocalDate;

import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * Encuentro de liga entre dos clubes, jugado a 4 tableros. Cada tablero reparte 1 punto
 * (1-0, 0-1 o ½-½), así que en un encuentro jugado homeBoardPoints + awayBoardPoints = 4.
 */
@Entity
@Getter
@Setter
public class LeagueMatch extends BaseEntity {

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "home_club_id")
    private Club homeClub;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "away_club_id")
    private Club awayClub;

    @NotNull
    @Min(1)
    private Integer round;

    @NotNull
    private LocalDate matchDate;

    private Double homeBoardPoints;

    private Double awayBoardPoints;

    @NotNull
    @Enumerated(EnumType.STRING)
    private MatchStatus status;
}
