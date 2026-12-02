package com.maidbooking.booking;

import com.maidbooking.domain.Slot;
import java.time.*;
import java.util.List;
public class InstantBooking implements BookingStrategy {
    public String type() { return "INSTANT"; }
    public List<Slot> slots(BookingRequest r, Instant now) {
        return List.of(new Slot(now, now.plusSeconds(r.durationMinutes() * 60L)));
    }
}
