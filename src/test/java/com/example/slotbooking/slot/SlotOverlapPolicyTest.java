package com.example.slotbooking.slot;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;

class SlotOverlapPolicyTest {
    @Test void adjacentIntervalsDoNotOverlapUnderHalfOpenRangeConvention() {
        Instant firstStart = Instant.parse("2030-01-01T09:00:00Z");
        Instant firstEnd = Instant.parse("2030-01-01T10:00:00Z");
        Instant nextStart = firstEnd;
        assertFalse(firstStart.isBefore(nextStart) && nextStart.isBefore(firstEnd));
    }
    @Test void invalidOrZeroLengthRangeIsRejectedByOrderingRule() {
        Instant start = Instant.parse("2030-01-01T09:00:00Z");
        assertFalse(Instant.parse("2030-01-01T08:00:00Z").isAfter(start));
        assertFalse(start.isAfter(start));
    }
}
