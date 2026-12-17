package es.us.dp1.teachers.chess;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import es.us.dp1.teachers.chess.booking.BookingRepository;
import es.us.dp1.teachers.chess.booking.BookingService;
import es.us.dp1.teachers.chess.booking.GameTable;
import es.us.dp1.teachers.chess.booking.GameTableRepository;

@DataJpaTest
public class Test1 {

    @Autowired
    GameTableRepository tableRepository;

    @Autowired
    BookingRepository bookingRepository;

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

    private List<String> codes(List<GameTable> tables) {
        return tables.stream().map(GameTable::getCode).toList();
    }

    @Test
    void test1BusyTablesOrderedByHours() {
        assertEquals(List.of("V1", "T1", "M1"), codes(tableRepository.findBusyTables(DEC_1, DEC_31, 3L)),
                "Mesas con al menos 3 horas confirmadas en diciembre, ordenadas por horas descendente");
    }

    @Test
    void test1CancelledBookingsDoNotCount() {
        assertEquals(List.of("V1", "T1"), codes(tableRepository.findBusyTables(DEC_1, DEC_31, 6L)),
                "M1 tiene 5 horas confirmadas (la reserva cancelada no cuenta)");
    }

    @Test
    void test1DateRangeIsInclusive() {
        assertEquals(List.of("M1", "T1", "M2"),
                codes(tableRepository.findBusyTables(DEC_1, LocalDate.of(2026, 12, 5), 1L)),
                "Las reservas del 1 y del 5 de diciembre están dentro del rango");
    }

    @Test
    void test1BookingsOutsideRangeDoNotCount() {
        List<String> result = codes(tableRepository.findBusyTables(DEC_1, DEC_31, 2L));
        assertTrue(!result.contains("M2"), "La reserva de noviembre de M2 no cuenta");
        assertTrue(!result.contains("M3"), "M3 no tiene reservas");
    }

    @Test
    void test1NoResults() {
        assertTrue(tableRepository.findBusyTables(DEC_1, DEC_31, 8L).isEmpty());
        assertTrue(tableRepository.findBusyTables(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 1, 31), 0L).isEmpty());
    }

    @Test
    void test1ServiceDelegatesToRepository() throws Exception {
        BookingService service = new BookingService(tableRepository, bookingRepository);
        Method m = Arrays.stream(service.getClass().getMethods())
                .filter(x -> x.getName().equals("getBusyTables"))
                .findFirst().orElse(null);
        assertNotNull(m, "Debe existir el método getBusyTables en BookingService");
        Object result = m.invoke(service, DEC_1, DEC_31, 3L);
        assertEquals(tableRepository.findBusyTables(DEC_1, DEC_31, 3L), result);
    }
}
