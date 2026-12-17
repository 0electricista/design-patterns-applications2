package es.us.dp1.teachers.chess.league.lineup;

import org.jpatterns.gof.PrototypePattern;

@PrototypePattern.Prototype
public interface LineupTemplate {

    LineupTemplate copy();
}
