package com.example.slotbooking.slot;

import com.example.slotbooking.booking.BookingRepository;
import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.user.*;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SlotService {
    private final SlotRepository slots; private final UserRepository users; private final BookingRepository bookings;
    public SlotService(SlotRepository slots, UserRepository users, BookingRepository bookings) { this.slots=slots; this.users=users; this.bookings=bookings; }
    @Transactional public SlotDtos.SlotResponse create(SlotDtos.CreateSlotRequest request, Long managerId) {
        validateRange(request.startTime(), request.endTime());
        AppUser manager=users.findById(managerId).orElseThrow(() -> ApiException.notFound("Manager account not found"));
        try { Slot slot=slots.saveAndFlush(new Slot(request.resourceName(), request.startTime(), request.endTime(), manager)); return response(slot, false); }
        catch (DataIntegrityViolationException ex) { throw ApiException.conflict("This resource already has a slot overlapping the requested time range."); }
    }
    @Transactional(readOnly=true) public List<SlotDtos.SlotResponse> list(boolean availableOnly) {
        return slots.findUpcoming(availableOnly).stream().map(s -> response(s, bookings.existsBySlot_Id(s.getId()))).toList();
    }
    @Transactional public SlotDtos.SlotResponse setBlocked(Long id, boolean blocked) {
        Slot slot=slots.findByIdForUpdate(id).orElseThrow(() -> ApiException.notFound("Slot not found"));
        if (blocked && bookings.existsBySlot_Id(id)) throw ApiException.conflict("A booked slot cannot be blocked.");
        slot.setStatus(blocked ? SlotStatus.BLOCKED : SlotStatus.AVAILABLE);
        return response(slot, bookings.existsBySlot_Id(id));
    }
    private void validateRange(Instant start, Instant end) {
        if (!end.isAfter(start)) throw ApiException.badRequest("endTime must be later than startTime");
        if (!start.isAfter(Instant.now())) throw ApiException.badRequest("Slots must start in the future");
    }
    private SlotDtos.SlotResponse response(Slot s, boolean booked) { return new SlotDtos.SlotResponse(s.getId(), s.getResourceName(), s.getStartTime(), s.getEndTime(), s.getStatus().name(), booked); }
}
