package es.us.dp1.teachers.chess.broadcast.badges;

public interface Badge {

    /** Devuelve la insignia junto al nombre del usuario, p. ej. "[★ Suscriptor] player3". */
    String render(String username);

    String getLabel();
}
