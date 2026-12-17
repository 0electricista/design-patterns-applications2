package es.us.dp1.teachers.chess.broadcast.badges;

import org.jpatterns.gof.FlyweightPattern;

@FlyweightPattern.ConcreteFlyweight
public class ChatBadge implements Badge {

    // Estado intrínseco: compartido e inmutable
    private final String icon;
    private final String label;
    private final String color;

    public ChatBadge(String icon, String label, String color) {
        this.icon = icon;
        this.label = label;
        this.color = color;
    }

    // Estado extrínseco (username): llega como parámetro, no se guarda
    @Override
    public String render(String username) {
        return "[" + icon + " " + label + "] " + username;
    }

    @Override
    public String getLabel() {
        return label;
    }

    public String getIcon() {
        return icon;
    }

    public String getColor() {
        return color;
    }
}
