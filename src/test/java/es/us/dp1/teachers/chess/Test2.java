package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.List;

import org.jpatterns.gof.BuilderPattern;
import org.jpatterns.gof.PrototypePattern;
import org.jpatterns.gof.StatePattern;
import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.league.lineup.Lineup;
import es.us.dp1.teachers.chess.league.lineup.LineupRegistry;
import es.us.dp1.teachers.chess.league.lineup.LineupTemplate;
import es.us.dp1.teachers.chess.league.report.MatchReport;
import es.us.dp1.teachers.chess.league.report.MatchReportBuilder;
import es.us.dp1.teachers.chess.league.state.FinishedState;
import es.us.dp1.teachers.chess.league.state.InProgressState;
import es.us.dp1.teachers.chess.league.state.MatchSheet;
import es.us.dp1.teachers.chess.league.state.PostponedState;
import es.us.dp1.teachers.chess.league.state.ScheduledState;
import es.us.dp1.teachers.chess.league.state.SheetState;

public class Test2 {

    private static final double DELTA = 0.001;

    private void assertAnnotated(Class<?> type, Class<? extends Annotation> annotation) {
        assertNotNull(type.getAnnotation(annotation), "La clase/interfaz " + type.getSimpleName()
                + " debería estar anotada con @" + annotation.getEnclosingClass().getSimpleName() + "."
                + annotation.getSimpleName());
    }

    // ---------------- Requisito A: acta del encuentro ----------------

    @Test
    void test2SheetAnnotations() {
        assertAnnotated(SheetState.class, StatePattern.State.class);
        assertAnnotated(ScheduledState.class, StatePattern.ConcreteState.class);
        assertAnnotated(InProgressState.class, StatePattern.ConcreteState.class);
        assertAnnotated(PostponedState.class, StatePattern.ConcreteState.class);
        assertAnnotated(FinishedState.class, StatePattern.ConcreteState.class);
        assertAnnotated(MatchSheet.class, StatePattern.Context.class);
    }

    @Test
    void test2NormalLifecycle() {
        MatchSheet sheet = new MatchSheet("Alfil Cordobes", "Caballo Gaditano");
        assertEquals("PROGRAMADO", sheet.getStateName());
        sheet.start();
        assertEquals("EN JUEGO", sheet.getStateName());
        sheet.recordResult(2.5, 1.5);
        assertEquals("FINALIZADO", sheet.getStateName());
        assertEquals(2.5, sheet.getHomePoints(), DELTA);
        assertEquals(1.5, sheet.getAwayPoints(), DELTA);
    }

    @Test
    void test2PostponeAndResume() {
        MatchSheet sheet = new MatchSheet("Torre de Malaga", "Dama Onubense");
        sheet.postpone();
        assertEquals("APLAZADO", sheet.getStateName());
        assertThrows(IllegalStateException.class, () -> sheet.recordResult(2, 2));
        assertThrows(IllegalStateException.class, sheet::postpone);
        sheet.start();
        assertEquals("EN JUEGO", sheet.getStateName());
    }

    @Test
    void test2InvalidTransitions() {
        MatchSheet scheduled = new MatchSheet("A", "B");
        assertThrows(IllegalStateException.class, () -> scheduled.recordResult(2, 2));
        assertNull(scheduled.getHomePoints());

        MatchSheet playing = new MatchSheet("A", "B");
        playing.start();
        assertThrows(IllegalStateException.class, playing::start);
        assertThrows(IllegalStateException.class, playing::postpone);

        MatchSheet finished = new MatchSheet("A", "B");
        finished.start();
        finished.recordResult(4, 0);
        assertThrows(IllegalStateException.class, finished::start);
        assertThrows(IllegalStateException.class, finished::postpone);
        assertThrows(IllegalStateException.class, () -> finished.recordResult(2, 2));
        assertEquals(4.0, finished.getHomePoints(), DELTA);
    }

    @Test
    void test2InvalidResultDoesNotChangeState() {
        MatchSheet sheet = new MatchSheet("A", "B");
        sheet.start();
        assertThrows(IllegalArgumentException.class, () -> sheet.recordResult(3, 2));
        assertThrows(IllegalArgumentException.class, () -> sheet.recordResult(-1, 5));
        assertEquals("EN JUEGO", sheet.getStateName());
        assertNull(sheet.getHomePoints());
    }

    @Test
    void test2StateCanBeSetExplicitly() {
        MatchSheet sheet = new MatchSheet("A", "B");
        sheet.setState(new FinishedState());
        assertEquals("FINALIZADO", sheet.getStateName());
        assertThrows(IllegalStateException.class, sheet::start);
    }

    // ---------------- Requisito B: alineaciones plantilla ----------------

    @Test
    void test2LineupAnnotations() {
        assertAnnotated(LineupTemplate.class, PrototypePattern.Prototype.class);
        assertAnnotated(Lineup.class, PrototypePattern.ConcretePrototype.class);
    }

    @Test
    void test2CopyIsADeepCopy() {
        Lineup original = new Lineup("Ajedrez Triana", "player2", List.of("player3", "player2", "player5", "player6"));
        Lineup copy = original.copy();
        assertNotSame(original, copy);
        assertEquals("Ajedrez Triana", copy.getClubName());
        assertEquals("player2", copy.getCaptain());
        assertEquals(original.getBoards(), copy.getBoards());

        copy.setBoard(4, "player10");
        copy.setCaptain("player3");
        assertEquals(List.of("player3", "player2", "player5", "player6"), original.getBoards(),
                "Modificar la copia no debe afectar al original (copia profunda de la lista)");
        assertEquals("player2", original.getCaptain());
        assertEquals("player10", copy.getBoards().get(3));
    }

    @Test
    void test2RegistryReturnsIndependentCopies() {
        LineupRegistry registry = new LineupRegistry();
        Lineup base = new Lineup("Club Ajedrez Sevilla", "player1", List.of("player1", "player4", "player7", "player8"));
        registry.register("titular", base);

        Lineup a = registry.create("titular");
        Lineup b = registry.create("titular");
        assertNotSame(base, a);
        assertNotSame(a, b);
        a.setBoard(1, "player9");
        assertEquals("player1", b.getBoards().get(0));
        assertEquals("player1", registry.create("titular").getBoards().get(0),
                "La plantilla registrada no debe cambiar al modificar las copias");
        assertThrows(IllegalArgumentException.class, () -> registry.create("suplentes"));
    }

    // ---------------- Requisito C: acta final ----------------

    @Test
    void test2ReportAnnotations() {
        assertAnnotated(MatchReport.class, BuilderPattern.Product.class);
        assertTrue(MatchReportBuilder.class.isAnnotationPresent(BuilderPattern.Builder.class)
                || MatchReportBuilder.class.isAnnotationPresent(BuilderPattern.ConcreteBuilder.class),
                "MatchReportBuilder debería estar anotada con @BuilderPattern.Builder o @BuilderPattern.ConcreteBuilder");
    }

    @Test
    void test2ReportHasNoPublicConstructor() {
        for (Constructor<?> c : MatchReport.class.getDeclaredConstructors())
            assertFalse(Modifier.isPublic(c.getModifiers()), "MatchReport no debe tener constructores públicos");
    }

    @Test
    void test2BuildReport() {
        MatchReportBuilder builder = new MatchReportBuilder("Club Ajedrez Sevilla", "Alfil Cordobes");
        assertEquals(builder, builder.round(3), "Los métodos del builder deben devolver el propio builder");
        MatchReport report = builder.arbiter("Arbitro Garcia")
                .board("1-0").board("1/2-1/2").board("0-1").board("1-0")
                .build();
        assertEquals("Club Ajedrez Sevilla", report.getHomeClub());
        assertEquals("Alfil Cordobes", report.getAwayClub());
        assertEquals(3, report.getRound());
        assertEquals("Arbitro Garcia", report.getArbiter());
        assertEquals(List.of("1-0", "1/2-1/2", "0-1", "1-0"), report.getBoardResults());
        assertEquals(2.5, report.getHomePoints(), DELTA);
        assertEquals(1.5, report.getAwayPoints(), DELTA);
    }

    @Test
    void test2InvalidReports() {
        assertThrows(IllegalArgumentException.class,
                () -> new MatchReportBuilder("A", "B").board("2-0"));
        assertThrows(IllegalStateException.class,
                () -> new MatchReportBuilder("A", "B").round(1).arbiter("X")
                        .board("1-0").board("1-0").board("1-0").build(), "Faltan tableros");
        assertThrows(IllegalStateException.class,
                () -> new MatchReportBuilder("A", "B").round(1)
                        .board("1-0").board("1-0").board("1-0").board("1-0").build(), "Falta el árbitro");
        assertThrows(IllegalStateException.class,
                () -> new MatchReportBuilder("A", "B").arbiter("X")
                        .board("1-0").board("1-0").board("1-0").board("1-0").build(), "Falta la jornada");
        assertThrows(IllegalStateException.class,
                () -> new MatchReportBuilder("A", "B").round(1).arbiter("X")
                        .board("1-0").board("1-0").board("1-0").board("1-0").board("0-1").build(),
                "Sobran tableros");
    }

    @Test
    void test2ReportResultsAreImmutable() {
        MatchReport report = new MatchReportBuilder("A", "B").round(1).arbiter("X")
                .board("0-1").board("0-1").board("1/2-1/2").board("0-1").build();
        assertEquals(0.5, report.getHomePoints(), DELTA);
        assertEquals(3.5, report.getAwayPoints(), DELTA);
        assertThrows(UnsupportedOperationException.class, () -> report.getBoardResults().add("1-0"));
        assertEquals(4, Arrays.asList(report.getBoardResults().toArray()).size());
    }
}
