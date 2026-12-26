package com.movie.reservation.repo;
import com.movie.reservation.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long> {
 List<Booking> findByUserIdOrderByBookingDateDesc(Long userId);
 List<Booking> findByUserNameIgnoreCaseOrderByBookingDateDesc(String name);
 Optional<Booking> findByIdempotencyKey(String key);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select b from Booking b where b.id=:id")
 Optional<Booking> findByIdForUpdate(@Param("id") Long id);
}
