package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface GameTableRepository extends CrudRepository<GameTable, Integer> {

    List<GameTable> findAll();

    @Query("SELECT t FROM Booking b JOIN b.table t "
            + "WHERE b.status = es.us.dp1.teachers.chess.booking.BookingStatus.CONFIRMED "
            + "AND b.bookingDate BETWEEN ?1 AND ?2 "
            + "GROUP BY t "
            + "HAVING SUM(b.hours) >= ?3 "
            + "ORDER BY SUM(b.hours) DESC")
    List<GameTable> findBusyTables(LocalDate from, LocalDate to, Long minHours);
}
