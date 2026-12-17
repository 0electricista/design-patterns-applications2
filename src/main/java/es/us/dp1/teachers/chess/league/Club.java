package es.us.dp1.teachers.chess.league;

import es.us.dp1.teachers.chess.model.NamedEntity;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Club extends NamedEntity {

    @NotBlank
    private String city;

    @NotNull
    @Min(1800)
    private Integer foundedYear;
}
