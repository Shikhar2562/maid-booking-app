package com.maidbooking.domain;

import java.time.Instant;
public record Slot(Instant start, Instant end) {
    public Slot {
        if (start == null || end == null || !start.isBefore(end)) throw new IllegalArgumentException("Invalid slot");
    }
    public boolean overlaps(Slot other) { return start.isBefore(other.end) && other.start.isBefore(end); }
    public boolean contains(Slot other) { return !other.start.isBefore(start) && !other.end.isAfter(end); }
}
