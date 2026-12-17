package es.us.dp1.teachers.chess.broadcast.badges;

import java.util.HashMap;
import java.util.Map;

import org.jpatterns.gof.FlyweightPattern;

@FlyweightPattern.FlyweightFactory
public class BadgeFactory {

    private final Map<String, Badge> pool = new HashMap<>();

    public Badge getBadge(String type) {
        Badge badge = pool.get(type);
        if (badge == null) {
            badge = switch (type) {
                case "SUBSCRIBER" -> new ChatBadge("★", "Suscriptor", "gold");
                case "MODERATOR" -> new ChatBadge("⚔", "Moderador", "green");
                case "VIP" -> new ChatBadge("♦", "VIP", "purple");
                default -> throw new IllegalArgumentException("Tipo de insignia desconocido: " + type);
            };
            pool.put(type, badge);
        }
        return badge;
    }

    /** Número de objetos insignia creados hasta ahora por esta factoría. */
    public int getCreatedBadges() {
        return pool.size();
    }
}
