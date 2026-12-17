package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Annotation;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.jpatterns.gof.DecoratorPattern;
import org.jpatterns.gof.FlyweightPattern;
import org.jpatterns.gof.StrategyPattern;
import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.broadcast.badges.Badge;
import es.us.dp1.teachers.chess.broadcast.badges.BadgeFactory;
import es.us.dp1.teachers.chess.broadcast.badges.ChatBadge;
import es.us.dp1.teachers.chess.broadcast.donations.CommissionPolicy;
import es.us.dp1.teachers.chess.broadcast.donations.DonationProcessor;
import es.us.dp1.teachers.chess.broadcast.donations.FlatCommission;
import es.us.dp1.teachers.chess.broadcast.donations.NoCommission;
import es.us.dp1.teachers.chess.broadcast.donations.PercentageCommission;
import es.us.dp1.teachers.chess.broadcast.format.BoldText;
import es.us.dp1.teachers.chess.broadcast.format.ChatText;
import es.us.dp1.teachers.chess.broadcast.format.PlainText;
import es.us.dp1.teachers.chess.broadcast.format.ShoutText;
import es.us.dp1.teachers.chess.broadcast.format.TextDecorator;
import es.us.dp1.teachers.chess.broadcast.format.TimestampText;

public class Test2 {

    private static final double DELTA = 0.001;

    private void assertAnnotated(Class<?> type, Class<? extends Annotation> annotation) {
        assertNotNull(type.getAnnotation(annotation), "La clase/interfaz " + type.getSimpleName()
                + " debería estar anotada con @" + annotation.getEnclosingClass().getSimpleName() + "."
                + annotation.getSimpleName());
    }

    // ---------------- Requisito A: insignias compartidas ----------------

    @Test
    void test2BadgeAnnotations() {
        assertAnnotated(Badge.class, FlyweightPattern.Flyweight.class);
        assertAnnotated(ChatBadge.class, FlyweightPattern.ConcreteFlyweight.class);
        assertAnnotated(BadgeFactory.class, FlyweightPattern.FlyweightFactory.class);
    }

    @Test
    void test2BadgesAreRendered() {
        BadgeFactory factory = new BadgeFactory();
        assertEquals("[★ Suscriptor] player3", factory.getBadge("SUBSCRIBER").render("player3"));
        assertEquals("[⚔ Moderador] player1", factory.getBadge("MODERATOR").render("player1"));
        assertEquals("[♦ VIP] player7", factory.getBadge("VIP").render("player7"));
        assertEquals("Suscriptor", factory.getBadge("SUBSCRIBER").getLabel());
    }

    @Test
    void test2BadgesAreShared() {
        BadgeFactory factory = new BadgeFactory();
        assertEquals(0, factory.getCreatedBadges(), "Las insignias se crean la primera vez que se piden");
        Badge first = factory.getBadge("SUBSCRIBER");
        assertSame(first, factory.getBadge("SUBSCRIBER"), "Debe devolverse SIEMPRE la misma instancia");
        assertEquals(1, factory.getCreatedBadges());

        List<String> rendered = new ArrayList<>();
        String[] types = { "SUBSCRIBER", "MODERATOR", "VIP" };
        for (int i = 0; i < 1000; i++)
            rendered.add(factory.getBadge(types[i % 3]).render("player" + i));
        assertEquals(1000, rendered.size());
        assertEquals(3, factory.getCreatedBadges(), "1000 mensajes, pero solo 3 objetos insignia");
        assertEquals("[♦ VIP] player998", rendered.get(998));
    }

    @Test
    void test2FactoriesDoNotShareState() {
        BadgeFactory a = new BadgeFactory();
        BadgeFactory b = new BadgeFactory();
        assertNotSame(a.getBadge("VIP"), b.getBadge("VIP"));
        assertEquals(1, a.getCreatedBadges());
    }

    @Test
    void test2UnknownBadge() {
        assertThrows(IllegalArgumentException.class, () -> new BadgeFactory().getBadge("ADMIN"));
    }

    // ---------------- Requisito B: formato de mensajes ----------------

    @Test
    void test2FormatAnnotations() {
        assertAnnotated(ChatText.class, DecoratorPattern.Component.class);
        assertAnnotated(PlainText.class, DecoratorPattern.ConcreteComponent.class);
        assertAnnotated(TextDecorator.class, DecoratorPattern.Decorator.class);
        assertAnnotated(BoldText.class, DecoratorPattern.ConcreteDecorator.class);
        assertAnnotated(ShoutText.class, DecoratorPattern.ConcreteDecorator.class);
        assertAnnotated(TimestampText.class, DecoratorPattern.ConcreteDecorator.class);
    }

    @Test
    void test2SingleFormats() {
        assertEquals("hola", new PlainText("hola").render());
        assertEquals("**hola**", new BoldText(new PlainText("hola")).render());
        assertEquals("HOLA!", new ShoutText(new PlainText("hola")).render());
        assertEquals("[09:05] hola", new TimestampText(new PlainText("hola"), LocalTime.of(9, 5)).render());
    }

    @Test
    void test2FormatsCanBeCombinedInAnyOrder() {
        LocalTime t = LocalTime.of(18, 30);
        assertEquals("[18:30] **jaque**",
                new TimestampText(new BoldText(new PlainText("jaque")), t).render());
        assertEquals("**[18:30] jaque**",
                new BoldText(new TimestampText(new PlainText("jaque"), t)).render());
        assertEquals("[18:30] **MATE!**",
                new TimestampText(new BoldText(new ShoutText(new PlainText("mate"))), t).render());
        assertEquals("**JAQUE!!**", new BoldText(new ShoutText(new ShoutText(new PlainText("jaque")))).render());
        assertTrue(new ShoutText(new PlainText("x")) instanceof TextDecorator);
    }

    // ---------------- Requisito C: comisiones de donaciones ----------------

    @Test
    void test2CommissionAnnotations() {
        assertAnnotated(CommissionPolicy.class, StrategyPattern.Strategy.class);
        assertAnnotated(NoCommission.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(FlatCommission.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(PercentageCommission.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(DonationProcessor.class, StrategyPattern.Context.class);
    }

    @Test
    void test2Commissions() {
        assertEquals(10.0, new NoCommission().netAmount(10), DELTA);
        assertEquals(9.5, new FlatCommission(0.5).netAmount(10), DELTA);
        assertEquals(0.0, new FlatCommission(0.5).netAmount(0.3), DELTA, "Nunca puede quedar negativo");
        assertEquals(8.5, new PercentageCommission(15).netAmount(10), DELTA);
    }

    @Test
    void test2ProcessorCanChangePolicy() {
        List<Double> donations = List.of(10.0, 2.0, 0.4);
        DonationProcessor processor = new DonationProcessor(new NoCommission());
        assertEquals(12.4, processor.process(donations), DELTA);
        processor.setPolicy(new FlatCommission(0.5));
        assertEquals(11.0, processor.process(donations), DELTA);
        processor.setPolicy(new PercentageCommission(50));
        assertEquals(6.2, processor.process(donations), DELTA);
        assertEquals(0.0, processor.process(List.of()), DELTA);
    }
}
