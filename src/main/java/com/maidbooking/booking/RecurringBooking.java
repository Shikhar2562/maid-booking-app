package com.maidbooking.booking;

import com.maidbooking.domain.Slot;
import java.time.*;
import java.util.*;
public class RecurringBooking implements BookingStrategy {
    public String type() { return "RECURRING"; }
    public List<Slot> slots(BookingRequest r, Instant now) {
        if (r.start() == null || !r.start().isAfter(now) || r.repeatWeeks() == null || r.repeatWeeks() < 1
            || r.repeatWeeks() > 12 || r.days() == null || r.days().isEmpty())
            throw new IllegalArgumentException("Future start, days and 1-12 weeks required");
        List<Slot> result = new ArrayList<>();
        ZonedDateTime first = r.start().atZone(ZoneOffset.UTC);
        for (int i = 0; i < r.repeatWeeks() * 7; i++) {
            ZonedDateTime date = first.plusDays(i);
            if (r.days().contains(date.getDayOfWeek())) {
                Instant start = date.toInstant();
                result.add(new Slot(start, start.plusSeconds(r.durationMinutes() * 60L)));
            }
        }
        return result;
    }
}
