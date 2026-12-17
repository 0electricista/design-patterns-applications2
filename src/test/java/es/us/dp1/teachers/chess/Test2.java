package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.annotation.Annotation;

import org.jpatterns.gof.CommandPattern;
import org.jpatterns.gof.StrategyPattern;
import org.junit.jupiter.api.Test;

import es.us.dp1.teachers.chess.booking.agenda.AgendaCommand;
import es.us.dp1.teachers.chess.booking.agenda.BookSlotCommand;
import es.us.dp1.teachers.chess.booking.agenda.ClubAgenda;
import es.us.dp1.teachers.chess.booking.agenda.FreeSlotCommand;
import es.us.dp1.teachers.chess.booking.agenda.ReceptionDesk;
import es.us.dp1.teachers.chess.booking.pricing.BookingPriceCalculator;
import es.us.dp1.teachers.chess.booking.pricing.HappyHourPricing;
import es.us.dp1.teachers.chess.booking.pricing.MemberPricing;
import es.us.dp1.teachers.chess.booking.pricing.PricingPolicy;
import es.us.dp1.teachers.chess.booking.pricing.RegularPricing;

public class Test2 {

    private static final double DELTA = 0.001;

    private void assertAnnotated(Class<?> type, Class<? extends Annotation> annotation) {
        assertNotNull(type.getAnnotation(annotation), "La clase/interfaz " + type.getSimpleName()
                + " debería estar anotada con @" + annotation.getEnclosingClass().getSimpleName() + "."
                + annotation.getSimpleName());
    }

    // ---------------- Requisito A: agenda con deshacer ----------------

    @Test
    void test2AgendaAnnotations() {
        assertAnnotated(AgendaCommand.class, CommandPattern.Command.class);
        assertAnnotated(BookSlotCommand.class, CommandPattern.ConcreteCommand.class);
        assertAnnotated(FreeSlotCommand.class, CommandPattern.ConcreteCommand.class);
        assertAnnotated(ReceptionDesk.class, CommandPattern.Invoker.class);
        assertAnnotated(ClubAgenda.class, CommandPattern.Receiver.class);
    }

    @Test
    void test2RunAndUndo() {
        ClubAgenda agenda = new ClubAgenda();
        ReceptionDesk desk = new ReceptionDesk();
        desk.run(new BookSlotCommand(agenda, "M1", 18));
        desk.run(new BookSlotCommand(agenda, "M1", 19));
        desk.run(new FreeSlotCommand(agenda, "M1", 18));
        assertFalse(agenda.isBooked("M1", 18));
        assertTrue(agenda.isBooked("M1", 19));
        assertEquals(3, desk.getHistorySize());

        desk.undoLast(); // vuelve a ocupar M1@18
        assertTrue(agenda.isBooked("M1", 18));
        desk.undoLast(); // libera M1@19
        assertFalse(agenda.isBooked("M1", 19));
        desk.undoLast(); // libera M1@18
        assertEquals(0, agenda.getBookedCount());
        assertEquals(0, desk.getHistorySize());
        assertDoesNotThrow(desk::undoLast, "Deshacer sin historial no debe lanzar errores");
    }

    @Test
    void test2UndoBookingOfAlreadyBookedSlot() {
        ClubAgenda agenda = new ClubAgenda();
        agenda.book("V1", 20); // reservada por otra vía
        ReceptionDesk desk = new ReceptionDesk();
        desk.run(new BookSlotCommand(agenda, "V1", 20)); // no cambia nada
        desk.undoLast();
        assertTrue(agenda.isBooked("V1", 20),
                "Deshacer una reserva que no ocupó nada no debe liberar la franja de otro");
    }

    @Test
    void test2UndoFreeOfAlreadyFreeSlot() {
        ClubAgenda agenda = new ClubAgenda();
        ReceptionDesk desk = new ReceptionDesk();
        desk.run(new FreeSlotCommand(agenda, "T1", 16)); // ya estaba libre
        desk.undoLast();
        assertFalse(agenda.isBooked("T1", 16),
                "Deshacer una liberación que no liberó nada no debe ocupar la franja");
    }

    // ---------------- Requisito B: tarifas ----------------

    @Test
    void test2PricingAnnotations() {
        assertAnnotated(PricingPolicy.class, StrategyPattern.Strategy.class);
        assertAnnotated(RegularPricing.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(HappyHourPricing.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(MemberPricing.class, StrategyPattern.ConcreteStrategy.class);
        assertAnnotated(BookingPriceCalculator.class, StrategyPattern.Context.class);
    }

    @Test
    void test2Policies() {
        assertEquals(30.0, new RegularPricing().price(10, 3), DELTA);
        assertEquals(21.0, new HappyHourPricing().price(10, 3), DELTA);
        assertEquals(20.0, new MemberPricing().price(10, 3), DELTA);
        assertEquals(0.0, new MemberPricing().price(10, 1), DELTA);
    }

    @Test
    void test2CalculatorCanChangePolicy() {
        BookingPriceCalculator calculator = new BookingPriceCalculator(new RegularPricing());
        assertEquals(13.0, calculator.total(4, 3), DELTA, "12 € + 1 € de gestión");
        calculator.setPolicy(new HappyHourPricing());
        assertEquals(9.4, calculator.total(4, 3), DELTA);
        calculator.setPolicy(new MemberPricing());
        assertEquals(9.0, calculator.total(4, 3), DELTA);
        assertEquals(1.0, calculator.total(4, 1), DELTA);
    }
}
