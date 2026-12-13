package com.example.slotbooking.booking;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    boolean existsBySlot_Id(Long slotId);
    List<Booking> findByUser_IdOrderByBookedAtDesc(Long userId);
    List<Booking> findAllByOrderByBookedAtDesc();
}
