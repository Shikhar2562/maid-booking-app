package com.maidbooking.booking;

import com.maidbooking.domain.Slot;
import java.time.*;
import java.util.List;
public class ScheduledBooking implements BookingStrategy {
    public String type() { return "SCHEDULED"; }
    public List<Slot> slots(BookingRequest r, Instant now) {
        if (r.start() == null || !r.start().isAfter(now)) throw new IllegalArgumentException("Future start required");
        return List.of(new Slot(r.start(), r.start().plusSeconds(r.durationMinutes() * 60L)));
    }
}
