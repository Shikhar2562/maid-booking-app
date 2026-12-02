package com.maidbooking.booking;

import com.maidbooking.domain.Slot;
import java.time.*;
import java.util.List;
public interface BookingStrategy {
    String type();
    List<Slot> slots(BookingRequest request, Instant now);
}
