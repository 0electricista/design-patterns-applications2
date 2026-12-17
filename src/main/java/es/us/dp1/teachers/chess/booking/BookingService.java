package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {

    private final GameTableRepository tableRepository;
    private final BookingRepository bookingRepository;

    @Autowired
    public BookingService(GameTableRepository tableRepository, BookingRepository bookingRepository) {
        this.tableRepository = tableRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional(readOnly = true)
    public List<GameTable> findAllTables() {
        return tableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<GameTable> findTableById(Integer id) {
        return tableRepository.findById(id);
    }

    /** Reservas CONFIRMADAS de una mesa en un día. */
    @Transactional(readOnly = true)
    public List<Booking> findConfirmedBookings(Integer tableId, LocalDate date) {
        return bookingRepository.findByTableIdAndBookingDateAndStatus(tableId, date, BookingStatus.CONFIRMED);
    }

    @Transactional(readOnly = true)
    public List<GameTable> getBusyTables(LocalDate from, LocalDate to, Long minHours) {
        return tableRepository.findBusyTables(from, to, minHours);
    }
}
