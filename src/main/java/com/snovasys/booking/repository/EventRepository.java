package com.snovasys.booking.repository;
import com.snovasys.booking.model.Event; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.Optional;
public interface EventRepository extends JpaRepository<Event,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from Event e where e.id=:id") Optional<Event> lockById(@Param("id") Long id);
}
