package com.movie.reservation.repo;
import com.movie.reservation.model.Seat;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface SeatRepository extends JpaRepository<Seat,Long> {
 List<Seat> findByMovieIdOrderBySeatNumber(Long movieId);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select s from Seat s where s.movie.id=:movieId and s.seatNumber in :numbers")
 List<Seat> lockSeats(@Param("movieId") Long movieId,@Param("numbers") Collection<String> numbers);
}
