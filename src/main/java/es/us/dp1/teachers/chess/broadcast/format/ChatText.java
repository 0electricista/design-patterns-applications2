package es.us.dp1.teachers.chess.broadcast.format;

import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.Component
public interface ChatText {

    String render();
}
