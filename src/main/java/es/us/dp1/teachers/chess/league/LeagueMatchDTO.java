package es.us.dp1.teachers.chess.league;

/** Respuesta del endpoint. */
public record LeagueMatchDTO(Integer id, String homeClub, String awayClub, Integer round,
        Double homeBoardPoints, Double awayBoardPoints, MatchStatus status) {

    public static LeagueMatchDTO of(LeagueMatch m) {
        return new LeagueMatchDTO(m.getId(), m.getHomeClub().getName(), m.getAwayClub().getName(),
                m.getRound(), m.getHomeBoardPoints(), m.getAwayBoardPoints(), m.getStatus());
    }
}
