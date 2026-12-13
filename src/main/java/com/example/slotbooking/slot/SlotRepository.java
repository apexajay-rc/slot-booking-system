package com.example.slotbooking.slot;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SlotRepository extends JpaRepository<Slot, Long> {
    @Query("select s from Slot s where (:availableOnly = false or (s.status = com.example.slotbooking.slot.SlotStatus.AVAILABLE and not exists (select b.id from Booking b where b.slot = s))) and s.endTime > CURRENT_TIMESTAMP order by s.startTime")
    List<Slot> findUpcoming(@Param("availableOnly") boolean availableOnly);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from Slot s where s.id = :id") Optional<Slot> findByIdForUpdate(@Param("id") Long id);
}
