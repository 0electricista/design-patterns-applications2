package es.us.dp1.teachers.chess.broadcast.format;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.ConcreteDecorator
public class TimestampText extends TextDecorator {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final LocalTime time;

    public TimestampText(ChatText text, LocalTime time) {
        super(text);
        this.time = time;
    }

    @Override
    public String render() {
        return "[" + time.format(FORMAT) + "] " + wrapped.render();
    }
}
