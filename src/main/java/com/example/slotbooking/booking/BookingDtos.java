package com.example.slotbooking.booking;

import java.time.Instant;

public final class BookingDtos {
    private BookingDtos() {}
    public record BookingResponse(Long bookingId, Long slotId, String resourceName, Instant startTime, Instant endTime, String status, Instant bookedAt, Long userId, String userName, String userEmail) {}
}
