package com.maidbooking.repository;

import com.maidbooking.domain.Booking;
import java.util.*;
public interface BookingRepository {
    Booking save(Booking booking);
    Optional<Booking> find(UUID id);
    List<Booking> byMaid(UUID maidId);
}
