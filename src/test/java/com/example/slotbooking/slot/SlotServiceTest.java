package com.example.slotbooking.slot;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.example.slotbooking.booking.BookingRepository;
import com.example.slotbooking.common.ApiException;
import com.example.slotbooking.user.AppUser;
import com.example.slotbooking.user.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;

class SlotServiceTest {
    private SlotRepository slots;
    private UserRepository users;
    private BookingRepository bookings;
    private SlotService service;

    @BeforeEach void setUp() {
        slots = Mockito.mock(SlotRepository.class);
        users = Mockito.mock(UserRepository.class);
        bookings = Mockito.mock(BookingRepository.class);
        service = new SlotService(slots, users, bookings);
    }

    @Test void rejectsEndTimeThatIsNotAfterStartTime() {
        Instant start = Instant.now().plusSeconds(600);
        var request = new SlotDtos.CreateSlotRequest("Room A", start, start);
        assertThrows(ApiException.class, () -> service.create(request, 1L));
        verifyNoInteractions(users, slots);
    }

    @Test void reportsConflictWhenDatabaseRejectsOverlappingResourceSlot() {
        Instant start = Instant.now().plusSeconds(600);
        var request = new SlotDtos.CreateSlotRequest("Room A", start, start.plusSeconds(1800));
        when(users.findById(1L)).thenReturn(Optional.of(mock(AppUser.class)));
        when(slots.saveAndFlush(any(Slot.class))).thenThrow(new DataIntegrityViolationException("exclusion constraint"));
        ApiException error = assertThrows(ApiException.class, () -> service.create(request, 1L));
        assertTrue(error.getMessage().contains("overlapping"));
    }
}
