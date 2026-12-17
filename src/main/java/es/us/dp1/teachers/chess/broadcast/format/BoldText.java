package es.us.dp1.teachers.chess.broadcast.format;

import org.jpatterns.gof.DecoratorPattern;

@DecoratorPattern.ConcreteDecorator
public class BoldText extends TextDecorator {

    public BoldText(ChatText text) {
        super(text);
    }

    @Override
    public String render() {
        return "**" + wrapped.render() + "**";
    }
}
