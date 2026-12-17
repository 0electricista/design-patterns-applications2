package es.us.dp1.teachers.chess.booking;

import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/** Mesa de juego del club que se puede reservar por horas. */
@Entity
@Getter
@Setter
public class GameTable extends BaseEntity {

    @NotBlank
    private String code;

    @NotNull
    @Enumerated(EnumType.STRING)
    private TableType tableType;

    @NotNull
    @Positive
    private Double hourlyRate;
}
