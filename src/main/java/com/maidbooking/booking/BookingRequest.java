package com.maidbooking.booking;

import java.time.*;
import java.util.*;
public record BookingRequest(UUID maidId, String customerId, String service, String type,
                             Instant start, int durationMinutes, Integer repeatWeeks, Set<DayOfWeek> days) {
    public BookingRequest {
        if (maidId == null || customerId == null || customerId.isBlank() || service == null || service.isBlank()
            || type == null || type.isBlank() || durationMinutes < 1 || durationMinutes > 1440)
            throw new IllegalArgumentException("Invalid booking request");
    }
}
