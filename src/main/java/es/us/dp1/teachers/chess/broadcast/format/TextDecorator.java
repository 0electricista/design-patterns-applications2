package es.us.dp1.teachers.chess.broadcast.format;

import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.Decorator
public abstract class TextDecorator implements ChatText {

    protected final ChatText wrapped;

    protected TextDecorator(ChatText wrapped) {
        this.wrapped = wrapped;
    }
}
