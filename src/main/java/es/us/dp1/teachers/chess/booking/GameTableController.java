package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.teachers.chess.exceptions.ResourceNotFoundException;

@RestController
@RequestMapping("/api/v1/tables")
public class GameTableController {

    private static final int OPENING_HOUR = 9;
    private static final int LAST_SLOT = 22;

    private final BookingService bookingService;

    @Autowired
    public GameTableController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // required = false: si falta el parámetro, Spring lanzaría MissingServletRequestParameterException
    // y el ExceptionHandlerController del seed la convertiría en un 500. Lo comprobamos nosotros.
    @GetMapping("/{id}/availability")
    public ResponseEntity<AvailabilityDTO> availability(@PathVariable Integer id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        GameTable table = bookingService.findTableById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GameTable", "id", id));
        if (date == null)
            return ResponseEntity.badRequest().build();

        Set<Integer> busy = new HashSet<>();
        for (Booking b : bookingService.findConfirmedBookings(id, date))
            for (int h = b.getStartHour(); h < b.getStartHour() + b.getHours(); h++)
                busy.add(h);

        List<Integer> free = new ArrayList<>();
        for (int h = OPENING_HOUR; h <= LAST_SLOT; h++)
            if (!busy.contains(h))
                free.add(h);
        return ResponseEntity.ok(new AvailabilityDTO(table.getCode(), date, free));
    }
}
