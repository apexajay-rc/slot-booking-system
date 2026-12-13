package com.example.slotbooking.booking;

import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.slot.*;
import com.example.slotbooking.user.*;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingService {
    private final BookingRepository bookings; private final SlotRepository slots; private final UserRepository users;
    public BookingService(BookingRepository bookings, SlotRepository slots, UserRepository users) { this.bookings=bookings; this.slots=slots; this.users=users; }
    @Transactional public BookingDtos.BookingResponse book(Long slotId, Long userId) {
        Slot slot=slots.findByIdForUpdate(slotId).orElseThrow(() -> ApiException.notFound("Slot not found"));
        if (slot.getStatus()!=SlotStatus.AVAILABLE) throw ApiException.conflict("This slot is not available.");
        if (!slot.getStartTime().isAfter(Instant.now())) throw ApiException.conflict("This slot has already started.");
        if (bookings.existsBySlot_Id(slotId)) throw ApiException.conflict("This slot has already been booked.");
        AppUser user=users.findById(userId).orElseThrow(() -> ApiException.notFound("User account not found"));
        try { return response(bookings.saveAndFlush(new Booking(slot, user))); }
        catch (DataIntegrityViolationException ex) { throw ApiException.conflict("This slot has already been booked."); }
    }
    @Transactional(readOnly=true) public List<BookingDtos.BookingResponse> ownBookings(Long userId) { return bookings.findByUser_IdOrderByBookedAtDesc(userId).stream().map(this::response).toList(); }
    @Transactional(readOnly=true) public List<BookingDtos.BookingResponse> allBookings() { return bookings.findAllByOrderByBookedAtDesc().stream().map(this::response).toList(); }
    private BookingDtos.BookingResponse response(Booking b) {
        Slot s=b.getSlot(); AppUser u=b.getUser();
        return new BookingDtos.BookingResponse(b.getId(), s.getId(), s.getResourceName(), s.getStartTime(), s.getEndTime(), b.getStatus().name(), b.getBookedAt(), u.getId(), u.getFullName(), u.getEmail());
    }
}
