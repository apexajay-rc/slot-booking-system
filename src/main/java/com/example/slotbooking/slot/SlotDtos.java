package com.example.slotbooking.slot;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public final class SlotDtos {
    private SlotDtos() {}
    public record CreateSlotRequest(@NotBlank @Size(max=120) String resourceName, @NotNull Instant startTime, @NotNull Instant endTime) {}
    public record SlotResponse(Long id, String resourceName, Instant startTime, Instant endTime, String status, boolean booked) {}
}
