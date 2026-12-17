package es.us.dp1.teachers.chess.broadcast.format;

import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.ConcreteComponent
public class PlainText implements ChatText {

    private final String text;

    public PlainText(String text) {
        this.text = text;
    }

    @Override
    public String render() {
        return text;
    }
}
