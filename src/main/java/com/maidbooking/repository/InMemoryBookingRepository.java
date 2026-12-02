package com.maidbooking.repository;

import com.maidbooking.domain.Booking;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
public class InMemoryBookingRepository implements BookingRepository {
    private final Map<UUID, Booking> data = new ConcurrentHashMap<>();
    public Booking save(Booking value) { data.put(value.id(), value); return value; }
    public Optional<Booking> find(UUID id) { return Optional.ofNullable(data.get(id)); }
    public List<Booking> byMaid(UUID maidId) { return data.values().stream().filter(b -> b.maidId().equals(maidId)).toList(); }
}
