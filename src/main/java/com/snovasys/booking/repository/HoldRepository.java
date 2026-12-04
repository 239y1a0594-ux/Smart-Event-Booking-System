package com.snovasys.booking.repository;
import com.snovasys.booking.model.SeatHold; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.time.Instant; import java.util.*;
public interface HoldRepository extends JpaRepository<SeatHold,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select h from SeatHold h where h.id=:id") Optional<SeatHold> lockById(@Param("id") Long id);
 @Query("select h from SeatHold h where h.eventId=:eventId and h.status='ACTIVE' and h.expiresAt<=:now") List<SeatHold> expired(@Param("eventId") Long eventId,@Param("now") Instant now);
 List<SeatHold> findByUserIdOrderByCreatedAtDesc(Long userId);
 @Query("select distinct h.eventId from SeatHold h where h.status='ACTIVE' and h.expiresAt<=:now") List<Long> expiredEventIds(@Param("now") Instant now);
}
