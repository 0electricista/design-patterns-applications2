package es.us.dp1.teachers.chess.booking;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

public interface GameTableRepository extends CrudRepository<GameTable, Integer> {

    List<GameTable> findAll();

    // Ejercicio 1: modifique esta consulta
    @Query("SELECT t FROM GameTable t")
    List<GameTable> findBusyTables(LocalDate from, LocalDate to, Long minHours);
}
