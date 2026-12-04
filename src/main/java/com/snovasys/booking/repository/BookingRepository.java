package com.snovasys.booking.repository;
import com.snovasys.booking.model.Booking; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*;
public interface BookingRepository extends JpaRepository<Booking,Long>{
 Optional<Booking> findByIdempotencyKey(String key);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select b from Booking b where b.id=:id") Optional<Booking> lockById(@Param("id") Long id);
 List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}
