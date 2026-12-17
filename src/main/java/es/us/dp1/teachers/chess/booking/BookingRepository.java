package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface BookingRepository extends CrudRepository<Booking, Integer> {

    List<Booking> findByTableIdAndBookingDateAndStatus(Integer tableId, LocalDate bookingDate, BookingStatus status);
}
