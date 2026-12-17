package es.us.dp1.teachers.chess.puzzle;

import es.us.dp1.teachers.chess.model.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Puzzle extends BaseEntity {

    @NotBlank
    private String title;

    @NotNull
    @Enumerated(EnumType.STRING)
    private PuzzleTheme theme;

    @NotNull
    @Min(400)
    private Integer rating;

    @NotBlank
    private String fen;
}
